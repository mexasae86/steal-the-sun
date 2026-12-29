package dev.sts.nationui;

import dev.sts.nationui.NationScreen.Tab;
import dev.sts.nationui.Ui.Style;
import dev.tacyeet.warringnations.network.WnClientState.MemberEntry;
import dev.tacyeet.warringnations.network.WnClientState.NationEntry;
import dev.tacyeet.warringnations.network.WnClientState.WarEntry;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.components.EditBox;

final class NationPage implements NationScreen.Page {
    @Override
    public void draw(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        int bottom = y + h;
        y = notice(screen, ui, x, y, w);
        int third = (w - 12) / 3;
        capital(ui, x, y, third);
        land(ui, x + third + 6, y, third);
        war(screen, ui, x + 2 * (third + 6), y, w - 2 * (third + 6));
        y += 60;
        if (Research.INSTALLED) {
            research(ui, x, y, w);
            y += 36;
        }
        int cards = bottom - y - 26;
        int half = (w - 6) / 2;
        treasury(screen, ui, x, y, half, cards);
        members(screen, ui, x + half + 6, y, w - half - 6, cards);
        message(ui, x, bottom - Ui.BUTTON, w);
    }

    /** Самое срочное: голосование, просьба другой нации, иначе сообщение дня. */
    private int notice(NationScreen screen, Ui ui, int x, int y, int w) {
        int below = VoteCard.draw(screen, ui, x, y, w);
        if (below > y) return below;
        List<NationEntry> asking = Nations.others().stream().filter(nation -> Nations.hasRequest(nation.nationId())).toList();
        if (!asking.isEmpty()) {
            ui.box(x, y, w, 36, 0xFF3A2414, Ui.ORANGE);
            ui.pennant(asking.get(0), x + 8, y + 8);
            int buttons = DiplomacyPage.answer(ui, asking.get(0), x + w - 8, y + 8);
            int textWidth = buttons - x - 36;
            ui.text(DiplomacyPage.requestText(asking.get(0)), x + 30, y + 8, textWidth, Ui.INK);
            ui.text(asking.size() > 1 ? "And " + (asking.size() - 1) + " more in Diplomacy." : DiplomacyPage.requestHint(asking.get(0)), x + 30, y + 20, textWidth, Ui.MUTED);
            return y + 42;
        }
        String motd = Nations.state().ownMotd();
        if (motd.isEmpty()) return y;
        ui.card(x, y, w, 22);
        Icon.SUN.draw(ui.g, x + 8, y + 6, 1, Ui.GOLD);
        ui.text(motd, x + 23, y + 7, w - 32, Ui.INK);
        return y + 28;
    }

    private void capital(Ui ui, int x, int y, int w) {
        ServerData.Capital capital = ServerData.capital();
        ui.card(x, y, w, 54);
        ui.label(Icon.CROWN, "Capital", x + 8, y + 8);
        ui.text(capital == null ? "No land yet" : capital.title(), x + 8, y + 23, w - 16, Ui.INK);
        String place = capital == null ? "Claim land first" : "Near " + (capital.x() * 16 + 8) + ", " + (capital.z() * 16 + 8);
        ui.text(place, x + 8, y + 37, w - 16, Ui.MUTED);
        if (capital != null) {
            ui.hint(x, y, w, 54, capital.chosen() ? "Keep it safe: whoever holds this chunk for " + ServerData.rule("holdSeconds") / 60 + " minutes in a war wins."
                : "You have not chosen a capital, so in a war the claimed chunk in the middle of your land counts as one.");
        }
    }

    private void land(Ui ui, int x, int y, int w) {
        NationEntry own = Nations.own();
        ui.card(x, y, w, 54);
        ui.label(Icon.MAP, "Land", x + 8, y + 8);
        ui.text(own.claimCount() + " of " + own.claimCap() + " chunks", x + 8, y + 23, w - 16, Ui.INK);
        ui.bar(x + 8, y + 38, w - 16, 7, own.claimCount() / (float) Math.max(1, own.claimCap()), Ui.GOLD);
    }

    private void war(NationScreen screen, Ui ui, int x, int y, int w) {
        List<WarEntry> wars = Nations.ownWars();
        ui.card(x, y, w, 54);
        ui.label(Icon.SWORD, "War", x + 8, y + 8);
        if (wars.isEmpty()) {
            ui.text("At peace", x + 8, y + 23, w - 16, Ui.GREEN);
            ui.text("Your blocks are safe", x + 8, y + 37, w - 16, Ui.MUTED);
            return;
        }
        WarEntry first = wars.get(0);
        ServerData.War war = ServerData.war(first.warId());
        ui.text(wars.size() == 1 ? Nations.enemyName(first) : wars.size() + " wars", x + 8, y + 23, w - 16, Ui.RED);
        ui.text((Nations.fighting(first) ? "Ends in " : "Starts in ") + Ui.clock(war.left()), x + 8, y + 37, w - 16, Ui.MUTED);
        ui.onClick(x, y, w, 54, () -> screen.open(Tab.WAR));
    }

