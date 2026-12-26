package io.github.chabelabela.evolutioncraft.knowledge;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;

/** What a player can use may have changed. This also comes when they enter the world, and when they wake up after dying. */
public final class KnowledgeChangedEvent extends Event {
    private final ServerPlayer player;

    KnowledgeChangedEvent(ServerPlayer player) {
        this.player = player;
    }

    public ServerPlayer player() {
        return this.player;
    }
}
