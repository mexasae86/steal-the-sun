package dev.sts.nationui;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.tacyeet.warringnations.client.render.WnBannerRenderer;
import dev.tacyeet.warringnations.network.WnClientState.NationEntry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

/**
 * Рисование и клики наших экранов. Экран рисуется заново каждый кадр: метод и рисует кнопку, и запоминает,
 * что сделать по клику в нее, поэтому отдельных виджетов и их обновления нет.
 */
final class Ui {
    static final int INK = 0xFFF6E3BD, MUTED = 0xFFC4A983, ORANGE = 0xFFF08C2E, GOLD = 0xFFF7B32B;
    static final int RED = 0xFFFF7B5E, GREEN = 0xFFA9CF6B, BLUE = 0xFF8FC3CF;
    static final int WINDOW = 0xFF1A120D, RAIL = 0xFF16100C, HEADER = 0xFF201711, CARD = 0xFF2A1F17;
    static final int CARD_LINE = 0xFF523C2A, FRAME = 0xFF8A5A33, OUTLINE = 0xFF0B0705, RIVET = 0xFFD08A4A;
    static final int LINE = 10, BUTTON = 20;

    enum Style {
        NORMAL(0xFF3A2A1E, 0xFF7A5A3C, INK),
        PRIMARY(0xFFC4611A, 0xFFF7B32B, 0xFFFFF4DC),
        DANGER(0xFF8F2A1C, 0xFFFF7B5E, 0xFFFFECE4),
        DISABLED(0xFF241A14, 0xFF4A3728, 0xFFA08A6C);

        final int fill, line, text;

        Style(int fill, int line, int text) {
            this.fill = fill;
            this.line = line;
            this.text = text;
        }
    }

    private record Hit(int x, int y, int w, int h, Runnable action) {}

    private record ScrollArea(String key, int x, int y, int w, int h, int max) {}

    final Font font = Minecraft.getInstance().font;
    GuiGraphics g;
    int mouseX, mouseY;
    /** Кнопка мыши зажата или была нажата с прошлого кадра: нужно холсту знамени. */
    boolean held, pressed;
    int heldButton;
    private float partialTick;
    private final List<Hit> hits = new ArrayList<>();
    private final List<ScrollArea> scrollAreas = new ArrayList<>();
    private final Map<String, Integer> scrolls = new HashMap<>();
    private final Map<String, EditBox> fields = new HashMap<>();
    private final List<EditBox> drawnFields = new ArrayList<>();
    private EditBox focused;
    private Runnable onEnter;
    private List<FormattedCharSequence> tooltip;

    // ---- Кадр и ввод ----

    void begin(GuiGraphics graphics, int x, int y, float partial) {
        g = graphics;
        mouseX = x;
        mouseY = y;
        partialTick = partial;
        hits.clear();
        scrollAreas.clear();
        drawnFields.clear();
        onEnter = null;
        tooltip = null;
    }

    /** Все нарисованное раньше перестает реагировать на мышь: сверху открыто окно. */
    void coverAll() {
        hits.clear();
        scrollAreas.clear();
        drawnFields.clear();
        onEnter = null;
        tooltip = null;
    }

    void end(int width, int height) {
        pressed = false;
        if (tooltip == null) return;
        int w = tooltip.stream().mapToInt(font::width).max().orElse(0) + 10;
        int h = tooltip.size() * LINE + 8;
        int x = Math.max(4, Math.min(mouseX + 10, width - w - 4));
        int y = mouseY + 14 + h > height ? mouseY - h - 6 : mouseY + 14;
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        box(x, y, w, h, 0xFF120C08, FRAME);
        for (int i = 0; i < tooltip.size(); i++) g.drawString(font, tooltip.get(i), x + 5, y + 5 + i * LINE, INK, false);
        g.pose().popPose();
    }

