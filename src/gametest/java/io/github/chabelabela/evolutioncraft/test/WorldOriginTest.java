package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.WorldOrigin;
import net.minecraft.gametest.framework.GameTestHelper;

final class WorldOriginTest {
    static void aNewWorldIsSigned(GameTestHelper helper) {
        helper.assertTrue(WorldOrigin.isMadeForUs(helper.getLevel().getServer()), "The test world was made with the mod, but doesn't say so");
        helper.succeed();
    }
}
