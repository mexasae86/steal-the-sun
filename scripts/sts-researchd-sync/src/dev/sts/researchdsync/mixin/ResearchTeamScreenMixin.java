package dev.sts.researchdsync.mixin;

import java.lang.reflect.Field;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Researchd 1.2.5 team screen crash: in multiplayer, init() finds no team on
 * the client and calls onClose() before teamNameEdit exists. onClose() then
 * calls teamNameEdit.getValue() -> NullPointerException. The screen has
 * already been closed by super.onClose() at that point, so skip the rest.
 */
@Mixin(targets = "com.portingdeadmods.researchd.client.screens.team.ResearchTeamScreen", remap = false)
public abstract class ResearchTeamScreenMixin {
    private static Field sts$editField;

    @Inject(method = "onClose",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;getValue()Ljava/lang/String;"),
            cancellable = true, remap = false)
    private void sts$skipIfNoEditBox(CallbackInfo ci) {
        try {
            if (sts$editField == null) {
                sts$editField = this.getClass().getDeclaredField("teamNameEdit");
                sts$editField.setAccessible(true);
            }
            if (sts$editField.get(this) == null) ci.cancel();
        } catch (ReflectiveOperationException e) {
            ci.cancel();
        }
    }
}
