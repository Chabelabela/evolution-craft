package io.github.chabelabela.evolutioncraft.test;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.gamerules.GameRules;

/** The bar that points to other players. */
final class LocatorBarTest {
    static void newWorldsHaveItSwitchedOff(GameTestHelper helper) {
        helper.assertValueEqual(helper.getLevel().getGameRules().get(GameRules.LOCATOR_BAR), false, "locator bar in a new world");
        helper.succeed();
    }
}
