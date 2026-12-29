package dev.sts.nationui;

import dev.tacyeet.warringnations.network.WnClientState.NationEntry;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Окно нации: рамка, вкладки, всплывающее окно и ответ сервера внизу. */
final class NationScreen extends Screen {
    enum Tab {
        NATION(Icon.HOME, "Nation"),
        WAR(Icon.SWORD, "War"),
        DIPLOMACY(Icon.HEART, "Diplomacy"),
        LAND(Icon.MAP, "Land"),
        MEMBERS(Icon.PEOPLE, "Members"),
        SETTINGS(Icon.GEAR, "Settings"),
        /** Без кнопки слева: открывается из Settings. */
        BANNER(Icon.PENCIL, "Banner");

        final Icon icon;
        final String title;

        Tab(Icon icon, String title) {
            this.icon = icon;
            this.title = title;
        }
    }

    interface Page {
        void draw(NationScreen screen, Ui ui, int x, int y, int w, int h);
    }

    static final int W = 560, H = 320;
    private static final int HEAD = 38, RAIL = 100, REPLY_MS = 6000;
    private static Tab last = Tab.NATION;

    private final Ui ui = new Ui();
    private Tab tab;
    private Page page;
    private Modal modal;
    private float scale = 1;
    private Component reply;
    private long replyUntil;

    NationScreen(Tab tab) {
        super(Component.literal("Nation"));
        open(tab);
    }

    static NationScreen reopened() {
        return new NationScreen(last);
    }

    void open(Tab next) {
        tab = next;
        if (next != Tab.BANNER) last = next;
        ui.forget();
        page = switch (next) {
            case NATION -> new NationPage();
            case WAR -> new WarPage();
            case DIPLOMACY -> new DiplomacyPage();
            case LAND -> new LandPage();
            case MEMBERS -> new MembersPage();
            case SETTINGS -> new SettingsPage();
            case BANNER -> new BannerPage();
        };
    }

    void show(Modal next) {
        modal = next;
    }

    void closeModal() {
        modal = null;
        ui.forget("ask");
        ui.forget("amount");
    }

    /** Ответ сервера на нашу команду: чат под окном не виден. */
    void reply(Component message) {
        if (ServerData.vote(Nations.me()) != null) return; // итог голосования видно на карточке
        // Без цветов сообщения: синее название нации на темном не прочитать
        reply = Component.literal(message.getString().replace("[WN] ", ""));
        replyUntil = Util.getMillis() + REPLY_MS;
    }

    /**
     * Окно всегда 560x320 своих точек. Если при масштабе интерфейса игрока оно не помещается, рисуем его мельче,
     * но целым числом пикселей на точку, чтобы шрифт остался четким.
     */
    @Override
    protected void init() {
        var window = Minecraft.getInstance().getWindow();
        int fits = Math.max(1, Math.min(window.getWidth() / (W + 8), window.getHeight() / (H + 8)));
        scale = (float) (Math.min(fits, window.getGuiScale()) / window.getGuiScale());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        int width = (int) (this.width / scale);
        int height = (int) (this.height / scale);
        int x = (width - W) / 2;
        int y = (height - H) / 2;
        g.pose().pushPose();
        g.pose().scale(scale, scale, 1);
        ui.begin(g, (int) (mouseX / scale), (int) (mouseY / scale), partial);
        if (modal != null) ui.mouseX = ui.mouseY = -1000; // под окном ничего не подсвечивается
        ui.frame(x, y, W, H, Ui.FRAME);
        NationEntry own = Nations.own();
        header(own, x + 2, y + 2);
        if (own == null) {
            noNation(x, y);
        } else if (tab == Tab.BANNER) {
            page.draw(this, ui, x + 13, y + HEAD + 10, W - 26, H - HEAD - 20);
        } else {
            rail(x + 2, y + HEAD + 2);
            page.draw(this, ui, x + RAIL + 13, y + HEAD + 10, W - RAIL - 26, H - HEAD - 20);
        }
        ui.rivets(x, y, W, H);
        if (modal != null) {
            ui.coverAll();
            ui.mouseX = (int) (mouseX / scale);
            ui.mouseY = (int) (mouseY / scale);
            g.pose().translate(0, 0, 200);
            g.fill(x, y, x + W, y + H, 0xB0000000);
            int mx = (width - modal.w) / 2;
            int my = (height - modal.h) / 2;
            ui.frame(mx, my, modal.w, modal.h, modal.line);
            modal.draw(this, ui, mx, my);
        }
        drawReply(width, y);
        ui.end(width, height);
        g.pose().popPose();
    }

