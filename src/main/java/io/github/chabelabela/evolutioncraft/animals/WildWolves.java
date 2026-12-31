package io.github.chabelabela.evolutioncraft.animals;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** What we teach wolves. They ask themselves anew each time whether they're wild, because they can be tamed. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class WildWolves {
    private WildWolves() {
    }

    @SubscribeEvent
    static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Wolf wolf && !event.getLevel().isClientSide()) {
            // Before biting and strolling, but after floating, panicking and sitting
            wolf.goalSelector.addGoal(3, new AfraidOfFire(wolf));
            wolf.goalSelector.addGoal(6, new SmellBlood(wolf));
            // After fighting back
            wolf.targetSelector.addGoal(4, new HuntAtNight<>(wolf, Player.class, null));
            wolf.targetSelector.addGoal(5, new HuntAtNight<>(wolf, Animal.class, Wolf.PREY_SELECTOR));
        }
    }
}
