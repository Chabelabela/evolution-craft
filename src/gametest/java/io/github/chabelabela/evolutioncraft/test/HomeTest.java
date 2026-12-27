package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.tribe.Home;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class HomeTest {
    private static final BlockPos NEXT_TO_IT = Pits.PIT.east();
    private static final BlockPos TOO_FAR_AWAY = Pits.PIT.east(9);

    static void theFirstFireIsTheHome(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        helper.assertValueEqual(Home.of(Tribes.of(player)), Optional.empty(), "home before there's a fire");
        Pits.light(helper, player);
        assertHome(helper, player, Pits.PIT);
        helper.assertValueEqual(Home.of(Players.savedAndLoadedTribe(helper, player)), Home.of(Tribes.of(player)), "home after saving and loading");
        helper.setBlock(NEXT_TO_IT, FireContent.FIRE_PIT.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, FireContent.EMBER.toStack());
        Players.click(helper, player, NEXT_TO_IT, new Vec3(0.5, 0.3, 0.5), Direction.UP);
        helper.assertBlockProperty(NEXT_TO_IT, FirePitBlock.FIRE, Stage.GLOWING);
        assertHome(helper, player, Pits.PIT); // the second fire is only a fire
        ServerPlayer other = Players.join(helper);
        Sky.pass(helper, DayTime.DAY, Pits.PIT);
        Pits.light(helper, other);
        helper.assertValueEqual(Home.of(Tribes.of(other)), Optional.empty(), "home of somebody who lights the fire of another tribe");
        Players.leaveAndSucceed(helper, player, other);
    }

    static void theWholeTribeHearsWhereItLives(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        ServerPlayer friend = Players.join(helper);
        Tribes.join(friend, Tribes.of(player));
        ServerPlayer stranger = Players.join(helper);
        Pits.light(helper, player);
        helper.assertValueEqual(Players.linesAboveTheHotbar(player), List.of("message.evolutioncraft.home"), "what whoever lit it sees");
        helper.assertValueEqual(Players.linesAboveTheHotbar(friend), List.of("message.evolutioncraft.home"), "what the friend sees");
        helper.assertValueEqual(Players.linesAboveTheHotbar(stranger), List.of(), "what somebody from another tribe sees");
        Players.leaveAndSucceed(helper, player, friend, stranger);
    }

    static void aNewFirePitTakesThePlaceOfALostOne(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.light(helper, player);
        build(helper, player, NEXT_TO_IT);
        assertHome(helper, player, Pits.PIT); // the old one is still there
        helper.destroyBlock(NEXT_TO_IT);
        helper.destroyBlock(Pits.PIT);
        assertHome(helper, player, Pits.PIT);
        ServerPlayer other = Players.join(helper);
        build(helper, other, NEXT_TO_IT);
        assertHome(helper, player, Pits.PIT); // somebody else's doesn't count
        helper.destroyBlock(NEXT_TO_IT);
        helper.setBlock(TOO_FAR_AWAY.below(), Blocks.STONE);
        build(helper, player, TOO_FAR_AWAY);
        assertHome(helper, player, Pits.PIT);
        helper.setBlock(TOO_FAR_AWAY, Blocks.AIR); // this is outside of the area that's cleaned up between tests
        helper.setBlock(TOO_FAR_AWAY.below(), Blocks.AIR);
        build(helper, player, NEXT_TO_IT);
        assertHome(helper, player, NEXT_TO_IT);
        Players.leaveAndSucceed(helper, player, other);
    }

    static void aFireThatLivesThroughTheNightTeachesHowItLives(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Players.learn(player, "sharp_edge", "carried_fire");
        ServerPlayer farAway = Players.join(helper);
        Tribes.join(farAway, Tribes.of(player));
        farAway.snapTo(helper.absoluteVec(new Vec3(Home.RADIUS + 5, 0, 2)));
        Sky.passUntil(helper, DayTime.DARK - 100); // the lightning only comes at sunset, so this is early enough
        burnTwoLogs(helper, player);
        Sky.passUntil(helper, DayTime.DAY - 100);
        Sky.pass(helper, 2, Pits.PIT);
        Players.assertState(helper, player, "kindling", DiscoveryState.HINTED);
        Sky.pass(helper, 200, Pits.PIT);
        Players.assertState(helper, player, "kindling", DiscoveryState.YOURS);
        Players.assertState(helper, farAway, "kindling", DiscoveryState.HINTED);
        Players.leaveAndSucceed(helper, player, farAway);
    }

    static void aFireThatWasLitAtNightDoesNot(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Players.learn(player, "sharp_edge", "carried_fire");
        Sky.passUntil(helper, DayTime.DARK + 100);
        burnTwoLogs(helper, player);
        Sky.passUntil(helper, 0);
        Sky.pass(helper, 2, Pits.PIT);
        Players.assertState(helper, player, "kindling", DiscoveryState.HINTED);
        Players.leaveAndSucceed(helper, player);
    }

    private static void burnTwoLogs(GameTestHelper helper, ServerPlayer player) {
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
    }

    private static void build(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
        player.setItemInHand(InteractionHand.MAIN_HAND, FireContent.FIRE_PIT_ITEM.toStack());
        Players.click(helper, player, pos.below(), new Vec3(0.5, 1, 0.5), Direction.UP);
        helper.assertBlockPresent(FireContent.FIRE_PIT.get(), pos);
    }

    private static void assertHome(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
        helper.assertValueEqual(Home.of(Tribes.of(player)), Optional.of(new GlobalPos(helper.getLevel().dimension(), helper.absolutePos(pos))), "home");
    }
}
