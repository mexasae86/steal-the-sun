package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.api.ResearchdApi;
import com.tacz.guns.client.gui.GunSmithTableScreen;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Shows only researched recipes in the TaCZ crafting tables. */
@Mixin(value = GunSmithTableScreen.class, remap = false)
public abstract class GunSmithTableScreenMixin {
    @Redirect(
            method = "classifyRecipes",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/crafting/RecipeManager;getAllRecipesFor(Lnet/minecraft/world/item/crafting/RecipeType;)Ljava/util/List;"),
            remap = false)
    private <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> sts$onlyResearched(
            RecipeManager manager, RecipeType<T> type) {
        List<RecipeHolder<T>> all = manager.getAllRecipesFor(type);
        Player player = Minecraft.getInstance().player;
        if (player == null) return all;
        return all.stream().filter(holder -> !ResearchdApi.isRecipeBlocked(player, holder)).toList();
    }
}
