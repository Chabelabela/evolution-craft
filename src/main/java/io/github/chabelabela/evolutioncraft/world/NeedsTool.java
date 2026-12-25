package io.github.chabelabela.evolutioncraft.world;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Trees, stone and ore don't break by hand, or with a tool that isn't made for them. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class NeedsTool {
    public static final TagKey<Block> TAG = TagKey.create(Registries.BLOCK, EvolutionCraft.id("needs_tool"));

    private NeedsTool() {
    }

    @SubscribeEvent
    static void stopBareHands(PlayerEvent.BreakSpeed event) {
        BlockState state = event.getState();
        Player player = event.getEntity();
        // Blocks without hardness, like dead coral, break at a touch. Speed 0 would make them unbreakable (0 / 0)
        if (state.is(TAG) && state.getDestroySpeed(player.level(), event.getPosition().orElse(BlockPos.ZERO)) > 0.0F) {
            // A tool that isn't made for the block works at speed 1, like a hand
            if (player.getMainHandItem().getDestroySpeed(state) <= 1.0F) {
                event.setNewSpeed(0.0F);
            }
        }
    }
}
