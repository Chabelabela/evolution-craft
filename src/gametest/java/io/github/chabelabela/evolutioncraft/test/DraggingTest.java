package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.animals.AnimalBody;
import io.github.chabelabela.evolutioncraft.animals.Dragging;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueOutput;

/** Spec, section 6, "Dragging". */
final class DraggingTest {
    private static ServerPlayer tie(GameTestHelper helper, AnimalBody body) {
        ServerPlayer player = Bodies.joinInFrontOf(helper, body, CraftingContent.CORD.toStack());
        Bodies.click(player, body);
        helper.assertTrue(body.getLeashHolder() == player, "The body should be tied to the player");
        helper.assertValueEqual(cords(player), 0, "cords in the hand");
        return player;
    }

    private static int cords(ServerPlayer player) {
        return player.getInventory().countItem(CraftingContent.CORD.get());
    }

    private static void assertOneCordOnTheGround(GameTestHelper helper) {
        List<ItemStack> things = Bodies.pickUpEverything(helper);
        helper.assertTrue(things.size() == 1 && things.getFirst().is(CraftingContent.CORD) && things.getFirst().getCount() == 1, "Only one cord should lie there, not " + things);
    }

    static void aClickTiesItAndAnotherLetsGo(GameTestHelper helper) {
        AnimalBody body = Bodies.of(helper, EntityTypes.PIG);
        ServerPlayer player = tie(helper, body);
        Bodies.click(player, body);
        helper.assertFalse(body.isLeashed(), "It shouldn't be tied any more");
        helper.assertValueEqual(cords(player), 1, "cords in the hand");
        helper.assertValueEqual(Bodies.pickUpEverything(helper), List.of(), "things on the ground");
        player.doTick();
        helper.assertFalse(Dragging.isDragging(player), "Nothing should hold the player back");
        Players.leaveAndSucceed(helper, player);
    }

    static void smallOnesMakeYouABitSlower(GameTestHelper helper) {
        for (EntityType<? extends LivingEntity> animal : List.of(EntityTypes.PIG, EntityTypes.GOAT, EntityTypes.SHEEP, EntityTypes.WOLF, EntityTypes.FOX)) {
            assertSpeed(helper, animal, 0.7);
        }
        helper.succeed();
    }

    static void bigOnesMakeYouHalfAsFast(GameTestHelper helper) {
        for (EntityType<? extends LivingEntity> animal : List.of(EntityTypes.COW, EntityTypes.HORSE, EntityTypes.LLAMA, EntityTypes.CAMEL, EntityTypes.POLAR_BEAR)) {
            assertSpeed(helper, animal, 0.5);
        }
        helper.succeed();
    }

