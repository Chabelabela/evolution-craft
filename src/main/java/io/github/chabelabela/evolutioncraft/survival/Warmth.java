package io.github.chabelabela.evolutioncraft.survival;

/**
 * How warm somebody is. Every second, everything that makes them cold is added up in points.
 * It's plain Java, so that the table in the spec can be tested without the game.
 *
 * @param left what's left of their warmth, from 0 to 100
 * @param cold the points of the last second. Above 0 they get colder, otherwise warmer
 * @param wetFor how many more seconds their things stay wet
 * @param frozenFor how many seconds nothing has been left
 */
public record Warmth(float left, float cold, int wetFor, int frozenFor) {
    public static final int MOST = 100;
    public static final Warmth FULL = new Warmth(MOST, 0, 0, 0);
    private static final int FREEZING = 30;
    private static final int STIFF = 10;
    private static final int SECONDS_UNTIL_DRY = 30;
    private static final int SECONDS_UNTIL_IT_HURTS = 8;

    enum Fireside {
        NONE(0), GLOWING(-3), BURNING(-8);

        private final int cold;

        Fireside(int cold) {
            this.cold = cold;
        }
    }

    /**
     * What's around somebody.
     *
     * @param land the temperature of the biome
     * @param rain whether rain or snow falls on them
     * @param rug whether there's a hide on the ground under them
     * @param clothes how many pieces of warm clothing they wear
     */
    record Around(float land, boolean night, boolean rain, boolean inWater, boolean roof, boolean rug, int clothes, Fireside fire) {
        private float cold(boolean wet) {
            return Math.clamp((0.8F - this.land) * 8, 0, 8)
                    + (this.night ? 3 : 0)
                    + (this.rain ? 2 : 0)
                    + (wet ? 4 : 0)
                    - (this.roof ? 1 : 0)
                    - (this.rug ? 1 : 0)
                    - 1.5F * this.clothes
                    + this.fire.cold;
        }
    }

    /** With a strength of 2, the cold takes twice as much, and with 0 nobody ever gets cold. */
    Warmth afterASecond(Around around, float strength) {
        int wetFor = around.inWater ? SECONDS_UNTIL_DRY : Math.max(0, this.wetFor - 1);
        float cold = around.cold(wetFor > 0);
        cold *= cold > 0 ? strength : 1;
        float left = cold > 0 ? Math.max(0, this.left - cold / 10) : Math.min(MOST, this.left + 1);
        return new Warmth(left, cold, wetFor, left == 0 && this.left == 0 ? this.frozenFor + 1 : 0);
    }

    public boolean isFalling() {
        return this.cold > 0;
    }

    /** Frost, and stiff legs. */
    public boolean isFreezing() {
        return this.left < FREEZING;
    }

    /** From 0 to 1, how far the frost has grown. */
    public float frost() {
        return Math.max(0, 1 - this.left / FREEZING);
    }

    public boolean canRun() {
        return this.left >= STIFF;
    }

    double speed() {
        return !this.canRun() ? -0.2 : this.isFreezing() ? -0.1 : 0;
    }

    boolean hurts() {
        return this.frozenFor > 0 && this.frozenFor % SECONDS_UNTIL_IT_HURTS == 0;
    }
}
