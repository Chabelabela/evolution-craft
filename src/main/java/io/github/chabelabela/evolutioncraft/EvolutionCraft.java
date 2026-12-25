package io.github.chabelabela.evolutioncraft;

import net.minecraft.resources.Identifier;
import net.neoforged.fml.common.Mod;

@Mod(EvolutionCraft.ID)
public final class EvolutionCraft {
    public static final String ID = "evolutioncraft";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }
}
