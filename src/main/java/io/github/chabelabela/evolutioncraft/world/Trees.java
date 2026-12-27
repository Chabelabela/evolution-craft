package io.github.chabelabela.evolutioncraft.world;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Which logs belong to one tree. */
public final class Trees {
    /** Lightning did this to a log. It still belongs to its tree. */
    private static final TagKey<Block> STRUCK = TagKey.create(Registries.BLOCK, EvolutionCraft.id("struck_by_lightning"));
    private static final int MOST_LOGS = 128;

    private Trees() {
    }

    /** The logs that stand on this one. None if no natural leaves grow on them, because then somebody has built with them. */
    public static Set<BlockPos> logsAbove(BlockGetter level, BlockPos trunk) {
        Set<BlockPos> logs = new LinkedHashSet<>();
        if (!level.getBlockState(trunk).is(BlockTags.LOGS)) {
            return logs;
        }
        boolean grows = false;
        Deque<BlockPos> next = new ArrayDeque<>(List.of(trunk));
        while (!next.isEmpty()) {
            BlockPos from = next.remove();
            BlockState log = level.getBlockState(from);
            for (BlockPos pos : BlockPos.betweenClosed(from.offset(-1, -1, -1), from.offset(1, 1, 1))) {
                BlockState state = level.getBlockState(pos);
                if (isSameTree(log, state) && pos.getY() > trunk.getY() && logs.size() < MOST_LOGS && logs.add(pos.immutable())) {
                    next.add(pos.immutable());
                }
                grows |= state.getBlock() instanceof LeavesBlock && !state.getValue(LeavesBlock.PERSISTENT);
            }
        }
        return grows ? logs : Set.of();
    }

    private static boolean isSameTree(BlockState log, BlockState other) {
        return other.is(log.getBlock()) || other.is(BlockTags.LOGS) && (log.is(STRUCK) || other.is(STRUCK));
    }
}
