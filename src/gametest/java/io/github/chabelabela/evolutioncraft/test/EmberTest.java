package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.Vec3;

final class EmberTest {
    private static final int SECOND = 20;

    static void itLivesThreeMinutes(GameTestHelper helper) {
        ServerPlayer player = playerWithEmber(helper);
        Sky.pass(helper, 90 * SECOND);
        player.getInventory().tick();
        helper.assertValueEqual(player.getMainHandItem().getBarWidth(), 7, "width of the bar after half its life, out of 13");
        Sky.pass(helper, 89 * SECOND);
        player.getInventory().tick();
        helper.assertFalse(player.getMainHandItem().isEmpty(), "It should live a little longer");
        Sky.pass(helper, 2 * SECOND);
        player.getInventory().tick();
        helper.assertTrue(player.getMainHandItem().isEmpty(), "It should be out");
        Players.leaveAndSucceed(helper, player);
    }

    static void rainKillsIt(GameTestHelper helper) {
        ServerPlayer player = playerWithEmber(helper);
        Sky.setBiome(helper, Biomes.PLAINS);
        Sky.rain(helper, true);
        player.getInventory().tick();
        Sky.rain(helper, false);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "It should be out");
        Players.leaveAndSucceed(helper, player);
    }

    static void lyingOnTheGroundItGoesOutToo(GameTestHelper helper) {
        ItemEntity ember = helper.spawnItem(FireContent.EMBER.get(), new Vec3(2.5, 0, 2.5));
        ember.tick();
        Sky.pass(helper, 179 * SECOND);
        ember.tick();
        helper.assertTrue(ember.isAlive(), "It should live a little longer");
        Sky.pass(helper, 2 * SECOND);
        ember.tick();
        helper.assertFalse(ember.isAlive(), "It should be out");
        helper.succeed();
    }

    private static ServerPlayer playerWithEmber(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, 0.5)));
        player.setItemInHand(InteractionHand.MAIN_HAND, FireContent.EMBER.toStack());
        player.getInventory().tick();
        return player;
    }
}
