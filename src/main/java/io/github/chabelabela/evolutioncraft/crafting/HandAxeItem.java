package io.github.chabelabela.evolutioncraft.crafting;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.world.Trees;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Fells trees: everything above the place where it cuts comes down with it. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class HandAxeItem extends StoneTool {
    /** How much longer it takes for every further log, compared to a single one. */
    private static final float LONGER_PER_LOG = 0.2F;

    HandAxeItem(Properties properties) {
        super(properties);
    }

    @SubscribeEvent
    static void takeLongerForWholeTrees(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (player.getMainHandItem().getItem() instanceof HandAxeItem) {
            event.getPosition().ifPresent(pos -> event.setNewSpeed(event.getNewSpeed() / (1 + LONGER_PER_LOG * Trees.logsAbove(player.level(), pos).size())));
        }
    }

    // Minecraft asks this just before it takes the block away, and not at all in creative mode
    @Override
    public boolean mineBlock(ItemStack axe, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (level instanceof ServerLevel serverLevel) {
            Set<BlockPos> logs = Trees.logsAbove(level, pos);
            ItemStack tool = axe.copy();
            logs.forEach(log -> bringDown(serverLevel, log, pos, miner, tool));
            axe.hurtAndBreak(logs.size(), miner, EquipmentSlot.MAINHAND);
            if (!logs.isEmpty()) { // one deep crack for all of them, because so many normal sounds at once would be far too loud
                state.getSounds(level, pos, miner).breakSound().ifPresent(sound -> level.playSound(null, pos, sound, SoundSource.BLOCKS, 1, 0.5F));
            }
        }
        return super.mineBlock(axe, level, state, pos, miner);
    }

    /** Takes one log away. What it drops lands at the foot of the tree. */
    private static void bringDown(ServerLevel level, BlockPos log, BlockPos foot, LivingEntity miner, ItemStack axe) {
        BlockState state = level.getBlockState(log);
        Block.getDrops(state, level, log, null, miner, axe).forEach(drop -> Block.popResource(level, foot, drop));
        level.removeBlock(log, false);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), log.getX() + 0.5, log.getY() + 0.5, log.getZ() + 0.5, 12, 0.25, 0.25, 0.25, 0.05);
    }
}
