package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.api.ResearchdApi;
import com.tacz.guns.inventory.GunSmithTableMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** TaCZ looks its gun recipes up by id, which Researchd does not filter: any table could craft any gun. */
@Mixin(value = GunSmithTableMenu.class, remap = false)
public abstract class GunSmithTableMenuMixin {
    @Inject(method = "doCraft", at = @At("HEAD"), cancellable = true, remap = false)
    private void sts$requireResearch(ResourceLocation recipeId, Player player, CallbackInfo ci) {
        if (!ResearchdApi.isRecipeBlocked(player, recipeId)) return;
        player.displayClientMessage(Component.translatable("message.steal-the-sun.not_researched"), true);
        ci.cancel();
    }
}
