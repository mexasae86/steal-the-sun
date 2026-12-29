package dev.sts.nationui;

import dev.sts.nationui.NationScreen.Tab;
import dev.sts.nationui.Ui.Style;
import dev.tacyeet.warringnations.nation.NationPermission;
import dev.tacyeet.warringnations.network.WnClientState;
import dev.tacyeet.warringnations.network.WnClientState.NationEntry;
import dev.tacyeet.warringnations.network.WnClientState.WarEntry;
import java.util.List;
import java.util.UUID;

final class DiplomacyPage implements NationScreen.Page {
    private static final int ROW = 44;

    @Override
    public void draw(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        List<NationEntry> nations = Nations.others();
        if (nations.isEmpty()) ui.text("There are no other nations yet.", x, y + 4, Ui.MUTED);
        int visible = (h - 14) / (ROW + 4);
        int first = ui.list("nations", x, y, w, visible * (ROW + 4) - 4, nations.size(), visible);
        int rowWidth = nations.size() > visible ? w - 8 : w;
        for (int i = 0; i < Math.min(visible, nations.size()); i++) row(screen, ui, nations.get(first + i), x, y + i * (ROW + 4), rowWidth);
        ui.text(blocked() == null ? "Point at a grey button to see why it is grey." : blocked(), x, y + h - 8, Ui.MUTED);
    }

    private static String blocked() {
        return Nations.can(NationPermission.MANAGE_DIPLOMACY) ? null : "Your role can't make agreements.";
    }

    private void row(NationScreen screen, Ui ui, NationEntry nation, int x, int y, int w) {
        UUID id = nation.nationId();
        ServerData.Presence presence = ServerData.presence(id);
        boolean asks = Nations.hasRequest(id);
        ui.box(x, y, w, ROW, asks ? 0xFF3A2414 : Ui.CARD, asks ? Ui.ORANGE : Ui.CARD_LINE);
        ui.pennant(nation, x + 8, y + 12);
        ui.text(nation.name(), x + 32, y + 12, 104, Ui.INK);
        ui.text(Ui.plural(nation.memberCount(), "member") + ", " + presence.online() + " online", x + 32, y + 25, 104, Ui.MUTED);
        ui.hint(x, y, 136, ROW, about(nation));
        int right = buttons(screen, ui, nation, x + w - 8, y + 12);
        String[] status = status(nation);
        int color = asks ? Ui.GOLD : Nations.warWith(id) != null ? Ui.RED : Nations.allied(id) ? Ui.GREEN : Nations.state().napActive().contains(id) ? Ui.BLUE : Ui.INK;
        ui.text(status[0], x + 144, y + 12, right - x - 150, color);
        ui.text(status[1], x + 144, y + 25, right - x - 150, Ui.MUTED);
    }

    private static String about(NationEntry nation) {
        String text = nation.description().isEmpty() ? "" : nation.description() + "\n";
        return text + "Level " + nation.level() + ", " + Ui.plural(nation.claimCount(), "chunk") + ", wars won " + nation.warsWon() + ", lost " + nation.warsLost() + ".";
    }

    private static String[] status(NationEntry nation) {
        UUID id = nation.nationId();
        WnClientState state = Nations.state();
        WarEntry war = Nations.warWith(id);
        if (Nations.hasRequest(id)) return new String[] {requestText(nation), requestHint(nation)};
        if (war != null) {
            return new String[] {"War", (Nations.fighting(war) ? "Ends in " : "Starts in ") + Ui.clock(ServerData.war(war.warId()).left())};
        }
        if (Nations.allied(id)) return new String[] {"Ally", "Can cross our land, not build"};
        if (state.napActive().contains(id)) return new String[] {"Truce", "Ending it takes " + ServerData.rule("truceHours") + " hours"};
        if (state.pendingAllyOut().contains(id)) return new String[] {"Alliance offered", "Waiting for their answer"};
        if (state.napPendingOut().contains(id)) return new String[] {"Truce offered", "Waiting for their answer"};
        if (ServerData.noticeMinutes(id) > 0) return new String[] {"Truce ending", Ui.duration(ServerData.noticeMinutes(id)) + " left"};
        if (ServerData.pauseMinutes(id) > 0) return new String[] {"Pause after war", Ui.duration(ServerData.pauseMinutes(id)) + " left"};
        return new String[] {"Neutral", "No agreements"};
    }

