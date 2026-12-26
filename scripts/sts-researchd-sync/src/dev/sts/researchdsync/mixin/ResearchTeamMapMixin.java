package dev.sts.researchdsync.mixin;

import com.portingdeadmods.portingdeadlibs.utils.UniqueArray;
import com.portingdeadmods.researchd.impl.research.SimpleResearchQueue;
import com.portingdeadmods.researchd.impl.team.ResearchTeamImpl;
import com.portingdeadmods.researchd.impl.team.ResearchTeamMap;
import com.portingdeadmods.researchd.impl.team.TeamResearches;
import com.portingdeadmods.researchd.impl.team.TeamSocialManagerImpl;
import java.util.HashMap;
import java.util.UUID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Researchd 1.2.5 gives every new team the same TeamResearches.EMPTY and TeamSocialManagerImpl.EMPTY objects,
 * and both are mutable. Until the server restarts, all teams created since the last start share one queue,
 * one progress and one invite list, and each new team resets them. Give every team its own objects.
 */
@Mixin(value = ResearchTeamMap.class, remap = false)
public abstract class ResearchTeamMapMixin {
    @Redirect(
            method = "createEmptyTeam",
            at = @At(
                    value = "NEW",
                    target = "(Ljava/util/UUID;Ljava/lang/String;)Lcom/portingdeadmods/researchd/impl/team/ResearchTeamImpl;"),
            remap = false)
    private ResearchTeamImpl sts$ownState(UUID id, String name) {
        // creationTime 0 = not set yet, createDefaultTeam sets it right after
        return new ResearchTeamImpl(
                name,
                id,
                new HashMap<>(),
                new TeamSocialManagerImpl(new UniqueArray<>(), new UniqueArray<>(), new UniqueArray<>()),
                new TeamResearches(new SimpleResearchQueue(), new HashMap<>(), new HashMap<>()),
                new HashMap<>(),
                0L);
    }
}
