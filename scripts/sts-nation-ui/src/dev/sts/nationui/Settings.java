package dev.sts.nationui;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Личные настройки игрока: config/sts_nation_ui-client.toml. */
final class Settings {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.BooleanValue RESEARCH_BOX =
        BUILDER.comment("Show the current research and the queue at the top right while playing").define("researchBox", true);
    static final ModConfigSpec SPEC = BUILDER.build();

    private Settings() {}

    static boolean researchBox() {
        return RESEARCH_BOX.get();
    }

    static void researchBox(boolean show) {
        RESEARCH_BOX.set(show);
        RESEARCH_BOX.save();
    }
}
