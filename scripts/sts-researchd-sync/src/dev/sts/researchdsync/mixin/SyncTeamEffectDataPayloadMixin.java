package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.impl.TeamResearchEffectDataMap;
import com.portingdeadmods.researchd.networking.team.manager.SyncTeamEffectDataPayload;
import dev.sts.researchdsync.PayloadSnapshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** See {@link PayloadSnapshot}. */
@Mixin(value = SyncTeamEffectDataPayload.class, remap = false)
public abstract class SyncTeamEffectDataPayloadMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, remap = false)
    private static TeamResearchEffectDataMap sts$copy(TeamResearchEffectDataMap live) {
        return PayloadSnapshot.copy(TeamResearchEffectDataMap.STREAM_CODEC, live);
    }
}