    private void header(NationEntry own, int x, int y) {
        int w = W - 4;
        ui.g.fill(x, y, x + w, y + HEAD - 2, Ui.HEADER);
        ui.g.fill(x, y + HEAD - 2, x + w, y + HEAD, Ui.CARD_LINE);
        ui.button("x", x + w - 30, y + 8, 20, Ui.Style.NORMAL, this::onClose);
        if (own == null) {
            ui.big("Nations", x + 14, y + 10, 200, Ui.INK);
            return;
        }
        ui.flag(own, x + 12, y + 2, 1);
        ui.big(own.name(), x + 36, y + 5, 260, Ui.INK);
        String tag = own.tag().isEmpty() ? "" : "[" + own.tag() + "] ";
        ui.text(tag + "Level " + own.level() + " " + own.tier().displayName().toLowerCase(java.util.Locale.ROOT), x + 36, y + 24, 260, Ui.MUTED);
        String money = Ui.money(ServerData.treasury());
        ui.right(money, x + w - 42, y + 8, Ui.GOLD);
        Icon.COIN.draw(ui.g, x + w - 42 - ui.font.width(money) - 14, y + 7, 1, Ui.GOLD);
        ui.right("in the treasury", x + w - 42, y + 20, Ui.MUTED);
    }

    private void rail(int x, int y) {
        int h = H - HEAD - 4;
        ui.g.fill(x, y, x + RAIL, y + h, Ui.RAIL);
        ui.g.fill(x + RAIL - 1, y, x + RAIL, y + h, 0xFF4A3728);
        int row = y + 9;
        for (Tab each : Tab.values()) {
            if (each == Tab.BANNER) continue;
            boolean on = each == tab;
            boolean over = ui.hover(x + 7, row, RAIL - 15, 26);
            ui.box(x + 7, row, RAIL - 15, 26, on ? 0xFFC4611A : over ? 0xFF33251B : 0xFF241A14, on ? Ui.GOLD : over ? Ui.FRAME : 0xFF4A3728);
            each.icon.draw(ui.g, x + 13, row + 8, 1, on ? 0xFFFFF4DC : Ui.ORANGE);
            ui.text(each.title, x + 27, row + 9, on ? 0xFFFFF4DC : 0xFFE6CFA6);
            int badge = each == Tab.DIPLOMACY ? Nations.requests() : each == Tab.WAR ? Nations.ownWars().size() : 0;
            if (badge > 0) {
                ui.g.fill(x + RAIL - 23, row + 7, x + RAIL - 11, row + 19, Ui.RED);
                ui.text(String.valueOf(badge), x + RAIL - 19, row + 9, 0xFF1A0D08);
            }
            ui.onClick(x + 7, row, RAIL - 15, 26, () -> open(each));
            row += 31;
        }
    }

    private void noNation(int x, int y) {
        Icon.HOME.draw(ui.g, x + W / 2 - 18, y + 92, 4, Ui.ORANGE);
        String title = "You are not in a nation yet";
        ui.big(title, x + W / 2 - ui.font.width(title), y + 146, W, Ui.INK);
        String text = "An admin puts players into nations. Ask in Discord or in chat.";
        ui.text(text, x + (W - ui.font.width(text)) / 2, y + 174, Ui.MUTED);
    }

    /** Поверх шапки: там нет кнопок, которые нажимают сразу после команды. */
    private void drawReply(int width, int top) {
        if (reply == null || Util.getMillis() > replyUntil) return;
        var lines = ui.font.split(reply, W - 60);
        int shown = Math.min(3, lines.size());
        int w = lines.stream().limit(shown).mapToInt(ui.font::width).max().orElse(0) + 20;
        int h = shown * Ui.LINE + 9;
        int x = (width - w) / 2;
        int y = top + (HEAD + 2 - h) / 2;
        ui.g.pose().pushPose();
        ui.g.pose().translate(0, 0, 300);
        ui.box(x, y, w, h, 0xFF120C08, Ui.ORANGE);
        for (int i = 0; i < shown; i++) ui.g.drawString(ui.font, lines.get(i), x + 10, y + 6 + i * Ui.LINE, Ui.INK, false);
        ui.g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        replyUntil = Math.min(replyUntil, Util.getMillis() + 1500);
        return ui.click(x / scale, y / scale, button);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        ui.held = false;
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        return ui.scroll(x / scale, y / scale, dy);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (ui.key(key, scan, modifiers)) return true;
        if (key == 256 && modal != null) {
            closeModal();
            return true;
        }
        if (key == 256 && tab == Tab.BANNER) {
            open(Tab.SETTINGS);
            return true;
        }
        if (key == 256 || minecraft.options.keyInventory.matches(key, scan) && modal == null) {
            onClose();
            return true;
        }
        return page instanceof BannerPage banner && modal == null && banner.key(key, modifiers);
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        return ui.type(c, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