    /** Возвращает левый край кнопок. */
    private int buttons(NationScreen screen, Ui ui, NationEntry nation, int right, int y) {
        UUID id = nation.nationId();
        String name = nation.name();
        WnClientState state = Nations.state();
        if (Nations.hasRequest(id)) return answer(ui, nation, right, y);
        if (Nations.warWith(id) != null) return place(ui, "War details", Style.NORMAL, null, right, y, () -> screen.open(Tab.WAR));
        if (Nations.allied(id)) {
            return place(ui, "End alliance", Style.NORMAL, blocked(), right, y, () -> screen.show(Modal.confirm("End the alliance with " + name + "?",
                "It ends at once, without a notice. After that either side can declare war.", "End alliance", () -> Nations.send("nation neutral " + name))));
        }
        if (state.napActive().contains(id)) {
            return place(ui, "End truce", Style.NORMAL, blocked(), right, y, () -> screen.show(Modal.confirm("End the truce with " + name + "?",
                "The whole server is told. For " + ServerData.rule("truceHours") + " hours a war between you still counts as breaking the truce.",
                "End truce", () -> Nations.send("nation nap revoke " + name))));
        }
        String war = Nations.warBlocked(nation);
        right = place(ui, "War", Style.DANGER, war, right, y, () -> screen.show(WarPage.declare(nation, null)));
        String sent = state.napPendingOut().contains(id) || state.pendingAllyOut().contains(id) ? "Wait for their answer first." : blocked();
        right = place(ui, "Truce", Style.NORMAL, sent, right, y, () -> Nations.send("nation nap request " + name));
        return place(ui, "Alliance", Style.NORMAL, sent, right, y, () -> Nations.send("nation ally request " + name));
    }

    private static int place(Ui ui, String label, Style style, String blocked, int right, int y, Runnable action) {
        int w = ui.buttonWidth(label);
        ui.button(label, right - w, y, w, style, blocked, action);
        return right - w - 5;
    }

    // ---- Просьбы других наций, их показывает и вкладка Nation ----

    static String requestText(NationEntry nation) {
        UUID id = nation.nationId();
        if (Nations.offersPeace(Nations.warWith(id))) return nation.name() + " offers peace";
        return nation.name() + (Nations.state().pendingAllyIn().contains(id) ? " wants an alliance" : " wants a truce");
    }

    static String requestHint(NationEntry nation) {
        UUID id = nation.nationId();
        if (Nations.offersPeace(Nations.warWith(id))) return "Accept, and the war ends.";
        return Nations.state().pendingAllyIn().contains(id) ? "They could cross your land." : "War then needs " + ServerData.rule("truceHours") + " h of notice.";
    }

    static int answer(Ui ui, NationEntry nation, int right, int y) {
        UUID id = nation.nationId();
        boolean peace = Nations.offersPeace(Nations.warWith(id));
        boolean ally = Nations.state().pendingAllyIn().contains(id);
        String blocked = peace && !Nations.can(NationPermission.DECLARE_WAR) ? "Your role can't end wars." : peace ? null : blocked();
        String kind = ally ? "nation ally " : "nation nap ";
        right = place(ui, "Decline", Style.NORMAL, blocked, right, y, () -> Nations.send(peace ? "war decline-peace" : kind + "decline " + nation.name()));
        return place(ui, "Accept", Style.PRIMARY, blocked, right, y, () -> Nations.send(peace ? "war accept-peace" : kind + "accept " + nation.name()));
    }
}
