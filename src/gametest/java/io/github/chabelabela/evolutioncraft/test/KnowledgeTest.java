package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.knowledge.StillNeeded;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import io.github.chabelabela.evolutioncraft.world.WorldContent;
import java.util.List;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HIDDEN;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HINTED;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.KNOWN;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.TOLD;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.YOURS;
import static io.github.chabelabela.evolutioncraft.test.Players.assertState;
import static io.github.chabelabela.evolutioncraft.test.Players.discovery;

final class KnowledgeTest {
    static void whoeverJoinsIsLikeUs(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        ServerPlayer alone = Players.join(helper);
        for (ServerPlayer player : List.of(one, other, alone)) {
            Players.learn(player, "sharp_edge", "carried_fire");
        }
        Players.assertState(helper, one, "others_like_us", DiscoveryState.HINTED);
        Tribes.join(other, Tribes.of(one));
        Players.assertState(helper, one, "others_like_us", DiscoveryState.YOURS);
        Players.assertState(helper, other, "others_like_us", DiscoveryState.YOURS);
        Players.assertState(helper, alone, "others_like_us", DiscoveryState.HINTED);
        Players.leaveAndSucceed(helper, one, other, alone);
    }

    static void whoeverIsTogetherFromTheStartFindsOutWithTheFire(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        Tribes.join(other, Tribes.of(one));
        Players.learn(one, "sharp_edge");
        helper.assertFalse(Knowledge.untold(one).contains(Players.discovery("others_like_us")), "Not before they've understood fire");
        Players.learn(one, "carried_fire");
        Players.assertState(helper, one, "others_like_us", DiscoveryState.YOURS);
        Players.assertState(helper, other, "others_like_us", DiscoveryState.YOURS);
        Players.leaveAndSucceed(helper, one, other);
    }

    static void aNewPlayerHasOneHintAndTheFirstPage(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        assertState(helper, player, "awake", KNOWN);
        assertState(helper, player, "sharp_edge", HINTED);
        assertState(helper, player, "hand_axe", HIDDEN);
        helper.assertValueEqual(Knowledge.stillNeeded(player), new StillNeeded(10, true, 2, true), "what's needed to end the age");
        Players.leaveAndSucceed(helper, player);
    }

    static void whatOnePlayerTellsEveryoneInTheTribeKnows(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        Tribes.join(one, Tribes.of(other));
        helper.assertTrue(Knowledge.discover(one, discovery("sharp_edge")), "Sharp Edge didn't happen");
        assertState(helper, one, "sharp_edge", YOURS);
        assertState(helper, one, "hand_axe", HINTED);
        assertState(helper, other, "sharp_edge", HINTED);
        assertState(helper, other, "hand_axe", HIDDEN);
        Object shownBefore = shown(other);

        helper.assertValueEqual(Knowledge.tell(one), List.of(discovery("sharp_edge")), "what was told");
        assertState(helper, one, "sharp_edge", KNOWN);
        assertState(helper, other, "sharp_edge", KNOWN);
        assertState(helper, other, "hand_axe", HINTED);
        helper.assertValueEqual(Knowledge.stillNeeded(other), new StillNeeded(9, true, 1, true), "what's needed to end the age");
        helper.assertFalse(shown(other).equals(shownBefore), "The other player's Chronicle still shows what it did before");
        helper.assertValueEqual(shown(other), shown(one), "what both Chronicles show about the tribe");
        Players.leaveAndSucceed(helper, one, other);
    }

    static void joiningPoolsWhatBothTribesKnow(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        Players.learn(one, "sharp_edge", "carried_fire");
        Knowledge.discover(one, discovery("hides"));
        Knowledge.tell(one);
        Knowledge.discover(one, discovery("hand_axe"));
        Players.learn(other, "cord");
        Tribes.join(one, Tribes.of(other));
        for (ServerPlayer player : List.of(one, other)) {
            assertState(helper, player, "sharp_edge", KNOWN);
            assertState(helper, player, "cord", KNOWN);
            assertState(helper, player, "hides", TOLD);
        }
        assertState(helper, one, "hand_axe", YOURS); // nobody has told this yet
        assertState(helper, other, "hand_axe", HINTED);
        helper.assertValueEqual(shown(other), shown(one), "what both Chronicles show about the tribe");
        Players.leaveAndSucceed(helper, one, other);
    }

    static void dyingLosesOnlyWhatWasNotTold(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "sharp_edge");
        Knowledge.discover(player, discovery("cord"));
        assertState(helper, player, "cord", YOURS);

        ServerPlayer after = helper.getLevel().getServer().getPlayerList().respawn(player, false, Entity.RemovalReason.KILLED);
        assertState(helper, after, "sharp_edge", KNOWN);
        assertState(helper, after, "cord", HINTED);
        helper.assertTrue(Knowledge.discover(after, discovery("cord")), "Cord can't be discovered again");
        Players.leaveAndSucceed(helper, after);
    }

    static void leavingTheWorldKeepsWhatWasNotTold(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Knowledge.discover(player, discovery("sharp_edge"));
        var file = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, player.registryAccess());
        player.saveWithoutId(file);

        ServerPlayer back = Players.join(helper);
        assertState(helper, back, "sharp_edge", HINTED);
        back.load(TagValueInput.create(ProblemReporter.DISCARDING, player.registryAccess(), file.buildResult()));
        assertState(helper, back, "sharp_edge", YOURS);
        Players.leaveAndSucceed(helper, player, back);
    }

    static void eatingCookedMeatIsADiscovery(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        eat(player, Items.COOKED_BEEF);
        assertState(helper, player, "cooked_meat", HIDDEN); // too early, without Carried Fire

        Players.learn(player, "carried_fire");
        assertState(helper, player, "cooked_meat", HINTED);
        eat(player, Items.BEEF);
        eat(player, Items.COOKED_COD);
        assertState(helper, player, "cooked_meat", HINTED);
        eat(player, Items.COOKED_BEEF); // the time before didn't use it up
        assertState(helper, player, "cooked_meat", YOURS);
        Players.leaveAndSucceed(helper, player);
    }

    static void pickingUpRedOchreIsADiscovery(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "others_like_us", "kindling");
        pickUp(player, CraftingContent.LOOSE_STONE.get());
        assertState(helper, player, "hands_on_the_wall", HINTED);
        pickUp(player, WorldContent.RED_OCHRE_ITEM.get());
        assertState(helper, player, "hands_on_the_wall", YOURS);
        Players.leaveAndSucceed(helper, player);
    }

    /** What the server has sent to the player's own computer about their tribe. */
    private static Object shown(ServerPlayer player) {
        return player.getData(NeoForgeRegistries.ATTACHMENT_TYPES.getValue(EvolutionCraft.id("tribe_view")));
    }

    private static void eat(ServerPlayer player, Item food) {
        new ItemStack(food).finishUsingItem(player.level(), player);
    }

    private static void pickUp(ServerPlayer player, Item item) {
        player.getInventory().add(new ItemStack(item));
        player.inventoryMenu.broadcastChanges();
    }
}
