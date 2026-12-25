package io.github.chabelabela.evolutioncraft.test;

import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HINTED;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.KNOWN;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.TOLD;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.YOURS;
import static io.github.chabelabela.evolutioncraft.test.Players.assertState;

import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;

final class CommandsTest {
    static void anIdeaCanBeTriedOutFromBeginningToEnd(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        String name = player.getGameProfile().name();
        assertFails(helper, "discover evolutioncraft:kindling " + name); // something it needs is missing
        run(helper, "discover evolutioncraft:sharp_edge " + name);
        run(helper, "learn evolutioncraft:carried_fire " + name);
        run(helper, "discover evolutioncraft:kindling " + name);
        assertState(helper, player, "kindling", YOURS);
        assertFails(helper, "think evolutioncraft:kindling 1 " + name); // nobody has told the tribe

        run(helper, "tell " + name);
        assertState(helper, player, "sharp_edge", KNOWN);
        assertState(helper, player, "kindling", TOLD);
        assertFails(helper, "tell " + name); // nothing left to tell

        run(helper, "think evolutioncraft:kindling 3 " + name);
        assertState(helper, player, "kindling", TOLD);
        run(helper, "think evolutioncraft:kindling 1 " + name);
        assertState(helper, player, "kindling", KNOWN);
        assertFails(helper, "learn evolutioncraft:kindling " + name);
        Players.leaveAndSucceed(helper, player);
    }

    static void aTribeCanLearnEverythingAtOnce(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        run(helper, "learn everything " + player.getGameProfile().name());
        player.registryAccess().lookupOrThrow(Discovery.REGISTRY).registryKeySet()
                .forEach(discovery -> assertState(helper, player, discovery.identifier().getPath(), KNOWN));
        Players.leaveAndSucceed(helper, player);
    }

    static void aPlayerCanBeMovedToAnotherTribe(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        String join = "join " + one.getGameProfile().name() + " " + other.getGameProfile().name();
        run(helper, join);
        helper.assertValueEqual(Tribes.of(one), Tribes.of(other), "the tribe of both");
        assertFails(helper, join);
        Players.leaveAndSucceed(helper, one, other);
    }

    static void theyAreOnlyForOperators(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        assertFails(helper, "learn evolutioncraft:sharp_edge", player.createCommandSourceStack());
        assertState(helper, player, "sharp_edge", HINTED);
        Players.leaveAndSucceed(helper, player);
    }

    private static void run(GameTestHelper helper, String command) {
        helper.assertTrue(works(helper, command, operator(helper)), "/evolutioncraft " + command + " doesn't work");
    }

    private static void assertFails(GameTestHelper helper, String command) {
        assertFails(helper, command, operator(helper));
    }

    private static void assertFails(GameTestHelper helper, String command, CommandSourceStack source) {
        helper.assertFalse(works(helper, command, source), "/evolutioncraft " + command + " works, but shouldn't");
    }

    private static boolean works(GameTestHelper helper, String command, CommandSourceStack source) {
        var worked = new AtomicBoolean();
        helper.getLevel().getServer().getCommands()
                .performPrefixedCommand(source.withCallback((success, result) -> worked.set(success)), "evolutioncraft " + command);
        return worked.get();
    }

    private static CommandSourceStack operator(GameTestHelper helper) {
        return helper.getLevel().getServer().createCommandSourceStack();
    }
}
