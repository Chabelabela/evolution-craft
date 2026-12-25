package io.github.chabelabela.evolutioncraft.test;

import static io.github.chabelabela.evolutioncraft.test.Players.assertState;
import static io.github.chabelabela.evolutioncraft.test.Players.discovery;

import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.tribe.Tribe;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.Set;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.SavedDataStorage;

final class TribesTest {
    static void everyoneFoundsTheirOwnTribe(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        helper.assertValueEqual(Tribes.of(one).players(), Set.of(one.getUUID()), "the first player's tribe");
        helper.assertValueEqual(Tribes.of(other).players(), Set.of(other.getUUID()), "the second player's tribe");
        Players.leaveAndSucceed(helper, one, other);
    }

    static void joiningMovesAPlayer(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        Tribe before = Tribes.of(one);
        Tribes.join(one, Tribes.of(other));
        helper.assertValueEqual(Tribes.of(one), Tribes.of(other), "the tribe of both");
        helper.assertValueEqual(Tribes.of(one).players(), Set.of(one.getUUID(), other.getUUID()), "players in it");
        helper.assertValueEqual(before.players(), Set.of(), "players in the tribe they left");
        Players.leaveAndSucceed(helper, one, other);
    }

    static void tribesAreSavedWithWhatTheyKnow(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        MinecraftServer server = helper.getLevel().getServer();
        server.getDataStorage().saveAndJoin(); // The first save always works. What changes after it has to be saved too

        Tribes.join(one, Tribes.of(other));
        Players.learn(one, "sharp_edge", "carried_fire");
        Knowledge.discover(one, discovery("kindling"));
        Knowledge.discover(one, discovery("hides"));
        Knowledge.tell(one);
        Knowledge.think(one, discovery("kindling"), 3);
        var knowledge = Knowledge.of(one).tribe();
        assertState(helper, one, "kindling", DiscoveryState.TOLD);
        server.getDataStorage().saveAndJoin();

        var file = new SavedDataStorage(server.getWorldPath(LevelResource.DATA), server.getFixerUpper(), server.registryAccess());
        Tribe loaded = file.get(Tribes.TYPE).of(one.getUUID());
        helper.assertValueEqual(loaded.players(), Set.of(one.getUUID(), other.getUUID()), "players after loading");
        helper.assertValueEqual(Knowledge.of(loaded), knowledge, "knowledge after loading");
        helper.assertValueEqual(Knowledge.of(loaded).ideas().firstEntry().getKey(), discovery("kindling"), "the idea it heard first");
        Players.leaveAndSucceed(helper, one, other);
    }
}
