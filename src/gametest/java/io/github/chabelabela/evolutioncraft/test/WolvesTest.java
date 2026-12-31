package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

final class WolvesTest {
    private static final int LONG_ENOUGH = 150;
    private @Nullable Wolf wild;
    private @Nullable Wolf tame;
    private double nearest = Double.MAX_VALUE;
    private double farthest;

    static void wildOnesStayAwayFromABurningFire(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos pit = sitAtAFire(helper, player, Stage.BURNING);
        WolvesTest wolves = new WolvesTest();
        whenLoaded(helper, pit)
                .thenExecute(() -> {
                    wolves.wild = wolf(helper, pit.north(18));
                    wolves.wild.setTarget(player);
                })
                .thenExecuteFor(LONG_ENOUGH, () -> wolves.nearest = Math.min(wolves.nearest, distance(wolves.wild, pit)))
                .thenExecute(() -> {
                    helper.assertTrue(wolves.nearest >= 10, "It came as close as " + wolves.nearest);
                    helper.assertTrue(wolves.nearest < 15, "It never tried to get closer than " + wolves.nearest);
                    Players.leaveAndSucceed(helper, player);
                });
    }

    static void aGlowingFireDoesNotKeepThemAway(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos pit = sitAtAFire(helper, player, Stage.GLOWING);
        whenLoaded(helper, pit)
                .thenExecute(() -> wolf(helper, pit.north(12)).setTarget(player))
                .thenWaitUntil(() -> helper.assertTrue(player.getHealth() < player.getMaxHealth(), "It didn't bite"))
                .thenExecute(() -> Players.leaveAndSucceed(helper, player));
    }

    static void onlyTameOnesLieAtTheFire(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos pit = sitAtAFire(helper, player, Stage.BURNING);
        WolvesTest wolves = new WolvesTest();
        whenLoaded(helper, pit)
                .thenExecute(() -> {
                    wolves.wild = wolf(helper, pit.north(3));
                    wolves.tame = wolf(helper, pit.south(3));
                    wolves.tame.tame(player);
                })
                .thenExecuteFor(LONG_ENOUGH, () -> wolves.farthest = Math.max(wolves.farthest, distance(wolves.tame, pit)))
                .thenExecute(() -> {
                    helper.assertTrue(distance(wolves.wild, pit) >= 10, "The wild one is " + distance(wolves.wild, pit) + " blocks away");
                    // It strolls up to 10 blocks from its owner. One that's afraid runs until it's more than 14 blocks away
                    helper.assertTrue(wolves.farthest < 13, "The tame one ran as far as " + wolves.farthest);
                    Players.leaveAndSucceed(helper, player);
                });
    }

    static void packsLiveInMorePlacesThanInMinecraft(GameTestHelper helper) {
        for (ResourceKey<Biome> place : List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.SNOWY_PLAINS, Biomes.MEADOW, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST,
                Biomes.DARK_FOREST, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.FOREST, Biomes.TAIGA)) {
            var herds = Wild.herds(helper, place, EntityTypes.WOLF);
            helper.assertValueEqual(herds.size(), 1, "kinds of packs in " + place.identifier());
            helper.assertTrue(herds.getFirst().count().minInclusive() >= 3 && herds.getFirst().count().maxInclusive() == 4, "They're " + herds + " in " + place.identifier());
        }
        helper.assertValueEqual(Wild.herds(helper, Biomes.DESERT, EntityTypes.WOLF).size(), 0, "kinds of packs in the desert");
        helper.succeed();
    }

    /** Far away from everything else. A fire that stands in the world like this never burns down. */
    private static BlockPos sitAtAFire(GameTestHelper helper, ServerPlayer player, Stage stage) {
        BlockPos pit = FarAway.goThere(helper, player).north();
        helper.getLevel().setBlockAndUpdate(pit, FireContent.FIRE_PIT.get().defaultBlockState().setValue(FirePitBlock.FIRE, stage));
        return pit;
    }

    private static GameTestSequence whenLoaded(GameTestHelper helper, BlockPos pit) {
        return helper.startSequence().thenWaitUntil(() -> helper.assertTrue(helper.getLevel().isPositionEntityTicking(pit.north(24)), "The land isn't loaded yet"));
    }

    private static Wolf wolf(GameTestHelper helper, BlockPos pos) {
        return EntityTypes.WOLF.spawn(helper.getLevel(), pos, EntitySpawnReason.COMMAND);
    }

    private static double distance(Wolf wolf, BlockPos pit) {
        return wolf.position().distanceTo(Vec3.atBottomCenterOf(pit));
    }
}
