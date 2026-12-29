package dev.sts.nationui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Текущее исследование и очередь справа вверху, как в Factorio. */
final class ResearchHud {
    private static final int W = 152, FILL = 0xC01A120D, EFFECTS = 54;
    private static final Ui UI = new Ui();

    private ResearchHud() {}

    /** Возвращает y под рамкой или 0, если ее нет. */
    static int draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        List<Research.Entry> queue = Research.queue();
        if (queue.isEmpty() || !Settings.researchBox() || mc.screen instanceof NationScreen) return 0;
        UI.begin(g, -1000, -1000, 0);
        int x = g.guiWidth() - W - 5;
        // Тот же угол занимают значки эффектов, а на узком экране и таймер войны
        boolean war = g.guiWidth() < 560 && Nations.state().inNation() && !Nations.ownWars().isEmpty();
        int y = war || mc.player.getActiveEffects().stream().anyMatch(effect -> effect.showIcon()) ? EFFECTS : 5;
        int h = queue.size() > 1 ? 46 : 26;
        Research.Entry now = queue.get(0);
        UI.box(x, y, W, h, FILL, Ui.CARD_LINE);
        now.icon(g, x + 5, y + 5);
        String percent = Math.round(now.progress() * 100) + "%";
        UI.text(now.name(), x + 26, y + 5, W - 31, Ui.INK);
        UI.right(percent, x + W - 5, y + 15, Ui.MUTED);
        UI.bar(x + 26, y + 16, W - 58, 5, now.progress(), Ui.GOLD);
        for (int i = 1; i < Math.min(queue.size(), 7); i++) queue.get(i).icon(g, x + 5 + (i - 1) * 19, y + 26);
        return y + h;
    }
}
