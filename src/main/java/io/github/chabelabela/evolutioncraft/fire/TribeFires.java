package io.github.chabelabela.evolutioncraft.fire;

import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.tribe.Home;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** What a tribe has to do with its fires: which of them is its home, and what they teach. */
final class TribeFires {
    /** This near to the old one, a new fire pit takes the place of a home that was destroyed. */
    private static final int SAME_PLACE = 8;

    private TribeFires() {
    }

    /** A player has lit this one. Their tribe lives at the first one. */
    static void lit(ServerPlayer player, GlobalPos pos) {
        if (Home.of(Tribes.of(player)).isEmpty()) {
            makeHome(player, pos);
        }
    }

    /** A player has put down a new one. */
    static void built(ServerPlayer player, GlobalPos pos) {
        Home.of(Tribes.of(player))
                .filter(home -> home.dimension() == pos.dimension() && home.pos().closerThan(pos.pos(), SAME_PLACE + 0.5) && !(player.level().getBlockEntity(home.pos()) instanceof FirePit))
                .ifPresent(home -> makeHome(player, pos));
    }

    /** From now on, the player's tribe lives here. Says whether that worked: not where somebody else lives. */
    static boolean makeHome(ServerPlayer player, GlobalPos pos) {
        if (Home.livingAt(player.level().getServer(), pos).isPresent()) {
            return false;
        }
        Home.move(Tribes.of(player), pos);
        player.sendOverlayMessage(Component.translatable("message.evolutioncraft.home"));
        return true;
    }

    /** Whoever lives at this fire has seen how it lives. */
    static void livedThroughTheNight(ServerLevel level, GlobalPos pos) {
        Home.livingAt(level.getServer(), pos).stream()
                .flatMap(tribe -> tribe.playersOnline(level.getServer()))
                .filter(player -> Home.isNear(player, pos))
                .forEach(player -> Knowledge.discover(player, Discovery.KINDLING));
    }
}
