package dev.sts.nationui;

import dev.sts.nationui.Ui.Style;
import dev.tacyeet.warringnations.nation.NationPermission;
import dev.tacyeet.warringnations.network.WnClientState.NationEntry;

/** Голосование нации за войну: на вкладках Nation и War. */
final class VoteCard {
    private VoteCard() {}

    static String title(ServerData.Vote vote, NationEntry target) {
        return vote.passed() ? "Your nation voted for war on " + target.name() : "Vote: war on " + target.name() + "?";
    }

    /** Возвращает y под карточкой или тот же y, если голосования нет. */
    static int draw(NationScreen screen, Ui ui, int x, int y, int w) {
        ServerData.Vote vote = ServerData.vote(Nations.me());
        NationEntry target = vote == null ? null : Nations.state().nationById(vote.target()).orElse(null);
        if (target == null) return y;
        ui.box(x, y, w, 36, 0xFF3A2414, Ui.ORANGE);
        ui.pennant(target, x + 8, y + 8);
        boolean declare = vote.passed() && Nations.can(NationPermission.DECLARE_WAR);
        int buttons = vote.passed() ? declare ? 88 : 0 : 114;
        int text = w - 38 - buttons;
        ui.text(title(vote, target), x + 30, y + 8, text, Ui.INK);
        String left = Ui.clock(vote.left()) + " left";
        String status = vote.yes() + " yes, " + vote.no() + " no. "
            + (declare ? "Declare it now, " : vote.passed() ? "A leader can declare it, " : Ui.plural(vote.needed(), "more vote") + " needed, ") + left;
        ui.text(status, x + 30, y + 20, text, Ui.MUTED);
        if (declare) {
            ui.button("Declare", x + w - 88, y + 8, 80, Style.DANGER, Nations.warBlocked(target), () -> screen.show(WarPage.declare(target, null)));
        } else if (!vote.passed()) {
            choice(ui, true, Boolean.TRUE.equals(vote.mine()), x + w - 114, y + 8);
            choice(ui, false, Boolean.FALSE.equals(vote.mine()), x + w - 58, y + 8);
        }
        return y + 42;
    }

    private static void choice(Ui ui, boolean yes, boolean chosen, int x, int y) {
        ui.button(yes ? "Yes" : "No", x, y, 50, chosen ? Style.PRIMARY : Style.NORMAL, null, () -> {
            if (!chosen) Nations.vote(yes);
        });
        if (chosen) ui.hint(x, y, 50, Ui.BUTTON, yes ? "You voted yes." : "You voted no.");
    }
}
