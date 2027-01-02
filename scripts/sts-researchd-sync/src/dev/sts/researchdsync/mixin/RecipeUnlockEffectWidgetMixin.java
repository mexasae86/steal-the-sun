package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.api.client.widgets.AbstractResearchInfoWidget;
import com.portingdeadmods.researchd.client.impl.info.effects.RecipeUnlockEffectWidget;
import com.portingdeadmods.researchd.compat.RecipeViewerHelper;
import com.portingdeadmods.researchd.impl.research.effect.RecipeUnlockEffect;
import com.portingdeadmods.researchd.utils.GuiUtils;
import dev.sts.researchdsync.client.Unlocks;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Researchd shows everything a research unlocks in one slot that flips through
 * the items, with the raw recipe ids as its tooltip. Show every item at once:
 * the name on hover, the recipe on click.
 */
@Mixin(value = RecipeUnlockEffectWidget.class, remap = false)
public abstract class RecipeUnlockEffectWidgetMixin extends AbstractResearchInfoWidget<RecipeUnlockEffect> {
    @Unique private static final int sts$COLUMNS = 6;
    @Shadow @Final public List<RecipeHolder<?>> recipes;
    @Unique private List<ItemStack> sts$items;

    private RecipeUnlockEffectWidgetMixin() {
        super(0, 0, null);
    }

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void sts$collect(int x, int y, RecipeUnlockEffect effect, CallbackInfo ci) {
        this.sts$items = Unlocks.of(effect);
        if (this.sts$items.isEmpty()) return;
        this.setWidth(Math.min(this.sts$items.size(), sts$COLUMNS) * Unlocks.CELL);
        this.setHeight((this.sts$items.size() + sts$COLUMNS - 1) / sts$COLUMNS * Unlocks.CELL);
    }

    @Unique
    private ItemStack sts$at(double mouseX, double mouseY) {
        int column = (int) Math.floor((mouseX - this.getX()) / Unlocks.CELL), row = (int) Math.floor((mouseY - this.getY()) / Unlocks.CELL);
        int i = row * sts$COLUMNS + column;
        return column < 0 || column >= sts$COLUMNS || row < 0 || i >= this.sts$items.size() ? ItemStack.EMPTY : this.sts$items.get(i);
    }

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true, remap = false)
    private void sts$grid(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (this.sts$items.isEmpty()) return;
        ci.cancel();
        for (int i = 0; i < this.sts$items.size(); i++) {
            int x = this.getX() + i % sts$COLUMNS * Unlocks.CELL, y = this.getY() + i / sts$COLUMNS * Unlocks.CELL;
            graphics.fill(x, y, x + 16, y + 16, BACKGROUND_COLOR);
            graphics.renderItem(this.sts$items.get(i), x, y);
        }
    }

    @Inject(method = "renderTooltip", at = @At("HEAD"), cancellable = true, remap = false)
    private void sts$name(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (this.sts$items.isEmpty()) return;
        ci.cancel();
        ItemStack item = this.isHovered() ? sts$at(mouseX, mouseY) : ItemStack.EMPTY;
        if (!item.isEmpty()) GuiUtils.renderTooltip(List.of(item.getHoverName()));
    }

    @Inject(method = "onClick", at = @At("HEAD"), cancellable = true, remap = false)
    private void sts$recipe(double mouseX, double mouseY, int button, CallbackInfo ci) {
        if (this.sts$items.isEmpty()) return;
        ci.cancel();
        ItemStack item = sts$at(mouseX, mouseY);
        if (!item.isEmpty()) RecipeViewerHelper.openRecipesByResult(item);
    }
}
