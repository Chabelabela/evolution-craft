package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.animals.AnimalBody;
import io.github.chabelabela.evolutioncraft.animals.AnimalsContent;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.equine.Donkey;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueOutput;

/** Spec, section 6, "Bodies". */
final class BodiesTest {
    static void anAnimalStaysWhereItDied(GameTestHelper helper) {
        AnimalBody body = Bodies.of(helper, EntityTypes.COW);
        helper.assertValueEqual(body.kind(), (EntityType<?>) EntityTypes.COW, "what it is");
        helper.assertTrue(body.hasHide() && body.left() == 1, "Nothing should be missing yet");
        helper.assertValueEqual(Bodies.pickUpEverything(helper), List.of(), "things on the ground");
        helper.assertValueEqual(body.getBbWidth(), EntityTypes.COW.getWidth(), "width");
        helper.succeed();
    }

    static void smallOnesFallApartAsInMinecraft(GameTestHelper helper) {
        Bodies.kill(helper, helper.spawn(EntityTypes.CHICKEN, Bodies.PLACE));
        helper.assertValueEqual(Bodies.all(helper).size(), 0, "bodies of a chicken");
        helper.assertTrue(Bodies.pickUpEverything(helper).stream().anyMatch(stack -> stack.is(Items.CHICKEN)), "A chicken should leave its meat");
        helper.succeed();
    }

    static void youngOnesLeaveNothing(GameTestHelper helper) {
        Bodies.of(helper, EntityTypes.COW).discard();
        Cow calf = helper.spawn(EntityTypes.COW, Bodies.PLACE);
        calf.setBaby(true);
        Bodies.kill(helper, calf);
        helper.assertValueEqual(Bodies.all(helper).size(), 0, "bodies of a calf");
        helper.assertValueEqual(Bodies.pickUpEverything(helper), List.of(), "things a calf leaves");
        helper.succeed();
    }

    static void aDeadWolfIsNotAngryAnyMore(GameTestHelper helper) {
        Wolf wolf = helper.spawn(EntityTypes.WOLF, Bodies.PLACE);
        ServerPlayer player = Players.join(helper);
        wolf.setTarget(player);
        wolf.updatePersistentAnger(helper.getLevel(), true);
        helper.assertTrue(wolf.isAngry(), "It should be angry as long as it lives");
        AnimalBody body = Bodies.of(helper, wolf);
        Entity drawn = EntityType.loadEntityRecursive(body.animal().copy(), helper.getLevel(), new EntitySpawnRequest(EntitySpawnReason.LOAD, true), EntityProcessor.NOP);
        helper.assertTrue(drawn instanceof Wolf dead && !dead.isAngry(), "Its eyes shouldn't be red");
        Players.leaveAndSucceed(helper, player);
    }

    static void whatItCarriedFallsDown(GameTestHelper helper) {
        Donkey donkey = helper.spawn(EntityTypes.DONKEY, Bodies.PLACE);
        donkey.setTamed(true);
        donkey.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
        donkey.setGuaranteedDrop(EquipmentSlot.SADDLE);
        donkey.getSlot(499).set(new ItemStack(Items.CHEST));
        donkey.getSlot(500).set(AnimalsContent.RAW_HIDE.toStack());
        AnimalBody body = Bodies.of(helper, donkey);
        List<ItemStack> fallen = Bodies.pickUpEverything(helper);
        helper.assertTrue(List.of(Items.SADDLE, Items.CHEST, AnimalsContent.RAW_HIDE.get()).stream().allMatch(item -> fallen.stream().anyMatch(stack -> stack.is(item))) && fallen.size() == 3, "Only these lie on the ground: " + fallen);
        helper.assertValueEqual(body.pieces().stream().filter(stack -> stack.is(AnimalsContent.RAW_HIDE)).count(), 1L, "hides in the body");
        helper.succeed();
    }

    static void hideThenMeatThenBones(GameTestHelper helper) {
        for (EntityType<? extends LivingEntity> animal : List.of(EntityTypes.COW, EntityTypes.SHEEP, EntityTypes.POLAR_BEAR)) {
            AnimalBody body = Bodies.of(helper, animal);
            List<Integer> order = body.pieces().stream().map(BodiesTest::turn).toList();
            helper.assertValueEqual(order, order.stream().sorted().toList(), "the order of " + body.pieces());
            helper.assertTrue(body.pieces().getFirst().is(AnimalsContent.RAW_HIDE) || body.pieces().getFirst().is(ItemTags.WOOL), "The skin comes first, not " + body.pieces());
            helper.assertTrue(body.pieces().stream().allMatch(piece -> piece.getCount() == 1), "One at a time: " + body.pieces());
            body.discard();
        }
        helper.succeed();
    }

    private static int turn(ItemStack piece) {
        if (piece.is(AnimalsContent.RAW_HIDE) || piece.is(ItemTags.WOOL)) {
            return 0;
        }
        if (piece.is(AnimalsContent.RAW_INNARDS)) {
            return 1;
        }
        return piece.has(DataComponents.FOOD) ? 2 : 3;
    }

    static void aKnifeNeedsOneSecondForEachPiece(GameTestHelper helper) {
        cutsWithin(helper, CraftingContent.FLINT_KNIFE.toStack(), 20);
    }

    static void aFlakeNeedsTwo(GameTestHelper helper) {
        cutsWithin(helper, CraftingContent.FLINT_FLAKE.toStack(), 40);
    }

    static void aHandAxeNeedsTwo(GameTestHelper helper) {
        cutsWithin(helper, CraftingContent.HAND_AXE.toStack(), 40);
    }

