package dev.sts.nationui;

import dev.sts.nationui.NationScreen.Tab;
import dev.sts.nationui.Ui.Style;
import dev.tacyeet.warringnations.nation.NationPermission;
import dev.tacyeet.warringnations.network.WnClientState.NationEntry;
import java.util.Locale;
import net.minecraft.client.gui.components.EditBox;

final class SettingsPage implements NationScreen.Page {
    @Override
    public void draw(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        NationEntry own = Nations.own();
        String blocked = Nations.can(NationPermission.MANAGE_SETTINGS) ? null : "Your role can't change settings.";
        String motdBlocked = Nations.can(NationPermission.SET_MOTD) ? null : "Your role can't change this.";
        int left = 290;
        int row = y;
        row = line(ui, "Name", "name", own.name(), 32, blocked, x, row, left, value -> "nation rename " + value);
        row = line(ui, "Tag", "tag", own.tag(), 5, blocked, x, row, left, value -> "nation tag " + value);
        row = line(ui, "About us", "about", own.description(), 120, blocked, x, row, left, value -> "nation description " + value);
        row = line(ui, "Message", "motd", Nations.state().ownMotd(), 120, motdBlocked, x, row, left, value -> value.isEmpty() ? "nation motd clear" : "nation motd " + value);
        row = line(ui, "Leader is", "title", own.leaderRoleName(), 24, blocked, x, row, left, value -> "nation leadertitle " + value);
        ui.text("Color", x, row + 5, Ui.MUTED);
        MembersPage.swatches(ui, x + 58, row, own.color(), blocked, color -> Nations.send("nation color " + String.format(Locale.ROOT, "%06X", color)));
        row += 27;
        boolean vote = own.warVoteRequired();
        ui.toggle("Members vote before a war", x + 58, row, left - 58, vote, Nations.leading() ? null : "Only the leader and co-leaders can change this.",
            () -> Nations.send("nation warvote " + (vote ? "off" : "on")));
        row += 18;
        boolean closed = ServerData.shopsClosed();
        ui.toggle("Shops closed to war enemies", x + 58, row, left - 58, closed, Nations.leading() ? null : "Only the leader and co-leaders can change this.",
            () -> Nations.send("nation shops " + (closed ? "open" : "close")));

        int px = x + left + 10, pw = w - left - 10;
        ui.card(px, y, pw, 176);
        ui.label(Icon.PENCIL, "Banner", px + 9, y + 9);
        ui.flag(own, px + (pw - 64) / 2, y + 22, 4);
        ui.button("Edit", px + 9, y + 152, pw - 18, 18, Style.PRIMARY, blocked, () -> screen.open(Tab.BANNER));

        if (Nations.isTopLeader()) {
            ui.button("Disband the nation", px, y + h - 20, pw, Style.DANGER, Nations.ownWars().isEmpty() ? null : "End your wars first.",
                () -> screen.show(Modal.confirm("Disband " + own.name() + " forever?",
                    "All land becomes free, everyone loses the nation's research, and the treasury goes to you. Only an admin can make a new nation.",
                    "Disband", () -> {
                        Nations.send("nation disband");
                        Nations.send("nation disband confirm");
                    })));
        }
    }

    private static int line(Ui ui, String label, String key, String current, int maxLength, String blocked, int x, int y, int w, java.util.function.UnaryOperator<String> command) {
        ui.text(label, x, y + 6, Ui.MUTED);
        Runnable[] save = new Runnable[1];
        EditBox field = ui.field(key, current, "", x + 58, y, w - 58 - 46, maxLength, () -> save[0].run());
        String value = field.getValue().trim();
        String reason = blocked != null ? blocked : value.equals(current) ? "Nothing changed." : null;
        save[0] = () -> {
            String typed = field.getValue().trim();
            if (blocked == null && !typed.equals(current)) Nations.send(command.apply(typed));
        };
        ui.button("Save", x + w - 42, y, 42, Style.NORMAL, reason, save[0]);
        return y + 25;
    }
}
