package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.world.LyingBlock;
import io.github.chabelabela.evolutioncraft.world.WorldContent;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class LyingBlockTest {
    private static final BlockPos GROUND = new BlockPos(1, 1, 1);
    private static final BlockPos POS = GROUND.above();
    private static final Map<Supplier<LyingBlock>, Supplier<Item>> ITEMS = Map.of(
            WorldContent.LOOSE_STONE, CraftingContent.LOOSE_STONE,
            WorldContent.LOOSE_FLINT, () -> Items.FLINT,
            WorldContent.FALLEN_BRANCH, () -> Items.STICK,
            WorldContent.RED_OCHRE, WorldContent.RED_OCHRE_ITEM);

    static void aRightClickPicksThemUp(GameTestHelper helper) {
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        ITEMS.forEach((block, item) -> {
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            helper.setBlock(POS, block.get());
            helper.useBlock(POS, player);
            helper.assertBlockPresent(Blocks.AIR, POS);
            int count = player.getInventory().countItem(item.get());
            boolean right = count == 1 || count == 2 && block == WorldContent.FALLEN_BRANCH;
            helper.assertTrue(right, block.get() + " gave " + count + " of " + item.get());
        });
        helper.succeed();
    }

    static void withFullPocketsTheyDropAtYourFeet(GameTestHelper helper) {
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        helper.setBlock(POS, WorldContent.LOOSE_STONE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            player.getInventory().setItem(slot, new ItemStack(Items.DIRT, 64));
        }
        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(POS)));
        helper.useBlock(POS, player);
        helper.assertBlockPresent(Blocks.AIR, POS); // the same click mustn't put down the dirt in the player's hand
        helper.succeedWhen(() -> helper.assertItemEntityPresent(CraftingContent.LOOSE_STONE.get(), POS, 3));
    }

    static void theyFallWhenTheGroundGoes(GameTestHelper helper) {
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        helper.setBlock(POS, WorldContent.LOOSE_FLINT.get());
        helper.setBlock(GROUND, Blocks.AIR);
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.AIR, POS);
            helper.assertItemEntityPresent(Items.FLINT, POS, 3);
        });
    }
}
