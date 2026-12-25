package io.github.chabelabela.evolutioncraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.level.levelgen.WorldDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Without a Nether and an End, Minecraft calls a world experimental and warns the player about it. Here every world is like that. */
@Mixin(WorldDimensions.class)
abstract class WorldDimensionsMixin {
    @ModifyExpressionValue(method = "bake", at = @At(value = "INVOKE", target = "Ljava/util/Set;containsAll(Ljava/util/Collection;)Z"))
    private boolean evolutioncraft$overworldIsEnough(boolean hasAllThree) {
        return true;
    }
}
