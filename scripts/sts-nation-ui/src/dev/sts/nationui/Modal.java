package dev.sts.nationui;

import dev.sts.nationui.Ui.Style;
import net.minecraft.client.gui.components.EditBox;

/** Окно поверх экрана. */
abstract class Modal {
    final int w, h;
    int line = Ui.FRAME;

    Modal(int w, int h) {
        this.w = w;
        this.h = h;
    }

    abstract void draw(NationScreen screen, Ui ui, int x, int y);

    static Modal confirm(String title, String text, String label, Runnable action) {
        Modal modal = new Modal(300, 116) {
            @Override
            void draw(NationScreen screen, Ui ui, int x, int y) {
                ui.text(title, x + 14, y + 14, w - 28, Ui.INK);
                ui.wrap(text, x + 14, y + 30, w - 28, 5, Ui.MUTED);
                ui.button("Cancel", x + 14, y + h - 32, 90, Style.NORMAL, screen::closeModal);
                ui.button(label, x + 112, y + h - 32, w - 126, Style.DANGER, () -> {
                    screen.closeModal();
                    action.run();
                });
            }
        };
        modal.line = 0xFFA33A26;
        return modal;
    }

    /** Одна строка текста: имя роли, новое название столицы. */
    static Modal ask(String title, String placeholder, String initial, int maxLength, String label, java.util.function.Consumer<String> action) {
        return new Modal(280, 92) {
            private boolean opened;

            @Override
            void draw(NationScreen screen, Ui ui, int x, int y) {
                ui.text(title, x + 14, y + 12, w - 28, Ui.INK);
                Runnable[] submit = new Runnable[1];
                EditBox field = ui.field("ask", initial, placeholder, x + 14, y + 28, w - 28, maxLength, () -> submit[0].run());
                if (!opened) ui.focusField("ask");
                opened = true;
                String value = field.getValue().trim();
                submit[0] = () -> {
                    String typed = field.getValue().trim();
                    if (typed.isEmpty()) return;
                    screen.closeModal();
                    action.accept(typed);
                };
                ui.button("Cancel", x + 14, y + h - 32, 80, Style.NORMAL, screen::closeModal);
                ui.button(label, x + 102, y + h - 32, w - 116, Style.PRIMARY, value.isEmpty() ? "Type something first." : null, submit[0]);
            }
        };
    }

    /** Сумма для казны. Монеты Numismatics: cog 64, crown 512, sun 4096 spurs. */
    static Modal amount(boolean deposit) {
        return new Modal(300, 146) {
            private boolean opened;

            @Override
            void draw(NationScreen screen, Ui ui, int x, int y) {
                ui.text(deposit ? "Put money in the treasury" : "Take money from the treasury", x + 14, y + 12, Ui.INK);
                ui.text(deposit ? "It comes from your bank account." : "The treasury has " + Ui.money(ServerData.treasury()) + ".", x + 14, y + 25, w - 28, Ui.MUTED);
                EditBox field = ui.field("amount", "", "Amount in spurs", x + 14, y + 40, w - 28, 9, null);
                field.setFilter(text -> text.chars().allMatch(Character::isDigit));
                if (!opened) ui.focusField("amount");
                opened = true;
                int value = field.getValue().isEmpty() ? 0 : Integer.parseInt(field.getValue());
                String[] names = {"+1 cog", "+1 crown", "+1 sun"};
                int[] coins = {64, 512, Nations.SUN};
                for (int i = 0; i < 3; i++) {
                    int coin = coins[i];
                    ui.button(names[i], x + 14 + i * 70, y + 64, 66, 18, Style.NORMAL, null, () -> field.setValue(String.valueOf(value + coin)));
                }
                ui.button("Clear", x + 224, y + 64, 62, 18, Style.NORMAL, null, () -> field.setValue(""));
                ui.text(value == 0 ? "1 sun = 4,096 spurs, 1 crown = 512, 1 cog = 64" : "= " + Ui.money(value), x + 14, y + 92, w - 28, value == 0 ? Ui.MUTED : Ui.GOLD);
                String blocked = value == 0 ? "Type an amount first." : !deposit && value > ServerData.treasury() ? "The treasury has less than that." : null;
                ui.button("Cancel", x + 14, y + h - 32, 80, Style.NORMAL, screen::closeModal);
                ui.button(deposit ? "Deposit" : "Withdraw", x + 102, y + h - 32, w - 116, Style.PRIMARY, blocked, () -> {
                    screen.closeModal();
                    Nations.send("nation treasury " + (deposit ? "deposit " : "withdraw ") + value);
                });
            }
        };
    }
}