    boolean click(double x, double y, int button) {
        held = pressed = true;
        heldButton = button;
        focus(null);
        for (EditBox field : drawnFields) {
            if (inside(x, y, field.getX() - 5, field.getY() - 6, field.getWidth() + 10, 20)) {
                focus(field);
                field.mouseClicked(x, field.getY() + 1, button);
                return true;
            }
        }
        if (button != 0) return false;
        for (Hit hit : List.copyOf(hits)) {
            if (inside(x, y, hit.x, hit.y, hit.w, hit.h)) {
                Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance
                    .forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1));
                hit.action.run();
                return true;
            }
        }
        return false;
    }

    boolean scroll(double x, double y, double amount) {
        for (ScrollArea area : scrollAreas) {
            if (!inside(x, y, area.x, area.y, area.w, area.h)) continue;
            int next = scrolls.getOrDefault(area.key, 0) - (int) Math.signum(amount);
            scrolls.put(area.key, Math.max(0, Math.min(next, area.max)));
            return true;
        }
        return false;
    }

    boolean key(int key, int scan, int modifiers) {
        if (focused == null || !drawnFields.contains(focused)) return false;
        if ((key == 257 || key == 335) && onEnter != null) {
            onEnter.run();
            return true;
        }
        focused.keyPressed(key, scan, modifiers);
        return key != 256; // Esc закрывает окно
    }

    boolean type(char c, int modifiers) {
        return focused != null && drawnFields.contains(focused) && focused.charTyped(c, modifiers);
    }

    private void focus(EditBox field) {
        if (focused != null) focused.setFocused(false);
        focused = field;
        if (field != null) field.setFocused(true);
    }

    void forget() {
        fields.clear();
        focus(null);
    }

    void forget(String key) {
        if (fields.get(key) == focused) focus(null);
        fields.remove(key);
    }

    static boolean inside(double px, double py, int x, int y, int w, int h) {
        return px >= x && py >= y && px < x + w && py < y + h;
    }

    boolean hover(int x, int y, int w, int h) {
        return inside(mouseX, mouseY, x, y, w, h);
    }

    void onClick(int x, int y, int w, int h, Runnable action) {
        hits.add(new Hit(x, y, w, h, action));
    }

    void hint(int x, int y, int w, int h, String text) {
        if (text != null && hover(x, y, w, h)) tooltip = font.split(FormattedText.of(text), 190);
    }

    // ---- Текст ----

    void text(String text, int x, int y, int color) {
        g.drawString(font, text, x, y, color, false);
    }

    /** Одна строка не шире w, длинная обрезается и показывается целиком в подсказке. */
    void text(String text, int x, int y, int w, int color) {
        String cut = cut(text, w);
        text(cut, x, y, color);
        if (!cut.equals(text)) hint(x, y - 1, w, LINE, text);
    }

    String cut(String text, int w) {
        return font.width(text) <= w ? text : font.plainSubstrByWidth(text, w - font.width("...")) + "...";
    }

    void right(String text, int right, int y, int color) {
        text(text, right - font.width(text), y, color);
    }

    void big(String text, int x, int y, int w, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(2, 2, 1);
        text(cut(text, w / 2), 0, 0, color);
        g.pose().popPose();
    }

    /** Возвращает y под текстом. */
    int wrap(String text, int x, int y, int w, int maxLines, int color) {
        List<FormattedCharSequence> lines = font.split(FormattedText.of(text), w);
        for (int i = 0; i < Math.min(lines.size(), maxLines); i++) g.drawString(font, lines.get(i), x, y + i * LINE, color, false);
        if (lines.size() > maxLines) hint(x, y, w, maxLines * LINE, text);
        return y + Math.min(lines.size(), maxLines) * LINE;
    }

    // ---- Части экранов ----

    void box(int x, int y, int w, int h, int fill, int line) {
        g.fill(x, y, x + w, y + h, line);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    void card(int x, int y, int w, int h) {
        box(x, y, w, h, CARD, CARD_LINE);
    }

    void frame(int x, int y, int w, int h, int line) {
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, OUTLINE);
        g.fill(x, y, x + w, y + h, line);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, WINDOW);
    }

    void rivets(int x, int y, int w, int h) {
        for (int rx : new int[] {x + 3, x + w - 6}) {
            for (int ry : new int[] {y + 3, y + h - 6}) {
                g.fill(rx + 1, ry + 1, rx + 4, ry + 4, OUTLINE);
                g.fill(rx, ry, rx + 3, ry + 3, RIVET);
            }
        }
    }

    void label(Icon icon, String text, int x, int y) {
        icon.draw(g, x, y - 1, 1, ORANGE);
        text(text, x + 13, y, MUTED);
    }

    void bar(int x, int y, int w, int h, float part, int color) {
        box(x, y, w, h, 0xFF0F0A07, 0xFF4A3728);
        int filled = Math.round((w - 2) * Math.max(0, Math.min(1, part)));
        if (filled > 0) g.fill(x + 1, y + 1, x + 1 + filled, y + h - 1, color);
    }

    int buttonWidth(String label) {
        return font.width(label) + 16;
    }

    void button(String label, int x, int y, int w, Style style, Runnable action) {
        button(label, x, y, w, style, null, action);
    }

    /** blocked: почему кнопка не работает (она серая, причина в подсказке), или null. */
    void button(String label, int x, int y, int w, Style style, String blocked, Runnable action) {
        button(label, x, y, w, BUTTON, style, blocked, action);
    }

    void button(String label, int x, int y, int w, int h, Style style, String blocked, Runnable action) {
        Style look = blocked == null ? style : Style.DISABLED;
        boolean over = blocked == null && hover(x, y, w, h);
        box(x, y, w, h, over ? lighten(look.fill) : look.fill, over ? INK : look.line);
        String cut = cut(label, w - 6);
        text(cut, x + (w - font.width(cut)) / 2, y + (h - 8) / 2, look.text);
        hint(x, y, w, h, blocked);
        if (blocked == null) onClick(x, y, w, h, action);
    }

    boolean toggle(String label, int x, int y, int w, boolean on, String blocked, Runnable action) {
        boolean over = blocked == null && hover(x, y, w, 14);
        box(x, y + 2, 10, 10, 0xFF0F0A07, over ? INK : Style.NORMAL.line);
        if (on) g.fill(x + 2, y + 4, x + 8, y + 10, blocked == null ? GOLD : MUTED);
        text(label, x + 15, y + 3, w - 15, blocked == null ? INK : MUTED);
        hint(x, y, w, 14, blocked);
        if (blocked == null) onClick(x, y, w, 14, action);
        return over;
    }

    EditBox field(String key, String initial, String placeholder, int x, int y, int w, int maxLength, Runnable enter) {
        EditBox field = fields.computeIfAbsent(key, name -> {
            EditBox box = new EditBox(font, x + 5, y + 6, w - 10, 10, Component.literal(placeholder));
            box.setBordered(false);
            box.setTextShadow(false);
            box.setMaxLength(maxLength);
            box.setTextColor(INK);
            box.setValue(initial);
            box.moveCursorToStart(false);
            return box;
        });
        field.setPosition(x + 5, y + 6);
        box(x, y, w, BUTTON, 0xFF0F0A07, field == focused ? GOLD : Style.NORMAL.line);
        if (field.getValue().isEmpty() && field != focused) text(placeholder, x + 5, y + 6, w - 10, 0xFF8D7A62);
        field.render(g, mouseX, mouseY, partialTick);
        drawnFields.add(field);
        if (field == focused) onEnter = enter;
        return field;
    }

    void focusField(String key) {
        EditBox field = fields.get(key);
        if (field != null) focus(field);
    }

    /** Список, который прокручивается целыми строками. Возвращает номер первой видимой строки. */
    int list(String key, int x, int y, int w, int h, int count, int visible) {
        int max = Math.max(0, count - visible);
        int first = Math.min(scrolls.getOrDefault(key, 0), max);
        scrollAreas.add(new ScrollArea(key, x, y, w, h, max));
        if (max > 0) {
            int size = Math.max(10, h * visible / count);
            g.fill(x + w - 3, y, x + w, y + h, 0xFF0F0A07);
            int top = y + (h - size) * first / max;
            g.fill(x + w - 3, top, x + w, top + size, FRAME);
        }
        return first;
    }

    /** Знамя нации 16x32, а без него полотно ее цвета. */
    void flag(NationEntry nation, int x, int y, int scale) {
        if (nation == null) return;
        flag(nation.nationId(), nation.customBanner(), nation.color(), x, y, scale);
    }

    void flag(UUID id, int[] banner, int color, int x, int y, int scale) {
        if (banner != null && banner.length == BannerPage.WIDTH * BannerPage.HEIGHT) {
            RenderSystem.enableBlend();
            g.blit(WnBannerRenderer.textureFor(id, banner, BannerPage.WIDTH, BannerPage.HEIGHT), x, y,
                BannerPage.WIDTH * scale, BannerPage.HEIGHT * scale, 0, 0, BannerPage.WIDTH, BannerPage.HEIGHT, BannerPage.WIDTH, BannerPage.HEIGHT);
            RenderSystem.disableBlend();
            return;
        }
        g.fill(x, y, x + 16 * scale, y + 2 * scale, 0xFF5A3D25);
        for (int row = 2; row < BannerPage.HEIGHT; row++) {
            int inset = BannerPage.inset(row);
            if (inset < 8) g.fill(x + inset * scale, y + row * scale, x + (16 - inset) * scale, y + (row + 1) * scale, 0xFF000000 | color);
        }
        Icon.SUN.draw(g, x + 3 * scale, y + 9 * scale, scale, 0x99000000);
    }

    /** Маленький цветной вымпел для строк списков. */
    void pennant(NationEntry nation, int x, int y) {
        if (nation != null && nation.customBanner() != null && nation.customBanner().length > 0) {
            flag(nation, x, y - 4, 1);
            return;
        }
        box(x, y, 16, 20, 0xFF000000 | (nation == null ? 0x555555 : nation.color()), OUTLINE);
        Icon.SUN.draw(g, x + 4, y + 5, 1, 0xBB000000);
    }

    static int lighten(int color) {
        int r = Math.min(255, (color >> 16 & 255) + 24), gr = Math.min(255, (color >> 8 & 255) + 20), b = Math.min(255, (color & 255) + 16);
        return 0xFF000000 | r << 16 | gr << 8 | b;
    }

    // ---- Числа ----

    static String number(long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }

    static String plural(long count, String word) {
        return number(count) + " " + word + (count == 1 ? "" : "s");
    }

    static String money(int spurs) {
        int suns = spurs / Nations.SUN;
        int rest = spurs % Nations.SUN;
        if (suns == 0) return plural(rest, "spur");
        return rest == 0 ? plural(suns, "sun") : plural(suns, "sun") + " " + plural(rest, "spur");
    }

    static String clock(int seconds) {
        return seconds >= 3600 ? String.format(Locale.ROOT, "%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
            : String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }

    static String duration(int minutes) {
        if (minutes < 60) return plural(minutes, "minute");
        return minutes % 60 == 0 || minutes >= 600 ? plural(Math.round(minutes / 60f), "hour") : plural(minutes / 60, "hour") + " " + plural(minutes % 60, "minute");
    }
}
