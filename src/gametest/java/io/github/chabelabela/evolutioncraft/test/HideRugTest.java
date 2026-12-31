package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.animals.AnimalsContent;
import io.github.chabelabela.evolutioncraft.animals.Fur;
import io.github.chabelabela.evolutioncraft.animals.HideRug;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Spec, section 6: a smoked hide can be laid on the ground as a rug and picked up again. */
final class HideRugTest {
    private static final BlockPos GROUND = new BlockPos(2, 0, 2);
    private static final BlockPos RUG = GROUND.above();

    static void layItDownAndPickItUp(GameTestHelper helper) {
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        ServerPlayer player = Players.join(helper);
        for (Fur fur : Fur.values()) {
            player.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(RUG.north())), 90, 0);
            ItemStack hide = fur.on(AnimalsContent.SMOKED_HIDE.toStack());
            player.setItemInHand(InteractionHand.MAIN_HAND, hide.copy());
            Players.click(helper, player, GROUND, new Vec3(0.5, 1, 0.5), Direction.UP);
            BlockState rug = helper.getBlockState(RUG);
            helper.assertTrue(rug.is(AnimalsContent.HIDE_RUG), "There should be a rug, not " + rug);
            helper.assertValueEqual(rug.getValue(HideRug.FUR), fur, "fur");
            helper.assertValueEqual(rug.getValue(HideRug.FACING), Direction.WEST, "where its head is");
            helper.assertTrue(player.getMainHandItem().isEmpty(), "The hide should be on the ground now");
            Players.click(helper, player, RUG, new Vec3(0.5, 0.06, 0.5), Direction.UP);
            helper.assertBlockPresent(Blocks.AIR, RUG);
            helper.assertTrue(ItemStack.matches(player.getMainHandItem(), hide), "It should be the same hide, not " + player.getMainHandItem());
        }
        Players.leaveAndSucceed(helper, player);
    }

    static void hittingItWorksToo(GameTestHelper helper) {
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        helper.setBlock(RUG, AnimalsContent.HIDE_RUG.get().defaultBlockState().setValue(HideRug.FUR, Fur.GOAT));
        helper.getLevel().destroyBlock(helper.absolutePos(RUG), true);
        List<ItemStack> things = Bodies.pickUpEverything(helper);
        helper.assertTrue(things.size() == 1 && ItemStack.matches(things.getFirst(), Fur.GOAT.on(AnimalsContent.SMOKED_HIDE.toStack())), "It should be a goat's hide, not " + things);
        helper.succeed();
    }

    static void itReachesFromHeadToTail(GameTestHelper helper) {
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        helper.setBlock(RUG, AnimalsContent.HIDE_RUG.get().defaultBlockState().setValue(HideRug.FACING, Direction.WEST));
        ServerPlayer player = Players.join(helper);
        Vec3 middle = Vec3.atBottomCenterOf(helper.absolutePos(RUG));
        assertOnIt(helper, player, middle, true);
        assertOnIt(helper, player, middle.add(0.9, 0, 0), true);
        assertOnIt(helper, player, middle.add(-0.9, 0, 0), true);
        assertOnIt(helper, player, middle.add(1.1, 0, 0), false);
        assertOnIt(helper, player, middle.add(0, 0, 0.9), false);
        assertOnIt(helper, player, middle.add(0, 1, 0), false);
        Players.leaveAndSucceed(helper, player);
    }

    private static void assertOnIt(GameTestHelper helper, ServerPlayer player, Vec3 place, boolean expected) {
        player.snapTo(place);
        helper.assertValueEqual(HideRug.isUnder(player), expected, "whether the rug is under somebody at " + place.subtract(Vec3.atBottomCenterOf(helper.absolutePos(RUG))));
    }
}
