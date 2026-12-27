package io.github.chabelabela.evolutioncraft.tribe;

import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Where a tribe lives: the place of its fire. A tribe has none until it lights its first one, and keeps it even if that fire pit is gone. */
public final class Home {
    /** Everything this near counts as lived in. */
    public static final int RADIUS = 48;

    private Home() {
    }

    public static Optional<GlobalPos> of(Tribe tribe) {
        return tribe.getExistingData(TribeContent.HOME);
    }

    public static void move(Tribe tribe, GlobalPos to) {
        tribe.setData(TribeContent.HOME, to);
    }

    /** The tribe that has its home exactly here. */
    public static Optional<Tribe> livingAt(MinecraftServer server, GlobalPos pos) {
        return Tribes.all(server).filter(tribe -> of(tribe).filter(pos::equals).isPresent()).findFirst();
    }

    /** Whether this player is near this place. */
    public static boolean isNear(ServerPlayer player, GlobalPos home) {
        return player.level().dimension() == home.dimension() && player.blockPosition().closerThan(home.pos(), RADIUS + 0.5);
    }
}
