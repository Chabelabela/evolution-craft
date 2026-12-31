package io.github.chabelabela.evolutioncraft.animals;

import io.github.chabelabela.evolutioncraft.world.DayTime;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.wolf.Wolf;
import org.jspecify.annotations.Nullable;

/** As long as it's night, wild wolves go for whoever they see. */
final class HuntAtNight<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
    private static final int SEES = 24;
    private final Wolf wolf;

    HuntAtNight(Wolf wolf, Class<T> prey, TargetingConditions.@Nullable Selector selector) {
        super(wolf, prey, 10, true, false, selector);
        this.wolf = wolf;
    }

    private boolean isHunting() {
        return !this.wolf.isTame() && !this.wolf.isBaby() && DayTime.isNight(this.wolf.level());
    }

    @Override
    protected double getFollowDistance() {
        return SEES;
    }

    @Override
    public boolean canUse() {
        return this.isHunting() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return this.isHunting() && super.canContinueToUse();
    }

    /** An animal that has hunted somebody is angry with them for a while. When it gets light, it lets go at once. */
    @Override
    public void stop() {
        super.stop();
        if (!DayTime.isNight(this.wolf.level())) {
            this.wolf.stopBeingAngry();
        }
    }
}