    /** Исследования у нации общие: research_team_sync.js держит команду Researchd равной нации. */
    private void research(Ui ui, int x, int y, int w) {
        Research.Current current = Research.current();
        ui.card(x, y, w, 30);
        ui.label(Icon.FLASK, "Research", x + 8, y + 11);
        int button = x + w - 98;
        ui.button("Research tree", button, y + 5, 90, Style.NORMAL, Research::openTree);
        int left = x + 78;
        int width = button - left - 10;
        if (current.name() == null) {
            ui.text("Nothing chosen. Pick one in the tree.", left, y + 11, width, Ui.ORANGE);
            return;
        }
        String percent = Math.round(current.progress() * 100) + "%";
        ui.text(current.name() + (current.queued() > 0 ? ", then " + current.queued() + " more" : ""), left, y + 6, width - ui.font.width(percent) - 6, Ui.INK);
        ui.right(percent, left + width, y + 6, Ui.MUTED);
        ui.bar(left, y + 18, width, 6, current.progress(), Ui.GOLD);
    }

    private void treasury(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        ui.card(x, y, w, h);
        ui.label(Icon.COIN, "Treasury", x + 8, y + 8);
        ui.text(Ui.money(ServerData.treasury()), x + 8, y + 24, w - 16, Ui.GOLD);
        int cost = ServerData.rule("warCost");
        ui.wrap(cost > 0 ? "Declaring a war costs " + Ui.money(cost) + "." : "Wars are free.", x + 8, y + 38, w - 16, 2, Ui.MUTED);
        int half = (w - 22) / 2;
        ui.button("Deposit", x + 8, y + h - 28, half, Style.PRIMARY, () -> screen.show(Modal.amount(true)));
        ui.button("Withdraw", x + 14 + half, y + h - 28, half, Style.NORMAL,
            Nations.leading() ? null : "Only the leader and co-leaders can withdraw.", () -> screen.show(Modal.amount(false)));
    }

    private void members(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        List<MemberEntry> members = sorted();
        long online = members.stream().filter(member -> Nations.isOnline(member.playerId())).count();
        ui.card(x, y, w, h);
        ui.label(Icon.PEOPLE, "Members, " + online + " of " + members.size() + " online", x + 8, y + 8);
        int rows = Math.max(1, (h - 28) / 13);
        int first = ui.list("home-members", x + 1, y + 22, w - 3, h - 26, members.size(), rows);
        for (int i = 0; i < Math.min(rows, members.size()); i++) {
            MemberEntry member = members.get(first + i);
            int row = y + 23 + i * 13;
            boolean on = Nations.isOnline(member.playerId());
            String role = role(member);
            ui.g.fill(x + 9, row + 1, x + 15, row + 7, on ? Ui.GREEN : 0xFF6D5A48);
            ui.text(member.playerName(), x + 20, row, w - 38 - ui.font.width(role), on ? Ui.INK : Ui.MUTED);
            ui.right(role, x + w - 9, row, member.leader() ? Ui.GOLD : Ui.MUTED);
        }
    }

    static String role(MemberEntry member) {
        if (!member.leader()) return ServerData.isLeader(member.playerId()) ? "Co-leader" : Nations.title(member.roleName());
        String title = Nations.own().leaderRoleName();
        return title == null || title.isEmpty() ? "Leader" : title;
    }

    /** Лидер, потом кто онлайн, потом по имени. */
    static List<MemberEntry> sorted() {
        return Nations.state().members().stream().sorted(Comparator.comparing((MemberEntry member) -> !member.leader())
            .thenComparing(member -> !Nations.isOnline(member.playerId())).thenComparing(member -> member.playerName().toLowerCase())).toList();
    }

    private void message(Ui ui, int x, int y, int w) {
        Runnable[] send = new Runnable[1];
        EditBox field = ui.field("message", "", "Message your nation", x, y, w - 60, 200, () -> send[0].run());
        String text = field.getValue().trim();
        send[0] = () -> {
            String message = field.getValue().trim(); // с прошлого кадра могли дописать
            if (message.isEmpty()) return;
            Nations.send("nation msg " + message);
            field.setValue("");
        };
        ui.button("Send", x + w - 54, y, 54, Style.NORMAL, text.isEmpty() ? "Type a message first." : null, send[0]);
    }
}
