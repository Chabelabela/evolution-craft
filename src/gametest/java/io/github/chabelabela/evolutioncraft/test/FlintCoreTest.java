package io.github.chabelabela.evolutioncraft.test;

import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HIDDEN;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HINTED;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.YOURS;
import static io.github.chabelabela.evolutioncraft.test.Players.assertState;
import static io.github.chabelabela.evolutioncraft.test.Players.click;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.crafting.Cells;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.crafting.FlintCore;
import io.github.chabelabela.evolutioncraft.crafting.KnappingShape;
import io.github.chabelabela.evolutioncraft.crafting.Strike;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;

final class FlintCoreTest {
    private static final BlockPos GROUND = new BlockPos(2, 1, 2);
    private static final BlockPos POS = GROUND.above();

    /** The fewest strikes for each shape: the column and row of a cell, and the side it's hit from. A small letter is a light strike. */
    private static final String HAND_AXE = "20w 50e 02W 72E 04w";
    private static final String SCRAPER = "11W 31W 51W 02w";
    private static final String SPEAR_POINT = "20w 50e 11E 72E 04W 75E 16N";
    private static final Map<Character, Direction> SIDES = Map.of('N', Direction.NORTH, 'E', Direction.EAST, 'S', Direction.SOUTH, 'W', Direction.WEST);

