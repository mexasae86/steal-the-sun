package dev.sts.nationui;

import com.portingdeadmods.researchd.api.ResearchdApi;
import com.portingdeadmods.researchd.api.client.ClientResearchIcon;
import com.portingdeadmods.researchd.api.research.ResearchInstance;
import com.portingdeadmods.researchd.api.team.ResearchQueue;
import com.portingdeadmods.researchd.api.team.ResearchTeam;
import com.portingdeadmods.researchd.impl.ResearchProgress;
import com.portingdeadmods.researchd.networking.research.ResearchQueueRemovePayload;
import com.portingdeadmods.researchd.utils.researches.ResearchTeamHelperClient;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceKey;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

/** Исследования нации из Researchd. Без Researchd этот класс работает, но показывать нечего. */
final class Research {
    static final boolean INSTALLED = ModList.get().isLoaded("researchd");

    private Research() {}

    /** Одно место в очереди. Первое исследуется сейчас. */
    interface Entry {
        String name();

        /** От 0 до 1. */
        float progress();

        /** Значок 16x16. */
        void icon(GuiGraphics g, int x, int y);

        void openInTree();

        /** Вместе с ним Researchd убирает и то, что без него не исследовать. */
        void remove();
    }

    static List<Entry> queue() {
        return INSTALLED ? Loaded.queue() : List.of();
    }

    static void openTree() {
        Loaded.openTree();
    }

    static void forget() {
        if (INSTALLED) Loaded.ICONS.clear();
    }

    /** Классы Researchd трогаем только здесь. */
    private static final class Loaded {
        static final Map<ResourceKey<?>, ClientResearchIcon<?>> ICONS = new HashMap<>();

        record Queued(ResearchTeam team, ResearchInstance research) implements Entry {
            @Override
            public String name() {
                return research.getDisplayName(Minecraft.getInstance().level).getString();
            }

            @Override
            public float progress() {
                ResearchProgress progress = team.getResearchProgresses().get(research.getResearch());
                return progress == null || progress.getMaxProgress() <= 0 ? 0 : Math.min(1, progress.getProgress() / progress.getMaxProgress());
            }

            @Override
            public void icon(GuiGraphics g, int x, int y) {
                ICONS.computeIfAbsent(research.getResearch(), key ->
                    ClientResearchIcon.getClientIcon(research.lookup(Minecraft.getInstance().level).researchIcon())).render(g, x, y, -1000, -1000, 1, 0);
            }

            @Override
            public void openInTree() {
                ResearchdApi.openScreenForResearch(research.getResearch());
            }

            @Override
            public void remove() {
                team.getQueue().remove(research.getResearch(), true);
                PacketDistributor.sendToServer(new ResearchQueueRemovePayload(research.getResearch()));
                team.refreshResearchStatus();
            }
        }

        static List<Entry> queue() {
            ResearchTeam team = ResearchTeamHelperClient.getTeam();
            if (team == null) return List.of();
            ResearchQueue queue = team.getQueue();
            List<Entry> entries = new ArrayList<>();
            for (int i = 0; i < queue.size(); i++) {
                ResearchInstance research = team.getResearches().get(queue.get(i));
                if (research != null) entries.add(new Queued(team, research));
            }
            return entries;
        }

        static void openTree() {
            ResearchdApi.openScreen();
        }
    }
}
