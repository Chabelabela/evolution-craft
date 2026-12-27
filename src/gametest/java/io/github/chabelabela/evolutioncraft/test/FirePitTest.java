package io.github.chabelabela.evolutioncraft.test;

import static io.github.chabelabela.evolutioncraft.test.Pits.PIT;

import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.fire.Fire;
import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePit;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

final class FirePitTest {
    private static final int SECOND = 20;

    static void aLogBurnsFiveMinutesAndGlowsTwo(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.assertPit(helper, Stage.COLD, 1);
        Pits.light(helper, player);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Sky.pass(helper, 5 * Fire.MINUTE - SECOND, PIT);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Sky.pass(helper, 2 * SECOND, PIT);
        Pits.assertPit(helper, Stage.GLOWING, 0);
        Sky.pass(helper, 2 * Fire.MINUTE - 2 * SECOND, PIT);
        Pits.assertPit(helper, Stage.GLOWING, 0);
        Sky.pass(helper, 2 * SECOND, PIT);
        Pits.assertPit(helper, Stage.COLD, 0);
        Players.leaveAndSucceed(helper, player);
    }

    static void aStickBurnsOneMinute(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.STICK);
        Pits.light(helper, player);
        Sky.pass(helper, Fire.MINUTE - SECOND, PIT);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Sky.pass(helper, 2 * SECOND, PIT);
        Pits.assertPit(helper, Stage.GLOWING, 0);
        Players.leaveAndSucceed(helper, player);
    }

    static void itHoldsTwentyMinutes(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        for (int log = 1; log <= 4; log++) {
            Pits.putIn(helper, player, Items.OAK_LOG);
            Pits.assertPit(helper, Stage.COLD, log);
        }
        Pits.click(helper, player, new ItemStack(Items.STICK));
        helper.assertValueEqual(player.getMainHandItem().getCount(), 1, "sticks left in the hand, because there's no more room");
        helper.assertBlockPresent(Blocks.AIR, PIT.above());
        Players.leaveAndSucceed(helper, player);
    }

    static void newWoodBringsAGlowingFireBack(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.light(helper, player);
        Pits.assertPit(helper, Stage.GLOWING, 0);
        Sky.pass(helper, Fire.MINUTE, PIT);
        Pits.putIn(helper, player, Items.STICK);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Sky.pass(helper, 4 * Fire.MINUTE, PIT);
        Pits.putIn(helper, player, Items.STICK);
        Pits.assertPit(helper, Stage.COLD, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void twoLogsLastUntilMorning(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
        Sky.passUntil(helper, 0);
        Sky.pass(helper, 2, PIT);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void rainPutsItOutInThirtySeconds(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Sky.setBiome(helper, Biomes.PLAINS);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
        Sky.rain(helper, true);
        Sky.pass(helper, 29 * SECOND, PIT);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Sky.pass(helper, 2 * SECOND, PIT);
        Pits.assertPit(helper, Stage.COLD, 1);
        helper.assertValueEqual(Pits.click(helper, player, FireContent.EMBER.toStack()), 1, "embers left, because it doesn't burn in the rain");
        Pits.assertPit(helper, Stage.COLD, 1);
        Sky.rain(helper, false);
        Pits.light(helper, player);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void aRoofKeepsTheRainOut(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Sky.setBiome(helper, Biomes.PLAINS);
        helper.setBlock(PIT.above(3), CraftingContent.THATCH.get());
        Pits.putIn(helper, player, Items.OAK_LOG);
        Sky.rain(helper, true);
        Pits.light(helper, player);
        Sky.pass(helper, Fire.MINUTE, PIT);
        Sky.rain(helper, false);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void cooksFourThingsAtOnce(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
        for (Item raw : new Item[] {Items.BEEF, Items.CHICKEN, Items.COD, Items.PORKCHOP}) {
            Pits.putIn(helper, player, raw);
        }
        helper.assertValueEqual(Pits.click(helper, player, new ItemStack(Items.BEEF)), 1, "pieces left, because there's no more room");
        Sky.pass(helper, 29 * SECOND, PIT);
        helper.assertItemEntityNotPresent(Items.COOKED_BEEF);
        Sky.pass(helper, 2 * SECOND, PIT);
        for (Item cooked : new Item[] {Items.COOKED_BEEF, Items.COOKED_CHICKEN, Items.COOKED_COD, Items.COOKED_PORKCHOP}) {
            helper.assertItemEntityCountIs(cooked, PIT, 1, 1);
        }
        Pits.putIn(helper, player, Items.BEEF); // there's room again, and this one takes as long as the first
        Sky.pass(helper, 29 * SECOND, PIT);
        helper.assertItemEntityCountIs(Items.COOKED_BEEF, PIT, 1, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void cooksOnlyWhileItBurns(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.STICK);
        Pits.light(helper, player);
        Sky.pass(helper, 50 * SECOND, PIT);
        Pits.putIn(helper, player, Items.BEEF);
        Sky.pass(helper, Fire.MINUTE, PIT);
        Pits.assertPit(helper, Stage.GLOWING, 0);
        helper.assertItemEntityNotPresent(Items.COOKED_BEEF); // it was only over the flames for ten seconds
        Pits.putIn(helper, player, Items.STICK);
        Sky.pass(helper, 19 * SECOND, PIT);
        helper.assertItemEntityNotPresent(Items.COOKED_BEEF);
        Sky.pass(helper, 2 * SECOND, PIT);
        helper.assertItemEntityPresent(Items.COOKED_BEEF);
        Players.leaveAndSucceed(helper, player);
    }

    static void givesBackWhatLiesInIt(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.BEEF);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.gameMode.destroyBlock(helper.absolutePos(PIT));
        helper.assertItemEntityPresent(FireContent.FIRE_PIT_ITEM.get());
        helper.assertItemEntityPresent(Items.BEEF);
        Players.leaveAndSucceed(helper, player);
    }

    static void needsSolidGround(GameTestHelper helper) {
        helper.setBlock(PIT, Blocks.STONE);
        helper.setBlock(PIT.above(), FireContent.FIRE_PIT.get());
        helper.setBlock(PIT, Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, PIT.above());
        helper.succeed();
    }

    static void givesLight(GameTestHelper helper) {
        assertLight(helper, Stage.COLD, 0);
        assertLight(helper, Stage.GLOWING, 5);
        assertLight(helper, Stage.BURNING, 14);
        helper.succeed();
    }

    private static void assertLight(GameTestHelper helper, Stage fire, int light) {
        BlockState state = FireContent.FIRE_PIT.get().defaultBlockState().setValue(FirePitBlock.FIRE, fire);
        helper.assertValueEqual(state.getLightEmission(helper.getLevel(), helper.absolutePos(PIT)), light, "light of a fire pit that's " + fire);
    }

    static void isSavedAndLoaded(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
        Pits.putIn(helper, player, Items.BEEF);
        Sky.pass(helper, 20 * SECOND, PIT);
        FirePit before = helper.getBlockEntity(PIT, FirePit.class);
        CompoundTag saved = before.saveWithFullMetadata(helper.getLevel().registryAccess());
        BlockState state = helper.getBlockState(PIT);
        helper.getLevel().setBlockEntity(BlockEntity.loadStatic(helper.absolutePos(PIT), state, saved, helper.getLevel().registryAccess()));
        FirePit after = helper.getBlockEntity(PIT, FirePit.class);
        helper.assertTrue(after != before, "Nothing was loaded");
        helper.assertValueEqual(after.fire(), before.fire(), "fire");
        Sky.pass(helper, 11 * SECOND, PIT);
        helper.assertItemEntityPresent(Items.COOKED_BEEF);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Players.leaveAndSucceed(helper, player);
    }
}
