package io.github.chabelabela.evolutioncraft.world;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTraderSpawner;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ModifyCustomSpawnersEvent;

/**
 * Creatures that don't belong in a realistic world. Biomes don't spawn them (biome modifier "banish"), the spawners
 * that work without biomes are gone, and {@link #keepsOut} catches every other way one could appear.
 */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class Banished {
    private static final TagKey<EntityType<?>> TAG = TagKey.create(Registries.ENTITY_TYPE, EvolutionCraft.id("banished"));

    /** Someone asked for the creature, or it exists already and is only loaded or moved. */
    private static final Set<EntitySpawnReason> ALLOWED = EnumSet.of(
            EntitySpawnReason.COMMAND,
            EntitySpawnReason.SPAWN_ITEM_USE,
            EntitySpawnReason.DISPENSER,
            EntitySpawnReason.BUCKET,
            EntitySpawnReason.STRUCTURE,
            EntitySpawnReason.LOAD,
            EntitySpawnReason.DIMENSION_TRAVEL);

    private Banished() {
    }

    /** Asked by EntityTypeMixin whenever the game is about to create any entity. */
    public static boolean keepsOut(EntityType<?> type, EntitySpawnRequest request) {
        return !request.ignoreChecks() && !ALLOWED.contains(request.reason()) && isBanished(type);
    }

    public static boolean isBanished(EntityType<?> type) {
        return BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type).is(TAG);
    }

    @SubscribeEvent
    static void removeSpawners(ModifyCustomSpawnersEvent event) {
        event.getCustomSpawners().removeIf(spawner -> spawner instanceof PhantomSpawner
                || spawner instanceof PatrolSpawner
                || spawner instanceof CatSpawner
                || spawner instanceof VillageSiege
                || spawner instanceof WanderingTraderSpawner);
    }
}
