package io.github.chabelabela.evolutioncraft.animals;

import io.github.chabelabela.evolutioncraft.fire.FirePits;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** At night, wild wolves come to dead animals and eat from them. Where there's only blood left, they look around and go away again. */
final class SmellBlood extends Goal {
    private static final int SMELLS = 48;
    private static final int TICKS_BETWEEN_LOOKS = 40;
    private static final int GIVES_UP_AFTER = 1200;
    private static final int HAS_SNIFFED = 1200;
    private final Wolf wolf;
    private @Nullable AnimalBody body;
    private @Nullable Vec3 place;
    private int wait;
    private int walked;

    SmellBlood(Wolf wolf) {
        this.wolf = wolf;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private boolean isHungry() {
        return !this.wolf.isTame() && this.wolf.getTarget() == null && DayTime.isNight(this.wolf.level());
    }

    @Override
    public boolean canUse() {
        if (!this.isHungry() || --this.wait > 0) {
            return false;
        }
        this.wait = reducedTickDelay(TICKS_BETWEEN_LOOKS);
        ServerLevel level = getServerLevel(this.wolf);
        this.body = level.getEntitiesOfClass(AnimalBody.class, this.wolf.getBoundingBox().inflate(SMELLS),
                        body -> body.hasMeat() && body.closerThan(this.wolf, SMELLS) && isInTheDark(level, body.blockPosition()))
                .stream().min(Comparator.comparingDouble(this.wolf::distanceToSqr)).orElse(null);
        this.place = this.body != null ? this.body.position()
                : Blood.nearest(level, this.wolf.blockPosition(), SMELLS).filter(pos -> isInTheDark(level, pos)).map(Vec3::atBottomCenterOf).orElse(null);
        return this.place != null;
    }

    /** They'd only run to and fro in front of a fire. */
    private static boolean isInTheDark(ServerLevel level, BlockPos pos) {
        return FirePits.nearestBurning(level, pos, AfraidOfFire.NOTICES_FROM).isEmpty();
    }

    @Override
    public void start() {
        this.walked = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return this.place != null && this.isHungry() && (this.body == null || this.body.isAlive() && this.body.hasMeat());
    }

    @Override
    public void stop() {
        this.wolf.getNavigation().stop();
        this.body = null;
        this.place = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        Vec3 to = this.body == null ? this.place : this.body.position(); // somebody may drag it away
        if (to == null) {
            return;
        }
        this.wolf.getLookControl().setLookAt(to.x, to.y, to.z);
        double reach = 1.5 + (this.body == null ? 0 : this.body.getBbWidth() / 2);
        if (this.wolf.distanceToSqr(to) > reach * reach) {
            if (this.walked++ % 20 == 0) {
                this.wolf.getNavigation().moveTo(to.x, to.y, to.z, 1);
            }
            if (this.walked > GIVES_UP_AFTER) {
                this.leaveAlone();
            }
            return;
        }
        this.wolf.getNavigation().stop();
        if (this.body == null) {
            this.leaveAlone();
        } else {
            this.body.letEat(this.wolf);
        }
    }

    private void leaveAlone() {
        this.wait = reducedTickDelay(HAS_SNIFFED);
        this.place = null;
    }
}
