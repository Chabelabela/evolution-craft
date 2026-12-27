package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.survival.SurvivalContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class HidesTest {
    private static final BlockPos PLACE = new BlockPos(2, 0, 2);

    static void animalsLeaveOneHideAndNoLeather(GameTestHelper helper) {
        HolderSet<EntityType<?>> animals = BuiltInRegistries.ENTITY_TYPE.getOrThrow(TagKey.create(Registries.ENTITY_TYPE, EvolutionCraft.id("has_a_hide")));
        helper.assertValueEqual(animals.size(), 14, "animals with a hide");
        for (Holder<EntityType<?>> animal : animals) {
            for (int i = 0; i < 5; i++) { // Minecraft's cows drop leather only sometimes
                List<ItemStack> drops = dropsOf(helper, (LivingEntity) helper.spawn(animal.value(), PLACE));
                helper.assertValueEqual(count(drops, SurvivalContent.RAW_HIDE.get()), 1, "hides of " + animal.getRegisteredName());
                helper.assertValueEqual(count(drops, Items.LEATHER), 0, "leather of " + animal.getRegisteredName());
            }
        }
        helper.succeed();
    }

    static void theRestOfWhatTheyLeaveStays(GameTestHelper helper) {
        List<ItemStack> drops = dropsOf(helper, helper.spawn(EntityTypes.COW, PLACE));
        helper.assertTrue(count(drops, Items.BEEF) >= 1, "A cow should still leave meat, not only " + drops);
        helper.assertValueEqual(count(dropsOf(helper, helper.spawn(EntityTypes.CHICKEN, PLACE)), SurvivalContent.RAW_HIDE.get()), 0, "hides of a chicken");
        helper.succeed();
    }

    static void calvesAndShornSheepLeaveNone(GameTestHelper helper) {
        Cow calf = helper.spawn(EntityTypes.COW, PLACE);
        calf.setBaby(true);
        helper.assertValueEqual(dropsOf(helper, calf).size(), 0, "things a calf leaves");
        Sheep sheep = helper.spawn(EntityTypes.SHEEP, PLACE);
        sheep.shear(helper.getLevel(), SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
        List<ItemStack> wool = pickUpEverything(helper);
        helper.assertTrue(!wool.isEmpty(), "Shearing should give wool");
        helper.assertValueEqual(count(wool, SurvivalContent.RAW_HIDE.get()), 0, "hides of a shorn sheep");
        helper.succeed();
    }

    static void pickingOneUpIsADiscovery(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "sharp_edge", "carried_fire");
        player.getInventory().add(SurvivalContent.RAW_HIDE.toStack());
        player.inventoryMenu.broadcastChanges();
        Players.assertState(helper, player, "hides", DiscoveryState.YOURS);
        Players.leaveAndSucceed(helper, player);
    }

    private static List<ItemStack> dropsOf(GameTestHelper helper, LivingEntity animal) {
        if (animal instanceof Mob mob) {
            mob.setNoAi(true);
        }
        animal.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1000);
        helper.assertTrue(animal.isDeadOrDying(), animal + " should be dead");
        animal.discard();
        return pickUpEverything(helper);
    }

    private static List<ItemStack> pickUpEverything(GameTestHelper helper) {
        List<ItemEntity> items = helper.getEntities(EntityTypes.ITEM, PLACE, 4);
        items.forEach(Entity::discard);
        return items.stream().map(ItemEntity::getItem).toList();
    }

    private static int count(List<ItemStack> stacks, Item item) {
        return stacks.stream().filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }
}
