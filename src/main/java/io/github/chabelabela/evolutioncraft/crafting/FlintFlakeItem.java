package io.github.chabelabela.evolutioncraft.crafting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Cuts grass. The fibre comes from the loot modifier fibre_from_grass. */
final class FlintFlakeItem extends Item {
    FlintFlakeItem(Properties properties) {
        super(properties);
    }

    // Minecraft's tools don't wear on anything that breaks at a touch, like grass
    @Override
    public boolean mineBlock(ItemStack flake, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (state.is(CraftingContent.GIVES_FIBRE)) {
            flake.hurtAndBreak(1, miner, EquipmentSlot.MAINHAND);
            return true;
        }
        return super.mineBlock(flake, level, state, pos, miner);
    }
}
