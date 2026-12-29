package dev.sts.nationui.mixin;

import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Панель войны самого мода лежит под миникартой. Вместо нее рисует {@link dev.sts.nationui.WarHud}. */
@Mixin(targets = "dev.tacyeet.warringnations.client.hud.WnHudOverlay", remap = false)
public class WnHudOverlayMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private static void sts$hide(GuiGraphics graphics, CallbackInfo ci) {
        ci.cancel();
    }
}
