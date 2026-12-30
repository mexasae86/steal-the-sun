package dev.sts.researchdsync.client;

import com.portingdeadmods.researchd.impl.research.effect.RecipeUnlockEffect;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

/** The items a research unlocks, and the block of icons that shows them inside a tooltip. */
public final class Unlocks {
    public static final int CELL = 17;

    /** Icons for the tooltip of the research under the mouse, set while the tree is drawn. Empty when there is none. */
    public static List<ItemStack> hovered = List.of();

    private static Object lastEffect;
    private static List<ItemStack> lastItems = List.of();

    private Unlocks() {}

    /** Every item once. Fan catalysts and decorative variants go last, the rest in registry order, which keeps each mod together. */
    public static List<ItemStack> of(RecipeUnlockEffect effect) {
        if (effect == lastEffect) return lastItems;
        var level = Minecraft.getInstance().level;
        List<ItemStack> items = new ArrayList<>();
        for (RecipeHolder<?> recipe : effect.getRecipes(level)) {
            ItemStack result = recipe.value().getResultItem(level.registryAccess());
            if (!result.isEmpty() && items.stream().noneMatch(s -> same(s, result))) items.add(result.copyWithCount(1));
        }
        items.sort(Comparator.<ItemStack>comparingInt(Unlocks::rank)
                .thenComparingInt(s -> BuiltInRegistries.ITEM.getId(s.getItem()))
                .thenComparing(s -> s.getHoverName().getString()));
        lastEffect = effect;
        return lastItems = items;
    }

    /**
     * All TaCZ guns are one item that differs only in its data, so for them the data counts. Everywhere else
     * the data is just a variant, such as the wood of a Sophisticated Storage barrel, and one icon is enough.
     */
    private static boolean same(ItemStack a, ItemStack b) {
        return BuiltInRegistries.ITEM.getKey(a.getItem()).getNamespace().equals("tacz")
                ? ItemStack.isSameItemSameComponents(a, b) : ItemStack.isSameItem(a, b);
    }

    /** Some researches unlock dozens of near-identical variants: keep them behind the machines. */
    private static int rank(ItemStack stack) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id.getNamespace().equals("dndecor")) return 3;
        if (id.getPath().contains("dyeing_catalyst")) return 2;
        return id.getPath().endsWith("_catalyst") ? 1 : 0;
    }

    public record Icons(List<ItemStack> items) implements TooltipComponent {}

    public record IconsView(List<ItemStack> items) implements ClientTooltipComponent {
        private static final int COLUMNS = 10, MAX = 40;

        private int shown() {
            return items.size() <= MAX ? items.size() : MAX - 1; // the last cell says how many are left
        }

        private int cells() {
            return Math.min(items.size(), MAX);
        }

        @Override
        public int getHeight() {
            return (cells() + COLUMNS - 1) / COLUMNS * CELL + 3;
        }

        @Override
        public int getWidth(Font font) {
            return Math.min(cells(), COLUMNS) * CELL;
        }

        @Override
        public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
            for (int i = 0; i < shown(); i++) graphics.renderItem(items.get(i), x + i % COLUMNS * CELL, y + i / COLUMNS * CELL);
            if (shown() < items.size())
                graphics.drawString(font, "+" + (items.size() - shown()), x + (MAX - 1) % COLUMNS * CELL, y + (MAX - 1) / COLUMNS * CELL + 4, 0xFFFFFF);
        }
    }
}
