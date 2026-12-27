package io.github.chabelabela.evolutioncraft.fire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FireTest {
    private static final int MINUTE = Fire.MINUTE;
    private static final Fire ONE_LOG = Fire.NONE.with(5 * MINUTE).lit();

    @Test
    void woodAloneDoesNotBurn() {
        Fire cold = Fire.NONE.with(MINUTE);
        assertTrue(cold.isOut());
        assertFalse(cold.isBurning());
        assertEquals(cold, cold.after(60 * MINUTE, false));
    }

    @Test
    void aLogBurnsThenGlowsForTwoMinutesAndThenIsCold() {
        assertTrue(ONE_LOG.after(5 * MINUTE - 1, false).isBurning());
        Fire glowing = ONE_LOG.after(5 * MINUTE, false);
        assertFalse(glowing.isBurning());
        assertFalse(glowing.isOut());
        assertFalse(ONE_LOG.after(7 * MINUTE - 1, false).isOut());
        assertTrue(ONE_LOG.after(7 * MINUTE, false).isOut());
    }

    @Test
    void manySmallStepsComeToTheSameAsOneBigOne() {
        for (int ticks : new int[] {3 * MINUTE, 6 * MINUTE, 8 * MINUTE}) {
            Fire fire = ONE_LOG;
            for (int i = 0; i < ticks; i++) {
                fire = fire.after(1, false);
            }
            assertEquals(ONE_LOG.after(ticks, false), fire);
        }
    }

    @Test
    void newWoodBringsAGlowingFireBackButNotAColdOne() {
        Fire back = ONE_LOG.after(6 * MINUTE, false).with(MINUTE);
        assertTrue(back.isBurning());
        assertFalse(back.after(3 * MINUTE - 1, false).isOut()); // afterwards it glows as long as ever
        assertTrue(back.after(3 * MINUTE, false).isOut());
        assertTrue(ONE_LOG.after(7 * MINUTE, false).with(MINUTE).isOut());
    }

    @Test
    void aFireWithoutWoodOnlyGlows() {
        Fire glowing = Fire.NONE.lit();
        assertFalse(glowing.isBurning());
        assertFalse(glowing.after(2 * MINUTE - 1, false).isOut());
        assertTrue(glowing.after(2 * MINUTE, false).isOut());
        assertTrue(glowing.with(MINUTE).isBurning());
    }

    @Test
    void itHoldsWoodForTwentyMinutes() {
        Fire fire = Fire.NONE;
        for (int i = 0; i < 4; i++) {
            assertTrue(fire.hasRoomFor(5 * MINUTE));
            fire = fire.with(5 * MINUTE);
        }
        assertFalse(fire.hasRoomFor(1));
        assertTrue(fire.lit().after(MINUTE, false).hasRoomFor(MINUTE));
    }

    @Test
    void twoLogsLastUntilMorning() {
        assertTrue(ONE_LOG.with(5 * MINUTE).after(9 * MINUTE, false).isBurning());
    }

    @Test
    void thirtySecondsOfRainPutItOutAndLeaveTheWood() {
        Fire wet = ONE_LOG.after(599, true);
        assertTrue(wet.isBurning());
        Fire out = wet.after(1, true);
        assertTrue(out.isOut());
        assertEquals(5 * MINUTE - 600, out.wood());
        assertEquals(out, ONE_LOG.after(10 * MINUTE, true)); // also when somebody sleeps through it
        assertTrue(Fire.NONE.lit().after(600, true).isOut());
    }

    @Test
    void itDriesAsSoonAsTheRainStops() {
        Fire dry = ONE_LOG.after(599, true).after(1, false);
        assertTrue(dry.after(599, true).isBurning());
    }

    @Test
    void foodCooksOnlyWhileItBurns() {
        assertEquals(100, ONE_LOG.burns(100, false));
        assertEquals(5 * MINUTE, ONE_LOG.burns(10 * MINUTE, false));
        assertEquals(600, ONE_LOG.burns(10 * MINUTE, true));
        assertEquals(0, Fire.NONE.lit().burns(100, false));
        assertEquals(0, Fire.NONE.with(MINUTE).burns(100, false));
    }
}
