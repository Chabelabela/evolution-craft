package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.crafting.Basket;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;

final class BasketAndThatchTest {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    static void aBasketHoldsEighteenStacks(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        helper.setBlock(POS, CraftingContent.BASKET.get());
        Players.click(helper, player, POS, new Vec3(0.5, 0.6, 0.5), Direction.UP);
        helper.assertTrue(player.containerMenu instanceof ChestMenu menu && menu.getContainer() == basket(helper), "The basket didn't open");
        helper.assertValueEqual(basket(helper).getContainerSize(), 18, "slots");
        Players.leaveAndSucceed(helper, player);
    }

    static void whatIsInABasketFallsOutWhenItBreaks(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        helper.setBlock(POS, CraftingContent.BASKET.get());
        basket(helper).setItem(0, new ItemStack(Items.STICK, 3));
        basket(helper).setItem(17, new ItemStack(Items.FLINT, 5));
        player.gameMode.destroyBlock(helper.absolutePos(POS));
        helper.assertItemEntityCountIs(Items.STICK, POS, 2, 3);
        helper.assertItemEntityCountIs(Items.FLINT, POS, 2, 5);
        helper.assertItemEntityCountIs(CraftingContent.BASKET_ITEM.get(), POS, 2, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void whatIsInABasketStaysWhenTheWorldIsClosed(GameTestHelper helper) {
        helper.setBlock(POS, CraftingContent.BASKET.get());
        basket(helper).setItem(17, new ItemStack(Items.FLINT, 5));
        var saved = basket(helper).saveWithFullMetadata(helper.getLevel().registryAccess());
        basket(helper).clearContent();
        basket(helper).loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
        helper.assertValueEqual(basket(helper).getItem(17).getCount(), 5, "flints in the last slot");
        helper.succeed();
    }

    static void twoThatchSlabsGiveTwo(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        helper.setBlock(POS, CraftingContent.THATCH_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE));
        player.gameMode.destroyBlock(helper.absolutePos(POS));
        helper.assertItemEntityCountIs(CraftingContent.THATCH_SLAB_ITEM.get(), POS, 2, 2);
        Players.leaveAndSucceed(helper, player);
    }

    static void theyBurnLikeHay(GameTestHelper helper) {
        for (Block block : List.of(CraftingContent.BASKET.get(), CraftingContent.THATCH.get(), CraftingContent.THATCH_SLAB.get(), CraftingContent.THATCH_STAIRS.get())) {
            helper.setBlock(POS, block);
            helper.assertTrue(helper.getBlockState(POS).isFlammable(helper.getLevel(), helper.absolutePos(POS), Direction.UP), block + " doesn't burn");
        }
        helper.setBlock(POS, Blocks.AIR);
        helper.succeed();
    }

    private static Basket basket(GameTestHelper helper) {
        return helper.getBlockEntity(POS, Basket.class);
    }
}
