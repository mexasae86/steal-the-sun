package dev.sts.researchdsync;

import dev.sts.researchdsync.client.ClientSetup;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Steal the Sun: Researchd sync fix.
 * Researchd 1.2.5 re-runs every team's research effects on each player login
 * and /reload, and each effect broadcasts its team's whole data to every
 * player. That's teams x researches packets per login. Right after the
 * re-init, Researchd already broadcasts the complete effect map in one
 * packet, so the per-effect syncs inside reinitializeAllTeamEffects are
 * dropped (see TeamResearchEffectDataMapMixin).
 */
@Mod(StsResearchdSync.MODID)
public class StsResearchdSync {
    public static final String MODID = "sts_researchd_sync";
    public static int suppressed = 0;

    public StsResearchdSync(IEventBus bus, Dist dist) {
        System.out.println("[sts_researchd_sync] loaded: per-effect syncs during team re-init will be skipped");
        if (dist == Dist.CLIENT) ClientSetup.register(bus);
    }

    /** True if the current call is inside ResearchTeamHelperServer.reinitializeAllTeamEffects. */
    public static boolean inReinit() {
        return StackWalker.getInstance().walk(s -> s.limit(32).anyMatch(f ->
            "reinitializeAllTeamEffects".equals(f.getMethodName())
            && f.getClassName().endsWith(".ResearchTeamHelperServer")));
    }
}
