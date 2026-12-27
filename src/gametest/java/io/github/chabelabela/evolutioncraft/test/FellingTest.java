package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.fire.FireContent;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;

final class FellingTest {
    private static final BlockPos STUMP = new BlockPos(2, 1, 2);
    private static final BlockPos CUT = STUMP.above();
    private static final BlockPos BRANCH = CUT.offset(1, 2, 1);
    private static final BlockPos LEAVES = CUT.above(2);

    static void everyLogAboveTheCutComesDown(GameTestHelper helper) {
        ServerPlayer player = woodcutter(helper);
        growTree(helper);
        cut(helper, player);
        helper.assertBlockPresent(Blocks.OAK_LOG, STUMP);
        assertGone(helper, CUT, CUT.above(), BRANCH);
        helper.assertItemEntityCountIs(Items.OAK_LOG, CUT, 0, 3); // all at the foot of the tree, also from the branch
        helper.assertValueEqual(player.getMainHandItem().getDamageValue(), 3, "uses lost");
        Players.leaveAndSucceed(helper, player);
    }

    static void whatSomebodyBuiltStaysUp(GameTestHelper helper) {
        ServerPlayer player = woodcutter(helper);
        growTree(helper);
        helper.setBlock(LEAVES, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true)); // put there by a player
        cut(helper, player);
        assertGone(helper, CUT);
        helper.assertBlockPresent(Blocks.OAK_LOG, CUT.above());
        helper.assertValueEqual(player.getMainHandItem().getDamageValue(), 1, "uses lost");
        Players.leaveAndSucceed(helper, player);
    }

    static void aTreeOfAnotherKindStaysUp(GameTestHelper helper) {
        ServerPlayer player = woodcutter(helper);
        growTree(helper);
        helper.setBlock(BRANCH, Blocks.BIRCH_LOG);
        cut(helper, player);
        assertGone(helper, CUT, CUT.above());
        helper.assertBlockPresent(Blocks.BIRCH_LOG, BRANCH);
        Players.leaveAndSucceed(helper, player);
    }

    static void aTreeThatLightningHasStruckIsStillOneTree(GameTestHelper helper) {
        ServerPlayer player = woodcutter(helper);
        growTree(helper);
        helper.setBlock(CUT.above(), FireContent.SMOULDERING_LOG.get());
        cut(helper, player);
        assertGone(helper, CUT, CUT.above(), BRANCH);
        Players.leaveAndSucceed(helper, player);
    }

    static void everyFurtherLogTakesAFifthLonger(GameTestHelper helper) {
        ServerPlayer player = woodcutter(helper);
        growTree(helper);
        float whole = speed(helper, player);
        helper.setBlock(LEAVES, Blocks.AIR);
        float single = speed(helper, player);
        helper.assertTrue(Math.abs(single / whole - 1.4F) < 0.001F, "Three logs take " + single / whole + " times as long as one");
        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.FLINT_FLAKE.toStack());
        helper.assertValueEqual(speed(helper, player), 0F, "speed with a flake");
        Players.leaveAndSucceed(helper, player);
    }

    private static float speed(GameTestHelper helper, ServerPlayer player) {
        return helper.getBlockState(CUT).getDestroyProgress(player, helper.getLevel(), helper.absolutePos(CUT));
    }

    static void atMost128FurtherLogsComeDown(GameTestHelper helper) {
        ServerPlayer player = woodcutter(helper);
        BlockPos top = new BlockPos(4, 8, 4);
        fill(helper, top, Blocks.OAK_LOG); // 6 layers of 25 above the cut
        helper.setBlock(STUMP.west(), Blocks.OAK_LEAVES);
        cut(helper, player);
        int left = 0;
        for (BlockPos pos : BlockPos.betweenClosed(CUT.offset(-2, 1, -2), top)) {
            left += helper.getBlockState(pos).is(Blocks.OAK_LOG) ? 1 : 0;
        }
        helper.assertValueEqual(left, 150 - 128, "logs that stayed up");
        helper.assertTrue(player.getMainHandItem().isEmpty(), "The axe is still whole after more logs than it has uses");
        fill(helper, top, Blocks.AIR); // it's higher than the area that's cleaned up between tests
        Players.leaveAndSucceed(helper, player);
    }

    private static void fill(GameTestHelper helper, BlockPos top, Block block) {
        BlockPos.betweenClosed(CUT.offset(-2, 0, -2), top).forEach(pos -> helper.setBlock(pos, block));
    }

    static void inCreativeModeOnlyOneLogGoes(GameTestHelper helper) {
        ServerPlayer player = woodcutter(helper);
        player.setGameMode(GameType.CREATIVE);
        growTree(helper);
        cut(helper, player);
        assertGone(helper, CUT);
        helper.assertBlockPresent(Blocks.OAK_LOG, CUT.above());
        Players.leaveAndSucceed(helper, player);
    }

    private static ServerPlayer woodcutter(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.HAND_AXE.toStack());
        return player;
    }

    /** A trunk of three logs with a slanting branch, and leaves that weren't put there by a player. */
    private static void growTree(GameTestHelper helper) {
        for (BlockPos pos : new BlockPos[] {STUMP, CUT, CUT.above(), BRANCH}) {
            helper.setBlock(pos, Blocks.OAK_LOG);
        }
        helper.setBlock(LEAVES, Blocks.OAK_LEAVES);
    }

    private static void cut(GameTestHelper helper, ServerPlayer player) {
        player.gameMode.destroyBlock(helper.absolutePos(CUT));
    }

    private static void assertGone(GameTestHelper helper, BlockPos... logs) {
        for (BlockPos log : logs) {
            helper.assertBlockPresent(Blocks.AIR, log);
        }
    }
}