    static void sneakingPutsAFlintDown(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        helper.setBlock(GROUND.west(), Blocks.GRASS_BLOCK);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FLINT, 2));
        click(helper, player, GROUND, new Vec3(0.5, 1, 0.5), Direction.UP);
        helper.assertBlockPresent(Blocks.AIR, POS); // not without sneaking

        player.setShiftKeyDown(true);
        click(helper, player, GROUND, new Vec3(0.5, 1, 0.5), Direction.UP);
        helper.assertValueEqual(core(helper).cells(), Cells.STONE, "the stone");
        helper.assertValueEqual(player.getMainHandItem().getCount(), 1, "flints left");

        click(helper, player, POS, new Vec3(FlintCore.MARGIN / 16, 0.06, 0.5), Direction.WEST);
        helper.assertBlockPresent(Blocks.AIR, POS.west()); // a click on the one that lies there doesn't put down another
        click(helper, player, GROUND, new Vec3(1, 0.5, 0.5), Direction.EAST);
        helper.assertBlockPresent(Blocks.AIR, GROUND.east()); // there's no ground below it
        Players.leaveAndSucceed(helper, player);
    }

    static void theFirstStrikeAndEveryThirdOneAfterItGiveAFlake(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        int[] flakes = {1, 1, 1, 2, 2};
        for (int i = 0; i < flakes.length; i++) {
            strike(helper, player, HAND_AXE.split(" ")[i]);
            helper.assertItemEntityCountIs(CraftingContent.FLINT_FLAKE.get(), POS, 2, flakes[i]);
        }
        helper.assertValueEqual(player.getMainHandItem().getCount(), 1, "loose stones, which aren't used up");
        Players.leaveAndSucceed(helper, player);
    }

    static void aStrikeIsTheDiscoveryOfTheSharpEdge(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        strike(helper, player, "33N"); // in the middle, where nothing breaks off
        helper.assertValueEqual(core(helper).cells(), Cells.STONE, "the stone");
        assertState(helper, player, "sharp_edge", HINTED);

        strike(helper, player, "02w");
        helper.assertValueEqual(core(helper).cells().count(), Cells.STONE.count() - 2, "cells after a light strike"); // the third one would be on the cut corner
        assertState(helper, player, "sharp_edge", YOURS);
        Players.leaveAndSucceed(helper, player);
    }

    static void itsSidesCanBeHitToo(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        click(helper, player, POS, new Vec3(1 - FlintCore.MARGIN / 16, 0.06, 0.55), Direction.EAST);
        Cells broken = Cells.STONE.hitBy(new Strike(7, 4, -1, 0, Strike.NORMAL));
        helper.assertValueEqual(core(helper).cells(), Cells.STONE.without(broken), "the stone");
        Players.leaveAndSucceed(helper, player);
    }

    static void aFinishedHandAxeCanBePickedUp(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        strike(helper, player, HAND_AXE.substring(0, HAND_AXE.lastIndexOf(' ')));
        helper.assertTrue(core(helper).finished().isEmpty(), "Finished too early");
        assertState(helper, player, "hand_axe", HINTED);
        strike(helper, player, HAND_AXE.substring(HAND_AXE.lastIndexOf(' ') + 1));
        helper.assertTrue(core(helper).finished().isPresent(), "Not finished");
        assertState(helper, player, "hand_axe", YOURS);

        clickWithEmptyHand(helper, player);
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.assertValueEqual(player.getInventory().countItem(CraftingContent.HAND_AXE.get()), 1, "hand axes");
        Players.leaveAndSucceed(helper, player);
    }

    static void aFinishedSpearPointIsAnIdeaOnceItsNeedsAreMet(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        strike(helper, player, SPEAR_POINT);
        assertState(helper, player, "bound_stone", HIDDEN);
        Players.learn(player, "sharp_edge", "hand_axe", "cord");
        helper.destroyBlock(POS);
        helper.setBlock(POS, CraftingContent.FLINT_CORE.get());
        strike(helper, player, SPEAR_POINT);
        assertState(helper, player, "bound_stone", YOURS);
        clickWithEmptyHand(helper, player);
        helper.assertValueEqual(player.getInventory().countItem(CraftingContent.SPEAR_POINT.get()), 1, "spear points");
        Players.leaveAndSucceed(helper, player);
    }

    static void aShapeCountsFromAllSides(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        strike(helper, player, "66E 46E 26E 75e"); // the scraper upside down
        helper.assertValueEqual(core(helper).finished().map(outline -> outline.shape().unwrapKey().orElseThrow()).orElse(null), key("scraper"), "what it became");
        Players.leaveAndSucceed(helper, player);
    }

    static void aSpoiledStoneShatters(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        strike(helper, player, "30N 37S");
        helper.assertBlockPresent(CraftingContent.FLINT_CORE.get(), POS); // a spear point still fits
        strike(helper, player, "32N");
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.assertItemEntityCountIs(CraftingContent.FLINT_FLAKE.get(), POS, 2, 1 + 2); // one from the first strike
        Players.leaveAndSucceed(helper, player);
    }

    static void whatItGivesWhenSomebodyBreaksIt(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        assertDrops(helper, player, Items.FLINT, 1);
        strike(helper, player, "20w");
        helper.killAllEntitiesOfClass(ItemEntity.class);
        assertDrops(helper, player, CraftingContent.FLINT_FLAKE.get(), 2);
        strike(helper, player, SCRAPER);
        helper.killAllEntitiesOfClass(ItemEntity.class);
        assertDrops(helper, player, CraftingContent.SCRAPER.get(), 1);
        Players.leaveAndSucceed(helper, player);
    }

    private static void assertDrops(GameTestHelper helper, ServerPlayer player, Item item, int count) {
        player.gameMode.destroyBlock(helper.absolutePos(POS));
        List<ItemEntity> drops = helper.getEntities(EntityTypes.ITEM, POS, 2);
        helper.assertValueEqual(drops.stream().map(drop -> drop.getItem().getItem()).distinct().toList(), List.of(item), "what it dropped");
        helper.assertValueEqual(drops.stream().mapToInt(drop -> drop.getItem().getCount()).sum(), count, "how many of " + item);
        helper.killAllEntitiesOfClass(ItemEntity.class);
        helper.setBlock(POS, CraftingContent.FLINT_CORE.get());
    }

    static void itFallsApartWhenTheGroundGoes(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        helper.setBlock(GROUND, Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.assertItemEntityCountIs(Items.FLINT, POS, 2, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void theStoneStaysAsItIsWhenTheWorldIsClosed(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        strike(helper, player, "20w 50e");
        FlintCore before = core(helper);
        var saved = before.saveWithFullMetadata(helper.getLevel().registryAccess());
        helper.setBlock(POS, Blocks.AIR);
        helper.setBlock(POS, CraftingContent.FLINT_CORE.get());
        core(helper).loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
        helper.assertValueEqual(core(helper).cells(), before.cells(), "the stone");
        helper.killAllEntitiesOfClass(ItemEntity.class);
        strike(helper, player, "02w"); // the third one, without a flake
        helper.assertItemEntityNotPresent(CraftingContent.FLINT_FLAKE.get());
        Players.leaveAndSucceed(helper, player);
    }

    /** A player with a loose stone in their hand, and a flint in front of them. */
    private static ServerPlayer knapper(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.LOOSE_STONE.toStack());
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        helper.setBlock(POS, CraftingContent.FLINT_CORE.get());
        return player;
    }

    private static void strike(GameTestHelper helper, ServerPlayer player, String strikes) {
        for (String strike : strikes.split(" ")) {
            char side = strike.charAt(2);
            Direction from = SIDES.get(Character.toUpperCase(side));
            double x = strike.charAt(0) - '0' + 0.5 + 0.4 * from.getStepX();
            double y = strike.charAt(1) - '0' + 0.5 + 0.4 * from.getStepZ();
            player.setShiftKeyDown(Character.isLowerCase(side));
            click(helper, player, POS, new Vec3((FlintCore.MARGIN + x * FlintCore.CELL) / 16, FlintCore.HEIGHT / 16, (FlintCore.MARGIN + y * FlintCore.CELL) / 16), Direction.UP);
        }
        player.setShiftKeyDown(false);
    }

    private static void clickWithEmptyHand(GameTestHelper helper, ServerPlayer player) {
        ItemStack stone = player.getMainHandItem();
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        click(helper, player, POS, new Vec3(0.5, FlintCore.HEIGHT / 16, 0.5), Direction.UP);
        if (!player.getMainHandItem().isEmpty()) { // it picked something up
            player.getInventory().setItem(20, player.getMainHandItem());
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, stone);
    }

    private static FlintCore core(GameTestHelper helper) {
        return helper.getBlockEntity(POS, FlintCore.class);
    }

    private static ResourceKey<KnappingShape> key(String name) {
        return ResourceKey.create(KnappingShape.REGISTRY, EvolutionCraft.id(name));
    }
}
