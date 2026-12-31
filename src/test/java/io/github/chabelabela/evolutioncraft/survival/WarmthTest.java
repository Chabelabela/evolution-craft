package io.github.chabelabela.evolutioncraft.survival;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.chabelabela.evolutioncraft.survival.Warmth.Around;
import io.github.chabelabela.evolutioncraft.survival.Warmth.Fireside;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WarmthTest {
    private static final int NIGHT = 500;
    private static final int HEALTH = 20;

    /** The table in section 5 of the spec. "Freezing" is somebody who's unhurt but nearly out of warmth. */
    @ParameterizedTest(name = "{0}")
    @CsvSource(quoteCharacter = '"', textBlock = """
            Plains,       0.8,  dies, freezing, warm,    warm,    warm
            Forest,       0.7,  dies, 3 health, warm,    warm,    warm
            Meadow,       0.5,  dies, dies,     warm,    warm,    warm
            Taiga,        0.25, dies, dies,     warm,    30 left, warm
            Snowy plains, 0.0,  dies, dies,     30 left, dies,    warm
            Snowy taiga,  -0.5, dies, dies,     dies,    dies,    warm
            """)
    void aNight(String name, float land, String nothing, String roof, String fire, String clothes, String clothesAndFire) {
        assertEquals(nothing, night(land, false, 0, Fireside.NONE), "nothing");
        assertEquals(roof, night(land, true, 0, Fireside.NONE), "roof");
        assertEquals(fire, night(land, false, 0, Fireside.BURNING), "fire");
        assertEquals(clothes, night(land, false, 4, Fireside.NONE), "full hide clothes");
        assertEquals(clothesAndFire, night(land, false, 4, Fireside.BURNING), "clothes and fire");
    }

    private static String night(float land, boolean roof, int clothes, Fireside fire) {
        Around around = new Around(land, true, false, false, roof, false, clothes, fire);
        Warmth warmth = Warmth.FULL;
        int health = HEALTH;
        for (int second = 0; second < NIGHT; second++) {
            warmth = warmth.afterASecond(around, 1);
            health -= warmth.hurts() ? 1 : 0;
        }
        if (health <= 0) {
            return "dies";
        }
        if (health < HEALTH) {
            return health + " health";
        }
        return warmth.left() == Warmth.MOST ? "warm" : warmth.left() < 1 ? "freezing" : Math.round(warmth.left()) + " left";
    }

    @Test
    void inTheSunOfThePlainsNobodyGetsCold() {
        assertEquals(Warmth.FULL, Warmth.FULL.afterASecond(day(false, false), 1));
    }

    @Test
    void waterStaysInTheClothesForHalfAMinute() {
        Warmth warmth = Warmth.FULL.afterASecond(day(false, true), 1);
        assertEquals(4, warmth.cold());
        for (int second = 1; second < 30; second++) {
            warmth = warmth.afterASecond(day(false, false), 1);
            assertEquals(4, warmth.cold(), "after " + second + " seconds");
        }
        assertFalse(warmth.afterASecond(day(false, false), 1).isFalling());
    }

    @Test
    void rainAndAGlowingFire() {
        assertEquals(2, Warmth.FULL.afterASecond(day(true, false), 1).cold());
        Around fire = new Around(0.8F, true, true, false, false, false, 0, Fireside.GLOWING);
        assertEquals(2, Warmth.FULL.afterASecond(fire, 1).cold());
    }

    @Test
    void aRugIsWorthAsMuchAsARoof() {
        Around rug = new Around(0.8F, true, false, false, false, true, 0, Fireside.NONE);
        assertEquals(2, Warmth.FULL.afterASecond(rug, 1).cold());
    }

    @Test
    void warmthComesBackOnePointASecond() {
        assertEquals(51, new Warmth(50, 3, 0, 0).afterASecond(day(false, false), 1).left());
        assertEquals(100, new Warmth(99.5F, 3, 0, 0).afterASecond(day(false, false), 1).left());
    }

    @Test
    void itHurtsEveryEightSecondsWhenNothingIsLeft() {
        Warmth warmth = new Warmth(0.1F, 0, 0, 0);
        for (int second = 0; second <= 24; second++) {
            warmth = warmth.afterASecond(new Around(0.8F, true, false, false, false, false, 0, Fireside.NONE), 1);
            assertEquals(second == 8 || second == 16 || second == 24, warmth.hurts(), "after " + second + " seconds");
        }
        assertFalse(warmth.afterASecond(day(false, false), 1).hurts());
    }

    @Test
    void theLessIsLeftTheHarderItGets() {
        assertEquals(0, warmth(30).speed());
        assertEquals(0, warmth(30).frost());
        assertFalse(warmth(30).isFreezing());
        assertEquals(-0.1, warmth(29).speed());
        assertTrue(warmth(29).isFreezing());
        assertTrue(warmth(10).canRun());
        assertEquals(-0.2, warmth(9).speed());
        assertFalse(warmth(9).canRun());
        assertEquals(1, warmth(0).frost());
    }

    @Test
    void theColdCanBeStrongerOrOff() {
        Around night = new Around(0.8F, true, false, false, false, false, 0, Fireside.NONE);
        assertEquals(99.4F, Warmth.FULL.afterASecond(night, 2).left(), 0.001F);
        assertEquals(Warmth.FULL, Warmth.FULL.afterASecond(night, 0));
        assertEquals(51, new Warmth(50, 0, 0, 0).afterASecond(new Around(0.8F, true, false, false, false, false, 4, Fireside.NONE), 2).left());
    }

    private static Warmth warmth(float left) {
        return new Warmth(left, 0, 0, 0);
    }

    private static Around day(boolean rain, boolean inWater) {
        return new Around(0.8F, false, rain, inWater, false, false, 0, Fireside.NONE);
    }
}
