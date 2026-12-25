package io.github.chabelabela.evolutioncraft.knowledge;

import java.util.Collection;

/** What the rules have to know about a discovery. K is what names one: a ResourceKey in the game, a word in the plain tests. */
public interface Definition<K> {
    Kind kind();

    Collection<K> needs();

    /** How many thoughts an idea takes. 0 for everything else. */
    int thoughts();
}
