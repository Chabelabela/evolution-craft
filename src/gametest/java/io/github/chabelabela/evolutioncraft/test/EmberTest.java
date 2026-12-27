package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import io.github.chabelabela.evolutioncraft.fire.SmoulderingLogBlock;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.Vec3;

final class EmberTest {
    private static final BlockPos WOOD = new BlockPos(3, 0, 2);
    private static final int SECOND = 20;

    static void dryGrassTakesItFromBurningWood(GameTestHelper helper) {
        ServerPlayer player = playerWithFibre(helper);
        Players.learn(player, "sharp_edge");
        helper.setBlock(WOOD, FireContent.SMOULDERING_LOG.get());
        clickWood(helper, player);
        helper.assertTrue(player.getMainHandItem().is(FireContent.EMBER), "The ember should be in the hand");
        helper.assertValueEqual(player.getInventory().countItem(CraftingContent.PLANT_FIBRE.get()), 4, "fibres left");
        Players.assertState(helper, player, "carried_fire", DiscoveryState.YOURS);
        Players.leaveAndSucceed(helper, player);
    }

    static void itAlsoComesFromAFirePitOrACampfire(GameTestHelper helper) {
        ServerPlayer player = playerWithFibre(helper);
        helper.setBlock(WOOD, Blocks.CAMPFIRE);
        clickWood(helper, player);
        helper.assertTrue(player.getMainHandItem().is(FireContent.EMBER), "There should be an ember from the campfire");
        ServerPlayer other = Pits.joinAtColdPit(helper);
        Pits.light(helper, other);
        Pits.assertPit(helper, Stage.GLOWING, 0);
        other.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.PLANT_FIBRE.toStack());
        Players.click(helper, other, Pits.PIT, new Vec3(0.5, 0.3, 0.5), Direction.UP);
        helper.assertTrue(other.getMainHandItem().is(FireContent.EMBER), "There should be an ember from the glowing fire pit");
        Players.leaveAndSucceed(helper, player, other);
    }

    static void nothingComesFromColdWood(GameTestHelper helper) {
        ServerPlayer player = playerWithFibre(helper);
        helper.setBlock(WOOD, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        clickWood(helper, player);
        helper.setBlock(WOOD, FireContent.FIRE_PIT.get());
        clickWood(helper, player);
        helper.setBlock(WOOD, Blocks.OAK_LOG);
        clickWood(helper, player);
        helper.assertValueEqual(player.getMainHandItem().getCount(), 5, "fibres left");
        Players.leaveAndSucceed(helper, player);
    }

    static void aLogThatLightningHasStruckSmouldersForADay(GameTestHelper helper) {
        helper.setBlock(WOOD, FireContent.SMOULDERING_LOG.get());
        Sky.pass(helper, 0, WOOD);
        Sky.pass(helper, DayTime.DAY - SECOND, WOOD);
        helper.assertBlockProperty(WOOD, SmoulderingLogBlock.LIT, true);
        Sky.pass(helper, 2 * SECOND, WOOD);
        helper.assertBlockProperty(WOOD, SmoulderingLogBlock.LIT, false);
        helper.succeed();
    }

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

    private static ServerPlayer playerWithFibre(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, 0.5)));
        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.PLANT_FIBRE.toStack(5));
        return player;
    }

    private static ServerPlayer playerWithEmber(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, 0.5)));
        player.setItemInHand(InteractionHand.MAIN_HAND, FireContent.EMBER.toStack());
        player.getInventory().tick();
        return player;
    }

    private static void clickWood(GameTestHelper helper, ServerPlayer player) {
        Players.click(helper, player, WOOD, new Vec3(0, 0.5, 0.5), Direction.WEST);
    }
}
