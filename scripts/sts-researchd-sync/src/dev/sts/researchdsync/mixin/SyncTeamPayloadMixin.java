package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.impl.team.ResearchTeamImpl;
import com.portingdeadmods.researchd.networking.team.manager.SyncTeamPayload;
import dev.sts.researchdsync.PayloadSnapshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** See {@link PayloadSnapshot}. */
@Mixin(value = SyncTeamPayload.class, remap = false)
public abstract class SyncTeamPayloadMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, remap = false)
    private static ResearchTeamImpl sts$copy(ResearchTeamImpl live) {
        return PayloadSnapshot.copy(ResearchTeamImpl.STREAM_CODEC, live);
    }
}