    private static void assertSpeed(GameTestHelper helper, EntityType<? extends LivingEntity> animal, double share) {
        AnimalBody body = Bodies.of(helper, animal);
        ServerPlayer player = Bodies.joinInFrontOf(helper, body, CraftingContent.CORD.toStack());
        double before = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        player.setSprinting(true);
        Bodies.click(player, body);
        helper.assertFalse(player.isSprinting() || ColdTest.canSprint(player), "Nobody can run with that");
        helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) / before - share) < 0.001, animal + ": " + player.getAttributeValue(Attributes.MOVEMENT_SPEED) / before + " times as fast");
        body.discard();
        player.doTick();
        helper.assertTrue(ColdTest.canSprint(player), "The body is gone, so the player can run again");
        assertOneCordOnTheGround(helper);
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    static void onlyOneAtATime(GameTestHelper helper) {
        AnimalBody first = Bodies.of(helper, EntityTypes.PIG);
        ServerPlayer player = tie(helper, first);
        Bodies.kill(helper, helper.spawn(EntityTypes.PIG, Bodies.PLACE));
        AnimalBody second = Bodies.all(helper).stream().filter(body -> body != first).findAny().orElseThrow();
        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.CORD.toStack(2));
        Bodies.click(player, second);
        helper.assertTrue(first.isLeashed() && !second.isLeashed(), "The player still drags the first one");
        helper.assertValueEqual(Players.linesAboveTheHotbar(player), List.of("message.evolutioncraft.only_one_body"), "what the player sees");
        helper.assertValueEqual(cords(player), 2, "cords in the hand");
        Players.leaveAndSucceed(helper, player);
    }

    static void aLeadIsNoCord(GameTestHelper helper) {
        AnimalBody body = Bodies.of(helper, EntityTypes.PIG);
        ServerPlayer player = Bodies.joinInFrontOf(helper, body, new ItemStack(Items.LEAD));
        Bodies.click(player, body);
        helper.assertFalse(body.isLeashed(), "It takes a cord");
        Players.leaveAndSucceed(helper, player);
    }

    static void youCanCutWhileItIsTied(GameTestHelper helper) {
        AnimalBody body = Bodies.of(helper, EntityTypes.PIG);
        ServerPlayer player = tie(helper, body);
        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.FLINT_KNIFE.toStack());
        Bodies.hold(player, body, 20);
        helper.assertFalse(body.hasHide(), "The hide should be off");
        helper.assertTrue(body.isLeashed(), "It should still be tied");
        Players.leaveAndSucceed(helper, player);
    }

    static void itComesAlong(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos start = FarAway.goThere(helper, player);
        LivingEntity[] pig = new LivingEntity[1];
        AnimalBody[] body = new AnimalBody[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(player.level().isPositionEntityTicking(start), "It isn't alive there yet"))
                .thenExecute(() -> {
                    pig[0] = EntityTypes.PIG.spawn(player.level(), start.east(), EntitySpawnReason.COMMAND);
                    Bodies.kill(helper, pig[0]);
                    body[0] = player.level().getEntitiesOfClass(AnimalBody.class, player.getBoundingBox().inflate(5)).getFirst();
                    player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.CORD.toStack());
                    Bodies.click(player, body[0]);
                })
                .thenExecuteFor(60, () -> player.snapTo(player.position().add(-0.1, 0, 0)))
                .thenIdle(10)
                .thenExecute(() -> {
                    double distance = body[0].distanceTo(player);
                    helper.assertTrue(body[0].isLeashed() && distance < 4, "It should be right behind the player, not " + distance + " blocks away");
                    helper.assertTrue(distance > 1, "It shouldn't lie on the player's feet: " + distance);
                })
                .thenExecute(() -> Players.leaveAndSucceed(helper, player))
                .thenSucceed();
    }

    static void theCordTearsWhenYouAreTooFarAway(GameTestHelper helper) {
        comesOff(helper, player -> player.snapTo(player.position().add(0, 11, 0)));
    }

    static void theCordStaysWhenYouDie(GameTestHelper helper) {
        comesOff(helper, player -> player.kill(helper.getLevel()));
    }

    static void theCordStaysWhenYouLeave(GameTestHelper helper) {
        comesOff(helper, player -> helper.getLevel().getServer().getPlayerList().remove(player));
    }

    private static void comesOff(GameTestHelper helper, Consumer<ServerPlayer> how) {
        AnimalBody body = Bodies.of(helper, EntityTypes.PIG);
        ServerPlayer player = tie(helper, body);
        how.accept(player);
        helper.startSequence()
                .thenIdle(3)
                .thenExecute(() -> {
                    helper.assertFalse(body.isLeashed(), "It shouldn't be tied any more");
                    assertOneCordOnTheGround(helper);
                    player.doTick();
                    helper.assertFalse(Dragging.isDragging(player), "Nothing should hold the player back");
                    helper.getLevel().getServer().getPlayerList().remove(player);
                })
                .thenSucceed();
    }

    static void theCordIsStillThereWhenTheWorldIsOpenedAgain(GameTestHelper helper) {
        AnimalBody body = Bodies.of(helper, EntityTypes.PIG);
        ServerPlayer player = tie(helper, body);
        TagValueOutput saved = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
        body.save(saved);
        body.setLeashData(null); // so that it doesn't drop one itself
        body.discard();
        Entity again = EntityType.loadEntityRecursive(saved.buildResult(), helper.getLevel(), new EntitySpawnRequest(EntitySpawnReason.LOAD, true), EntityProcessor.NOP);
        helper.getLevel().addFreshEntity(again);
        helper.startSequence()
                .thenIdle(3)
                .thenExecute(() -> assertOneCordOnTheGround(helper))
                .thenExecute(() -> Players.leaveAndSucceed(helper, player))
                .thenSucceed();
    }
}
