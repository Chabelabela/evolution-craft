package io.github.chabelabela.evolutioncraft.crafting;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemUseAnimation;
import org.jspecify.annotations.Nullable;

/** A tool that can be put into the crafting grid too. There it loses one use instead of being used up. */
public class StoneTool extends Item {
    public StoneTool(Properties properties) {
        super(properties);
    }

    /** How it's held while it cuts up an animal. */
    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BRUSH;
    }

    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemInstance tool) {
        ItemStack worn = tool instanceof ItemStack stack ? stack.copyWithCount(1) : ((ItemStackTemplate) tool).create();
        worn.setDamageValue(worn.getDamageValue() + 1);
        return worn.isBroken() ? null : ItemStackTemplate.fromStack(worn);
    }
}
