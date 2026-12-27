package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

final class NextLightningTest {
    static void comesTwoEveningsLater(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        FarAway.goThere(helper, player);
        // Lightning only looks at the tribes once a second. In that tick, two days go by
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getGameTime() % 20 == 0, "It's not time yet")).thenExecute(() -> {
            Players.learn(player, "sharp_edge");
            Sky.passUntil(helper, DayTime.SUNSET + 100);
            assertStruck(helper, player, 1);
            Sky.pass(helper, DayTime.DAY);
            assertStruck(helper, player, 1);
            Sky.pass(helper, DayTime.DAY);
            assertStruck(helper, player, 2);
            Players.leaveAndSucceed(helper, player);
        });
    }

    private static void assertStruck(GameTestHelper helper, ServerPlayer player, int times) {
        ServerLevel level = helper.getLevel();
        NeoForge.EVENT_BUS.post(new LevelTickEvent.Post(() -> true, level));
        helper.assertValueEqual(Wild.find(level, player.blockPosition(), 4, state -> state.is(FireContent.SMOULDERING_LOG)).size(), times, "smouldering logs");
    }
}
