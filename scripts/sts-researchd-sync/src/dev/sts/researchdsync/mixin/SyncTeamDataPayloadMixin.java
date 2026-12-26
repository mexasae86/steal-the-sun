package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.impl.team.ResearchTeamMap;
import com.portingdeadmods.researchd.networking.team.manager.SyncTeamDataPayload;
import dev.sts.researchdsync.PayloadSnapshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** See {@link PayloadSnapshot}. */
@Mixin(value = SyncTeamDataPayload.class, remap = false)
public abstract class SyncTeamDataPayloadMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, remap = false)
    private static ResearchTeamMap sts$copy(ResearchTeamMap live) {
        return PayloadSnapshot.copy(ResearchTeamMap.STREAM_CODEC, live);
    }
}
