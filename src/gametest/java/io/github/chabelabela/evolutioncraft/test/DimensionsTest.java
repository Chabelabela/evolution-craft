package io.github.chabelabela.evolutioncraft.test;

import com.mojang.serialization.Lifecycle;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

final class DimensionsTest {
    static void everyWorldTypeHasOnlyTheOverworld(GameTestHelper helper) {
        forEachWorldType(helper, (name, dimensions) ->
                helper.assertValueEqual(dimensions.dimensions().keySet(), Set.of(LevelStem.OVERWORLD), "dimensions of " + name));
        helper.succeed();
    }

    /** Minecraft warns about experimental worlds when they're made and when they're opened. */
    static void noWorldTypeCountsAsExperimental(GameTestHelper helper) {
        var none = new MappedRegistry<>(Registries.LEVEL_STEM, Lifecycle.stable()).freeze();
        forEachWorldType(helper, (name, dimensions) ->
                helper.assertValueEqual(dimensions.bake(none).lifecycle(), Lifecycle.stable(), "lifecycle of " + name));
        helper.succeed();
    }

    private static void forEachWorldType(GameTestHelper helper, BiConsumer<String, WorldDimensions> check) {
        helper.getLevel().registryAccess().lookupOrThrow(Registries.WORLD_PRESET).listElements()
                .filter(preset -> !preset.is(WorldPresets.FLAT_ALL_DIMENSIONS)) // the test server's own world
                .forEach(preset -> check.accept(preset.getRegisteredName(), preset.value().createWorldDimensions()));
    }
}
