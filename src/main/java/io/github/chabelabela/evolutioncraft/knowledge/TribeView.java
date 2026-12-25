package io.github.chabelabela.evolutioncraft.knowledge;

import net.minecraft.resources.ResourceKey;

/** What the Chronicle says about a player's tribe. */
record TribeView(TribeKnowledge<ResourceKey<Discovery>> knowledge, int members) {
}
