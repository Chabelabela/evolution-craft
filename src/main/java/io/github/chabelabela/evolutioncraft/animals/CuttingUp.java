package io.github.chabelabela.evolutioncraft.animals;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import org.jspecify.annotations.Nullable;

/** Hold the button on a body with something sharp, and piece after piece comes off. Whoever looks away starts the piece again. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class CuttingUp {
    public static final TagKey<Item> TOOLS = TagKey.create(Registries.ITEM, EvolutionCraft.id("cuts_up_animals"));
    private static final int WITH_A_KNIFE = 20;
    private static final int WITHOUT = 40;
    private static final int STROKE = 6;

    private CuttingUp() {
    }

    static InteractionResult begin(Player player, InteractionHand hand) {
        if (!player.getItemInHand(hand).is(TOOLS)) {
            return InteractionResult.PASS;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    private static @Nullable AnimalBody bodyInFrontOf(LivingEntity user, ItemStack tool) {
        return tool.is(TOOLS) && user instanceof Player player
                && ProjectileUtil.getHitResultOnViewVector(player, EntitySelector.CAN_BE_PICKED, player.entityInteractionRange()) instanceof EntityHitResult hit
                && hit.getEntity() instanceof AnimalBody body ? body : null;
    }

    @SubscribeEvent
    static void takesThisLong(LivingEntityUseItemEvent.Start event) {
        if (bodyInFrontOf(event.getEntity(), event.getItem()) != null) {
            event.setDuration(event.getItem().is(CraftingContent.FLINT_KNIFE) ? WITH_A_KNIFE : WITHOUT);
        }
    }

    @SubscribeEvent
    static void stopWhenLookingAway(LivingEntityUseItemEvent.Tick event) {
        if (!event.getItem().is(TOOLS)) {
            return;
        }
        AnimalBody body = bodyInFrontOf(event.getEntity(), event.getItem());
        if (body == null) {
            event.getEntity().stopUsingItem();
        } else if (event.getDuration() % STROKE == 0) {
            body.level().playSound(event.getEntity(), body.blockPosition(), AnimalsContent.CUTTING.get(), event.getEntity().getSoundSource(), 0.5F, 0.8F + 0.4F * body.level().getRandom().nextFloat());
        }
    }

    @SubscribeEvent
    static void cutOffAPiece(LivingEntityUseItemEvent.Finish event) {
        AnimalBody body = bodyInFrontOf(event.getEntity(), event.getItem());
        if (body != null && event.getEntity() instanceof ServerPlayer player) {
            body.cutOff(player.level());
            event.getResultStack().hurtAndBreak(1, player, player.getUsedItemHand().asEquipmentSlot());
        }
    }
}
