package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import java.util.List;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biomes;

final class FireDrillTest {
    private static final int FIVE_SECONDS = 100;

    static void lightsAColdPitWithinFiveSeconds(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        ItemStack drill = begin(helper, player);
        hold(player, FIVE_SECONDS - 1);
        Pits.assertPit(helper, Stage.COLD, 0);
        hold(player, 1);
        Pits.assertPit(helper, Stage.GLOWING, 0);
        helper.assertValueEqual(drill.getDamageValue(), 1, "wear");
        Pits.click(helper, player, drill);
        helper.assertFalse(player.isUsingItem(), "It's already lit");
        Players.leaveAndSucceed(helper, player);
    }

    static void whoeverLooksAwayStartsAgain(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        begin(helper, player);
        hold(player, FIVE_SECONDS - 10);
        player.absSnapRotationTo(0, -90);
        hold(player, 1);
        Pits.lookAt(helper, player);
        hold(player, 9);
        Pits.assertPit(helper, Stage.COLD, 0);
        begin(helper, player);
        hold(player, FIVE_SECONDS - 1);
        Pits.assertPit(helper, Stage.COLD, 0);
        Players.leaveAndSucceed(helper, player);
    }

    static void worksTenTimes(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        ItemStack drill = begin(helper, player);
        for (int i = 0; i < 10; i++) {
            helper.assertFalse(drill.isEmpty(), "It broke after " + i);
            helper.setBlock(Pits.PIT, FireContent.FIRE_PIT.get());
            Pits.click(helper, player, drill);
            hold(player, FIVE_SECONDS);
            Pits.assertPit(helper, Stage.GLOWING, 0);
        }
        helper.assertTrue(drill.isEmpty(), "It should have broken");
        Players.leaveAndSucceed(helper, player);
    }

    static void notInTheRain(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Sky.setBiome(helper, Biomes.PLAINS);
        Sky.rain(helper, true);
        begin(helper, player);
        helper.assertFalse(player.isUsingItem(), "It's useless in the rain");
        helper.assertValueEqual(Players.linesAboveTheHotbar(player), List.of("message.evolutioncraft.too_wet"), "what the player sees");
        Sky.rain(helper, false);
        begin(helper, player);
        hold(player, FIVE_SECONDS - 1);
        Sky.rain(helper, true); // it begins to rain at the last moment
        hold(player, 1);
        Sky.rain(helper, false);
        Pits.assertPit(helper, Stage.COLD, 0);
        Players.leaveAndSucceed(helper, player);
    }

    private static ItemStack begin(GameTestHelper helper, ServerPlayer player) {
        ItemStack drill = FireContent.FIRE_DRILL.toStack();
        Pits.lookAt(helper, player);
        Pits.click(helper, player, drill);
        return drill;
    }

    private static void hold(ServerPlayer player, int ticks) {
        for (int i = 0; i < ticks; i++) {
            player.doTick();
        }
    }
}
