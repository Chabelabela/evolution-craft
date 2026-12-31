package io.github.chabelabela.evolutioncraft.knowledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.Recipe;

/**
 * One entry in the Chronicle: a file in data/evolutioncraft/evolutioncraft/knowledge.
 * Its texts are in the language file, its picture is textures/gui/chronicle, and the hidden advancement that notices when it happens is advancement/knowledge.
 *
 * @param place its place on the cave wall, counted from the upper left, row by row
 * @param opens the recipes that the recipe book shows from then on
 */
public record Discovery(int place, Kind kind, int thoughts, List<ResourceKey<Discovery>> needs, List<ResourceKey<Recipe<?>>> opens)
        implements Definition<ResourceKey<Discovery>> {
    public static final ResourceKey<Registry<Discovery>> REGISTRY = ResourceKey.createRegistryKey(EvolutionCraft.id("knowledge"));

    /** How many places the cave wall has. */
    public static final int ROWS = 4;
    public static final int PLACES_IN_A_ROW = 5;

    public static final ResourceKey<Discovery> SHARP_EDGE = ResourceKey.create(REGISTRY, EvolutionCraft.id("sharp_edge"));
    public static final ResourceKey<Discovery> CORD = ResourceKey.create(REGISTRY, EvolutionCraft.id("cord"));
    public static final ResourceKey<Discovery> CARRIED_FIRE = ResourceKey.create(REGISTRY, EvolutionCraft.id("carried_fire"));
    public static final ResourceKey<Discovery> COOKED_MEAT = ResourceKey.create(REGISTRY, EvolutionCraft.id("cooked_meat"));
    public static final ResourceKey<Discovery> KINDLING = ResourceKey.create(REGISTRY, EvolutionCraft.id("kindling"));
    public static final ResourceKey<Discovery> HIDES = ResourceKey.create(REGISTRY, EvolutionCraft.id("hides"));
    public static final ResourceKey<Discovery> SECOND_SKIN = ResourceKey.create(REGISTRY, EvolutionCraft.id("second_skin"));
    public static final ResourceKey<Discovery> OTHERS_LIKE_US = ResourceKey.create(REGISTRY, EvolutionCraft.id("others_like_us"));
    public static final ResourceKey<Discovery> GREAT_BEAST = ResourceKey.create(REGISTRY, EvolutionCraft.id("great_beast"));
    public static final ResourceKey<Discovery> HANDS_ON_THE_WALL = ResourceKey.create(REGISTRY, EvolutionCraft.id("hands_on_the_wall"));

    static final Codec<Discovery> CODEC = RecordCodecBuilder.<Discovery>create(instance -> instance.group(
                    Codec.intRange(0, ROWS * PLACES_IN_A_ROW - 1).fieldOf("place").forGetter(Discovery::place),
                    ExtraCodecs.<Kind>legacyEnum(name -> Kind.valueOf(name.toUpperCase(Locale.ROOT))).fieldOf("kind").forGetter(Discovery::kind),
                    ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("thoughts", 0).forGetter(Discovery::thoughts),
                    ResourceKey.codec(REGISTRY).listOf().optionalFieldOf("needs", List.of()).forGetter(Discovery::needs),
                    ResourceKey.codec(Registries.RECIPE).listOf().optionalFieldOf("opens", List.of()).forGetter(Discovery::opens))
            .apply(instance, Discovery::new)).validate(discovery -> discovery.kind == Kind.IDEA == discovery.thoughts > 0
                    ? DataResult.success(discovery)
                    : DataResult.error(() -> "An idea takes thoughts, and nothing else does"));

    /** One of its texts: title, hint, idea or page. */
    public static Component text(ResourceKey<Discovery> discovery, String which) {
        return Component.translatable(discovery.identifier().toLanguageKey("knowledge", which));
    }
}
