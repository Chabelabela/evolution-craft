package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.NeedsTool;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

final class NeedsToolTest {
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    static void treesStoneAndOreDontBreakByHand(GameTestHelper helper) {
        for (Block block : List.of(Blocks.OAK_LOG, Blocks.STONE, Blocks.SANDSTONE, Blocks.COAL_ORE, Blocks.DEEPSLATE_IRON_ORE)) {
            helper.assertValueEqual(progress(helper, block, Items.AIR), 0.0F, block + " by hand");
            helper.assertValueEqual(progress(helper, block, Items.STICK), 0.0F, block + " with a stick");
        }
        helper.succeed();
    }

    static void theRightToolBreaksThem(GameTestHelper helper) {
        helper.assertTrue(progress(helper, Blocks.OAK_LOG, Items.STONE_AXE) > 0, "An axe doesn't break a log");
        helper.assertTrue(progress(helper, Blocks.STONE, Items.STONE_PICKAXE) > 0, "A pickaxe doesn't break stone");
        helper.assertValueEqual(progress(helper, Blocks.STONE, Items.STONE_AXE), 0.0F, "stone with an axe");
        helper.succeed();
    }

    static void earthPlantsAndIceBreakByHand(GameTestHelper helper) {
        for (Block block : List.of(Blocks.DIRT, Blocks.SAND, Blocks.GRAVEL, Blocks.CLAY, Blocks.OAK_LEAVES, Blocks.SHORT_GRASS, Blocks.ICE)) {
            helper.assertTrue(progress(helper, block, Items.AIR) > 0, block + " doesn't break by hand");
        }
        helper.succeed();
    }

    /** The speed is divided by the hardness, so speed 0 on a block without hardness would give NaN and never break it. */
    static void everyBlockGivesARealNumber(GameTestHelper helper) {
        List<Block> broken = BuiltInRegistries.BLOCK.stream()
                .filter(block -> block.defaultBlockState().is(NeedsTool.TAG) && Float.isNaN(progress(helper, block, Items.AIR)))
                .toList();
        helper.assertValueEqual(broken, List.of(), "blocks without a number");
        helper.succeed();
    }

    private static float progress(GameTestHelper helper, Block block, Item tool) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setSelectedItem(new ItemStack(tool));
        BlockState state = block.defaultBlockState();
        return state.getDestroyProgress(player, helper.getLevel(), helper.absolutePos(POS));
    }
}
