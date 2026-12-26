package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.api.research.effects.ResearchEffectData;
import com.portingdeadmods.researchd.impl.SyncEffectDataPayload;
import dev.sts.researchdsync.PayloadSnapshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** See {@link PayloadSnapshot}. */
@Mixin(value = SyncEffectDataPayload.class, remap = false)
public abstract class SyncEffectDataPayloadMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, remap = false)
    private static ResearchEffectData<?> sts$copy(ResearchEffectData<?> live) {
        return PayloadSnapshot.copy(ResearchEffectData.STREAM_CODEC, live);
    }
}
