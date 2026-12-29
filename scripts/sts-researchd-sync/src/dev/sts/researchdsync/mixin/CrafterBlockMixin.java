package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.api.ResearchdApi;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The vanilla Crafter crafts on a scheduled tick, where Researchd has no team, so it made locked items.
 * The result is filtered after the lookup: the Crafter's recipe cache is shared by all teams.
 */
@Mixin(CrafterBlock.class)
public abstract class CrafterBlockMixin {
    @Redirect(
            method = "dispenseFrom",
            at = @At(value = "INVOKE", target =
                    "Lnet/minecraft/world/level/block/CrafterBlock;getPotentialResults(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/CraftingInput;)Ljava/util/Optional;"))
    private Optional<RecipeHolder<CraftingRecipe>> sts$onlyResearched(
            Level level, CraftingInput input, BlockState state, ServerLevel serverLevel, BlockPos pos) {
        Optional<RecipeHolder<CraftingRecipe>> recipe = CrafterBlock.getPotentialResults(level, input);
        BlockEntity crafter = level.getBlockEntity(pos);
        UUID team = crafter == null ? null : ResearchdApi.getOrMigratePlacedByTeam(crafter, level);
        return team == null ? recipe : recipe.filter(holder -> !ResearchdApi.isRecipeBlocked(level, team, holder));
    }
}
