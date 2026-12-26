package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.api.ResearchdApi;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedcore.upgrades.crafting.CraftingUpgradeContainer;
import net.p3pp3rf1y.sophisticatedcore.util.RecipeHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The crafting upgrade of backpacks and storage asks for all matching recipes, a call Researchd does not filter. */
@Mixin(value = CraftingUpgradeContainer.class, remap = false)
public abstract class CraftingUpgradeContainerMixin {
    @Redirect(
            method = "updateCraftingResult",
            at = @At(value = "INVOKE", target = 
                    "Lnet/p3pp3rf1y/sophisticatedcore/util/RecipeHelper;safeGetRecipesFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Ljava/util/List;"),
            remap = false)
    private <I extends CraftingInput, T extends Recipe<I>> List<RecipeHolder<T>> sts$onlyResearched(
            RecipeType<T> type, I input, Level level,
            Level levelArg, Player player, CraftingContainer grid, ResultContainer result, ResultSlot resultSlot) {
        return RecipeHelper.safeGetRecipesFor(type, input, level).stream()
                .filter(holder -> !ResearchdApi.isRecipeBlocked(player, holder))
                .collect(Collectors.toList());
    }
}
