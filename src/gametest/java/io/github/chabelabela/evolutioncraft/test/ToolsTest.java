package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.neoforged.neoforge.registries.DeferredItem;

final class ToolsTest {
    private static final BlockPos GROUND = new BlockPos(2, 1, 2);
    private static final BlockPos POS = GROUND.above();

    static void usesAndDamageAreThoseOfTheSpec(GameTestHelper helper) {
        assertTool(helper, CraftingContent.FLINT_FLAKE, 20, 2);
        assertTool(helper, CraftingContent.FLINT_KNIFE, 60, 3);
        assertTool(helper, CraftingContent.HAND_AXE, 60, 4);
        assertTool(helper, CraftingContent.SCRAPER, 30, 1);
        assertTool(helper, CraftingContent.FLINT_SPEAR, 80, 6);
        helper.succeed();
    }

    private static void assertTool(GameTestHelper helper, DeferredItem<Item> tool, int uses, double damage) {
        ItemStack stack = tool.toStack();
        helper.assertValueEqual(stack.getMaxDamage(), uses, "uses of " + tool.getId());
        helper.assertValueEqual(stack.getAttributeModifiers().compute(Attributes.ATTACK_DAMAGE, 1, EquipmentSlot.MAINHAND), damage, "damage of " + tool.getId());
    }

    static void hittingAnAnimalWearsThem(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        for (DeferredItem<Item> tool : List.of(CraftingContent.FLINT_FLAKE, CraftingContent.FLINT_KNIFE, CraftingContent.HAND_AXE, CraftingContent.SCRAPER)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, tool.toStack());
            player.attack(helper.spawn(EntityTypes.COW, POS));
            helper.assertValueEqual(player.getMainHandItem().getDamageValue(), 1, "uses lost by " + tool.getId());
        }
        Players.leaveAndSucceed(helper, player);
    }

    static void flakesAndKnivesCutFibreFromGrass(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        List<Block> plants = List.of(Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.SHORT_DRY_GRASS, Blocks.TALL_DRY_GRASS, Blocks.FERN, Blocks.LARGE_FERN);
        for (DeferredItem<Item> tool : List.of(CraftingContent.FLINT_FLAKE, CraftingContent.FLINT_KNIFE)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, tool.toStack());
            for (Block plant : plants) {
                int fibre = cut(helper, player, plant);
                helper.assertTrue(fibre == 1 || fibre == 2, plant + " gave " + fibre + " fibre");
            }
            helper.assertValueEqual(player.getMainHandItem().getDamageValue(), plants.size(), "uses lost by " + tool.getId());
        }
        helper.assertValueEqual(cut(helper, player, Blocks.POPPY), 0, "fibre from a flower");

        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.HAND_AXE.toStack());
        for (Block plant : plants) {
            helper.assertValueEqual(cut(helper, player, plant), 0, "fibre from " + plant + " without a flake");
        }
        Players.leaveAndSucceed(helper, player);
    }

    private static int cut(GameTestHelper helper, ServerPlayer player, Block plant) {
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        if (plant instanceof DoublePlantBlock) {
            DoublePlantBlock.placeAt(helper.getLevel(), plant.defaultBlockState(), helper.absolutePos(POS), Block.UPDATE_ALL);
        } else {
            helper.setBlock(POS, plant);
        }
        player.gameMode.destroyBlock(helper.absolutePos(POS));
        helper.assertBlockPresent(Blocks.AIR, POS);
        int fibre = helper.getEntities(EntityTypes.ITEM, POS, 2).stream()
                .map(ItemEntity::getItem)
                .filter(stack -> stack.is(CraftingContent.PLANT_FIBRE))
                .mapToInt(ItemStack::getCount)
                .sum();
        helper.killAllEntitiesOfClass(ItemEntity.class);
        return fibre;
    }
}
