package io.github.chabelabela.evolutioncraft.animals;

import io.github.chabelabela.evolutioncraft.world.DayTime;
import io.github.chabelabela.evolutioncraft.world.PassingTime;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Remembers since when this blood lies here. */
public final class Blood extends BlockEntity {
    private long spiltAt = -1;

    Blood(BlockPos pos, BlockState state) {
        super(AnimalsContent.BLOOD_ENTITY.get(), pos, state);
    }

    /** On this block if there's room on the ground, or else on none. */
    static void spill(ServerLevel level, BlockPos pos) {
        BlockState blood = AnimalsContent.BLOOD.get().defaultBlockState();
        BlockState there = level.getBlockState(pos);
        if (!there.is(blood.getBlock()) && there.canBeReplaced() && there.getFluidState().isEmpty() && blood.canSurvive(level, pos)) {
            level.setBlockAndUpdate(pos, blood);
            if (level.getBlockEntity(pos) instanceof Blood here) {
                here.spiltAt = PassingTime.now(level);
                here.setChanged();
            }
        }
    }

    static Optional<BlockPos> nearest(ServerLevel level, BlockPos pos, int radius) {
        return level.getPoiManager().findClosest(AnimalsContent.BLOODY_GROUND::is, pos, radius, PoiManager.Occupancy.ANY);
    }

    boolean isDry(ServerLevel level) {
        if (this.spiltAt < 0) { // put there by a command
            this.spiltAt = PassingTime.now(level);
            this.setChanged();
        }
        return PassingTime.now(level) - this.spiltAt >= DayTime.DAY;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("spilt_at", this.spiltAt);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.spiltAt = input.getLongOr("spilt_at", -1);
    }
}
