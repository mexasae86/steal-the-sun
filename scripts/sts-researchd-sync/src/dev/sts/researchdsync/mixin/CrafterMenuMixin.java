package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.api.ResearchdApi;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CrafterBlock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The Crafter screen should not preview a result the block will refuse to make. */
@Mixin(CrafterMenu.class)
public abstract class CrafterMenuMixin {
    @Shadow
    @Final
    private Player player;

    @Redirect(
            method = "refreshRecipeResult",
            at = @At(value = "INVOKE", target =
                    "Lnet/minecraft/world/level/block/CrafterBlock;getPotentialResults(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/CraftingInput;)Ljava/util/Optional;"))
    private Optional<RecipeHolder<CraftingRecipe>> sts$onlyResearched(Level level, CraftingInput input) {
        return CrafterBlock.getPotentialResults(level, input)
                .filter(holder -> !ResearchdApi.isRecipeBlocked(player, holder));
    }
}
