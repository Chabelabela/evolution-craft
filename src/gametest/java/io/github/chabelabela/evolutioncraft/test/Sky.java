package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.DayTime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Turns the clock and makes rain. Only for tests that do so within a single tick, see {@link GameTests}. */
final class Sky {
    private Sky() {
    }

    /** As if everyone had slept for this long. */
    static void pass(GameTestHelper helper, int ticks) {
        ServerLevel level = helper.getLevel();
        level.getServer().clockManager().addTicks(level.registryAccess().getOrThrow(WorldClocks.OVERWORLD), ticks);
    }

    /** And then this block notices it. */
    static void pass(GameTestHelper helper, int ticks, BlockPos pos) {
        pass(helper, ticks);
        tick(helper, pos, helper.getBlockEntity(pos, BlockEntity.class));
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> void tick(GameTestHelper helper, BlockPos pos, T entity) {
        BlockState state = helper.getBlockState(pos);
        BlockEntityTicker<T> ticker = ((EntityBlock) state.getBlock()).getTicker(helper.getLevel(), state, (BlockEntityType<T>) entity.getType());
        if (ticker != null) {
            ticker.tick(helper.getLevel(), helper.absolutePos(pos), state, entity);
        }
    }

    /** Goes on to the next time that it's this time of day. */
    static void passUntil(GameTestHelper helper, int time) {
        pass(helper, Math.floorMod(time - DayTime.now(helper.getLevel()), DayTime.DAY));
    }

    /** The world of the tests is a desert, where it never rains. */
    static void setBiome(GameTestHelper helper, ResourceKey<Biome> biome) {
        FillBiomeCommand.fill(helper.getLevel(), helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(4, 4, 4)),
                helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(biome));
    }

    static void rain(GameTestHelper helper, boolean raining) {
        helper.getLevel().setRainLevel(raining ? 1 : 0);
    }
}
