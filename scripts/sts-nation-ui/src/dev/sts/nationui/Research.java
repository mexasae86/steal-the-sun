package dev.sts.nationui;

import com.portingdeadmods.researchd.api.ResearchdApi;
import com.portingdeadmods.researchd.api.research.ResearchInstance;
import com.portingdeadmods.researchd.api.team.ResearchTeam;
import com.portingdeadmods.researchd.impl.ResearchProgress;
import com.portingdeadmods.researchd.utils.researches.ResearchTeamHelperClient;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.ModList;

/** Исследования нации из Researchd. Без Researchd этот класс работает, но показывать нечего. */
final class Research {
    static final boolean INSTALLED = ModList.get().isLoaded("researchd");

    private Research() {}

    /** name: null, если ничего не выбрано. */
    record Current(String name, float progress, int queued) {}

    static Current current() {
        return Loaded.current();
    }

    static void openTree() {
        Loaded.openTree();
    }

    /** Классы Researchd трогаем только здесь. */
    private static final class Loaded {
        static Current current() {
            ResearchTeam team = ResearchTeamHelperClient.getTeam();
            if (team == null || team.getQueue().isEmpty()) return new Current(null, 0, 0);
            ResearchInstance research = team.getResearches().get(team.getCurrentResearch());
            if (research == null) return new Current(null, 0, 0);
            ResearchProgress progress = team.getCurrentProgress();
            float part = progress == null || progress.getMaxProgress() <= 0 ? 0 : progress.getProgress() / progress.getMaxProgress();
            return new Current(research.getDisplayName(Minecraft.getInstance().level).getString(), Math.min(1, part), team.getQueue().size() - 1);
        }

        static void openTree() {
            ResearchdApi.openScreen();
        }
    }
}
