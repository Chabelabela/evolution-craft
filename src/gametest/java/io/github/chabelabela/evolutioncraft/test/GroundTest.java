package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.world.DarkLineFeature;
import io.github.chabelabela.evolutioncraft.world.WorldContent;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

/** What lies on the ground of a new world, and the dark line below it. */
final class GroundTest {
    private static final TagKey<Biome> HAS_RED_OCHRE = TagKey.create(Registries.BIOME, EvolutionCraft.id("has_red_ochre"));

    /** In 9 chunks there are about 24 stones, 13 flint and 30 branches. */
    static void aForestHasStonesFlintAndBranches(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        List<BlockPos> ground = Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(Biomes.BIRCH_FOREST)), 1).toList();
        assertAtLeast(helper, 9, find(wild, ground, WorldContent.LOOSE_STONE), "loose stones");
        assertAtLeast(helper, 4, find(wild, ground, WorldContent.LOOSE_FLINT), "flint");
        List<BlockPos> branches = find(wild, ground, WorldContent.FALLEN_BRANCH);
        assertAtLeast(helper, 9, branches, "branches");
        for (BlockPos branch : branches) {
            boolean underLeaves = IntStream.rangeClosed(1, 16).anyMatch(up -> wild.getBlockState(branch.above(up)).is(BlockTags.LEAVES));
            helper.assertTrue(underLeaves, "A branch without a tree at " + branch.toShortString());
        }
        helper.succeed();
    }

    /** About 10 in 9 chunks of badlands, and 4 in 81 chunks around a river. Often there are many in one place and none in the next. */
    static void redOchreLiesInBadlandsAndByRivers(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        List<BlockPos> inBadlands = find(wild, Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(BiomeTags.IS_BADLANDS)), 1).toList(), WorldContent.RED_OCHRE);
        List<BlockPos> byRiver = find(wild, Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(BiomeTags.IS_RIVER)), 4).toList(), WorldContent.RED_OCHRE);
        assertAtLeast(helper, 4, inBadlands, "red ochre in badlands");
        assertAtLeast(helper, 1, byRiver, "red ochre by a river");
        for (BlockPos ochre : byRiver) {
            boolean belongs = BlockPos.betweenClosedStream(ochre.offset(-8, 0, -8), ochre.offset(8, 0, 8))
                    .anyMatch(pos -> wild.getBiome(pos).is(BiomeTags.IS_RIVER) || wild.getBiome(pos).is(HAS_RED_OCHRE));
            helper.assertTrue(belongs, "Red ochre far from any river at " + ochre.toShortString());
        }
        helper.succeed();
    }

    /** Only caves interrupt it. */
    static void theDarkLineIsUnderAllLand(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        List<BlockPos> land = Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(Biomes.PLAINS)), 1)
                .filter(pos -> wild.getBlockState(pos.below()).is(DarkLineFeature.NATURAL_GROUND))
                .toList();
        int withLine = 0;
        for (BlockPos pos : land) {
            BlockPos surface = pos.below();
            List<Integer> depths = IntStream.rangeClosed(1, 40).filter(down -> isDarkEarth(wild, surface.below(down))).boxed().toList();
            helper.assertTrue(depths.stream().allMatch(depth -> depth >= 7 && depth <= 9), "Dark earth " + depths + " below " + surface.toShortString());
            helper.assertTrue(depths.size() <= 1, "More than one block of dark earth below " + surface.toShortString());
            withLine += depths.size();
        }
        helper.assertTrue(withLine >= land.size() * 0.9, "Dark earth under only " + withLine + " of " + land.size() + " columns");
        helper.succeed();
    }

    static void thereIsNoDarkLineUnderWater(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        List<BlockPos> water = Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(Biomes.OCEAN)), 0)
                .filter(pos -> wild.getBlockState(pos.below()).is(Blocks.WATER))
                .toList();
        helper.assertTrue(!water.isEmpty(), "No water in an ocean");
        for (BlockPos pos : water) {
            BlockPos floor = wild.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, pos).below();
            boolean darkEarth = IntStream.rangeClosed(1, 40).anyMatch(down -> isDarkEarth(wild, floor.below(down)));
            helper.assertTrue(!darkEarth, "Dark earth under the sea at " + floor.toShortString());
        }
        helper.succeed();
    }

    private static boolean isDarkEarth(ServerLevel wild, BlockPos pos) {
        return wild.getBlockState(pos).is(WorldContent.DARK_EARTH.get());
    }

    private static List<BlockPos> find(ServerLevel wild, List<BlockPos> ground, Supplier<? extends Block> block) {
        return ground.stream().filter(pos -> wild.getBlockState(pos).is(block.get())).toList();
    }

    private static void assertAtLeast(GameTestHelper helper, int least, List<BlockPos> found, String what) {
        helper.assertTrue(found.size() >= least, "Only " + found.size() + " " + what);
    }
}
