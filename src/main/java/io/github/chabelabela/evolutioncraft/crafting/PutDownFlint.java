package io.github.chabelabela.evolutioncraft.crafting;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

/** Whoever sneaks can put a flint on the ground to shape it. The flint is Minecraft's own item, so this is an event. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class PutDownFlint {
    private PutDownFlint() {
    }

    @SubscribeEvent
    static void putDown(UseItemOnBlockEvent event) {
        Player player = event.getPlayer();
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK || !event.getItemStack().is(Items.FLINT)
                || player == null || !player.isSecondaryUseActive()) {
            return;
        }
        Level level = event.getLevel();
        BlockPlaceContext place = new BlockPlaceContext(event.getUseOnContext());
        BlockPos pos = place.getClickedPos();
        BlockState core = CraftingContent.FLINT_CORE.get().defaultBlockState();
        // A click on a flint that lies there already is meant for that one, for example with a loose stone in the other hand
        if (level.getBlockState(event.getPos()).is(core.getBlock()) || !place.canPlace() || !core.canSurvive(level, pos)
                || !player.mayUseItemAt(pos, place.getClickedFace(), event.getItemStack())) {
            return;
        }
        level.setBlock(pos, core, Block.UPDATE_ALL_IMMEDIATE);
        BlockSoundSet sounds = core.getSounds(level, pos, player);
        sounds.placeSound().ifPresent(sound -> level.playSound(player, pos, sound, SoundSource.BLOCKS, 0.7F, sounds.pitch()));
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, core));
        event.getItemStack().consume(1, player);
        event.cancelWithResult(InteractionResult.SUCCESS);
    }
}
