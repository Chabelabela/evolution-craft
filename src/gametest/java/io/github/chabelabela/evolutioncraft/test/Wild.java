package io.github.chabelabela.evolutioncraft.test;

import com.mojang.datafixers.util.Pair;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** A second dimension that only exists in tests, with the same land as a normal world (always the same seed). */
final class Wild {
    private static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, EvolutionCraft.id("wild"));

    private Wild() {
    }

    static ServerLevel level(GameTestHelper helper) {
        return helper.getLevel().getServer().getLevel(KEY);
    }

    static BlockPos nearest(ServerLevel wild, Predicate<Holder<Biome>> biome) {
        return nearest(wild, new BlockPos(0, 63, 0), biome);
    }

    static BlockPos nearest(ServerLevel wild, BlockPos to, Predicate<Holder<Biome>> biome) {
        Pair<BlockPos, Holder<Biome>> found = wild.findClosestBiome3d(biome, to, 6400, 32, 64);
        if (found == null) {
            throw new IllegalStateException("No such biome within 6400 blocks");
        }
        return found.getFirst();
    }

    /** Every block of some kind in the chunks around a place, from the bottom of the world to the top. */
    static List<BlockPos> find(ServerLevel wild, BlockPos center, int chunkRadius, Predicate<BlockState> kind) {
        List<BlockPos> found = new ArrayList<>();
        ChunkPos.rangeClosed(ChunkPos.containing(center), chunkRadius)
                .forEach(chunk -> wild.getChunk(chunk.x(), chunk.z()).findBlocks(kind, (pos, state) -> found.add(pos.immutable())));
        return found;
    }

    /** The first free block above the ground of every column in the chunks around a place. */
    static Stream<BlockPos> ground(ServerLevel wild, BlockPos center, int chunkRadius) {
        return ChunkPos.rangeClosed(ChunkPos.containing(center), chunkRadius).flatMap(chunk -> {
            wild.getChunk(chunk.x(), chunk.z());
            return BlockPos.betweenClosedStream(chunk.getMinBlockX(), 0, chunk.getMinBlockZ(), chunk.getMaxBlockX(), 0, chunk.getMaxBlockZ())
                    .map(column -> wild.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column).immutable());
        });
    }

    /** How animals of this kind appear in a biome, by itself or by one of our files. */
    static List<MobSpawnSettings.SpawnerData> herds(GameTestHelper helper, ResourceKey<Biome> biome, EntityType<?> animal) {
        return helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(biome).value().getAttributes()
                .applyModifier(EnvironmentAttributes.NATURAL_MOB_SPAWNS, MobSpawnSettings.EMPTY).getMobsToSpawn(MobCategory.CREATURE).unwrap().stream()
                .map(Weighted::value).filter(herd -> herd.type() == animal).toList();
    }
}
