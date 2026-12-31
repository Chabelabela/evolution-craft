package io.github.chabelabela.evolutioncraft.animals;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** A body that's tied to somebody with a cord comes along, but it's heavy. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class Dragging {
    /** This makes players slower. The game tells it to the player's own client, which decides about sprinting. */
    private static final Identifier SLOWER = EvolutionCraft.id("dragging");
    /** In cubic blocks, as wide and as high as the living animal. A goat is just below the first one, and a camel below the second. */
    private static final double SMALL = 1.1;
    private static final double MOVABLE = 10;

    private Dragging() {
    }

    public static boolean isDragging(Player player) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        return speed != null && speed.hasModifier(SLOWER);
    }

    private static double size(EntityType<?> animal) {
        return animal.getWidth() * animal.getWidth() * animal.getHeight();
    }

    /** A right-click on a body, with anything that doesn't cut. */
    static InteractionResult tieOrUntie(AnimalBody body, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (body.getLeashHolder() == player) {
            if (player instanceof ServerPlayer) {
                body.removeLeash();
                body.playSound(SoundEvents.LEAD_UNTIED);
                if (!player.hasInfiniteMaterials()) {
                    player.getInventory().placeItemBackInInventory(CraftingContent.CORD.toStack(), Prediction.SERVER_ONLY);
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (!held.is(CraftingContent.CORD) || body.isLeashed()) {
            return InteractionResult.PASS;
        }
        if (size(body.kind()) > MOVABLE) {
            return refuse(player, "too_heavy");
        }
        if (isDragging(player)) {
            return refuse(player, "only_one_body");
        }
        if (player instanceof ServerPlayer) {
            held.consume(1, player);
            body.setLeashedTo(player, true);
            body.playSound(SoundEvents.LEAD_TIED);
            player.getAttribute(Attributes.MOVEMENT_SPEED).addOrUpdateTransientModifier(
                    new AttributeModifier(SLOWER, size(body.kind()) > SMALL ? -0.5 : -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            player.setSprinting(false);
        }
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult refuse(Player player, String why) {
        if (player instanceof ServerPlayer) {
            player.sendOverlayMessage(Component.translatable("message.evolutioncraft." + why));
        }
        return InteractionResult.FAIL;
    }

    /** However the cord came off, or if the body is suddenly somewhere else, nothing holds the player back any more. */
    @SubscribeEvent
    static void letGo(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && isDragging(player)
                && Leashable.leashableLeashedTo(player).stream().noneMatch(AnimalBody.class::isInstance)) {
            player.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(SLOWER);
        }
    }
}
