package io.github.chabelabela.evolutioncraft.fire;

import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.tribe.Home;
import io.github.chabelabela.evolutioncraft.tribe.Tribe;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** What a tribe has to do with its fires: which of them is its home, whether one is left, and what they teach. */
final class TribeFires {
    /** This near to the old one, a new fire pit takes the place of a home that was destroyed. */
    private static final int SAME_PLACE = 8;

    private TribeFires() {
    }

    /** A player has lit this one. Their tribe lives at the first one. */
    static void lit(ServerPlayer player, GlobalPos pos) {
        Tribe tribe = Tribes.of(player);
        Set<GlobalPos> fires = new HashSet<>(tribe.getData(FireContent.FIRES));
        fires.add(pos);
        tribe.setData(FireContent.FIRES, fires);
        if (Home.of(tribe).isEmpty()) {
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
        Tribes.of(player).playersOnline(player.level().getServer()).forEach(member -> member.sendOverlayMessage(Component.translatable("message.evolutioncraft.home")));
        return true;
    }

    /** Whether one of the fires that the tribe has lit is still alive. */
    static boolean isAnyAlive(MinecraftServer server, Tribe tribe) {
        Set<GlobalPos> fires = new HashSet<>(tribe.getData(FireContent.FIRES));
        fires.removeIf(pos -> !isAlive(server.getLevel(pos.dimension()), pos));
        tribe.setData(FireContent.FIRES, fires);
        return !fires.isEmpty();
    }

    private static boolean isAlive(ServerLevel level, GlobalPos pos) {
        if (level == null || !(level.getBlockEntity(pos.pos()) instanceof FirePit pit)) {
            return false;
        }
        pit.passTime(level); // nobody may have been near it for days
        return !pit.fire().isOut();
    }

    /** Whoever lives at this fire has seen how it lives. */
    static void livedThroughTheNight(ServerLevel level, GlobalPos pos) {
        Home.livingAt(level.getServer(), pos).stream()
                .flatMap(tribe -> tribe.playersOnline(level.getServer()))
                .filter(player -> Home.isNear(player, pos))
                .forEach(player -> Knowledge.discover(player, Discovery.KINDLING));
    }
}
