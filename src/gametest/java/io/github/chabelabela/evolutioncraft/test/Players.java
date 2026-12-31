package io.github.chabelabela.evolutioncraft.test;

import com.mojang.authlib.GameProfile;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.tribe.Tribe;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.SavedDataStorage;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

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
        player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket()); // nothing can hurt them before that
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

    /** A right-click with what's in the main hand, on a point of the block that's measured from its lowest corner. */
    static void click(GameTestHelper helper, ServerPlayer player, BlockPos block, Vec3 point, Direction side) {
        BlockPos pos = helper.absolutePos(block);
        BlockHitResult hit = new BlockHitResult(Vec3.atLowerCornerOf(pos).add(point), side, pos, false);
        player.gameMode.useItemOn(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
    }

    /** Every line that has been shown above this player's hotbar, by its name in the language file. */
    static List<String> linesAboveTheHotbar(ServerPlayer player) {
        return ((EmbeddedChannel) player.connection.getConnection().channel()).outboundMessages().stream()
                .filter(packet -> packet instanceof ClientboundSystemChatPacket(Component _, boolean overlay) && overlay)
                .map(packet -> ((TranslatableContents) ((ClientboundSystemChatPacket) packet).content().getContents()).getKey())
                .toList();
    }

    /** The player's tribe, as it comes back when the world is closed and opened again. */
    static Tribe savedAndLoadedTribe(GameTestHelper helper, ServerPlayer player) {
        return savedAndLoaded(helper, Tribes.TYPE).of(player.getUUID());
    }

    /** Something that's saved with the world, as it comes back when the world is closed and opened again. */
    static <T extends SavedData> T savedAndLoaded(GameTestHelper helper, SavedDataType<T> type) {
        MinecraftServer server = helper.getLevel().getServer();
        server.getDataStorage().saveAndJoin();
        return new SavedDataStorage(server.getWorldPath(LevelResource.DATA), server.getFixerUpper(), server.registryAccess()).get(type);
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
