package dev.sts.nationui;

import com.mojang.blaze3d.platform.NativeImage;
import dev.sts.nationui.NationScreen.Tab;
import dev.sts.nationui.Ui.Style;
import dev.tacyeet.warringnations.client.render.WnBannerRenderer;
import dev.tacyeet.warringnations.client.render.WnPremadeBanners;
import dev.tacyeet.warringnations.client.ui.WnCharges;
import dev.tacyeet.warringnations.network.BannerPackets;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

/** Редактор знамени. Формат мода: 16x32, сверху 2 ряда древка, снизу полотно сужается на 7 рядов. */
final class BannerPage implements NationScreen.Page {
    static final int WIDTH = 16, HEIGHT = 32;
    private static final int POLE = 2, TAPER = 7, ZOOM = 8;
    private static final int[] PALETTE = {
        0xFF1A120D, 0xFF4A3728, 0xFF8A5A33, 0xFFC4A983, 0xFFF6E3BD, 0xFFFFFFFF, 0xFFBFC4C9, 0xFF6B7178,
        0xFF7A1F14, 0xFFC9382B, 0xFFFF7B5E, 0xFFF08C2E, 0xFFF7B32B, 0xFFFFE680, 0xFF8FB35A, 0xFF3F6B32,
        0xFF1F4A46, 0xFF4FA7A5, 0xFF8FC3CF, 0xFF7F9FD0, 0xFF34508F, 0xFF1C2445, 0xFF6A4A8F, 0xFFE07FA0};

    private enum Tool {
        DRAW("Draw", "Hold the mouse to paint. Right button erases."),
        FILL("Fill", "Fills an area of one color."),
        PICK("Pick", "Takes a color from the banner."),
        ERASE("Erase", "Removes paint."),
        STAMP("Stamp", "Puts the chosen symbol under the mouse.");

        final String title, hint;

        Tool(String title, String hint) {
            this.title = title;
            this.hint = hint;
        }
    }

    private final int[] pixels = new int[WIDTH * HEIGHT];
    private final Deque<int[]> undo = new ArrayDeque<>();
    private final Map<String, boolean[]> stamps = new HashMap<>();
    private Tool tool = Tool.DRAW;
    private int color = 0xFFF7B32B;
    private int size = 1;
    private int stampSize = 12;
    private String stamp = "sun";
    private boolean mirror;
    private boolean stroke;
    private int lastX, lastY;
    private boolean designs;
    private static volatile boolean fileWindow;

    BannerPage() {
        int[] own = Nations.own() == null ? null : Nations.own().customBanner();
        if (own != null && own.length == pixels.length) System.arraycopy(own, 0, pixels, 0, pixels.length);
        else fillCloth(Nations.own() == null ? 0xFFF7B32B : 0xFF000000 | Nations.own().color());
        pole();
    }

    /** Сколько точек с каждого края не входит в полотно в этом ряду. */
    static int inset(int row) {
        return Math.max(0, row - (HEIGHT - TAPER) + 1);
    }

    private static boolean paintable(int x, int y) {
        return x >= 0 && x < WIDTH && y >= POLE && y < HEIGHT && x >= inset(y) && x < WIDTH - inset(y);
    }

    private void fillCloth(int paint) {
        for (int i = 0; i < pixels.length; i++) if (paintable(i % WIDTH, i / WIDTH)) pixels[i] = paint;
    }

    private void pole() {
        for (int x = 0; x < WIDTH; x++) {
            pixels[x] = x == 0 || x == WIDTH - 1 ? 0xFFD08A4A : 0xFF8A5A33;
            pixels[WIDTH + x] = x == 0 || x == WIDTH - 1 ? 0xFF8A5A33 : 0xFF5A3D25;
        }
    }