    private static void cutsWithin(GameTestHelper helper, ItemStack tool, int ticks) {
        AnimalBody body = Bodies.of(helper, EntityTypes.COW);
        List<ItemStack> all = body.pieces();
        ServerPlayer player = Bodies.joinInFrontOf(helper, body, tool);
        Bodies.hold(player, body, ticks - 1);
        helper.assertValueEqual(body.pieces().size(), all.size(), "pieces left just before");
        helper.assertValueEqual(tool.getDamageValue(), 0, "wear just before");
        Bodies.hold(player, body, 1);
        helper.assertValueEqual(body.pieces().size(), all.size() - 1, "pieces left");
        helper.assertValueEqual(tool.getDamageValue(), 1, "wear");
        helper.assertFalse(body.hasHide(), "The hide should be off");
        List<ItemStack> fallen = Bodies.pickUpEverything(helper);
        helper.assertTrue(fallen.size() == 1 && ItemStack.matches(fallen.getFirst(), all.getFirst()), "It should be the hide of this cow, not " + fallen);
        Bodies.hold(player, body, ticks * (all.size() - 1));
        helper.assertTrue(body.isRemoved(), "Nothing is left of it, but there's still " + body.pieces());
        helper.assertValueEqual(tool.getDamageValue(), all.size(), "wear");
        helper.assertValueEqual(Bodies.pickUpEverything(helper).stream().mapToInt(ItemStack::getCount).sum(), all.size() - 1, "everything else");
        Players.leaveAndSucceed(helper, player);
    }

    static void itTakesSomethingSharp(GameTestHelper helper) {
        AnimalBody body = Bodies.of(helper, EntityTypes.COW);
        int all = body.pieces().size();
        ServerPlayer player = Bodies.joinInFrontOf(helper, body, ItemStack.EMPTY);
        Bodies.hold(player, body, 50);
        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.SCRAPER.toStack());
        Bodies.hold(player, body, 50);
        helper.assertValueEqual(body.pieces().size(), all, "pieces left");
        Players.leaveAndSucceed(helper, player);
    }

    static void whoeverLooksAwayStartsThePieceAgain(GameTestHelper helper) {
        AnimalBody body = Bodies.of(helper, EntityTypes.COW);
        int all = body.pieces().size();
        ServerPlayer player = Bodies.joinInFrontOf(helper, body, CraftingContent.FLINT_KNIFE.toStack());
        Bodies.hold(player, body, 15);
        player.absSnapRotationTo(180, 0);
        player.doTick();
        helper.assertFalse(player.isUsingItem(), "Nobody cuts what they don't look at");
        Bodies.lookAt(player, body);
        Bodies.hold(player, body, 19);
        helper.assertValueEqual(body.pieces().size(), all, "pieces left");
        Bodies.hold(player, body, 1);
        helper.assertValueEqual(body.pieces().size(), all - 1, "pieces left");
        Players.leaveAndSucceed(helper, player);
    }

    static void nobodyCanHitIt(GameTestHelper helper) {
        AnimalBody body = Bodies.of(helper, EntityTypes.COW);
        ServerPlayer player = Bodies.joinInFrontOf(helper, body, CraftingContent.HAND_AXE.toStack());
        for (int i = 0; i < 10; i++) {
            player.attack(body);
        }
        helper.assertFalse(body.isRemoved(), "It should still be there");
        player.setGameMode(GameType.CREATIVE);
        player.attack(body);
        helper.assertTrue(body.isRemoved(), "Somebody who builds should be able to clear it away");
        Players.leaveAndSucceed(helper, player);
    }

    static void goneAfterADayButTheBonesStay(GameTestHelper helper) {
        AnimalBody body = Bodies.of(helper, EntityTypes.COW);
        long bones = body.pieces().stream().filter(piece -> piece.is(Items.BONE)).count();
        helper.assertTrue(bones > 0, "A cow has bones");
        Sky.pass(helper, DayTime.DAY - 100);
        body.tickCount = 20; // it looks once a second
        body.tick();
        helper.assertFalse(body.isRemoved(), "It should lie there for a whole day");
        Sky.pass(helper, 100);
        body.tickCount = 20; // it looks once a second
        body.tick();
        helper.assertTrue(body.isRemoved(), "It should be gone after a day");
        List<ItemStack> left = Bodies.pickUpEverything(helper);
        helper.assertTrue(left.stream().allMatch(stack -> stack.is(Items.BONE)), "Only bones should be left, not " + left);
        helper.assertValueEqual(left.stream().mapToInt(ItemStack::getCount).sum(), (int) bones, "bones");
        helper.succeed();
    }

    static void theSameWhenTheWorldIsOpenedAgain(GameTestHelper helper) {
        AnimalBody body = Bodies.of(helper, EntityTypes.POLAR_BEAR);
        ServerPlayer player = Bodies.joinInFrontOf(helper, body, CraftingContent.FLINT_KNIFE.toStack());
        Bodies.hold(player, body, 20);
        TagValueOutput saved = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
        body.save(saved);
        Entity loaded = EntityType.loadEntityRecursive(saved.buildResult(), helper.getLevel(), new EntitySpawnRequest(EntitySpawnReason.LOAD, true), EntityProcessor.NOP);
        if (!(loaded instanceof AnimalBody again)) {
            throw helper.assertionException("It's now " + loaded);
        }
        helper.assertValueEqual(again.kind(), (EntityType<?>) EntityTypes.POLAR_BEAR, "what it is");
        helper.assertTrue(ItemStack.listMatches(again.pieces(), body.pieces()), again.pieces() + " should be " + body.pieces());
        helper.assertValueEqual(again.left(), body.left(), "how much is left");
        helper.assertFalse(again.hasHide(), "The hide was off already");
        helper.assertValueEqual(again.getBbWidth(), body.getBbWidth(), "width");
        Players.leaveAndSucceed(helper, player);
    }
}
