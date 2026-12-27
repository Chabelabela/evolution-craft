package io.github.chabelabela.evolutioncraft.fire;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

/** A handful of dry grass takes a little fire from burning wood. Some of that wood is Minecraft's own, so this is an event. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class TakeEmber {
    private static final TagKey<Item> TINDER = TagKey.create(Registries.ITEM, EvolutionCraft.id("tinder"));
    private static final TagKey<Block> BURNING_WOOD = TagKey.create(Registries.BLOCK, EvolutionCraft.id("burning_wood"));

    private TakeEmber() {
    }

    /** Whether there's a fire on this block to take an ember from. */
    public static boolean isPossible(BlockState state) {
        return state.is(BURNING_WOOD) && state.getValueOrElse(BlockStateProperties.LIT, true)
                && state.getValueOrElse(FirePitBlock.FIRE, FirePitBlock.Stage.BURNING) != FirePitBlock.Stage.COLD;
    }

    @SubscribeEvent
    static void take(UseItemOnBlockEvent event) {
        Player player = event.getPlayer();
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK || !event.getItemStack().is(TINDER)
                || player == null || !isPossible(event.getLevel().getBlockState(event.getPos()))) {
            return;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            ItemStack tinder = event.getItemStack();
            tinder.consume(1, player);
            // The ember goes into the hand, because there's no time to look for it
            player.setItemInHand(event.getHand(), FireContent.EMBER.toStack());
            player.getInventory().placeItemBackInInventory(tinder, Prediction.SERVER_ONLY);
            event.getLevel().playSound(null, event.getPos(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.2F, 1.4F);
            Knowledge.discover(serverPlayer, Discovery.CARRIED_FIRE);
        }
        event.cancelWithResult(InteractionResult.SUCCESS);
    }
}
