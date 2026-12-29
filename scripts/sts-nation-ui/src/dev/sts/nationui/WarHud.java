package dev.sts.nationui;

import dev.tacyeet.warringnations.nation.NationPermission;
import dev.tacyeet.warringnations.network.WnClientState.CaptureEntry;
import dev.tacyeet.warringnations.network.WnClientState.NationEntry;
import dev.tacyeet.warringnations.network.WnClientState.WarEntry;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Война вверху по центру экрана и просьбы других наций справа. */
final class WarHud {
    private static final int W = 236, NOTICE_MS = 12000, FILL = 0xE01A120D;
    private static final Ui UI = new Ui();
    /** Просьбы, о которых уже сказали. */
    private static final Set<String> SEEN = new HashSet<>();
    private static NationEntry notice;
    private static long noticeUntil;
    private static int researchBottom;

    private WarHud() {}

    static void forget() {
        SEEN.clear();
        notice = null;
    }

    static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || mc.getDebugOverlay().showDebugScreen()) return;
        researchBottom = ResearchHud.draw(g);
        if (!Nations.state().inNation()) return;
        UI.begin(g, -1000, -1000, 0);
        if (mc.screen instanceof NationScreen) return;
        int y = 4;
        List<WarEntry> wars = Nations.ownWars();
        for (WarEntry war : wars.stream().limit(3).toList()) y = war(war, (g.guiWidth() - W) / 2, y) + 5;
        capture(g, y);
        if (!vote(g)) request(g);
    }

    static boolean isWarBar(String title) {
        return Nations.ownWars().stream().anyMatch(war -> title.contains(war.attackerName()) && title.contains(war.defenderName()));
    }

    private static int war(WarEntry war, int x, int y) {
        ServerData.War info = ServerData.war(war.warId());
        if (!info.known()) return y - 5;
        boolean fighting = Nations.fighting(war);
        boolean losing = info.own().held() > 0 || info.own().contested();
        boolean taking = info.enemy().held() > 0 || info.enemy().contested();
        boolean safe = fighting && !taking && !losing && !ServerData.presence(Nations.enemy(war)).raidable();
        boolean peace = Nations.offersPeace(war);
        int h = 19 + (losing ? 24 : 0) + (taking ? 24 : 0) + (safe ? 12 : 0) + (peace ? 12 : 0);
        UI.g.fill(x - 1, y - 1, x + W + 1, y + h + 1, Ui.OUTLINE);
        UI.box(x, y, W, h, FILL, losing ? Ui.RED : Ui.FRAME);
        Icon.SWORD.draw(UI.g, x + 7, y + 5, 1, Ui.RED);
        String clock = Ui.clock(info.left());
        UI.text((fighting ? "War with " : "War soon: ") + Nations.enemyName(war), x + 21, y + 6, W - 36 - UI.font.width(clock), Ui.INK);
        UI.right(clock, x + W - 7, y + 6, Ui.GOLD);
        int row = y + 19;
        if (losing) row = hold("Your capital is falling", info.own(), Ui.RED, x, row);
        if (taking) row = hold("Taking their capital", info.enemy(), Ui.GREEN, x, row);
        if (safe) {
            UI.text("Too few of them online: no raids now", x + 7, row, W - 14, Ui.MUTED);
            row += 12;
        }
        if (peace) UI.text("They offer peace: open the nation menu", x + 7, row, W - 14, Ui.BLUE);
        return y + h;
    }

    private static int hold(String text, ServerData.Side side, int color, int x, int y) {
        int goal = Math.max(1, ServerData.rule("holdSeconds"));
        String count = Ui.clock(side.held()) + " / " + Ui.clock(goal);
        Icon.CROWN.draw(UI.g, x + 7, y - 1, 1, Ui.GOLD);
        UI.text(side.contested() ? "Capital contested" : text, x + 21, y, W - 34 - UI.font.width(count), side.contested() ? Ui.ORANGE : color);
        UI.right(count, x + W - 7, y, Ui.INK);
        UI.bar(x + 7, y + 11, W - 14, 7, side.held() / (float) goal, side.contested() ? Ui.ORANGE : color);
        return y + 24;
    }

    /** Захват соседнего чанка: только пока стоишь в нем. */
    private static void capture(GuiGraphics g, int y) {
        var player = Minecraft.getInstance().player;
        String dimension = player.level().dimension().location().toString();
        for (CaptureEntry capture : Nations.state().activeCaptures()) {
            if (capture.chunkX() != player.chunkPosition().x || capture.chunkZ() != player.chunkPosition().z || !capture.dimension().equals(dimension)) continue;
            boolean ours = capture.capturerNationId().equals(Nations.ownId());
            int x = (g.guiWidth() - W) / 2;
            UI.g.fill(x - 1, y - 1, x + W + 1, y + 31, Ui.OUTLINE);
            UI.box(x, y, W, 30, FILL, Ui.FRAME);
            UI.text(ours ? "Capturing this chunk" : "This chunk is being captured", x + 7, y + 6, Ui.INK);
            UI.right(Math.round(capture.fraction() * 100) + "%", x + W - 7, y + 6, Ui.INK);
            UI.bar(x + 7, y + 17, W - 14, 7, capture.fraction(), ours ? Ui.GREEN : Ui.RED);
            return;
        }
    }

    /** Висит, пока игрок не проголосует; у того, кто может объявить войну, и после решения. */
    private static boolean vote(GuiGraphics g) {
        ServerData.Vote vote = ServerData.vote(Nations.me());
        if (vote == null || (vote.passed() ? !Nations.can(NationPermission.DECLARE_WAR) : vote.mine() != null)) return false;
        NationEntry target = Nations.state().nationById(vote.target()).orElse(null);
        if (target == null) return false;
        box(g, target, VoteCard.title(vote, target), (vote.passed() ? "Declare it" : "Vote") + " in the nation menu. " + Ui.clock(vote.left()));
        return true;
    }

    private static void request(GuiGraphics g) {
        Set<String> now = new HashSet<>();
        for (NationEntry nation : Nations.others()) {
            UUID id = nation.nationId();
            if (!Nations.hasRequest(id)) continue;
            String key = DiplomacyPage.requestText(nation);
            now.add(key);
            if (SEEN.contains(key)) continue;
            notice = nation;
            noticeUntil = Util.getMillis() + NOTICE_MS;
        }
        SEEN.clear();
        SEEN.addAll(now);
        if (notice == null || Util.getMillis() > noticeUntil || !Nations.hasRequest(notice.nationId())) return;
        box(g, notice, DiplomacyPage.requestText(notice), "Open the nation menu to answer.");
    }

    private static void box(GuiGraphics g, NationEntry nation, String text, String hint) {
        int w = Math.min(220, Math.max(UI.font.width(text), UI.font.width(hint)) + 42);
        int x = g.guiWidth() - w - 6;
        int y = Math.max(g.guiHeight() / 4, researchBottom + 6);
        UI.g.fill(x - 1, y - 1, x + w + 1, y + 37, Ui.OUTLINE);
        UI.box(x, y, w, 36, FILL, Ui.ORANGE);
        UI.pennant(nation, x + 8, y + 8);
        UI.text(text, x + 32, y + 8, w - 38, Ui.INK);
        UI.text(hint, x + 32, y + 20, w - 38, Ui.MUTED);
    }
}
