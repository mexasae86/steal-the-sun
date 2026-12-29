package dev.sts.researchdsync.mixin;

import dev.sts.researchdsync.StsResearchdSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Logging only: reports how many syncs were skipped by each re-init.
@Mixin(targets = "com.portingdeadmods.researchd.utils.researches.ResearchTeamHelperServer", remap = false)
public abstract class ResearchTeamHelperServerMixin {
    @Inject(method = "reinitializeAllTeamEffects", at = @At("RETURN"), remap = false)
    private static void sts$logSkipped(CallbackInfo ci) {
        System.out.println("[sts_researchd_sync] team effects re-initialised, skipped "
            + StsResearchdSync.suppressed + " per-effect syncs (the full map is sent once instead)");
        StsResearchdSync.suppressed = 0;
    }
}
