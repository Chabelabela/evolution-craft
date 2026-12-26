package io.github.chabelabela.evolutioncraft.test;

import com.mojang.authlib.GameProfile;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;

/** Players who came into the world like real ones, only that nobody sits behind them. */
final class Players {
    private static int count;

    private Players() {
    }

    static ServerPlayer join(GameTestHelper helper) {
        var cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "Tester" + ++count), false);
        var player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), cookie.gameProfile(), cookie.clientInformation());
        var connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        helper.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(GameType.SURVIVAL); // the world of the tests is a creative one
        return player;
    }

    /** The end of a test with players. */
    static void leaveAndSucceed(GameTestHelper helper, ServerPlayer... players) {
        for (ServerPlayer player : players) {
            helper.getLevel().getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    static ResourceKey<Discovery> discovery(String name) {
        return ResourceKey.create(Discovery.REGISTRY, EvolutionCraft.id(name));
    }

    static void learn(ServerPlayer player, String... names) {
        for (String name : names) {
            Knowledge.learn(player, discovery(name));
        }
    }

    static void assertState(GameTestHelper helper, ServerPlayer player, String name, DiscoveryState expected) {
        helper.assertValueEqual(Knowledge.of(player).state(discovery(name)), expected, name);
    }
}
