package io.github.chabelabela.evolutioncraft.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.codec.RegistryFixedCodec;

/** A shape as it lies on a stone, turned clockwise by some quarters. */
public record Outline(Holder<KnappingShape> shape, int turn) {
    static final Codec<Outline> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    RegistryFixedCodec.create(KnappingShape.REGISTRY).fieldOf("shape").forGetter(Outline::shape),
                    Codec.intRange(0, 3).fieldOf("turn").forGetter(Outline::turn))
            .apply(instance, Outline::new));

    public Cells cells() {
        return this.shape.value().cells().turn(this.turn);
    }

    private int tooMany(Cells stone) {
        return stone.without(this.cells()).count();
    }

    /** Everything that this stone can still become, in every direction in which it fits. */
    static List<Outline> on(Cells stone, RegistryAccess registries) {
        return registries.lookupOrThrow(KnappingShape.REGISTRY).listElements()
                .flatMap(shape -> IntStream.range(0, 4).mapToObj(turn -> new Outline(shape, turn)))
                .filter(outline -> stone.contains(outline.cells()))
                .toList();
    }

    /** What this stone is already, if it's finished. */
    static Optional<Outline> finished(Cells stone, RegistryAccess registries) {
        return on(stone, registries).stream()
                .filter(outline -> outline.tooMany(stone) <= KnappingShape.TOO_MANY)
                .min(Comparator.comparingInt(outline -> outline.tooMany(stone)));
    }
}
