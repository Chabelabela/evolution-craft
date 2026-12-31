package io.github.chabelabela.evolutioncraft.animals;

import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jspecify.annotations.Nullable;

/** When all the others are too far away, it goes to the nearest of them. */
final class StayWithTheHerd extends Goal {
    private static final int SEES = 32;
    private static final int TOO_FAR = 10;
    private static final int CLOSE_ENOUGH = 6;
    private static final int TICKS_BETWEEN_LOOKS = 100;
    private final Mammoth mammoth;
    private @Nullable Mammoth nearest;
    private int wait;

    StayWithTheHerd(Mammoth mammoth) {
        this.mammoth = mammoth;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (--this.wait > 0) {
            return false;
        }
        this.wait = reducedTickDelay(TICKS_BETWEEN_LOOKS);
        this.nearest = this.mammoth.herd(SEES).stream().min(Comparator.comparingDouble(this.mammoth::distanceToSqr)).orElse(null);
        return this.nearest != null && !this.nearest.closerThan(this.mammoth, TOO_FAR);
    }

    @Override
    public boolean canContinueToUse() {
        return this.nearest != null && this.nearest.isAlive() && !this.nearest.closerThan(this.mammoth, CLOSE_ENOUGH) && !this.mammoth.getNavigation().isDone();
    }

    @Override
    public void start() {
        if (this.nearest != null) {
            this.mammoth.getNavigation().moveTo(this.nearest, 1);
        }
    }

    @Override
    public void stop() {
        this.mammoth.getNavigation().stop();
        this.nearest = null;
    }
}
