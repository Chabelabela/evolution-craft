package io.github.chabelabela.evolutioncraft.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Only the HUD asks this, to decide whether to draw the experience bar and the level. The other bars stay as they are. */
@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin {
    @Inject(method = "hasExperience", at = @At("HEAD"), cancellable = true)
    private void evolutioncraft$hideExperience(CallbackInfoReturnable<Boolean> result) {
        result.setReturnValue(false);
    }
}
