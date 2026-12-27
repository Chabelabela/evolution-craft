package io.github.chabelabela.evolutioncraft.fire;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.Nullable;

/** What lightning leaves of a log. After a day it's only charred. */
public final class SmoulderingLogBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public SmoulderingLogBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.Y).setValue(LIT, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, LIT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SmoulderingLog(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!state.getValue(LIT)) {
            return null;
        }
        return createTickerHelper(type, FireContent.SMOULDERING_LOG_ENTITY.get(), level instanceof ServerLevel serverLevel
                ? (same, pos, now, log) -> log.passTime(serverLevel)
                : SmoulderingLog::smoke);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        if (random.nextInt(16) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS,
                    0.5F + random.nextFloat(), 0.4F + 0.5F * random.nextFloat(), false);
        }
        Direction side = Direction.getRandom(random);
        if (!level.getBlockState(pos.relative(side)).isSolidRender()) {
            level.addParticle(random.nextInt(4) == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.SMOKE,
                    pos.getX() + 0.5 + place(side.getStepX(), random), pos.getY() + 0.5 + place(side.getStepY(), random), pos.getZ() + 0.5 + place(side.getStepZ(), random),
                    0, 0.01, 0);
        }
    }

    /** Just outside of the side it comes from, and anywhere on it. */
    private static double place(int step, RandomSource random) {
        return step == 0 ? random.nextDouble() - 0.5 : 0.55 * step;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return RotatedPillarBlock.rotatePillar(state, rotation);
    }
}
