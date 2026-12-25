package io.github.chabelabela.evolutioncraft.mixin;

import net.minecraft.client.tutorial.CompletedTutorialStepInstance;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.client.tutorial.TutorialStepInstance;
import net.minecraft.client.tutorial.TutorialSteps;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * After moving and looking around, Minecraft's tutorial tells players to punch a tree and make planks. Neither works here, so
 * those parts are over before they begin. The player's settings still say which part is next, so plain Minecraft can go on with it.
 */
@Mixin(TutorialSteps.class)
abstract class TutorialStepsMixin {
    @Inject(method = "create", at = @At("HEAD"), cancellable = true)
    private void evolutioncraft$endAfterMoving(Tutorial tutorial, CallbackInfoReturnable<TutorialStepInstance> result) {
        if ((Object) this != TutorialSteps.MOVEMENT) {
            result.setReturnValue(new CompletedTutorialStepInstance(tutorial));
        }
    }
}
