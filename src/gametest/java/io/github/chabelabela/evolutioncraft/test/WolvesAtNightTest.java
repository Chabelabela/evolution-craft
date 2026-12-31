package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.animals.AnimalBody;
import io.github.chabelabela.evolutioncraft.animals.AnimalsContent;
import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Spec, section 6, "Wolves smell it". There's only somebody who watches, so that they don't hunt them. */
final class WolvesAtNightTest {
    private @Nullable Wolf wolf;
    private @Nullable AnimalBody body;
    private long pieces;

    private static AnimalBody body(ServerLevel level, GameTestHelper helper, BlockPos pos) {
        LivingEntity cow = EntityTypes.COW.spawn(level, pos, EntitySpawnReason.COMMAND);
        Bodies.kill(helper, cow);
        return level.getEntitiesOfClass(AnimalBody.class, cow.getBoundingBox().inflate(1)).getFirst();
    }

    private static Wolf wolf(ServerLevel level, BlockPos pos) {
        return EntityTypes.WOLF.spawn(level, pos, EntitySpawnReason.COMMAND);
    }

    private static long meat(AnimalBody body) {
        return body.pieces().stream().filter(piece -> piece.has(DataComponents.FOOD)).count();
    }

    private static BlockPos watch(GameTestHelper helper, ServerPlayer player) {
        BlockPos place = FarAway.goThere(helper, player);
        player.setGameMode(GameType.SPECTATOR);
        return place;
    }

    private static GameTestSequence whenLoaded(GameTestHelper helper, BlockPos place) {
        return helper.startSequence().thenWaitUntil(() -> {
            helper.assertTrue(helper.getLevel().isPositionEntityTicking(place.north(24)), "The land isn't loaded yet");
            helper.assertTrue(helper.getLevel().isPositionEntityTicking(place.south(24)), "The land isn't loaded yet");
        });
    }

    static void theyComeFromFarAway(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos place = watch(helper, player);
        WolvesAtNightTest night = new WolvesAtNightTest();
        whenLoaded(helper, place)
                .thenExecute(() -> {
                    night.body = body(helper.getLevel(), helper, place.south(22));
                    night.wolf = wolf(helper.getLevel(), place.north(22));
                })
                .thenWaitUntil(() -> helper.assertTrue(night.wolf.distanceTo(night.body) < 30, "It's still " + night.wolf.distanceTo(night.body) + " blocks away"))
                .thenExecute(() -> Players.leaveAndSucceed(helper, player));
    }

    static void theyEatFromIt(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos place = watch(helper, player);
        WolvesAtNightTest night = new WolvesAtNightTest();
        whenLoaded(helper, place)
                .thenExecute(() -> {
                    night.body = body(helper.getLevel(), helper, place);
                    night.pieces = meat(night.body);
                    wolf(helper.getLevel(), place.north(5));
                    wolf(helper.getLevel(), place.north(6));
                })
                .thenWaitUntil(() -> helper.assertTrue(meat(night.body) < night.pieces, "They haven't eaten yet"))
                .thenExecuteFor(80, () -> helper.assertValueEqual(meat(night.body), night.pieces - 1, "meat after the first bite"))
                .thenExecute(() -> {
                    helper.assertTrue(night.body.hasHide(), "They leave the hide");
                    Players.leaveAndSucceed(helper, player);
                });
    }

    static void notAtABurningFire(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos place = watch(helper, player);
        WolvesAtNightTest night = new WolvesAtNightTest();
        whenLoaded(helper, place)
                .thenExecute(() -> {
                    helper.getLevel().setBlockAndUpdate(place.east(3), FireContent.FIRE_PIT.get().defaultBlockState().setValue(FirePitBlock.FIRE, Stage.BURNING));
                    night.body = body(helper.getLevel(), helper, place);
                    night.pieces = meat(night.body);
                    night.wolf = wolf(helper.getLevel(), place.north(17));
                })
                .thenExecuteFor(150, () -> helper.assertTrue(night.wolf.distanceTo(night.body) > 9, "It came as close as " + night.wolf.distanceTo(night.body)))
                .thenExecute(() -> {
                    helper.assertValueEqual(meat(night.body), night.pieces, "meat");
                    Players.leaveAndSucceed(helper, player);
                });
    }

    static void theySniffAtBloodAndLeave(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos place = watch(helper, player);
        WolvesAtNightTest night = new WolvesAtNightTest();
        Vec3 blood = Vec3.atBottomCenterOf(place);
        whenLoaded(helper, place)
                .thenExecute(() -> {
                    helper.getLevel().setBlockAndUpdate(place, AnimalsContent.BLOOD.get().defaultBlockState());
                    night.wolf = wolf(helper.getLevel(), place.north(14));
                })
                .thenWaitUntil(() -> helper.assertTrue(night.wolf.position().distanceTo(blood) < 2, "It's still " + night.wolf.position().distanceTo(blood) + " blocks away"))
                .thenWaitUntil(() -> helper.assertFalse(smellsSomething(night.wolf), "It should lose interest"))
                .thenExecuteFor(60, () -> helper.assertFalse(smellsSomething(night.wolf), "It shouldn't come back so soon"))
                .thenExecute(() -> Players.leaveAndSucceed(helper, player));
    }

    private static boolean smellsSomething(Wolf wolf) {
        return wolf.goalSelector.getAvailableGoals().stream().anyMatch(goal -> goal.isRunning() && goal.getGoal().getClass().getSimpleName().equals("SmellBlood"));
    }

    static void tameOnesDoNotSteal(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos place = watch(helper, player);
        WolvesAtNightTest night = new WolvesAtNightTest();
        whenLoaded(helper, place)
                .thenExecute(() -> {
                    night.body = body(helper.getLevel(), helper, place);
                    night.pieces = meat(night.body);
                    night.wolf = wolf(helper.getLevel(), place.north(2));
                    night.wolf.tame(player); // without an owner it would only sit there
                })
                .thenIdle(120)
                .thenExecute(() -> {
                    helper.assertValueEqual(meat(night.body), night.pieces, "meat");
                    Players.leaveAndSucceed(helper, player);
                });
    }
}
