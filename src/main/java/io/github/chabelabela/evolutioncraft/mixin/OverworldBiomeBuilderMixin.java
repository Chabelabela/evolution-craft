package io.github.chabelabela.evolutioncraft.mixin;

import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Minecraft's list of which land belongs to which climate. Three lands in it couldn't exist in our world, so real ones take
 * their place. Mushroom islands get the land that fits their climate, and the pale garden becomes a dark forest. The deep dark
 * is left out, so the caves are the same there as everywhere else.
 */
@Mixin(OverworldBiomeBuilder.class)
abstract class OverworldBiomeBuilderMixin {
    @Shadow
    @Final
    private Climate.Parameter[] temperatures;

    @Shadow
    @Final
    private Climate.Parameter[] humidities;

    /** Ordinary land for every temperature and humidity. */
    @Shadow
    @Final
    private ResourceKey<Biome>[][] MIDDLE_BIOMES;

    @ModifyVariable(method = "addBiomes", at = @At("HEAD"), argsOnly = true)
    private Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> evolutioncraft$onlyRealLand(
            Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> list) {
        return entry -> {
            ResourceKey<Biome> land = entry.getSecond();
            if (land == Biomes.MUSHROOM_FIELDS) {
                this.evolutioncraft$addIslands(list, entry.getFirst());
            } else if (land == Biomes.PALE_GARDEN) {
                list.accept(Pair.of(entry.getFirst(), Biomes.DARK_FOREST));
            } else if (land != Biomes.DEEP_DARK) {
                list.accept(entry);
            }
        };
    }

    @Unique
    private void evolutioncraft$addIslands(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> list, Climate.ParameterPoint farSea) {
        for (int i = 0; i < this.temperatures.length; i++) {
            for (int j = 0; j < this.humidities.length; j++) {
                var climate = new Climate.ParameterPoint(this.temperatures[i], this.humidities[j], farSea.continentalness(),
                        farSea.erosion(), farSea.depth(), farSea.weirdness(), farSea.offset());
                list.accept(Pair.of(climate, this.MIDDLE_BIOMES[i][j]));
            }
        }
    }
}