    @Override
    public void draw(NationScreen screen, Ui ui, int x, int y, int w, int h) {
        if (designs) {
            designs(ui, x, y, w, h);
            return;
        }
        canvas(ui, x, y);
        int panel = x + WIDTH * ZOOM + 14;
        tools(ui, panel, y, 186);
        int right = panel + 200;
        stamps(ui, right, y, x + w - right);
        int bottom = y + h - Ui.BUTTON;
        ui.button("Ready designs", right, bottom - 50, x + w - right, Style.NORMAL, () -> designs = true);
        int half = (x + w - right - 6) / 2;
        String choosing = fileWindow ? "A file window is already open." : null;
        ui.button("Open file", right, bottom - 25, half, Style.NORMAL, choosing, () -> load(screen));
        ui.button("Save file", right + half + 6, bottom - 25, half, Style.NORMAL, choosing, () -> store(screen));
        ui.button("Cancel", right, bottom, 62, Style.NORMAL, () -> screen.open(Tab.SETTINGS));
        ui.button("Save banner", right + 68, bottom, x + w - right - 68, Style.PRIMARY, () -> {
            Nations.sent();
            BannerPackets.sendSave(pixels.clone());
            screen.open(Tab.SETTINGS);
        });
    }

    // ---- Холст ----

    private void canvas(Ui ui, int x, int y) {
        ui.g.fill(x - 1, y - 1, x + WIDTH * ZOOM + 1, y + HEIGHT * ZOOM + 1, Ui.OUTLINE);
        for (int i = 0; i < pixels.length; i++) {
            int px = x + i % WIDTH * ZOOM, py = y + i / WIDTH * ZOOM;
            boolean paintable = paintable(i % WIDTH, i / WIDTH);
            int shade = !paintable ? Ui.RAIL : (i % WIDTH + i / WIDTH) % 2 == 0 ? 0xFF3A3029 : 0xFF2C241E;
            ui.g.fill(px, py, px + ZOOM, py + ZOOM, pixels[i] >>> 24 == 0 ? shade : pixels[i]);
        }
        if (mirror) ui.g.fill(x + WIDTH * ZOOM / 2, y + POLE * ZOOM, x + WIDTH * ZOOM / 2 + 1, y + HEIGHT * ZOOM, 0x88FFFFFF);
        int cx = Math.floorDiv(ui.mouseX - x, ZOOM), cy = Math.floorDiv(ui.mouseY - y, ZOOM);
        boolean over = cx >= 0 && cx < WIDTH && cy >= 0 && cy < HEIGHT;
        if (over) preview(ui, x, y, cx, cy);
        if (!ui.held && !ui.pressed) stroke = false;
        if (!(ui.held || ui.pressed) || !over && !stroke) return;
        if (!stroke) {
            if (tool != Tool.PICK) remember();
            stroke = true;
            lastX = cx;
            lastY = cy;
            switch (tool) {
                case FILL -> flood(cx, cy);
                case PICK -> {
                    if (pixels[cy * WIDTH + cx] >>> 24 != 0) color = pixels[cy * WIDTH + cx];
                    ui.forget("hex");
                    tool = Tool.DRAW;
                    ui.held = false; // тем же нажатием не рисуем
                }
                case STAMP -> stampAt(cx, cy);
                default -> { }
            }
        }
        if (tool != Tool.DRAW && tool != Tool.ERASE || !ui.held && !ui.pressed) return;
        int paint = tool == Tool.ERASE || ui.heldButton == 1 ? 0 : color;
        int steps = Math.max(1, Math.max(Math.abs(cx - lastX), Math.abs(cy - lastY)));
        for (int i = 0; i <= steps; i++) dab(lastX + (cx - lastX) * i / steps, lastY + (cy - lastY) * i / steps, paint);
        lastX = cx;
        lastY = cy;
    }

