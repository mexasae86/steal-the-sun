package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.client.screens.research.AbstractResearchScreen;
import dev.sts.researchdsync.client.Unlocks;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Adds the icons of everything a research unlocks to its tooltip in the tree. */
@Mixin(value = AbstractResearchScreen.class, remap = false)
public abstract class AbstractResearchScreenMixin {
    @Redirect(method = "renderTooltip",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderComponentTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;II)V"),
            remap = false)
    private void sts$withIcons(GuiGraphics graphics, Font font, List<Component> text, int mouseX, int mouseY) {
        if (Unlocks.hovered.isEmpty()) graphics.renderComponentTooltip(font, text, mouseX, mouseY);
        else graphics.renderTooltip(font, text, Optional.of(new Unlocks.Icons(Unlocks.hovered)), mouseX, mouseY);
    }
}
