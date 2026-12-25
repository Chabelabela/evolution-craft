package io.github.chabelabela.evolutioncraft.mixin;

import io.github.chabelabela.evolutioncraft.world.Banished;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Every new entity comes from this one method. It may return null (vanilla does that for monsters on peaceful),
 * so everything that calls it already copes with getting nothing.
 */
@Mixin(EntityType.class)
abstract class EntityTypeMixin {
    @Inject(
            method = "create(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/EntitySpawnRequest;)Lnet/minecraft/world/entity/Entity;",
            at = @At("HEAD"),
            cancellable = true)
    private void evolutioncraft$keepBanishedOut(Level level, EntitySpawnRequest request, CallbackInfoReturnable<Entity> result) {
        if (Banished.keepsOut((EntityType<?>) (Object) this, request)) {
            result.setReturnValue(null);
        }
    }
}
