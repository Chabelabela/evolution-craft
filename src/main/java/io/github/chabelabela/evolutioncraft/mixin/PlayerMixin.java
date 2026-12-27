package io.github.chabelabela.evolutioncraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.chabelabela.evolutioncraft.survival.Cold;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** This is what's asked before somebody sprints. Whoever is too hungry can't, and neither can whoever is too cold. */
@Mixin(Player.class)
abstract class PlayerMixin {
    @ModifyReturnValue(method = "hasEnoughFoodToDoExhaustiveManoeuvres", at = @At("RETURN"))
    private boolean evolutioncraft$tooColdToRun(boolean canRun) {
        return canRun && Cold.warmth((Player) (Object) this).canRun();
    }
}