    private void preview(Ui ui, int x, int y, int cx, int cy) {
        if (tool == Tool.STAMP) {
            boolean[] mask = mask(stamp, stampSize);
            for (int i = 0; i < mask.length; i++) {
                int px = cx - stampSize / 2 + i % stampSize, py = cy - stampSize / 2 + i / stampSize;
                if (mask[i] && paintable(px, py)) ui.g.fill(x + px * ZOOM + 2, y + py * ZOOM + 2, x + px * ZOOM + ZOOM - 2, y + py * ZOOM + ZOOM - 2, color);
            }
            return;
        }
        int dab = tool == Tool.DRAW || tool == Tool.ERASE ? size : 1;
        int left = x + (cx - (dab - 1) / 2) * ZOOM, top = y + (cy - (dab - 1) / 2) * ZOOM;
        ui.g.renderOutline(left, top, dab * ZOOM, dab * ZOOM, 0xFFFFFFFF);
    }

    private void dab(int cx, int cy, int paint) {
        for (int dx = 0; dx < size; dx++) {
            for (int dy = 0; dy < size; dy++) set(cx - (size - 1) / 2 + dx, cy - (size - 1) / 2 + dy, paint);
        }
    }

    private void set(int x, int y, int paint) {
        if (paintable(x, y)) pixels[y * WIDTH + x] = paint;
        if (mirror && paintable(WIDTH - 1 - x, y)) pixels[y * WIDTH + WIDTH - 1 - x] = paint;
    }

