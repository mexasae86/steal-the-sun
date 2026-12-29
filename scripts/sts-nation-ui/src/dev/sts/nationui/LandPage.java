package dev.sts.nationui;

import dev.ftb.mods.ftbchunks.client.gui.ChunkScreen;
import dev.sts.nationui.Ui.Style;
import dev.tacyeet.warringnations.nation.NationPermission;
import dev.tacyeet.warringnations.network.WnClientState.NationEntry;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

final class LandPage implements NationScreen.Page {
    private static final int CELL = 11, COLUMNS = 21;

    @Override
    public void draw(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        int map = COLUMNS * CELL + 1;
        map(ui, x, y, h / CELL * CELL + 1);
        int side = x + map + 8;
        controls(screen, ui, side, y, w - map - 8, h);
    }

    private static String dimension() {
        return Minecraft.getInstance().player.level().dimension().location().toString();
    }

    private void map(Ui ui, int x, int y, int h) {
        LocalPlayer player = Minecraft.getInstance().player;
        String dimension = dimension();
        int rows = h / CELL;
        int left = player.chunkPosition().x - COLUMNS / 2;
        int top = player.chunkPosition().z - rows / 2;
        ServerData.Capital capital = ServerData.capital();
        ui.g.fill(x, y, x + COLUMNS * CELL + 1, y + rows * CELL + 1, 0xFF3A2C20);
        for (int column = 0; column < COLUMNS; column++) {
            for (int row = 0; row < rows; row++) {
                int cx = left + column, cz = top + row;
                int px = x + column * CELL + 1, py = y + row * CELL + 1;
                UUID owner = Nations.state().ownerAt(dimension, cx, cz).orElse(null);
                NationEntry nation = owner == null ? null : Nations.state().nationById(owner).orElse(null);
                ui.g.fill(px, py, px + CELL - 1, py + CELL - 1, nation == null ? 0xFF1F1812 : 0xFF000000 | nation.color());
                if (capital != null && capital.x() == cx && capital.z() == cz && capital.dimension().equals(dimension)) {
                    Icon.CROWN.draw(ui.g, px, py, 1, 0xFF1A120D);
                }
                ui.hint(px, py, CELL - 1, CELL - 1, (nation == null ? "Free land" : nation.name()) + "\nBlocks " + cx * 16 + ", " + cz * 16);
            }
        }
        int px = x + COLUMNS / 2 * CELL, py = y + rows / 2 * CELL;
        ui.g.renderOutline(px, py, CELL + 1, CELL + 1, 0xFFFFFFFF);
        ui.g.renderOutline(px - 1, py - 1, CELL + 3, CELL + 3, Ui.OUTLINE);
        ui.text("N", x + COLUMNS * CELL / 2 - 2, y + 3, Ui.INK);
    }

    private void controls(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        LocalPlayer player = Minecraft.getInstance().player;
        NationEntry own = Nations.own();
        int bottom = y + h;
        ui.label(Icon.MAP, "Our land", x, y + 2);
        ui.text(own.claimCount() + " of " + own.claimCap() + " chunks", x, y + 16, w, Ui.INK);
        ui.bar(x, y + 28, w, 8, own.claimCount() / (float) Math.max(1, own.claimCap()), Ui.GOLD);
        int line = ui.wrap("Each member adds " + ServerData.rule("memberClaims") + ", levels add more, " + ServerData.rule("maxClaims") + " at most.", x, y + 42, w, 3, Ui.MUTED);
        ui.text("Kept loaded: " + ServerData.forceLoaded() + " of " + ServerData.rule("maxForceLoaded"), x, line + 4, w, Ui.MUTED);
        ui.hint(x, line + 3, w, 10, "These chunks keep working when nobody is near. Choose them on the big map.");

        UUID owner = Nations.state().ownerAt(dimension(), player.chunkPosition().x, player.chunkPosition().z).orElse(null);
        boolean ours = own.nationId().equals(owner);
        String here = owner == null ? "free land" : ours ? "our land" : Nations.state().nationById(owner).map(NationEntry::name).orElse("another nation");
        ui.wrap("You stand on " + here + ".", x, line + 22, w, 2, Ui.INK);
        int row = bottom - 4 * 25 + 5;
        ui.button("Open the big map", x, row, w, Style.PRIMARY, () -> ChunkScreen.openChunkScreen());
        if (ours) {
            ui.button("Give up this chunk", x, row + 25, w, Style.NORMAL, allow(NationPermission.UNCLAIM_LAND),
                () -> screen.show(Modal.confirm("Give up this chunk?", "Anyone can build here after that.", "Give up", () -> Nations.send("unclaim"))));
        } else {
            String blocked = owner != null ? "This chunk belongs to another nation." : own.claimCount() >= own.claimCap() ? "You have no free chunks left." : allow(NationPermission.CLAIM_LAND);
            ui.button("Claim this chunk", x, row + 25, w, Style.NORMAL, blocked, () -> Nations.send("claim"));
        }
        ServerData.Capital capital = ServerData.capital();
        boolean chosen = capital != null && capital.chosen();
        String capitalRight = allow(NationPermission.MANAGE_CAPITAL);
        ui.button("Make this the capital", x, row + 50, w, Style.NORMAL, !ours ? "Stand on your own land first." : capitalRight,
            () -> screen.show(Modal.ask("Name of the capital", "Name", chosen ? capital.name() : "", 32, "Set capital here", name -> Nations.send("nation capital set " + name))));
        ui.button("Rename the capital", x, row + 75, w, Style.NORMAL, !chosen ? "Choose a capital first." : capitalRight,
            () -> screen.show(Modal.ask("New name of the capital", "Name", capital.name(), 32, "Rename", name -> Nations.send("nation capital rename " + name))));
    }

    private static String allow(NationPermission permission) {
        return Nations.can(permission) ? null : "Your role can't do this.";
    }
}
