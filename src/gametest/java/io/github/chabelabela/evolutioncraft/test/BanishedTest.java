package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.Banished;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTraderSpawner;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ModifyCustomSpawnersEvent;

final class BanishedTest {
    /** The ocelot is a real animal, although Minecraft spawns it like a monster. */
    static void everyMonsterIsBanishedButNotTheOcelot(GameTestHelper helper) {
        List<EntityType<?>> missing = BuiltInRegistries.ENTITY_TYPE.stream()
                .filter(type -> type.getCategory() == MobCategory.MONSTER && !Banished.isBanished(type))
                .toList();
        helper.assertValueEqual(missing, List.of(), "monsters that aren't banished");
        helper.assertTrue(!Banished.isBanished(EntityTypes.OCELOT), "The ocelot is banished");
        helper.succeed();
    }

    static void biomesDontSpawnThem(GameTestHelper helper) {
        Map<String, Set<String>> found = new TreeMap<>();
        helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).listElements().forEach(biome -> {
            MobSpawnSettings spawns = biome.value().getAttributes().applyModifier(EnvironmentAttributes.NATURAL_MOB_SPAWNS, MobSpawnSettings.EMPTY);
            for (MobCategory category : MobCategory.values()) {
                spawns.getMobsToSpawn(category).unwrap().forEach(entry -> {
                    EntityType<?> type = entry.value().type();
                    if (Banished.isBanished(type)) {
                        found.computeIfAbsent(biome.key().identifier().getPath(), key -> new TreeSet<>()).add(type.toShortString());
                    }
                });
            }
        });
        helper.assertValueEqual(found, Map.of(), "banished creatures in biomes");
        helper.succeed();
    }

    static void theSpawnersThatDontNeedBiomesAreOff(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<CustomSpawner> spawners = new ArrayList<>(List.of(new PhantomSpawner(), new PatrolSpawner(), new CatSpawner(),
                new VillageSiege(), new WanderingTraderSpawner(level.getServer().getDataStorage())));
        NeoForge.EVENT_BUS.post(new ModifyCustomSpawnersEvent(level, spawners));
        helper.assertValueEqual(spawners, List.of(), "spawners that still run");
        helper.succeed();
    }

    static void onlyTheWaysSomeoneAsksForWork(GameTestHelper helper) {
        for (EntitySpawnReason reason : EntitySpawnReason.values()) {
            boolean allowed = switch (reason) {
                case COMMAND, SPAWN_ITEM_USE, DISPENSER, BUCKET, STRUCTURE, LOAD, DIMENSION_TRAVEL -> true;
                default -> false;
            };
            helper.assertValueEqual(EntityTypes.VILLAGER.create(helper.getLevel(), reason) != null, allowed, "villager by " + reason);
            helper.assertTrue(EntityTypes.COW.create(helper.getLevel(), reason) != null, "no cow by " + reason);
        }
        helper.succeed();
    }

    static void lightningLeavesAPigAPig(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        Pig pig = helper.spawn(EntityTypes.PIG, pos, EntitySpawnReason.COMMAND);
        helper.spawn(EntityTypes.LIGHTNING_BOLT, pos, EntitySpawnReason.TRIGGERED);
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(pig.isAlive(), "The pig turned into something else");
            helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "The lightning missed the pig");
            helper.succeed();
        });
    }

    static void aSnowGolemCantBeBuilt(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 1, 1), Blocks.SNOW_BLOCK);
        helper.setBlock(new BlockPos(1, 2, 1), Blocks.SNOW_BLOCK);
        helper.setBlock(new BlockPos(1, 3, 1), Blocks.CARVED_PUMPKIN);
        helper.runAfterDelay(5, () -> {
            helper.assertEntitiesPresent(EntityTypes.SNOW_GOLEM, new BlockPos(1, 1, 1), 0, 3);
            helper.assertBlockPresent(Blocks.CARVED_PUMPKIN, new BlockPos(1, 3, 1));
            helper.succeed();
        });
    }
}