    private void flood(int x, int y) {
        if (!paintable(x, y)) return;
        int from = pixels[y * WIDTH + x];
        if (from == color) return;
        Deque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[] {x, y});
        while (!queue.isEmpty()) {
            int[] at = queue.poll();
            if (!paintable(at[0], at[1]) || pixels[at[1] * WIDTH + at[0]] != from) continue;
            pixels[at[1] * WIDTH + at[0]] = color;
            queue.add(new int[] {at[0] + 1, at[1]});
            queue.add(new int[] {at[0] - 1, at[1]});
            queue.add(new int[] {at[0], at[1] + 1});
            queue.add(new int[] {at[0], at[1] - 1});
        }
    }

    private void stampAt(int cx, int cy) {
        boolean[] mask = mask(stamp, stampSize);
        for (int i = 0; i < mask.length; i++) {
            if (mask[i]) set(cx - stampSize / 2 + i % stampSize, cy - stampSize / 2 + i / stampSize, color);
        }
    }

    private void remember() {
        undo.push(pixels.clone());
        if (undo.size() > 50) undo.removeLast();
    }

    private void undo() {
        if (!undo.isEmpty()) System.arraycopy(undo.pop(), 0, pixels, 0, pixels.length);
    }

    boolean key(int key, int modifiers) {
        if (key != 90 || (modifiers & 2) == 0) return false; // Ctrl+Z
        undo();
        return true;
    }

    // ---- Инструменты ----

    private void tools(Ui ui, int x, int y, int w) {
        int third = (w - 8) / 3;
        for (Tool each : Tool.values()) {
            int i = each.ordinal();
            int bx = x + i % 3 * (third + 4), by = y + i / 3 * 24;
            ui.button(each.title, bx, by, third, each == tool ? Style.PRIMARY : Style.NORMAL, () -> tool = each);
            ui.hint(bx, by, third, Ui.BUTTON, each.hint);
        }
        ui.button("Undo", x + 2 * (third + 4), y + 24, third, Style.NORMAL, undo.isEmpty() ? "Nothing to undo." : null, this::undo);
        ui.text("Brush", x, y + 56, Ui.MUTED);
        for (int i = 1; i <= 4; i++) {
            int next = i;
            ui.button(String.valueOf(i), x + 36 + (i - 1) * 24, y + 52, 20, 16, i == size ? Style.PRIMARY : Style.NORMAL, null, () -> size = next);
        }
        ui.toggle("Mirror", x + 138, y + 53, w - 138, mirror, null, () -> mirror = !mirror);

        ui.text("Color", x, y + 80, Ui.MUTED);
        ui.box(x + 36, y + 75, 40, 18, color, Ui.INK);
        EditBox hex = ui.field("hex", String.format(Locale.ROOT, "%06X", color & 0xFFFFFF), "", x + 82, y + 74, w - 82, 6, null);
        String typed = hex.getValue();
        if (typed.matches("[0-9a-fA-F]{6}")) color = 0xFF000000 | Integer.parseInt(typed, 16);
        int cell = w / 8;
        for (int i = 0; i < PALETTE.length; i++) {
            int paint = PALETTE[i];
            int px = x + i % 8 * cell, py = y + 100 + i / 8 * cell;
            ui.box(px, py, cell - 2, cell - 2, paint, paint == color ? 0xFFFFFFFF : ui.hover(px, py, cell - 2, cell - 2) ? Ui.INK : Ui.OUTLINE);
            ui.onClick(px, py, cell - 2, cell - 2, () -> {
                color = paint;
                ui.forget("hex");
                if (tool == Tool.ERASE || tool == Tool.PICK) tool = Tool.DRAW;
            });
        }
        int below = y + 100 + 3 * cell + 6;
        ui.button("Paint all", x, below, (w - 6) / 2, Style.NORMAL, () -> {
            remember();
            fillCloth(color);
        });
        ui.button("Clear", x + (w - 6) / 2 + 6, below, (w - 6) / 2, Style.NORMAL, () -> {
            remember();
            fillCloth(0);
        });
        ui.wrap(tool.hint, x, below + 28, w, 3, Ui.MUTED);
    }

    private void stamps(Ui ui, int x, int y, int w) {
        ui.text("Symbols", x, y + 4, Ui.MUTED);
        int[] sizes = {8, 12, 16};
        for (int i = 0; i < sizes.length; i++) {
            int next = sizes[i];
            ui.button(new String[] {"S", "M", "L"}[i], x + w - 66 + i * 23, y, 20, 16, next == stampSize ? Style.PRIMARY : Style.NORMAL, null, () -> stampSize = next);
        }
        int columns = 6, cell = w / columns;
        for (int i = 0; i < WnCharges.NAMES.length; i++) {
            String name = WnCharges.NAMES[i];
            int px = x + i % columns * cell, py = y + 22 + i / columns * cell;
            boolean on = tool == Tool.STAMP && name.equals(stamp);
            ui.box(px, py, cell - 3, cell - 3, on ? 0xFFC4611A : Ui.CARD, on ? Ui.GOLD : ui.hover(px, py, cell - 3, cell - 3) ? Ui.INK : Ui.CARD_LINE);
            boolean[] mask = mask(name, 16);
            int offset = (cell - 3 - 16) / 2;
            for (int bit = 0; bit < mask.length; bit++) {
                if (mask[bit]) ui.g.fill(px + offset + bit % 16, py + offset + bit / 16, px + offset + bit % 16 + 1, py + offset + bit / 16 + 1, Ui.INK);
            }
            ui.onClick(px, py, cell - 3, cell - 3, () -> {
                stamp = name;
                tool = Tool.STAMP;
            });
        }
    }

    /** Форма символа мода в нужном размере: точка есть, если закрашена хотя бы треть ее площади. */
    private boolean[] mask(String name, int side) {
        return stamps.computeIfAbsent(name + side, key -> {
            boolean[] mask = new boolean[side * side];
            try (InputStream in = Minecraft.getInstance().getResourceManager().open(WnCharges.of(name)); NativeImage image = NativeImage.read(in)) {
                for (int i = 0; i < mask.length; i++) {
                    int x0 = i % side * image.getWidth() / side, x1 = Math.max(x0 + 1, (i % side + 1) * image.getWidth() / side);
                    int y0 = i / side * image.getHeight() / side, y1 = Math.max(y0 + 1, (i / side + 1) * image.getHeight() / side);
                    int filled = 0;
                    for (int px = x0; px < x1; px++) for (int py = y0; py < y1; py++) if (image.getPixelRGBA(px, py) >>> 24 > 100) filled++;
                    mask[i] = filled * 3 >= (x1 - x0) * (y1 - y0);
                }
            } catch (Exception e) {
                Arrays.fill(mask, false);
            }
            return mask;
        });
    }

    // ---- Готовые знамена и файлы ----

    private void designs(Ui ui, int x, int y, int w, int h) {
        List<WnPremadeBanners.Design> all = WnPremadeBanners.all();
        ui.text("Ready designs", x, y + 6, Ui.INK);
        ui.button("Back", x + w - 60, y, 60, Style.NORMAL, () -> designs = false);
        int columns = 12, cellW = 44, cellH = 76;
        int visible = (h - 28) / cellH;
        int rows = (all.size() + columns - 1) / columns;
        int first = ui.list("designs", x, y + 28, w, visible * cellH - 6, rows, visible);
        for (int i = first * columns; i < Math.min(all.size(), (first + visible) * columns); i++) {
            WnPremadeBanners.Design design = all.get(i);
            int px = x + i % columns * cellW, py = y + 28 + (i / columns - first) * cellH;
            ui.box(px, py, cellW - 5, cellH - 6, Ui.CARD, ui.hover(px, py, cellW - 5, cellH - 6) ? Ui.GOLD : Ui.CARD_LINE);
            ui.g.blit(WnBannerRenderer.textureFor("sts_design_" + i, design.pixels(), WIDTH, HEIGHT), px + 4, py + 3, 32, 64, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
            ui.onClick(px, py, cellW - 5, cellH - 6, () -> {
                remember();
                replace(design.pixels());
                designs = false;
            });
        }
    }

    private void replace(int[] next) {
        for (int i = 0; i < pixels.length; i++) if (paintable(i % WIDTH, i / WIDTH)) pixels[i] = next[i];
    }

    /** Окно выбора файла ждет игрока, поэтому живет в своем потоке: иначе игра замирает и сервер отключает игрока. */
    private static void chooseFile(Supplier<String> window, Consumer<String> then) {
        fileWindow = true;
        Thread thread = new Thread(() -> {
            String file = null;
            try {
                file = window.get();
            } finally {
                fileWindow = false;
            }
            String chosen = file;
            if (chosen != null) Minecraft.getInstance().execute(() -> then.accept(chosen));
        }, "sts_nation_ui file window");
        thread.setDaemon(true);
        thread.start();
    }

    private void load(NationScreen screen) {
        chooseFile(() -> TinyFileDialogs.tinyfd_openFileDialog("Open a 16x32 PNG", null, null, null, false), file -> read(screen, file));
    }

    private void read(NationScreen screen, String file) {
        try (InputStream in = java.nio.file.Files.newInputStream(Path.of(file)); NativeImage image = NativeImage.read(in)) {
            if (image.getWidth() != WIDTH || image.getHeight() != HEIGHT) {
                screen.reply(Component.literal("The picture must be 16x32 pixels, this one is " + image.getWidth() + "x" + image.getHeight() + "."));
                return;
            }
            int[] next = new int[pixels.length];
            for (int i = 0; i < next.length; i++) next[i] = WnBannerRenderer.fromNativeImageFormat(image.getPixelRGBA(i % WIDTH, i / WIDTH));
            remember();
            replace(next);
        } catch (Exception e) {
            screen.reply(Component.literal("This file can't be opened as a PNG picture."));
        }
    }

    private void store(NationScreen screen) {
        chooseFile(() -> TinyFileDialogs.tinyfd_saveFileDialog("Save the banner", "banner.png", null, null), file -> write(screen, file));
    }

    private void write(NationScreen screen, String file) {
        try (NativeImage image = new NativeImage(WIDTH, HEIGHT, true)) {
            for (int i = 0; i < pixels.length; i++) image.setPixelRGBA(i % WIDTH, i / WIDTH, WnBannerRenderer.toNativeImageFormat(pixels[i]));
            image.writeToFile(Path.of(file));
            screen.reply(Component.literal("Saved to " + file));
        } catch (Exception e) {
            screen.reply(Component.literal("The file could not be saved."));
        }
    }
}
