package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.SmoulderingLogBlock;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biomes;

final class LightningTest {
    /** Long enough for the sun to set, and then for two looks at the tribes. */
    private static final int AFTER_SUNSET = 60;
    private static int forests;

    static void strikesATreeNearThoseWhoKnowASharpEdge(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "sharp_edge");
        // When this test runs several times at once, everyone needs a forest of their own
        BlockPos start = FarAway.go(player, wild, Wild.nearest(wild, new BlockPos(3000 * forests++, 63, 0), biome -> biome.is(Biomes.FOREST)));
        afterSunset(helper, player, struck -> {
            helper.assertValueEqual(struck.size(), 1, "smouldering logs");
            BlockPos log = struck.getFirst();
            double distance = Math.sqrt(log.atY(0).distSqr(start.atY(0)));
            helper.assertTrue(distance >= 30 && distance <= 50, "It's " + distance + " blocks away");
            helper.assertTrue(wild.getBlockState(log.above()).is(BlockTags.LOGS), "There should be more of the tree above it");
            helper.assertTrue(wild.getBlockState(log.below(2)).is(BlockTags.DIRT), "It should be easy to reach from the ground");
        });
    }

    static void withoutTreesItStrikesTheGround(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "sharp_edge");
        FarAway.goThere(helper, player);
        afterSunset(helper, player, struck -> {
            helper.assertValueEqual(struck.size(), 1, "smouldering logs");
            Direction.Axis axis = helper.getLevel().getBlockState(struck.getFirst()).getValue(SmoulderingLogBlock.AXIS);
            helper.assertTrue(axis != Direction.Axis.Y, "It should lie on its side");
            helper.assertTrue(helper.getLevel().getBlockState(struck.getFirst().below()).isSolidRender(), "It should lie on the ground");
        });
    }

    static void notForThoseWhoDoNotKnowASharpEdge(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        FarAway.goThere(helper, player);
        afterSunset(helper, player, struck -> helper.assertValueEqual(struck, List.of(), "smouldering logs"));
    }

    static void notForThoseWhoCanMakeFire(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "sharp_edge", "carried_fire", "kindling");
        FarAway.goThere(helper, player);
        afterSunset(helper, player, struck -> helper.assertValueEqual(struck, List.of(), "smouldering logs"));
    }

    static void notForThoseWhoStillHaveAFire(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Players.learn(player, "sharp_edge");
        Pits.light(helper, player);
        FarAway.goThere(helper, player);
        afterSunset(helper, player, struck -> helper.assertValueEqual(struck, List.of(), "smouldering logs"));
    }

    private static void afterSunset(GameTestHelper helper, ServerPlayer player, Consumer<List<BlockPos>> check) {
        ServerLevel level = player.level();
        BlockPos around = player.blockPosition();
        helper.runAfterDelay(AFTER_SUNSET, () -> {
            check.accept(Wild.find(level, around, 4, state -> state.is(FireContent.SMOULDERING_LOG)));
            Players.leaveAndSucceed(helper, player);
        });
    }
}
