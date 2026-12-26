package io.github.chabelabela.evolutioncraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.chabelabela.evolutioncraft.crafting.StoneTool;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The recipe book leaves out everything that's damaged. Our tools are only a little more worn after crafting, so it may use them. */
@Mixin(Inventory.class)
abstract class InventoryMixin {
    @ModifyReturnValue(method = "isUsableForCrafting", at = @At("RETURN"))
    private static boolean evolutioncraft$wornToolsToo(boolean usable, ItemStack stack) {
        return usable || stack.getItem() instanceof StoneTool;
    }
}
