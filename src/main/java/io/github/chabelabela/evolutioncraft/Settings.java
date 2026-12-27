package io.github.chabelabela.evolutioncraft;

import net.neoforged.neoforge.common.ModConfigSpec;

/** What can be set, in config/evolutioncraft-synced.toml. A copy of that file in the folder syncedconfig of a world counts for that world only. */
public final class Settings {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.DoubleValue COLD_STRENGTH = BUILDER
            .comment("How fast the cold takes your warmth. 2 is twice as fast, and with 0 nobody ever gets cold.")
            .defineInRange("cold.strength", 1.0, 0, 10);
    static final ModConfigSpec SPEC = BUILDER.build();

    private Settings() {
    }
}
