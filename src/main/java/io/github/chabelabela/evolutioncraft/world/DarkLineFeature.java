package io.github.chabelabela.evolutioncraft.world;

import com.mojang.serialization.MapCodec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/** One block of dark earth under all land, 8 blocks (give or take 1) below the surface. Runs once per chunk. */
public record DarkLineFeature() implements Feature {
    public static final MapCodec<DarkLineFeature> CODEC = MapCodec.unit(DarkLineFeature::new);
    public static final TagKey<Block> NATURAL_GROUND = TagKey.create(Registries.BLOCK, EvolutionCraft.id("natural_ground"));

    private static final Noise UNEVENNESS = new SimplexNoise(RandomSource.create(0));

    @Override
    public MapCodec<DarkLineFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos chunkCorner) {
        for (BlockPos column : BlockPos.betweenClosed(chunkCorner, chunkCorner.offset(15, 0, 15))) {
            int x = column.getX();
            int z = column.getZ();
            int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
            boolean underWater = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1 > ground;
            BlockPos pos = new BlockPos(x, ground - depth(x, z), z);
            if (!underWater && level.getBlockState(pos).is(NATURAL_GROUND)) {
                level.setBlock(pos, WorldContent.DARK_EARTH.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        return true;
    }

    /** 7, 8 or 9, changing slowly, so that the line looks like a layer and not like scattered blocks. */
    private static int depth(int x, int z) {
        return 8 + Math.clamp(Math.round(UNEVENNESS.get(x / 24.0, z / 24.0)), -1, 1);
    }
}
