package io.github.chabelabela.evolutioncraft.knowledge;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent.AdvancementProgressEvent;

/** Notices when a discovery happens. The hidden advancement knowledge/(name) says when that is, so most discoveries need no code. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class DiscoveryWatcher {
    private static final String FOLDER = "knowledge/";

    private DiscoveryWatcher() {
    }

    // AdvancementEarnEvent would be the obvious one, but it never comes for hidden advancements
    @SubscribeEvent
    static void notice(AdvancementProgressEvent event) {
        Identifier advancement = event.getAdvancement().id();
        if (event.getProgressType() != AdvancementProgressEvent.ProgressType.GRANT || !event.getAdvancementProgress().isDone()
                || !advancement.getPath().startsWith(FOLDER)) {
            return;
        }
        ServerPlayer player = event.getEntity();
        ResourceKey<Discovery> discovery = ResourceKey.create(Discovery.REGISTRY, advancement.withPath(path -> path.substring(FOLDER.length())));
        if (!player.registryAccess().lookupOrThrow(Discovery.REGISTRY).containsKey(discovery)) {
            return;
        }
        // Always taken back: it may have come too early, or the player may die before they tell anyone. Then it has to happen again
        for (String criterion : event.getAdvancementProgress().getCompletedCriteria()) {
            player.getAdvancements().revoke(event.getAdvancement(), criterion);
        }
        Knowledge.discover(player, discovery);
    }
}
