package dev.sts.nationui;

import dev.sts.nationui.Ui.Style;
import dev.tacyeet.warringnations.nation.NationLogEntry;
import dev.tacyeet.warringnations.nation.NationPermission;
import dev.tacyeet.warringnations.network.WnClientState.MemberEntry;
import dev.tacyeet.warringnations.network.WnClientState.NationEntry;
import dev.tacyeet.warringnations.network.WnClientState.RoleEntry;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;

/** Люди нации, роли и журнал. */
final class MembersPage implements NationScreen.Page {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.ENGLISH).withZone(ZoneId.systemDefault());
    private static final String[] VIEWS = {"People", "Roles", "Log"};
    static final int[] COLORS = {0xF7B32B, 0xF08C2E, 0xC9543C, 0xE07FA0, 0xB59AD0, 0x7F9FD0, 0x4FA7A5, 0x8FB35A, 0x4F7F3F, 0xD8C49A, 0x8A5A33, 0xBFC4C9};

    /** Права, которые что-то дают в нашем паке. Приглашения, заявки, дом и правительство у нас выключены. */
    private record Right(NationPermission permission, String name, String hint) {}

    private static final List<Right> RIGHTS = List.of(
        new Right(NationPermission.CLAIM_LAND, "Claim land", "Claim new chunks."),
        new Right(NationPermission.UNCLAIM_LAND, "Give up land", "Remove claims."),
        new Right(NationPermission.FORCE_LOAD_CHUNKS, "Keep chunks loaded", "Choose chunks that work when nobody is near."),
        new Right(NationPermission.MANAGE_CLAIM_ACCESS, "Share land", "Let players from other nations use a chunk."),
        new Right(NationPermission.MANAGE_CAPITAL, "Move the capital", "Set and rename the capital."),
        new Right(NationPermission.DECLARE_WAR, "War and peace", "Declare wars, offer peace and surrender."),
        new Right(NationPermission.MANAGE_DIPLOMACY, "Diplomacy", "Alliances and truces."),
        new Right(NationPermission.KICK_MEMBERS, "Remove members", "Only an admin can add them back."),
        new Right(NationPermission.PROMOTE_MEMBERS, "Give roles", "Change the roles of members."),
        new Right(NationPermission.MANAGE_ROLES, "Edit roles", "Create, change and delete roles."),
        new Right(NationPermission.MANAGE_SETTINGS, "Settings", "Name, color, banner and other settings."),
        new Right(NationPermission.SET_MOTD, "Message of the day", "Change the message at the top of the Nation tab."));

    private int view;
    private UUID member;
    private UUID role;

    @Override
    public void draw(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        for (int i = 0; i < VIEWS.length; i++) {
            int index = i;
            ui.button(VIEWS[i], x + i * 70, y, 66, 16, i == view ? Style.PRIMARY : Style.NORMAL, null, () -> {
                view = index;
                ui.forget();
            });
        }
        y += 22;
        h -= 22;
        if (view == 0) people(screen, ui, x, y, w, h);
        else if (view == 1) roles(screen, ui, x, y, w, h);
        else log(ui, x, y, w, h);
    }

    private static String allow(NationPermission permission) {
        return Nations.can(permission) ? null : "Your role can't do this.";
    }

    // ---- Люди ----

    private static void face(Ui ui, UUID player, int x, int y, int size) {
        var connection = Minecraft.getInstance().getConnection();
        var info = connection == null ? null : connection.getPlayerInfo(player);
        PlayerFaceRenderer.draw(ui.g, info == null ? DefaultPlayerSkin.get(player) : info.getSkin(), x, y, size);
    }

    private void people(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        List<MemberEntry> members = NationPage.sorted();
        MemberEntry selected = members.stream().filter(each -> each.playerId().equals(member)).findFirst().orElse(members.isEmpty() ? null : members.get(0));
        int list = 206;
        int visible = (h - 14) / 24;
        int first = ui.list("people", x, y, list, visible * 24 - 2, members.size(), visible);
        int rowWidth = members.size() > visible ? list - 7 : list;
        for (int i = 0; i < Math.min(visible, members.size()); i++) {
            MemberEntry each = members.get(first + i);
            int row = y + i * 24;
            boolean on = Nations.isOnline(each.playerId());
            ui.box(x, row, rowWidth, 22, each == selected ? 0xFF3A2A1E : Ui.CARD, each == selected ? Ui.GOLD : ui.hover(x, row, rowWidth, 22) ? Ui.FRAME : Ui.CARD_LINE);
            face(ui, each.playerId(), x + 5, row + 5, 12);
            ui.g.fill(x + 14, row + 14, x + 19, row + 19, Ui.OUTLINE);
            ui.g.fill(x + 15, row + 15, x + 18, row + 18, on ? Ui.GREEN : 0xFF6D5A48);
            String name = NationPage.role(each);
            ui.right(name, x + rowWidth - 7, row + 7, each.leader() ? Ui.GOLD : Ui.MUTED);
            ui.text(each.playerName(), x + 24, row + 7, rowWidth - 38 - ui.font.width(name), on ? Ui.INK : Ui.MUTED);
            ui.onClick(x, row, rowWidth, 22, () -> member = each.playerId());
        }
        ui.text("New members are added by an admin.", x, y + h - 8, list, Ui.MUTED);
        if (selected != null) person(screen, ui, selected, x + list + 8, y, w - list - 8, h);
    }

    private void person(NationScreen screen, Ui ui, MemberEntry person, int x, int y, int w, int h) {
        UUID id = person.playerId();
        String name = person.playerName();
        boolean me = id.equals(Nations.me());
        boolean co = !person.leader() && ServerData.isLeader(id);
        ui.card(x, y, w, h);
        face(ui, id, x + 9, y + 9, 24);
        ui.text(name + (me ? " (you)" : ""), x + 40, y + 11, w - 48, Ui.INK);
        ui.text((Nations.isOnline(id) ? "Online" : "Offline") + (co ? ", co-leader" : person.leader() ? ", leader" : ""), x + 40, y + 23, w - 48, Ui.MUTED);
        ui.text("Role", x + 9, y + 42, Ui.MUTED);
        List<RoleEntry> roles = Nations.own().roles();
        // Co-leader в моде всегда стоит на последней роли, сменить ее нельзя
        if (person.leader() || co) ui.wrap((co ? "A co-leader" : "The leader") + " always has every right.", x + 9, y + 55, w - 18, 2, Ui.INK);
        String blocked = allow(NationPermission.PROMOTE_MEMBERS);
        int buttons = person.leader() || !Nations.isTopLeader() ? 0 : 50;
        int bottom = y + h - 9;
        int listTop = y + 54;
        int listHeight = bottom - 25 - buttons - listTop;
        int visible = Math.max(1, listHeight / 16);
        int first = ui.list("person-roles", x + 9, listTop, w - 18, visible * 16, roles.size(), visible);
        for (int i = 0; i < Math.min(visible, roles.size()) && !person.leader() && !co; i++) {
            RoleEntry each = roles.get(first + i);
            int row = listTop + i * 16;
            boolean has = each.roleId().equals(person.roleId());
            ui.g.fill(x + 9, row + 3, x + 12, row + 13, 0xFF000000 | each.color());
            ui.toggle(Nations.title(each.name()), x + 16, row, w - 32, has, blocked, () -> {
                if (!has) Nations.send("nation role assign " + name + " " + Nations.word(each.name()));
            });
        }
        if (buttons > 0) {
            ui.button(co ? "Remove as co-leader" : "Make co-leader", x + 9, bottom - 70, w - 18, Style.NORMAL,
                null, () -> Nations.send("nation leader " + (co ? "remove " : "add ") + name));
            ui.button("Hand over the nation", x + 9, bottom - 45, w - 18, Style.NORMAL, me ? "This is you." : null, () -> screen.show(Modal.confirm("Make " + name + " the leader?",
                "You stop being the leader. Only " + name + " can give it back.", "Hand over", () -> Nations.sendConfirmed("nation transfer", name))));
        }
        if (me) {
            ui.button("Leave the nation", x + 9, bottom - 20, w - 18, Style.DANGER, person.leader() ? "Hand over the nation first." : null,
                () -> screen.show(Modal.confirm("Leave " + Nations.own().name() + "?",
                    "You lose the nation's land, treasury and research. Only an admin can add you back.", "Leave", () -> Nations.send("nation leave"))));
        } else {
            ui.button("Remove from the nation", x + 9, bottom - 20, w - 18, Style.DANGER, person.leader() ? "You can't remove the leader." : allow(NationPermission.KICK_MEMBERS),
                () -> screen.show(Modal.confirm("Remove " + name + "?", "Only an admin can add them back. Their research starts again from zero.", "Remove", () -> Nations.send("nation kick " + name))));
        }
    }

    // ---- Роли ----

    private void roles(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        NationEntry own = Nations.own();
        List<RoleEntry> roles = own.roles();
        RoleEntry selected = roles.stream().filter(each -> each.roleId().equals(role)).findFirst().orElse(roles.isEmpty() ? null : roles.get(0));
        String blocked = allow(NationPermission.MANAGE_ROLES);
        int list = 130;
        int visible = (h - 26) / 24;
        int first = ui.list("roles", x, y, list, visible * 24 - 2, roles.size(), visible);
        int rowWidth = roles.size() > visible ? list - 7 : list;
        for (int i = 0; i < Math.min(visible, roles.size()); i++) {
            RoleEntry each = roles.get(first + i);
            int row = y + i * 24;
            long count = holders(each);
            ui.box(x, row, rowWidth, 22, each == selected ? 0xFF3A2A1E : Ui.CARD, each == selected ? Ui.GOLD : ui.hover(x, row, rowWidth, 22) ? Ui.FRAME : Ui.CARD_LINE);
            ui.g.fill(x + 5, row + 5, x + 9, row + 17, 0xFF000000 | each.color());
            ui.text(Nations.title(each.name()), x + 15, row + 7, rowWidth - 36, Ui.INK);
            ui.right(String.valueOf(count), x + rowWidth - 7, row + 7, Ui.MUTED);
            ui.onClick(x, row, rowWidth, 22, () -> role = each.roleId());
        }
        ui.button("New role", x, y + h - 20, list, Style.NORMAL, blocked,
            () -> screen.show(Modal.ask("Name of the new role", "Name", "", 24, "Create", name -> Nations.send("nation role create " + Nations.word(name)))));
        if (selected != null) role(screen, ui, own, selected, blocked, x + list + 8, y, w - list - 8, h);
    }

    private static long holders(RoleEntry role) {
        return Nations.state().members().stream().filter(each -> !ServerData.isLeader(each.playerId()) && role.roleId().equals(each.roleId())).count();
    }

    private void role(NationScreen screen, Ui ui, NationEntry own, RoleEntry selected, String blocked, int x, int y, int w, int h) {
        String word = Nations.word(selected.name());
        String title = Nations.title(selected.name());
        String key = "role-" + selected.roleId();
        ui.card(x, y, w, h);
        EditBox field = ui.field(key, title, "Name", x + 9, y + 8, w - 88, 24, null);
        String name = field.getValue().trim();
        ui.button("Rename", x + w - 73, y + 8, 64, Style.NORMAL, blocked != null ? blocked : name.isEmpty() || name.equals(title) ? "Type a new name first." : null, () -> {
            Nations.send("nation role rename " + word + " " + Nations.word(name));
            ui.forget(key);
        });
        swatches(ui, x + 9, y + 34, selected.color(), blocked, color -> Nations.send("nation role color " + word + " " + String.format(Locale.ROOT, "%06X", color)));
        int half = (w - 18) / 2;
        for (int i = 0; i < RIGHTS.size(); i++) {
            Right right = RIGHTS.get(i);
            int rx = x + 9 + i % 2 * half;
            int ry = y + 56 + i / 2 * 16;
            boolean on = selected.supreme() || selected.has(right.permission);
            String locked = blocked != null ? blocked : selected.supreme() ? "This role has every right." : null;
            ui.toggle(right.name, rx, ry, half - 4, on, locked, () -> Nations.send("nation role " + (on ? "revoke " : "grant ") + word + " " + right.permission.name()));
            if (locked == null) ui.hint(rx, ry, half - 4, 14, right.hint);
        }
        int line = y + 56 + RIGHTS.size() / 2 * 16 + 3;
        ui.g.fill(x + 9, line, x + w - 9, line + 1, Ui.CARD_LINE);
        boolean supreme = selected.supreme();
        ui.toggle("Every right", x + 9, line + 5, half - 4, supreme, blocked, () -> {
            if (supreme) Nations.send("nation role supreme " + word + " false");
            else screen.show(Modal.confirm("Give " + title + " every right?", "Everyone with this role can do almost everything a leader can, also end the nation's agreements.",
                "Give every right", () -> Nations.send("nation role supreme " + word + " true")));
        });
        int bottom = y + h - 27;
        ui.button("Up", x + 9, bottom, 36, 18, Style.NORMAL, blocked, () -> Nations.send("nation role moveup " + word));
        ui.button("Down", x + 49, bottom, 40, 18, Style.NORMAL, blocked, () -> Nations.send("nation role movedown " + word));
        String keep = blocked != null ? blocked : own.roles().size() == 1 ? "A nation needs at least one role." : null;
        ui.button("Delete role", x + w - 85, bottom, 76, 18, Style.DANGER, keep, () -> {
            // Мод требует назвать новую роль для тех, у кого была эта: берем самую младшую из остальных
            RoleEntry next = own.roles().stream().filter(each -> each != selected).reduce((one, two) -> two).orElseThrow();
            long holders = holders(selected);
            screen.show(Modal.confirm("Delete the role " + title + "?",
                holders == 0 ? "Nobody has it now." : Ui.plural(holders, "member") + " will become " + Nations.title(next.name()) + ".", "Delete",
                () -> Nations.sendConfirmedIfAsked("nation role delete", word + " " + Nations.word(next.name()))));
        });
    }

    static void swatches(Ui ui, int x, int y, int current, String blocked, java.util.function.IntConsumer pick) {
        for (int i = 0; i < COLORS.length; i++) {
            int color = COLORS[i];
            int sx = x + i * 19;
            boolean on = (current & 0xFFFFFF) == color;
            ui.box(sx, y, 16, 16, 0xFF000000 | color, on ? 0xFFFFFFFF : blocked == null && ui.hover(sx, y, 16, 16) ? Ui.INK : Ui.OUTLINE);
            ui.hint(sx, y, 16, 16, blocked);
            if (blocked == null) ui.onClick(sx, y, 16, 16, () -> pick.accept(color));
        }
    }

    // ---- Журнал ----

    private void log(Ui ui, int x, int y, int w, int h) {
        List<NationLogEntry> entries = Nations.state().ownActivityLog().stream().sorted((a, b) -> Long.compare(b.timestamp(), a.timestamp())).toList();
        ui.card(x, y, w, h);
        if (entries.isEmpty()) ui.text("Nothing has happened yet.", x + 9, y + 9, Ui.MUTED);
        int visible = (h - 14) / 13;
        int first = ui.list("log", x + 2, y + 6, w - 5, h - 12, entries.size(), visible);
        for (int i = 0; i < Math.min(visible, entries.size()); i++) {
            NationLogEntry entry = entries.get(first + i);
            int row = y + 8 + i * 13;
            ui.text(TIME.format(Instant.ofEpochMilli(entry.timestamp())), x + 9, row, Ui.MUTED);
            ui.text(entry.message(), x + 88, row, w - 100, Ui.INK);
        }
    }
}
