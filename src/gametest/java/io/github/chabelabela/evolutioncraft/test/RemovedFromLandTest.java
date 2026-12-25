package io.github.chabelabela.evolutioncraft.test;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;

/** What Minecraft normally puts into the land and we don't want. */
final class RemovedFromLandTest {
    static void noVanillaStructures(GameTestHelper helper) {
        List<String> left = helper.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE).listElements()
                .filter(structure -> structure.value().biomes().size() > 0)
                .map(Holder::getRegisteredName)
                .toList();
        helper.assertValueEqual(left, List.of(), "structures that still appear");
        helper.succeed();
    }

    static void noDungeonsWellsOrInfestedStone(GameTestHelper helper) {
        Set<String> unwanted = Set.of("minecraft:monster_room", "minecraft:monster_room_deep", "minecraft:desert_well", "minecraft:ore_infested");
        Set<String> left = new TreeSet<>();
        helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).listElements()
                .flatMap(biome -> biome.value().getGenerationSettings().features().stream())
                .flatMap(step -> step.stream().map(Holder::getRegisteredName))
                .filter(unwanted::contains)
                .forEach(left::add);
        helper.assertValueEqual(left, Set.of(), "features that still appear");
        helper.succeed();
    }

    /** Minecraft chooses a land by numbers: temperature, humidity, distance from the sea, erosion, depth and oddness. */
    static void realLandTakesThePlaceOfFantasy(GameTestHelper helper) {
        assertLand(helper, Climate.target(-0.8F, -0.5F, -1.1F, 0.0F, 0.0F, 0.0F), Biomes.SNOWY_PLAINS, "a mushroom island in the cold");
        assertLand(helper, Climate.target(0.8F, -0.5F, -1.1F, 0.0F, 0.0F, 0.0F), Biomes.DESERT, "a mushroom island in the heat");
        assertLand(helper, Climate.target(0.0F, 0.6F, 0.6F, -0.3F, 0.0F, -0.65F), Biomes.DARK_FOREST, "a pale garden");
        assertLand(helper, Climate.target(0.0F, -0.2F, 0.5F, -0.8F, 1.1F, 0.0F), Biomes.PLAINS, "the deep dark under plains");
        helper.succeed();
    }

    private static void assertLand(GameTestHelper helper, Climate.TargetPoint climate, ResourceKey<Biome> expected, String fantasy) {
        var biomes = (MultiNoiseBiomeSource) Wild.level(helper).getChunkSource().getGenerator().getBiomeSource();
        helper.assertValueEqual(biomes.getNoiseBiome(climate).getRegisteredName(), expected.identifier().toString(), "land in place of " + fantasy);
    }

    static void darkForestsHaveNoGiantMushrooms(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        BlockPos forest = Wild.nearest(wild, biome -> biome.is(Biomes.DARK_FOREST));
        helper.assertTrue(!Wild.find(wild, forest, 1, state -> state.is(Blocks.DARK_OAK_LOG)).isEmpty(), "No dark forest at " + forest.toShortString());
        assertNone(helper, Wild.find(wild, forest, 1, state -> state.getBlock() instanceof HugeMushroomBlock), "giant mushroom");
        helper.succeed();
    }

    static void boneMealDoesntMakeMushroomsGiant(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        BlockPos pos = new BlockPos(8, 250, 8); // in the open sky, because a giant one needs more room than a test has
        wild.setBlockAndUpdate(pos.below(), Blocks.PODZOL.defaultBlockState());
        for (Block mushroom : List.of(Blocks.RED_MUSHROOM, Blocks.BROWN_MUSHROOM)) {
            wild.setBlockAndUpdate(pos, mushroom.defaultBlockState());
            ItemStack boneMeal = new ItemStack(Items.BONE_MEAL, 64);
            for (int use = 0; use < 64; use++) {
                BoneMealItem.growCrop(boneMeal, wild, pos);
            }
            helper.assertTrue(wild.getBlockState(pos).is(mushroom), mushroom + " turned into " + wild.getBlockState(pos));
            helper.assertValueEqual(boneMeal.getCount(), 64, "bone meal left after trying it on " + mushroom);
        }
        helper.succeed();
    }

    static void cavesHaveNoGlowingPlants(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        BlockPos cave = Wild.nearest(wild, biome -> biome.is(Biomes.LUSH_CAVES));
        helper.assertTrue(!Wild.find(wild, cave, 1, state -> state.is(Blocks.MOSS_BLOCK)).isEmpty(), "No lush cave at " + cave.toShortString());
        assertNone(helper, Wild.find(wild, cave, 1, state -> state.is(Blocks.GLOW_LICHEN)), "glow lichen");
        assertNone(helper, Wild.find(wild, cave, 1, state -> state.is(Blocks.CAVE_VINES) || state.is(Blocks.CAVE_VINES_PLANT)), "glow berry vine");
        helper.succeed();
    }

    private static void assertNone(GameTestHelper helper, List<BlockPos> found, String what) {
        helper.assertTrue(found.isEmpty(), found.size() + " blocks of " + what + (found.isEmpty() ? "" : ", the first at " + found.getFirst().toShortString()));
    }
}
