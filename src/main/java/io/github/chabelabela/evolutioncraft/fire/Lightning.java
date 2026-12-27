package io.github.chabelabela.evolutioncraft.fire;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.tribe.Tribe;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import io.github.chabelabela.evolutioncraft.world.DarkLineFeature;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import io.github.chabelabela.evolutioncraft.world.PassingTime;
import io.github.chabelabela.evolutioncraft.world.Trees;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** The first fire comes from the sky: in the evening, lightning strikes a tree not far from a tribe that needs it. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class Lightning {
    static final int NEAREST = 30;
    static final int FARTHEST = 50;
    /** For this long after sunset we look for a good place, once a second. */
    private static final int EVENING = 1000;
    /** Two days, counted from evening to evening, however late in the evening it was. */
    private static final int REST = 2 * DayTime.DAY - EVENING;

    private Lightning() {
    }

    @SubscribeEvent
    static void lookAtTheTribes(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level && level.canHaveWeather()
                && level.getGameTime() % 20 == 0 && DayTime.since(level, DayTime.SUNSET) < EVENING) {
            Tribes.all(level.getServer()).filter(tribe -> needsFire(level, tribe)).toList().forEach(tribe -> strikeNear(level, tribe));
        }
    }

    private static boolean needsFire(ServerLevel level, Tribe tribe) {
        Optional<Long> last = tribe.getExistingData(FireContent.LAST_STRIKE);
        return (last.isEmpty() || PassingTime.now(level) - last.get() >= REST)
                && !Knowledge.of(tribe).known().contains(Discovery.KINDLING)
                && !TribeFires.isAnyAlive(level.getServer(), tribe);
    }

    private static void strikeNear(ServerLevel level, Tribe tribe) {
        List<ServerPlayer> ready = tribe.playersOnline(level.getServer())
                .filter(player -> player.level() == level && player.isAlive() && !player.isSpectator() && Knowledge.of(player).canUse(Discovery.SHARP_EDGE))
                .toList();
        Util.getRandomSafe(ready, level.getRandom()).ifPresent(player -> {
            if (strikeNear(level, player.blockPosition())) {
                tribe.setData(FireContent.LAST_STRIKE, PassingTime.now(level));
            }
        });
    }

    /** Strikes a tree not far from here, or the ground if there is no tree. Says whether there was a place for it. */
    static boolean strikeNear(ServerLevel level, BlockPos pos) {
        List<BlockPos> trunks = new ArrayList<>();
        List<BlockPos> ground = new ArrayList<>();
        for (BlockPos column : BlockPos.betweenClosed(pos.offset(-FARTHEST, 0, -FARTHEST), pos.offset(FARTHEST, 0, FARTHEST))) {
            double distance = Math.sqrt(column.distSqr(pos));
            if (distance < NEAREST || distance > FARTHEST || !level.isLoaded(column)) {
                continue;
            }
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column).below();
            if (level.getBlockState(top).is(BlockTags.LOGS)) {
                trunks.add(top);
            } else if (level.getBlockState(top).is(DarkLineFeature.NATURAL_GROUND) && level.getBlockState(top.above()).canBeReplaced()) {
                ground.add(top.above());
            }
        }
        Util.shuffle(trunks, level.getRandom());
        for (BlockPos top : trunks) {
            Optional<BlockPos> foot = foot(level, top);
            if (foot.isPresent()) {
                BlockState log = level.getBlockState(foot.get());
                level.setBlockAndUpdate(foot.get(), FireContent.SMOULDERING_LOG.get().defaultBlockState()
                        .setValue(SmoulderingLogBlock.AXIS, log.getValueOrElse(SmoulderingLogBlock.AXIS, Direction.Axis.Y)));
                strike(level, top.above());
                return true;
            }
        }
        Optional<BlockPos> place = Util.getRandomSafe(ground, level.getRandom());
        place.ifPresent(free -> {
            level.setBlockAndUpdate(free, FireContent.SMOULDERING_LOG.get().defaultBlockState()
                    .setValue(SmoulderingLogBlock.AXIS, Direction.Plane.HORIZONTAL.getRandomAxis(level.getRandom())));
            strike(level, free);
        });
        return place.isPresent();
    }

    /** The log of this trunk that's easiest to reach from the ground. None if it's only a branch, or part of a house. */
    private static Optional<BlockPos> foot(ServerLevel level, BlockPos top) {
        BlockPos lowest = top;
        while (level.getBlockState(lowest.below()).is(BlockTags.LOGS)) {
            lowest = lowest.below();
        }
        if (!level.getBlockState(lowest.below()).is(DarkLineFeature.NATURAL_GROUND) || Trees.logsAbove(level, lowest).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(lowest.equals(top) ? lowest : lowest.above());
    }

    /** Only to see and to hear. A real one would set the forest on fire. */
    private static void strike(ServerLevel level, BlockPos pos) {
        LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
        bolt.snapTo(Vec3.atBottomCenterOf(pos));
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
    }
}
