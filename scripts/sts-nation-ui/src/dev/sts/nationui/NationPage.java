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
            y += 60;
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
        List<Research.Entry> queue = Research.queue();
        ui.card(x, y, w, 54);
        ui.label(Icon.FLASK, "Research", x + 8, y + 8);
        ui.button("Open tree", x + w - 78, y + 24, 70, Style.NORMAL, Research::openTree);
        boolean box = Settings.researchBox();
        ui.toggle("Show while playing", x + w - 118, y + 5, 110, box, null, () -> Settings.researchBox(!box));
        if (queue.isEmpty()) {
            ui.text("Nothing chosen. Pick a research in the tree.", x + 8, y + 30, w - 96, Ui.ORANGE);
            return;
        }
        Research.Entry now = queue.get(0);
        slot(ui, now, x + 8, y + 22, false);
        String percent = Math.round(now.progress() * 100) + "%";
        ui.text(now.name(), x + 38, y + 24, 122, Ui.INK);
        ui.right(percent, x + 160, y + 37, Ui.MUTED);
        ui.bar(x + 38, y + 37, 94, 7, now.progress(), Ui.GOLD);
        if (queue.size() == 1) return;
        ui.text("Next", x + 174, y + 8, Ui.MUTED);
        for (int i = 1; i < Math.min(queue.size(), 7); i++) slot(ui, queue.get(i), x + 174 + (i - 1) * 28, y + 22, true);
    }

    /** Клик открывает исследование в дереве, крестик на следующих убирает из очереди. */
    private static void slot(Ui ui, Research.Entry entry, int x, int y, boolean removable) {
        boolean over = ui.hover(x, y, 24, 24);
        ui.box(x, y, 24, 24, over ? Ui.lighten(Style.NORMAL.fill) : Style.NORMAL.fill, over ? Ui.INK : Style.NORMAL.line);
        entry.icon(ui.g, x + 4, y + 4);
        if (removable && over) {
            boolean cross = ui.hover(x + 13, y, 11, 11);
            ui.g.pose().pushPose();
            ui.g.pose().translate(0, 0, 200); // поверх предмета
            ui.box(x + 13, y, 11, 11, cross ? Style.DANGER.fill : Ui.OUTLINE, Style.DANGER.line);
            ui.text("x", x + 16, y + 1, Style.DANGER.text);
            ui.g.pose().popPose();
            ui.onClick(x + 13, y, 11, 11, entry::remove);
            if (cross) {
                ui.hint(x, y, 24, 24, "Take " + entry.name() + " out of the queue, with everything that needs it.");
                return;
            }
        }
        ui.hint(x, y, 24, 24, entry.name());
        ui.onClick(x, y, 24, 24, entry::openInTree);
    }

    private void treasury(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        ui.card(x, y, w, h);
        ui.label(Icon.COIN, "Treasury", x + 8, y + 8);
        ui.text(Ui.money(ServerData.treasury()), x + 8, y + 24, w - 16, Ui.GOLD);
        int cost = ServerData.rule("warCost");
        if (h >= 78) ui.wrap(cost > 0 ? "Declaring a war costs " + Ui.money(cost) + "." : "Wars are free.", x + 8, y + 38, w - 16, 2, Ui.MUTED);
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
