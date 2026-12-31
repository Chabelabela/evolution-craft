package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.Settings;
import io.github.chabelabela.evolutioncraft.animals.AnimalsContent;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.survival.Cold;
import io.github.chabelabela.evolutioncraft.survival.SurvivalContent;
import io.github.chabelabela.evolutioncraft.survival.Warmth;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class ColdTest {
    private static final BlockPos ABOVE_THE_HEAD = new BlockPos(2, 3, 2);

    static void everythingAroundYouCounts(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        assertCold(helper, player, 0, "a day on the plains");
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        assertCold(helper, player, 3, "night");
        Sky.setBiome(helper, Biomes.SNOWY_PLAINS);
        assertCold(helper, player, 9.4F, "snowy land");
        Sky.rain(helper, true);
        assertCold(helper, player, 11.4F, "falling snow");
        Sky.setBiome(helper, Biomes.PLAINS);
        assertCold(helper, player, 5, "rain");
        helper.setBlock(ABOVE_THE_HEAD, Blocks.OAK_LEAVES);
        assertCold(helper, player, 3, "leaves keep the rain off, but not the cold");
        helper.setBlock(ABOVE_THE_HEAD, CraftingContent.THATCH.get());
        assertCold(helper, player, 2, "a roof");
        Sky.rain(helper, false);
        Players.leaveAndSucceed(helper, player);
    }

    static void waterMakesYouCold(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        player.tickCount = 1; // so that only this test lets seconds pass
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.WATER);
        player.doTick();
        assertCold(helper, player, 4, "in the water");
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.WATER);
        assertCold(helper, player, 4, "under water, which isn't a roof");
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.AIR);
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.AIR);
        player.doTick();
        assertCold(helper, player, 4, "still wet");
        pass(player, 30);
        assertCold(helper, player, 0, "dry again");
        Players.leaveAndSucceed(helper, player);
    }

    static void aFireWarmsFromFiveBlocksAway(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        helper.setBlock(new BlockPos(2, 0, 2), FireContent.FIRE_PIT.get().defaultBlockState().setValue(FirePitBlock.FIRE, Stage.BURNING));
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, -2.5)));
        assertCold(helper, player, -8, "burning, 5 blocks away");
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, -3.5)));
        assertCold(helper, player, 0, "burning, 6 blocks away");
        helper.setBlock(new BlockPos(2, 0, 2), FireContent.FIRE_PIT.get().defaultBlockState().setValue(FirePitBlock.FIRE, Stage.GLOWING));
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, 0.5)));
        assertCold(helper, player, -3, "glowing");
        Players.leaveAndSucceed(helper, player);
    }

    static void everyPieceOfHideClothingHelps(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        player.setItemSlot(EquipmentSlot.HEAD, SurvivalContent.HIDE_HOOD.toStack());
        assertCold(helper, player, -1.5F, "hood");
        player.setItemSlot(EquipmentSlot.CHEST, SurvivalContent.HIDE_CLOAK.toStack());
        assertCold(helper, player, -3, "and cloak");
        player.setItemSlot(EquipmentSlot.LEGS, SurvivalContent.HIDE_LEGGINGS.toStack());
        assertCold(helper, player, -4.5F, "and leggings");
        player.setItemSlot(EquipmentSlot.FEET, SurvivalContent.FOOT_WRAPS.toStack());
        assertCold(helper, player, -6, "and foot wraps");
        player.setItemSlot(EquipmentSlot.MAINHAND, SurvivalContent.HIDE_HOOD.toStack());
        assertCold(helper, player, -6, "but only what you wear");
        Players.leaveAndSucceed(helper, player);
    }

    static void aRugOnTheGroundHelps(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        assertCold(helper, player, 0, "on the ground");
        helper.setBlock(new BlockPos(2, 0, 2), AnimalsContent.HIDE_RUG.get());
        assertCold(helper, player, -1, "on a rug");
        Players.leaveAndSucceed(helper, player);
    }

    /** At night in the snow you lose 0.94 warmth a second. */
    static void theLessWarmthTheWorseItGets(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        Players.learn(player, "sharp_edge", "carried_fire", "cord", "hides");
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        Sky.setBiome(helper, Biomes.SNOWY_PLAINS);
        double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        pass(player, 74);
        assertSpeed(helper, player, speed);
        Players.assertState(helper, player, "second_skin", DiscoveryState.HINTED);
        pass(player, 1);
        assertSpeed(helper, player, 0.9 * speed);
        Players.assertState(helper, player, "second_skin", DiscoveryState.YOURS);
        pass(player, 20);
        helper.assertTrue(canSprint(player), "With " + Cold.warmth(player).left() + " warmth you can still run");
        pass(player, 1);
        assertSpeed(helper, player, 0.8 * speed);
        helper.assertFalse(canSprint(player), "With " + Cold.warmth(player).left() + " warmth you can't run");
        pass(player, 18);
        helper.assertValueEqual(player.getHealth(), 20F, "health with " + Cold.warmth(player).left() + " warmth");
        pass(player, 1);
        helper.assertValueEqual(player.getHealth(), 19F, "health 8 seconds later");
        pass(player, 7);
        helper.assertValueEqual(player.getHealth(), 19F, "health after 7 more seconds");
        player.damageCooldownTime = 0;
        pass(player, 1);
        helper.assertValueEqual(player.getHealth(), 18F, "health after 8 more seconds");
        Players.leaveAndSucceed(helper, player);
    }

    static void whoeverDiesStartsAgainWithAllTheirWarmth(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        pass(player, 10);
        helper.assertTrue(Cold.warmth(player).left() < Warmth.MOST, "Nights are cold");
        ServerPlayer after = helper.getLevel().getServer().getPlayerList().respawn(player, false, Entity.RemovalReason.KILLED);
        helper.assertValueEqual(Cold.warmth(after), Warmth.FULL, "warmth");
        Players.leaveAndSucceed(helper, after);
    }

    static void inCreativeModeNobodyIsCold(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        pass(player, 10);
        player.setGameMode(GameType.CREATIVE);
        pass(player, 1);
        helper.assertValueEqual(Cold.warmth(player), Warmth.FULL, "warmth");
        Players.leaveAndSucceed(helper, player);
    }

    static void theColdCanBeSwitchedOff(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        Settings.COLD_STRENGTH.set(0.0);
        try {
            pass(player, 10);
            helper.assertValueEqual(Cold.warmth(player), Warmth.FULL, "warmth");
        } finally {
            Settings.COLD_STRENGTH.set(1.0);
        }
        Players.leaveAndSucceed(helper, player);
    }

    static void whoeverGetsColderCannotFallAsleep(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        Sky.passUntil(helper, DayTime.NIGHTFALL + 600);
        helper.getLevel().updateSkyBrightness();
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, 0.5)), 0, 0);
        player.setItemInHand(player.getUsedItemHand(), new ItemStack(Items.STRAW_BED));
        Players.click(helper, player, new BlockPos(2, -1, 1), new Vec3(0.5, 1, 0.5), Direction.UP);
        BlockPos bed = new BlockPos(2, 0, 1);
        helper.assertBlockPresent(Blocks.STRAW_BED, bed);
        pass(player, 1);
        Players.click(helper, player, bed, new Vec3(0.5, 0.5, 0.5), Direction.UP);
        helper.assertFalse(player.isSleeping(), "It's too cold to sleep");
        helper.assertTrue(Players.linesAboveTheHotbar(player).contains("message.evolutioncraft.too_cold_to_sleep"), "The player should see why");
        helper.setBlock(new BlockPos(0, 0, 1), FireContent.FIRE_PIT.get().defaultBlockState().setValue(FirePitBlock.FIRE, Stage.BURNING));
        pass(player, 1);
        Players.click(helper, player, bed, new Vec3(0.5, 0.5, 0.5), Direction.UP);
        helper.assertTrue(player.isSleeping(), "At a fire, everybody can sleep");
        Players.leaveAndSucceed(helper, player);
    }

    private static ServerPlayer joinOnThePlains(GameTestHelper helper) {
        Sky.setBiome(helper, Biomes.PLAINS);
        Sky.passUntil(helper, DayTime.DAYBREAK + 1000);
        ServerPlayer player = Players.join(helper);
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, 2.5)));
        return player;
    }

    private static void pass(ServerPlayer player, int seconds) {
        for (int i = 0; i < seconds; i++) {
            Cold.passSecond(player);
        }
    }

    private static void assertCold(GameTestHelper helper, ServerPlayer player, float points, String what) {
        pass(player, 1);
        float cold = Cold.warmth(player).cold();
        helper.assertTrue(Math.abs(cold - points) < 0.01, what + ": expected " + points + " but it was " + cold);
    }

    private static void assertSpeed(GameTestHelper helper, ServerPlayer player, double expected) {
        double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        helper.assertTrue(Math.abs(speed - expected) < 0.0001, "With " + Cold.warmth(player).left() + " warmth the speed should be " + expected + " but is " + speed);
    }

    /** Only the player's own computer asks this, so it isn't public. */
    static boolean canSprint(ServerPlayer player) {
        try {
            var method = Player.class.getDeclaredMethod("hasEnoughFoodToDoExhaustiveManoeuvres");
            method.setAccessible(true);
            return (boolean) method.invoke(player);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
