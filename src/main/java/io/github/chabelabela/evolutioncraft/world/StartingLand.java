package io.github.chabelabela.evolutioncraft.world;

import com.mojang.datafixers.util.Pair;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;

/** New worlds start on open ground in the nearest land where someone without anything can live. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class StartingLand {
    public static final TagKey<Biome> TAG = TagKey.create(Registries.BIOME, EvolutionCraft.id("starting_land"));

    /** How far to look for the land, and then for open ground in it. The first is what /locate uses. */
    private static final int LAND_RADIUS = 6400;
    private static final int GROUND_RADIUS = 64;

    private StartingLand() {
    }

    @SubscribeEvent
    static void moveWorldSpawn(LevelEvent.CreateSpawnPosition event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        find(level).ifPresent(ground -> {
            event.getSettings().setSpawn(LevelData.RespawnData.of(level.dimension(), ground, 0.0F, 0.0F));
            // By default Minecraft spreads players over 10 blocks around the spawn, and also puts them on treetops
            GameRules rules = level.getGameRules();
            if (rules.get(GameRules.RESPAWN_RADIUS).equals(GameRules.RESPAWN_RADIUS.defaultValue())) {
                rules.set(GameRules.RESPAWN_RADIUS, 0, level.getServer());
            }
            event.setCanceled(true);
        });
    }

    /** Empty if there's no such land, for example in a world with only one biome. The game then chooses by itself. */
    public static Optional<BlockPos> find(ServerLevel level) {
        ServerChunkCache chunks = level.getChunkSource();
        BlockPos origin = chunks.getGenerator().getOrigin(chunks.randomState()).getMiddleBlockPosition(level.getSeaLevel());
        Pair<BlockPos, Holder<Biome>> land = level.findClosestBiome3d(biome -> biome.is(TAG), origin, LAND_RADIUS, 32, 64);
        return land == null ? Optional.empty() : findClearing(level, land.getFirst());
    }

    /** The nearest clearing. If there's none, the nearest open ground has to do. */
    public static Optional<BlockPos> findClearing(ServerLevel level, BlockPos center) {
        BlockPos firstOpenGround = null;
        for (BlockPos column : BlockPos.spiralAround(center, GROUND_RADIUS, Direction.EAST, Direction.SOUTH)) {
            BlockPos top = top(level, column);
            if (isOpenGround(level, top)) {
                if (isClearing(level, top)) {
                    return Optional.of(top);
                }
                if (firstOpenGround == null) {
                    firstOpenGround = top;
                }
            }
        }
        return Optional.ofNullable(firstOpenGround);
    }

    /** Open ground two blocks around as well, so that nobody wakes up with their face in the leaves. */
    private static boolean isClearing(ServerLevel level, BlockPos center) {
        for (BlockPos column : BlockPos.betweenClosed(center.offset(-2, 0, -2), center.offset(2, 0, 2))) {
            BlockPos top = top(level, column);
            if (Math.abs(top.getY() - center.getY()) > 1 || !isOpenGround(level, top)) {
                return false;
            }
        }
        return true;
    }

    private static BlockPos top(ServerLevel level, BlockPos column) {
        level.getChunk(column); // makes the land if it isn't there yet. Asking for the height alone doesn't
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
    }

    /** Leaves, water and trunks count for the height, so earth directly below means that nothing is above. */
    private static boolean isOpenGround(ServerLevel level, BlockPos top) {
        return level.getBlockState(top.below()).is(BlockTags.SUBSTRATE_OVERWORLD) && level.getBiome(top).is(TAG);
    }
}
