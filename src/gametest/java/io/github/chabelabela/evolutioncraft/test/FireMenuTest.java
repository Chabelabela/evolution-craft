package io.github.chabelabela.evolutioncraft.test;

import static io.github.chabelabela.evolutioncraft.test.Pits.PIT;

import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FireMenu;
import io.github.chabelabela.evolutioncraft.fire.FireMenu.Whose;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.tribe.Home;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

final class FireMenuTest {
    static void whatYouTellAtHomeTheWholeTribeKnows(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
        ServerPlayer friend = Players.join(helper);
        Tribes.join(friend, Tribes.of(player));
        ServerPlayer stranger = Players.join(helper);
        Knowledge.discover(player, Players.discovery("sharp_edge"));
        sitDown(helper, player, PIT, Whose.OURS);
        press(player, FireMenu.TELL);
        Players.assertState(helper, friend, "sharp_edge", DiscoveryState.KNOWN);
        helper.assertValueEqual(Players.linesAboveTheHotbar(friend), List.of("message.evolutioncraft.told"), "what the friend sees");
        Knowledge.discover(player, Players.discovery("hand_axe"));
        Knowledge.discover(player, Players.discovery("cord"));
        press(player, FireMenu.TELL);
        press(player, FireMenu.TELL); // there's nothing left to tell
        helper.assertValueEqual(Players.linesAboveTheHotbar(friend), List.of("message.evolutioncraft.told", "message.evolutioncraft.told.several"), "what the friend sees");
        helper.assertValueEqual(Players.linesAboveTheHotbar(stranger), List.of(), "what somebody from another tribe sees");
        helper.assertFalse(Players.linesAboveTheHotbar(player).contains("message.evolutioncraft.told"), "Nobody has to be told what they said themselves");
        Players.leaveAndSucceed(helper, player, friend, stranger);
    }

    static void nobodyTellsStoriesAtAFireThatOnlyGlows(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.light(helper, player);
        Knowledge.discover(player, Players.discovery("sharp_edge"));
        sitDown(helper, player, PIT, Whose.OURS);
        press(player, FireMenu.TELL);
        Players.assertState(helper, player, "sharp_edge", DiscoveryState.YOURS);
        Players.leaveAndSucceed(helper, player);
    }

    static void anotherFireCanBecomeTheHome(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.light(helper, player);
        BlockPos next = PIT.east(2);
        helper.setBlock(next, FireContent.FIRE_PIT.get());
        Knowledge.discover(player, Players.discovery("sharp_edge"));
        sitDown(helper, player, next, Whose.NOBODYS);
        press(player, FireMenu.TELL);
        Players.assertState(helper, player, "sharp_edge", DiscoveryState.YOURS);
        press(player, FireMenu.MAKE_HOME);
        helper.assertValueEqual(Home.of(Tribes.of(player)), Optional.of(new GlobalPos(helper.getLevel().dimension(), helper.absolutePos(next))), "home");
        sitDown(helper, player, next, Whose.OURS);
        Players.leaveAndSucceed(helper, player);
    }

    static void theHomeOfOthersStaysTheirs(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
        ServerPlayer stranger = Players.join(helper);
        stranger.snapTo(player.position());
        Knowledge.discover(stranger, Players.discovery("sharp_edge"));
        sitDown(helper, stranger, PIT, Whose.SOMEBODYS);
        press(stranger, FireMenu.TELL);
        press(stranger, FireMenu.MAKE_HOME);
        Players.assertState(helper, stranger, "sharp_edge", DiscoveryState.YOURS);
        helper.assertValueEqual(Home.of(Tribes.of(stranger)), Optional.empty(), "home of the stranger");
        sitDown(helper, player, PIT, Whose.OURS);
        Players.leaveAndSucceed(helper, player, stranger);
    }

    static void onlyAnEmptyHandSitsDown(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.click(helper, player, CraftingContent.HAND_AXE.toStack());
        helper.assertFalse(player.containerMenu instanceof FireMenu, "Somebody with an axe in the hand wants to do something else");
        sitDown(helper, player, PIT, Whose.NOBODYS);
        helper.destroyBlock(PIT);
        helper.assertFalse(player.containerMenu.stillValid(player), "The fire pit is gone");
        Players.leaveAndSucceed(helper, player);
    }

    private static void sitDown(GameTestHelper helper, ServerPlayer player, BlockPos pit, Whose whose) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        Players.click(helper, player, pit, new Vec3(0.5, 0.3, 0.5), Direction.UP);
        if (!(player.containerMenu instanceof FireMenu menu)) {
            throw helper.assertionException("No menu has opened");
        }
        helper.assertValueEqual(menu.whose(), whose, "whose fire it is");
    }

    private static void press(ServerPlayer player, int button) {
        player.connection.handleContainerButtonClick(new ServerboundContainerButtonClickPacket(player.containerMenu.containerId, button));
    }
}
