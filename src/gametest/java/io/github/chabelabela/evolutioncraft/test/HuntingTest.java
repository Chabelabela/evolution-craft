package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.DayTime;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

/** Spec, section 6: whom wild wolves hunt at night. Everything happens within one tick, so the wolves think much faster than usual. */
final class HuntingTest {
    private static final int NIGHT = 18000;
    private static final int NOON = 6000;

    private static Wolf wolfNear(ServerPlayer player, int distance) {
        Wolf wolf = EntityTypes.WOLF.spawn(player.level(), player.blockPosition().north(distance), EntitySpawnReason.COMMAND);
        wolf.setPersistenceRequired();
        return wolf;
    }

    /** Whom it's after when it has had a few seconds to look around. */
    private static @Nullable LivingEntity target(Wolf wolf) {
        for (int i = 0; i < 100 && wolf.getTarget() == null; i++) {
            wolf.targetSelector.tick();
            wolf.getSensing().tick();
        }
        return wolf.getTarget();
    }

    private static void hunts(GameTestHelper helper, int time, int distance, boolean expected, Consumer<Wolf> change) {
        ServerPlayer player = Players.join(helper);
        FarAway.goThere(helper, player);
        Sky.passUntil(helper, time);
        Wolf wolf = wolfNear(player, distance);
        change.accept(wolf);
        LivingEntity target = target(wolf);
        Sky.passUntil(helper, 1000);
        wolf.discard();
        helper.assertValueEqual(target == player, expected, "it hunts the player");
        Players.leaveAndSucceed(helper, player);
    }

    static void atNightItHuntsPlayers(GameTestHelper helper) {
        hunts(helper, NIGHT, 23, true, wolf -> {
        });
    }

    static void onlyWithin24Blocks(GameTestHelper helper) {
        hunts(helper, NIGHT, 26, false, wolf -> {
        });
    }

    static void notByDay(GameTestHelper helper) {
        hunts(helper, NOON, 10, false, wolf -> {
        });
    }

    static void notWhenItIsTame(GameTestHelper helper) {
        hunts(helper, NIGHT, 10, false, wolf -> wolf.setTame(true, false));
    }

    static void notWhenItIsAPup(GameTestHelper helper) {
        hunts(helper, NIGHT, 10, false, wolf -> wolf.setBaby(true));
    }

    static void aWallHidesYou(GameTestHelper helper) {
        hunts(helper, NIGHT, 10, false, wolf -> BlockPos.betweenClosed(wolf.blockPosition().offset(-2, 0, 2), wolf.blockPosition().offset(2, 3, 2))
                .forEach(pos -> wolf.level().setBlockAndUpdate(pos, Blocks.OAK_PLANKS.defaultBlockState())));
    }

    static void whoeverHidesIsForgotten(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        FarAway.goThere(helper, player);
        Sky.passUntil(helper, NIGHT);
        Wolf wolf = wolfNear(player, 10);
        helper.assertTrue(target(wolf) == player, "It should hunt first");
        BlockPos wall = wolf.blockPosition().south(2);
        BlockPos.betweenClosed(wall.offset(-2, 0, 0), wall.offset(2, 3, 0)).forEach(pos -> wolf.level().setBlockAndUpdate(pos, Blocks.OAK_PLANKS.defaultBlockState()));
        for (int i = 0; i < 100; i++) {
            wolf.getSensing().tick();
            wolf.targetSelector.tick();
        }
        LivingEntity target = wolf.getTarget();
        Sky.passUntil(helper, 1000);
        wolf.discard();
        helper.assertTrue(target == null, "It should have forgotten the player");
        Players.leaveAndSucceed(helper, player);
    }

    static void notInAPeacefulWorld(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        Difficulty before = helper.getLevel().getDifficulty();
        server.setDifficulty(Difficulty.PEACEFUL, true);
        try {
            hunts(helper, NIGHT, 10, false, wolf -> {
            });
        } finally {
            server.setDifficulty(before, true);
        }
    }

    static void inTheMorningItLetsGo(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        FarAway.goThere(helper, player);
        Sky.passUntil(helper, NIGHT);
        Wolf wolf = wolfNear(player, 10);
        helper.assertTrue(target(wolf) == player, "It should hunt first");
        wolf.updatePersistentAnger(player.level(), true); // as it does in every tick
        helper.assertTrue(wolf.isAngry(), "It should look angry");
        Sky.passUntil(helper, DayTime.DAYBREAK);
        wolf.targetSelector.tick();
        helper.assertTrue(target(wolf) == null, "It should have let go");
        helper.assertFalse(wolf.isAngry(), "It shouldn't look angry any more");
        wolf.discard();
        Players.leaveAndSucceed(helper, player);
    }

    static void atNightItHuntsAnimalsToo(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos place = FarAway.goThere(helper, player);
        for (var prey : List.of(EntityTypes.SHEEP, EntityTypes.RABBIT, EntityTypes.FOX)) {
            helper.assertTrue(Wolf.PREY_SELECTOR.test((LivingEntity) prey.create(helper.getLevel(), EntitySpawnReason.COMMAND), helper.getLevel()), "Wolves should eat " + prey);
        }
        player.setGameMode(GameType.SPECTATOR);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(player.level().isPositionEntityTicking(place.north(24)), "The land isn't loaded yet"))
                .thenExecute(() -> {
                    Sky.passUntil(helper, NIGHT);
                    Wolf wolf = wolfNear(player, 1);
                    LivingEntity sheep = EntityTypes.SHEEP.spawn(player.level(), place.north(22), EntitySpawnReason.COMMAND); // by day it wouldn't see that far
                    LivingEntity target = target(wolf);
                    Sky.passUntil(helper, 1000);
                    helper.assertTrue(target == sheep, "It should hunt the sheep, not " + target);
                    wolf.discard();
                    sheep.discard();
                    helper.getLevel().getServer().getPlayerList().remove(player);
                })
                .thenSucceed();
    }
}
