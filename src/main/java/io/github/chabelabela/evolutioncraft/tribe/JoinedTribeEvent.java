package io.github.chabelabela.evolutioncraft.tribe;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;

/** A player has moved from one tribe to another. The old one can still be read here, even if it has just lost its last player. */
public final class JoinedTribeEvent extends Event {
    private final ServerPlayer player;
    private final Tribe before;
    private final Tribe tribe;

    JoinedTribeEvent(ServerPlayer player, Tribe before, Tribe tribe) {
        this.player = player;
        this.before = before;
        this.tribe = tribe;
    }

    public ServerPlayer player() {
        return this.player;
    }

    public Tribe before() {
        return this.before;
    }

    public Tribe tribe() {
        return this.tribe;
    }
}
