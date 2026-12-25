package io.github.chabelabela.evolutioncraft.test;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;

/** What Minecraft normally puts into the land and we don't want. */
final class RemovedFromLandTest {
    static void noVanillaStructures(GameTestHelper helper) {
        List<String> left = helper.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE).listElements()
                .filter(structure -> structure.value().biomes().size() > 0)
                .map(Holder::getRegisteredName)
                .toList();
        helper.assertValueEqual(left, List.of(), "structures that still appear");
        helper.succeed();
    }

    static void noDungeonsWellsOrInfestedStone(GameTestHelper helper) {
        Set<String> unwanted = Set.of("minecraft:monster_room", "minecraft:monster_room_deep", "minecraft:desert_well", "minecraft:ore_infested");
        Set<String> left = new TreeSet<>();
        helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).listElements()
                .flatMap(biome -> biome.value().getGenerationSettings().features().stream())
                .flatMap(step -> step.stream().map(Holder::getRegisteredName))
                .filter(unwanted::contains)
                .forEach(left::add);
        helper.assertValueEqual(left, Set.of(), "features that still appear");
        helper.succeed();
    }
}
