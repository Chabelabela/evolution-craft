package io.github.chabelabela.evolutioncraft.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

/**
 * Something that a stone can be shaped into: a file in data/evolutioncraft/evolutioncraft/knapping_shape.
 *
 * @param cells     what has to be left of the stone. The top of the drawing is the top in the Chronicle too
 * @param makes     the tool
 * @param discovery what the player discovers by finishing it, if it's anything
 * @param drawnAt   the entry in the Chronicle where it's drawn
 */
public record KnappingShape(Cells cells, Holder<Item> makes, Optional<ResourceKey<Discovery>> discovery, ResourceKey<Discovery> drawnAt) {
    public static final ResourceKey<Registry<KnappingShape>> REGISTRY = ResourceKey.createRegistryKey(EvolutionCraft.id("knapping_shape"));

    /** So many cells may be left around a shape when it's finished. */
    static final int TOO_MANY = 2;

    private static final Codec<Cells> CELLS = Codec.STRING.listOf().comapFlatMap(KnappingShape::read, Cells::rows);
    static final Codec<KnappingShape> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    CELLS.fieldOf("cells").forGetter(KnappingShape::cells),
                    Item.CODEC.fieldOf("makes").forGetter(KnappingShape::makes),
                    ResourceKey.codec(Discovery.REGISTRY).optionalFieldOf("discovery").forGetter(KnappingShape::discovery),
                    ResourceKey.codec(Discovery.REGISTRY).fieldOf("drawn_at").forGetter(KnappingShape::drawnAt))
            .apply(instance, KnappingShape::new));

    private static DataResult<Cells> read(List<String> rows) {
        try {
            Cells cells = Cells.parse(rows);
            return Cells.STONE.contains(cells) ? DataResult.success(cells) : DataResult.error(() -> "This shape is bigger than a stone: " + rows);
        } catch (IllegalArgumentException e) {
            return DataResult.error(e::getMessage);
        }
    }
}
