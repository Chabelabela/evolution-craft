package io.github.chabelabela.evolutioncraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.chabelabela.evolutioncraft.crafting.Recipes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The crafting grid, also the one in the inventory, stays empty for something that the player's tribe doesn't know how to make. */
@Mixin(CraftingMenu.class)
abstract class CraftingMenuMixin {
    @WrapOperation(method = "slotChangedCraftingGrid", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/ResultContainer;setRecipeUsed(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/item/crafting/RecipeHolder;)Z"))
    private static boolean evolutioncraft$onlyWhatTheyCanMake(ResultContainer result, ServerPlayer player, RecipeHolder<?> recipe, Operation<Boolean> original) {
        return Recipes.canMake(player, recipe.id()) && original.call(result, player, recipe);
    }
}
