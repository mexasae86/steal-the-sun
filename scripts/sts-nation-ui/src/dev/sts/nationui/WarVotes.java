package dev.sts.nationui;

import dev.sts.nationui.mixin.WnApiImplAccessor;
import dev.tacyeet.warringnations.nation.NationId;
import dev.tacyeet.warringnations.war.WarVoteStore;
import java.util.UUID;

/** Единственная часть мода, которая работает на сервере. Вызывает kubejs/server_scripts/nation_ui.js. */
public final class WarVotes {
    private WarVotes() {}

    /** Голосование нации за войну или null. */
    public static WarVoteStore.PendingVote current(Object api, UUID nation, long tick) {
        return ((WnApiImplAccessor) api).sts$state().get().warVotes().current(new NationId(nation), tick).orElse(null);
    }
}
