package io.github.chabelabela.evolutioncraft.mixin;

import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

/** The bar that points to other players gives away where everyone is. It's off unless someone switches it on with the game rule. */
@Mixin(GameRules.class)
abstract class GameRulesMixin {
    @ModifyArg(method = "<clinit>", index = 2,
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=locator_bar")),
            at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/world/level/gamerules/GameRules;registerBoolean(Ljava/lang/String;Lnet/minecraft/world/level/gamerules/GameRuleCategory;Z)Lnet/minecraft/world/level/gamerules/GameRule;"))
    private static boolean evolutioncraft$locatorBarIsOffByDefault(boolean on) {
        return false;
    }
}
