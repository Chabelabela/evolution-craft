package io.github.chabelabela.evolutioncraft.animals;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** It turns to you and trumpets, and then it runs in a straight line, past you. Whoever steps aside in time isn't hit. Afterwards it has to catch its breath. */
final class Charge extends Goal {
    private static final int WARNING = 30;
    private static final int RESTING = 40;
    private static final int LONGEST_RUN = 60;
    private static final double SPEED = 1.9;
    private static final double PAST_YOU = 5;
    private static final double FARTHEST = 20;
    private final Mammoth mammoth;
    /** Below 0 it warns, then it runs. */
    private int ticks;
    private int rest;
    private boolean hasHit;

    Charge(Mammoth mammoth) {
        this.mammoth = mammoth;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mammoth.getTarget();
        return target != null && target.isAlive();
    }

    /** Once it runs, it runs to the end. */
    @Override
    public boolean canContinueToUse() {
        return this.canUse() || this.ticks >= 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.rest = 0;
        this.warn();
    }

    @Override
    public void stop() {
        this.mammoth.setMood(Mammoth.Mood.CALM);
        this.mammoth.getNavigation().stop();
    }

    private void warn() {
        this.ticks = -WARNING;
        this.hasHit = false;
        this.mammoth.getNavigation().stop();
        this.mammoth.setMood(Mammoth.Mood.WARNING);
        this.mammoth.makeSound(AnimalsContent.MAMMOTH_WARNING.get());
    }

    @Override
    public void tick() {
        LivingEntity target = this.mammoth.getTarget();
        if (this.rest > 0) {
            if (--this.rest == 0) {
                this.ticks = -1; // so that it can end here
                if (target != null) {
                    this.warn();
                }
            }
        } else if (this.ticks < 0) {
            if (target != null) {
                this.turnTo(target);
            }
            if (++this.ticks == 0 && target != null) {
                this.run(target);
            }
        } else {
            if (!this.hasHit && target != null && this.mammoth.getBoundingBox().inflate(0.3).intersects(target.getBoundingBox())) {
                this.hasHit = true;
                this.mammoth.doHurtTarget(getServerLevel(this.mammoth), target);
            }
            if (++this.ticks > LONGEST_RUN || this.mammoth.getNavigation().isDone()) {
                this.rest = RESTING;
                this.mammoth.setMood(Mammoth.Mood.CALM);
                this.mammoth.getNavigation().stop();
            }
        }
    }

    private void turnTo(LivingEntity target) {
        this.mammoth.getLookControl().setLookAt(target, 30, 30);
        Vec3 to = target.position().subtract(this.mammoth.position());
        float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
        this.mammoth.setYRot(Mth.approachDegrees(this.mammoth.getYRot(), yaw, 8));
        this.mammoth.setYBodyRot(this.mammoth.getYRot());
    }

    private void run(LivingEntity target) {
        Vec3 way = target.position().subtract(this.mammoth.position()).multiply(1, 0, 1);
        double far = Math.min(way.length() + PAST_YOU, FARTHEST);
        Vec3 to = this.mammoth.position().add(way.normalize().scale(far));
        this.mammoth.setMood(Mammoth.Mood.CHARGING);
        this.mammoth.getNavigation().moveTo(to.x, target.getY(), to.z, SPEED);
    }
}
