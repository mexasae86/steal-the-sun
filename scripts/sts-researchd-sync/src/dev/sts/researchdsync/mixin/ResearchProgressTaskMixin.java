package dev.sts.researchdsync.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Progress is a float that grows by 1/200 or 1/400 of a pack per tick, so rounding can leave it a hair short of the
 * goal after the last pack and ask for one more. Less than 1% of a pack left counts as done.
 */
@Mixin(targets = "com.portingdeadmods.researchd.impl.ResearchProgress$Task", remap = false)
public abstract class ResearchProgressTaskMixin {
    @Shadow
    private float progress;

    @Shadow
    @Final
    private float maxProgress;

    @Inject(method = "addProgress", at = @At("RETURN"), remap = false)
    private void sts$finishRounding(float added, CallbackInfo ci) {
        if (this.maxProgress - this.progress < 0.01f) {
            this.progress = this.maxProgress;
        }
    }
}
