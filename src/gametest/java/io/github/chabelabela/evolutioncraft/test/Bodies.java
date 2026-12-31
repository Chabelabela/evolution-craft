package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.animals.AnimalBody;
import io.github.chabelabela.evolutioncraft.animals.AnimalsContent;
import java.util.List;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Dead animals for tests. */
final class Bodies {
    static final BlockPos PLACE = new BlockPos(2, 0, 2);

    private Bodies() {
    }

    static AnimalBody of(GameTestHelper helper, EntityType<? extends LivingEntity> animal) {
        return of(helper, helper.spawn(animal, PLACE));
    }

    static AnimalBody of(GameTestHelper helper, LivingEntity animal) {
        kill(helper, animal);
        List<AnimalBody> bodies = all(helper);
        helper.assertValueEqual(bodies.size(), 1, "bodies");
        helper.assertTrue(animal.isRemoved(), "The animal should be gone, there's only its body now");
        return bodies.getFirst();
    }

    static void kill(GameTestHelper helper, LivingEntity animal) {
        if (animal instanceof Mob mob) {
            mob.setNoAi(true);
        }
        animal.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1000);
        helper.assertTrue(animal.isDeadOrDying(), animal + " should be dead");
    }

    static List<AnimalBody> all(GameTestHelper helper) {
        return helper.getEntities(AnimalsContent.ANIMAL_BODY.get(), PLACE, 4);
    }

    static List<ItemStack> pickUpEverything(GameTestHelper helper) {
        List<ItemEntity> items = helper.getEntities(EntityTypes.ITEM, PLACE, 4);
        items.forEach(Entity::discard);
        return items.stream().map(ItemEntity::getItem).toList();
    }

    /** Somebody who stands in front of it and looks at it, with this in the hand. */
    static ServerPlayer joinInFrontOf(GameTestHelper helper, AnimalBody body, ItemStack held) {
        ServerPlayer player = Players.join(helper);
        player.snapTo(body.position().add(0, 0, -1.6));
        lookAt(player, body);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return player;
    }

    static void lookAt(ServerPlayer player, AnimalBody body) {
        player.lookAt(EntityAnchorArgument.Anchor.EYES, body.getBoundingBox().getCenter());
    }

    static void click(ServerPlayer player, AnimalBody body) {
        player.interactOn(body, InteractionHand.MAIN_HAND, Vec3.ZERO);
    }

    /** Holds the button for this many ticks. When a piece is done, the hand begins the next one, like in the game. */
    static void hold(ServerPlayer player, AnimalBody body, int ticks) {
        for (int i = 0; i < ticks; i++) {
            if (!player.isUsingItem() && !body.isRemoved()) {
                click(player, body);
            }
            player.doTick();
        }
    }
}
