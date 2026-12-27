package io.github.chabelabela.evolutioncraft;

import net.neoforged.neoforge.common.ModConfigSpec;

/** What can be set for each world, in the file syncedconfig/evolutioncraft-synced.toml in the world's folder. */
public final class Settings {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.DoubleValue COLD_STRENGTH = BUILDER
            .comment("How fast the cold takes your warmth. 2 is twice as fast, and with 0 nobody ever gets cold.")
            .defineInRange("cold.strength", 1.0, 0, 10);
    static final ModConfigSpec SPEC = BUILDER.build();

    private Settings() {
    }
}
