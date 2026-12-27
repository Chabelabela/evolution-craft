package io.github.chabelabela.evolutioncraft.fire;

/**
 * A fire and the wood in it. All times are in ticks.
 *
 * @param wood how long its wood will burn
 * @param glow how long it will go on glowing after that. A fire without any glow left is out
 * @param rain how long it has been raining on it
 */
public record Fire(int wood, int glow, int rain) {
    public static final int MINUTE = 60 * 20;
    static final int MOST_WOOD = 20 * MINUTE;
    static final int GLOWS = 2 * MINUTE;
    static final int STANDS_RAIN = 30 * 20;
    static final Fire NONE = new Fire(0, 0, 0);

    public boolean isOut() {
        return this.glow == 0;
    }

    public boolean isBurning() {
        return !this.isOut() && this.wood > 0;
    }

    boolean hasRoomFor(int moreWood) {
        return this.wood + moreWood <= MOST_WOOD;
    }

    /** New wood brings a glowing fire back, but not one that's out. */
    Fire with(int moreWood) {
        return new Fire(this.wood + moreWood, this.isOut() ? 0 : GLOWS, this.rain);
    }

    Fire lit() {
        return new Fire(this.wood, GLOWS, 0);
    }

    /** For how much of this time it burns. */
    int burns(long ticks, boolean raining) {
        return this.isBurning() ? (int) Math.min(this.wood, raining ? Math.min(ticks, STANDS_RAIN - this.rain) : ticks) : 0;
    }

    /** What it's like after this time. */
    Fire after(long ticks, boolean raining) {
        if (this.isOut()) {
            return this;
        }
        int burnt = this.burns(ticks, raining);
        if (raining && this.rain + ticks >= STANDS_RAIN) {
            return new Fire(this.wood - burnt, 0, 0);
        }
        int glowLeft = (int) Math.max(0, this.glow - (ticks - burnt));
        return new Fire(this.wood - burnt, glowLeft, raining && glowLeft > 0 ? this.rain + (int) ticks : 0);
    }
}
