package dev.sts.researchdsync.mixin;

import dev.sts.researchdsync.StsResearchdSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.portingdeadmods.researchd.impl.TeamResearchEffectDataMap", remap = false)
public abstract class TeamResearchEffectDataMapMixin {
    @Inject(method = "sync", at = @At("HEAD"), cancellable = true, remap = false)
    private void sts$skipSyncDuringReinit(CallbackInfo ci) {
        if (StsResearchdSync.inReinit()) {
            StsResearchdSync.suppressed++;
            ci.cancel();
        }
    }
}
