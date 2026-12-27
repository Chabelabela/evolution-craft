package io.github.chabelabela.evolutioncraft.world;

import net.minecraft.world.level.Level;

/** The time of day, in ticks after Minecraft's morning. */
public final class DayTime {
    public static final int DAY = 24000;
    /** The sun touches the ground. */
    public static final int SUNSET = 12000;
    /** From here on it's dark enough for a bed, and from there on it's light again. */
    public static final int NIGHTFALL = 12542;
    public static final int DAYBREAK = 23460;
    /** The last colour has left the sky. */
    public static final int DARK = 13800;

    private DayTime() {
    }

    public static int now(Level level) {
        return since(level, 0);
    }

    /** How long ago it was this time of day. */
    public static int since(Level level, int time) {
        return (int) Math.floorMod(level.getDefaultClockTime() - time, (long) DAY);
    }

    public static boolean isNight(Level level) {
        return now(level) >= NIGHTFALL && now(level) < DAYBREAK;
    }
}
