package dev.sts.nationui;

import dev.sts.nationui.Ui.Style;
import dev.tacyeet.warringnations.nation.NationPermission;
import dev.tacyeet.warringnations.network.WnClientState.NationEntry;
import dev.tacyeet.warringnations.network.WnClientState.WarEntry;
import dev.tacyeet.warringnations.war.WarRecord;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class WarPage implements NationScreen.Page {
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMM", java.util.Locale.ENGLISH).withZone(ZoneId.systemDefault());
    private UUID selected;

    @Override
    public void draw(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        List<WarEntry> wars = Nations.ownWars();
        int below = VoteCard.draw(screen, ui, x, y, w);
        h -= below - y;
        y = below;
        if (wars.isEmpty()) {
            peace(screen, ui, x, y, w, h);
            return;
        }
        WarEntry war = wars.stream().filter(each -> each.warId().equals(selected)).findFirst().orElse(wars.get(0));
        int bottom = y + h;
        if (wars.size() > 1) {
            int chip = (w - 6 * (wars.size() - 1)) / wars.size();
            for (int i = 0; i < wars.size(); i++) {
                WarEntry each = wars.get(i);
                ui.button(Nations.enemyName(each), x + i * (chip + 6), y, chip, 16, each == war ? Style.PRIMARY : Style.NORMAL, null, () -> selected = each.warId());
            }
            y += 22;
        }
        war(screen, ui, war, x, y, w, bottom - y);
    }

    private void war(NationScreen screen, Ui ui, WarEntry war, int x, int y, int w, int h) {
        UUID enemy = Nations.enemy(war);
        String name = Nations.enemyName(war);
        ServerData.War info = ServerData.war(war.warId());
        boolean fighting = Nations.fighting(war);
        boolean attacking = war.attacker().equals(Nations.ownId());
        int bottom = y + h;

        ui.box(x, y, w, 40, 0xFF331A13, 0xFFA33A26);
        Icon.SWORD.draw(ui.g, x + 10, y + 11, 2, Ui.RED);
        ui.text((fighting ? "At war with " : "War is coming with ") + name, x + 38, y + 10, w - 160, Ui.INK);
        ui.text(!fighting ? "No raids until the timer ends." : attacking ? "You declared it. If time runs out, they win." : "They declared it. If time runs out, you win.",
            x + 38, y + 23, w - 160 + 20, Ui.MUTED);
        String clock = Ui.clock(info.left());
        ui.big(clock, x + w - 10 - ui.font.width(clock) * 2, y + 6, 200, Ui.GOLD);
        ui.right(fighting ? "until it ends" : "until it starts", x + w - 10, y + 26, Ui.MUTED);
        y += 46;

        int half = (w - 6) / 2;
        ServerData.Capital capital = ServerData.capital();
        side(ui, Nations.own(), "Your nation", capital == null ? "No capital" : capital.title(), info.own(), Ui.RED, x, y, half);
        side(ui, Nations.state().nationById(enemy).orElse(null), name, "Find their capital", info.enemy(), Ui.GREEN, x + half + 6, y, w - half - 6);
        y += 76;

        int card = bottom - y - 26;
        int wide = w * 56 / 100;
        ui.card(x, y, wide, card);
        ui.label(Icon.CROWN, "How to win", x + 8, y + 8);
        int line = ui.wrap("Stand in their capital chunk for " + ServerData.rule("holdSeconds") / 60 + " minutes with no defender in it.", x + 8, y + 21, wide - 16, 3, Ui.INK);
        ServerData.Presence them = ServerData.presence(enemy);
        boolean open = fighting && them.raidable();
        ui.wrap(!fighting ? "Their land opens for raids when the timer ends." : open ? "You can raid them now."
            : "Too few of them are online, so their land is safe right now.", x + 8, line + 5, wide - 16, 2, open ? Ui.GREEN : Ui.ORANGE);
        shops(ui, x + wide + 6, y, w - wide - 6, card);

        y = bottom - Ui.BUTTON;
        boolean offered = Nations.offersPeace(war);
        String noDeal = !Nations.can(NationPermission.DECLARE_WAR) ? "Your role can't do this." : null;
        String noOffer = noDeal != null ? noDeal : fighting ? null : "Only when the fighting has started.";
        if (offered) {
            ui.button("Accept peace", x, y, 100, Style.PRIMARY, noDeal, () -> Nations.send("war accept-peace"));
            ui.button("Decline", x + 106, y, 70, Style.NORMAL, noDeal, () -> Nations.send("war decline-peace"));
        } else {
            String sent = !info.peaceFrom().isEmpty() ? "You already offered peace. Wait for their answer." : noOffer;
            ui.button(info.peaceFrom().isEmpty() ? "Offer peace" : "Peace offered", x, y, 100, Style.PRIMARY, sent, () -> Nations.send("war propose-peace " + name));
        }
        ui.button("Surrender", x + w - 90, y, 90, Style.DANGER, noDeal, () -> screen.show(Modal.confirm("Surrender to " + name + "?",
            "They win the war at once. You can't declare a new war on them for " + ServerData.rule("pauseHours") + " hours, but they can declare one on you.",
            "Surrender", () -> {
                Nations.send("war surrender " + name);
                Nations.send("war surrender confirm");
            })));
    }

    private void side(Ui ui, NationEntry nation, String title, String capital, ServerData.Side side, int color, int x, int y, int w) {
        ServerData.Presence presence = nation == null ? new ServerData.Presence(0, 0, false) : ServerData.presence(nation.nationId());
        int goal = Math.max(1, ServerData.rule("holdSeconds"));
        ui.card(x, y, w, 70);
        ui.pennant(nation, x + 8, y + 8);
        ui.text(title, x + 30, y + 9, w - 38, Ui.INK);
        ui.text(presence.online() + " of " + presence.members() + " online", x + 30, y + 21, w - 38, Ui.MUTED);
        Icon.CROWN.draw(ui.g, x + 8, y + 37, 1, Ui.GOLD);
        String held = side.contested() ? "contested" : Ui.clock(side.held()) + " / " + Ui.clock(goal);
        ui.text(capital, x + 22, y + 38, w - 36 - ui.font.width(held), Ui.INK);
        ui.right(held, x + w - 8, y + 38, side.contested() ? Ui.ORANGE : side.held() > 0 ? color : Ui.MUTED);
        ui.bar(x + 8, y + 52, w - 16, 9, side.held() / (float) goal, side.contested() ? Ui.ORANGE : color);
    }

    static void shops(Ui ui, int x, int y, int w, int h) {
        boolean closed = ServerData.shopsClosed();
        ui.card(x, y, w, h);
        ui.label(Icon.SHOP, "Our shops", x + 8, y + 8);
        ui.wrap(closed ? "Closed to nations we fight." : "Open to everyone, also enemies.", x + 8, y + 22, w - 16, 2, Ui.INK);
        ui.button(closed ? "Open to everyone" : "Close to enemies", x + 8, y + h - 27, w - 16, Style.NORMAL,
            Nations.leading() ? null : "Only the leader and co-leaders can do this.", () -> Nations.send("nation shops " + (closed ? "open" : "close")));
    }

    // ---- Мир ----

    private record Call(NationEntry ally, NationEntry enemy) {}

    /** Войны союзников, в которые можно вступить. */
    private static List<Call> calls() {
        List<Call> calls = new ArrayList<>();
        for (WarEntry war : Nations.state().activeWars()) {
            boolean attacker = Nations.allied(war.attacker());
            boolean defender = Nations.allied(war.defender());
            if (attacker == defender) continue; // чужая война или союзники воюют друг с другом
            NationEntry ally = Nations.state().nationById(attacker ? war.attacker() : war.defender()).orElse(null);
            NationEntry enemy = Nations.state().nationById(attacker ? war.defender() : war.attacker()).orElse(null);
            if (ally != null && enemy != null) calls.add(new Call(ally, enemy));
        }
        return calls;
    }

    private void peace(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        int bottom = y + h;
        ui.card(x, y, w, 40);
        Icon.SHIELD.draw(ui.g, x + 10, y + 11, 2, Ui.GREEN);
        ui.text("At peace", x + 38, y + 10, Ui.INK);
        int peace = ServerData.rule("peaceMinutes");
        ui.text(peace > 0 ? "Peace time: nobody can declare war for " + Ui.duration(peace) + " of server time."
            : "No one can break your blocks or open your chests. Wars start in Diplomacy.", x + 38, y + 23, w - 46, Ui.MUTED);
        y += 46;
        for (Call call : calls().stream().limit(2).toList()) {
            ui.box(x, y, w, 36, 0xFF3A2414, Ui.ORANGE);
            ui.pennant(call.ally, x + 8, y + 8);
            ui.text(call.ally.name() + " is at war with " + call.enemy.name(), x + 30, y + 8, w - 130, Ui.INK);
            ui.text("Joining is a separate war of your own.", x + 30, y + 20, w - 130, Ui.MUTED);
            ui.button("Join", x + w - 88, y + 8, 80, Style.DANGER, Nations.warBlocked(call.enemy), () -> screen.show(declare(call.enemy, call.ally)));
            y += 42;
        }
        int log = (w - 6) * 62 / 100;
        history(ui, x, y, log, bottom - y);
        shops(ui, x + log + 6, y, w - log - 6, 78);
    }

    private void history(Ui ui, int x, int y, int w, int h) {
        List<WarRecord> past = Nations.state().warHistoryFor(Nations.ownId()).stream()
            .sorted((a, b) -> Long.compare(b.endedAt(), a.endedAt())).toList();
        ui.card(x, y, w, h);
        ui.label(Icon.CLOCK, "Past wars", x + 8, y + 8);
        if (past.isEmpty()) ui.text("None yet.", x + 8, y + 24, Ui.MUTED);
        int rows = (h - 28) / 24;
        int first = ui.list("history", x + 1, y + 22, w - 3, h - 26, past.size(), rows);
        for (int i = 0; i < Math.min(rows, past.size()); i++) {
            WarRecord record = past.get(first + i);
            int row = y + 24 + i * 24;
            boolean attacker = record.attacker().value().equals(Nations.ownId());
            boolean won = record.winner() != null && record.winner().value().equals(Nations.ownId());
            String day = DAY.format(Instant.ofEpochMilli(record.endedAt()));
            ui.text(attacker ? record.defenderName() : record.attackerName(), x + 8, row, w - 24 - ui.font.width(day), Ui.INK);
            ui.right(day, x + w - 10, row, Ui.MUTED);
            String result = !record.decisive() ? "Peace" : won ? "Won" : "Lost";
            String chunks = record.chunksAnnexed() > 0 ? ", " + Ui.plural(record.chunksAnnexed(), "chunk") + " changed hands" : "";
            ui.text(result + chunks, x + 8, row + 10, w - 18, !record.decisive() ? Ui.BLUE : won ? Ui.GREEN : Ui.RED);
        }
    }

    // ---- Объявление войны ----

    /** ally: вступить в его войну; null, если война своя. */
    static Modal declare(NationEntry target, NationEntry ally) {
        Modal modal = new Modal(370, 214) {
            @Override
            void draw(NationScreen screen, Ui ui, int x, int y) {
                NationEntry own = Nations.own();
                String title = "Declare war on " + target.name() + "?";
                ui.pennant(own, x + 16, y + 14);
                ui.pennant(target, x + w - 32, y + 14);
                String cut = ui.cut(title, w - 80);
                ui.text(cut, x + (w - ui.font.width(cut)) / 2, y + 20, Ui.INK);
                int cost = ServerData.rule("warCost");
                ui.card(x + 14, y + 42, w - 28, 70);
                fact(ui, Icon.COIN, "Cost", Ui.money(cost) + " of your " + Ui.money(ServerData.treasury()), x + 22, y + 50);
                fact(ui, Icon.CLOCK, "Warning", Ui.duration(ServerData.rule("warningMinutes")) + " with no raids", x + 22, y + 64);
                fact(ui, Icon.SWORD, "Fight", "up to " + Ui.duration(ServerData.rule("warMinutes")) + ", if time runs out they win", x + 22, y + 78);
                fact(ui, Icon.CROWN, "To win", "hold their capital for " + ServerData.rule("holdSeconds") / 60 + " minutes", x + 22, y + 92);
                String blocked = Nations.warBlocked(target);
                boolean voting = own.warVoteRequired() && ServerData.vote(Nations.me()) == null;
                int line = y + 120;
                if (blocked != null) {
                    ui.wrap(blocked, x + 16, line, w - 32, 3, Ui.RED);
                } else if (ServerData.noticeMinutes(target.nationId()) > 0) {
                    ui.wrap("Your truce ended recently. Declaring now breaks it, and the whole server will be told. Wait "
                        + Ui.duration(ServerData.noticeMinutes(target.nationId())) + " to avoid that.", x + 16, line, w - 32, 3, Ui.ORANGE);
                } else {
                    ui.wrap(own.memberCount() + " of you against " + target.memberCount() + " of them. "
                        + (voting ? "Your nation votes first. More than half of the members have to vote, and most of those votes must be yes. Yours counts as yes." : "The whole server will see it."), x + 16, line, w - 32, 3, Ui.MUTED);
                }
                ui.button("Cancel", x + 14, y + h - 34, 100, Style.NORMAL, screen::closeModal);
                ui.button(voting ? "Start the vote" : "Declare war for " + Ui.money(cost), x + 122, y + h - 34, w - 136, Style.DANGER, blocked, () -> {
                    screen.closeModal();
                    String action = ally == null ? "declare " : "reinforce ";
                    Nations.send("war " + action + (ally == null ? "" : Nations.word(ally.name()) + " ") + target.name());
                    Nations.send("war " + action + "confirm");
                });
            }
        };
        modal.line = 0xFFA33A26;
        return modal;
    }

    private static void fact(Ui ui, Icon icon, String name, String value, int x, int y) {
        icon.draw(ui.g, x, y - 1, 1, Ui.ORANGE);
        ui.text(name, x + 15, y, Ui.MUTED);
        ui.text(value, x + 68, y, 260, Ui.INK);
    }
}
