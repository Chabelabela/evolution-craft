package io.github.chabelabela.evolutioncraft.fire;

import io.github.chabelabela.evolutioncraft.world.DayTime;
import io.github.chabelabela.evolutioncraft.world.PassingTime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Knows how long a log that lightning has struck goes on smouldering, and shows it from far away. */
public final class SmoulderingLog extends BlockEntity {
    static final int BURNS = DayTime.DAY;

    /** In passing time. Until the first tick we don't know. */
    private long burnsUntil;

    public SmoulderingLog(BlockPos pos, BlockState state) {
        super(FireContent.SMOULDERING_LOG_ENTITY.get(), pos, state);
    }

    void passTime(ServerLevel level) {
        long now = PassingTime.now(level);
        if (this.burnsUntil == 0) {
            this.burnsUntil = now + BURNS;
            this.setChanged();
        } else if (now >= this.burnsUntil) {
            level.setBlockAndUpdate(this.worldPosition, this.getBlockState().setValue(SmoulderingLogBlock.LIT, false));
        }
    }

    /** On the player's own computer. The smoke starts above the tree, because leaves would hold it back. */
    static void smoke(Level level, BlockPos pos, BlockState state, SmoulderingLog log) {
        RandomSource random = level.getRandom();
        if (random.nextInt(2) == 0) {
            level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true,
                    pos.getX() + random.nextDouble(), level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) + random.nextDouble(), pos.getZ() + random.nextDouble(),
                    0, 0.07, 0);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("burns_until", this.burnsUntil);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.burnsUntil = input.getLongOr("burns_until", 0);
    }
}
