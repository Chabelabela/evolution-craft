package io.github.chabelabela.evolutioncraft.survival;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.fire.FirePits;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.jspecify.annotations.Nullable;

/** Wild wolves stay 10 blocks away from a burning fire, even when they're after somebody who sits at it. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class AfraidOfFire extends Goal {
    /** They run nearly 3 blocks between two looks, so they have to turn round before it's 10. */
    private static final int NOTICES_FROM = 14;
    private static final int TICKS_BETWEEN_LOOKS = 10;
    /** Before biting and strolling, but after floating, panicking and sitting. */
    private static final int PRIORITY = 3;
    private final Wolf wolf;
    private int wait;
    private @Nullable Path away;

    private AfraidOfFire(Wolf wolf) {
        this.wolf = wolf;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @SubscribeEvent
    static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Wolf wolf && !event.getLevel().isClientSide()) {
            wolf.goalSelector.addGoal(PRIORITY, new AfraidOfFire(wolf));
        }
    }

    @Override
    public boolean canUse() {
        if (this.wolf.isTame() || --this.wait > 0) {
            return false;
        }
        Vec3 fire = FirePits.nearestBurning(getServerLevel(this.wolf), this.wolf.blockPosition(), NOTICES_FROM).map(Vec3::atBottomCenterOf).orElse(null);
        if (fire == null) {
            this.wait = reducedTickDelay(TICKS_BETWEEN_LOOKS);
            return false;
        }
        Vec3 to = LandRandomPos.getPosAway(this.wolf, 16, 7, fire);
        if (to == null || to.distanceToSqr(fire) <= this.wolf.distanceToSqr(fire)) {
            return false;
        }
        this.away = this.wolf.getNavigation().createPath(to.x, to.y, to.z, 0);
        return this.away != null;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.wolf.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.wolf.getNavigation().moveTo(this.away, 1.3);
    }
}
