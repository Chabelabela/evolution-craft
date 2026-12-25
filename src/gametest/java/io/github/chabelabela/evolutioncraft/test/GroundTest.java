package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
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

/** What lies on the ground of a new world. */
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

    /** About 14 in 9 chunks of badlands, and 6 in 25 chunks around a river. */
    static void redOchreLiesInBadlandsAndByRivers(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        List<BlockPos> inBadlands = find(wild, Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(BiomeTags.IS_BADLANDS)), 1).toList(), WorldContent.RED_OCHRE);
        List<BlockPos> byRiver = find(wild, Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(BiomeTags.IS_RIVER)), 2).toList(), WorldContent.RED_OCHRE);
        assertAtLeast(helper, 4, inBadlands, "red ochre in badlands");
        assertAtLeast(helper, 1, byRiver, "red ochre by a river");
        for (BlockPos ochre : byRiver) {
            boolean belongs = BlockPos.betweenClosedStream(ochre.offset(-8, 0, -8), ochre.offset(8, 0, 8))
                    .anyMatch(pos -> wild.getBiome(pos).is(BiomeTags.IS_RIVER) || wild.getBiome(pos).is(HAS_RED_OCHRE));
            helper.assertTrue(belongs, "Red ochre far from any river at " + ochre.toShortString());
        }
        helper.succeed();
    }

    private static List<BlockPos> find(ServerLevel wild, List<BlockPos> ground, Supplier<? extends Block> block) {
        return ground.stream().filter(pos -> wild.getBlockState(pos).is(block.get())).toList();
    }

    private static void assertAtLeast(GameTestHelper helper, int least, List<BlockPos> found, String what) {
        helper.assertTrue(found.size() >= least, "Only " + found.size() + " " + what);
    }
}
