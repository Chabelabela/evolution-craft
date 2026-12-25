package io.github.chabelabela.evolutioncraft.knowledge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;

/** Everything the knowledge part registers. */
public final class KnowledgeContent {
    private KnowledgeContent() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(NewDatapackRegistryEvent.class, event -> event.worldRegistry(Discovery.REGISTRY, Discovery.CODEC, Discovery.CODEC));
    }
}
