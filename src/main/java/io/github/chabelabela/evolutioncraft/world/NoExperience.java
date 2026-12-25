package io.github.chabelabela.evolutioncraft.world;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.world.entity.ExperienceOrb;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** Mobs, blocks, breeding, fishing and bottles all give experience as orbs, so without orbs there's none. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class NoExperience {
    private NoExperience() {
    }

    @SubscribeEvent
    static void keepOrbsOut(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ExperienceOrb) {
            event.setCanceled(true);
        }
    }
}
