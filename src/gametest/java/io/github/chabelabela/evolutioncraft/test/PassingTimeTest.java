package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.DayTime;
import io.github.chabelabela.evolutioncraft.world.PassingTime;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;

final class PassingTimeTest {
    static void countsTheHoursThatEveryoneSleepsThrough(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long evening = PassingTime.now(level);
        Sky.pass(helper, 9000);
        helper.assertValueEqual(PassingTime.now(level) - evening, 9000L, "ticks that have passed");
        helper.assertValueEqual(PassingTime.now(level) - evening, 9000L, "ticks that have passed, asked again");
        helper.succeed();
    }

    static void neverGoesBack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long before = PassingTime.now(level);
        Sky.pass(helper, -3000);
        helper.assertValueEqual(PassingTime.now(level) - before, 0L, "ticks after the clock was put back");
        Sky.pass(helper, 100);
        helper.assertValueEqual(PassingTime.now(level) - before, 100L, "ticks after it went on from there");
        helper.succeed();
    }

    /** A clock that was put back far enough, or stopped long enough, is behind the game time. */
    static void goesOnWhenAWorldWithASlowClockIsOpenedAgain(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        int back = (int) level.getDefaultClockTime();
        Sky.pass(helper, -back);
        helper.assertTrue(level.getDefaultClockTime() < level.getGameTime(), "The clock should be behind");
        long before = PassingTime.now(level);
        PassingTime opened = Players.savedAndLoaded(helper, PassingTime.TYPE);
        long after = opened.look(level);
        Sky.pass(helper, back);
        helper.assertValueEqual(after - before, 0L, "ticks that passed while the world was closed");
        helper.succeed();
    }

    static void knowsTheTimeOfDay(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Sky.passUntil(helper, DayTime.SUNSET);
        helper.assertValueEqual(DayTime.now(level), DayTime.SUNSET, "time of day");
        helper.assertValueEqual(DayTime.since(level, DayTime.SUNSET), 0, "time since sunset");
        helper.assertFalse(DayTime.isNight(level), "Sunset isn't night yet");
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        helper.assertTrue(DayTime.isNight(level), "It should be night");
        Sky.passUntil(helper, 0);
        helper.assertFalse(DayTime.isNight(level), "It's morning");
        helper.assertValueEqual(DayTime.since(level, DayTime.SUNSET), DayTime.DAY / 2, "time since sunset");
        helper.succeed();
    }
}
