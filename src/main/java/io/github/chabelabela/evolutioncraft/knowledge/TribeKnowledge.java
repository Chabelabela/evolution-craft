package io.github.chabelabela.evolutioncraft.knowledge;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SequencedMap;
import java.util.Set;

/**
 * What a tribe knows, and the ideas it has heard but not finished, each with the thoughts that went into it so far.
 * The ideas are in the order in which the tribe heard them. It never changes: every step gives a new one.
 */
public record TribeKnowledge<K>(Set<K> known, SequencedMap<K, Integer> ideas) {
    public TribeKnowledge {
        known = Set.copyOf(known);
        ideas = Collections.unmodifiableSequencedMap(new LinkedHashMap<>(ideas));
    }

    public static <K> TribeKnowledge<K> nothing() {
        return new TribeKnowledge<>(Set.of(), new LinkedHashMap<>());
    }

    public TribeKnowledge<K> learn(K discovery) {
        return this.pool(new TribeKnowledge<>(Set.of(discovery), new LinkedHashMap<>()));
    }

    public TribeKnowledge<K> hear(K idea) {
        return this.pool(new TribeKnowledge<>(Set.of(), new LinkedHashMap<>(Map.of(idea, 0))));
    }

    /** Thinks about an idea that the tribe has heard. Once enough thoughts are together, the tribe knows it. */
    public TribeKnowledge<K> think(K idea, int thoughts, int needed) {
        if (!this.ideas.containsKey(idea)) {
            return this;
        }
        int together = this.ideas.get(idea) + thoughts;
        return together >= needed ? this.learn(idea) : this.pool(new TribeKnowledge<>(Set.of(), new LinkedHashMap<>(Map.of(idea, together))));
    }

    /** Everything that either of the two knows. For an idea that both are thinking about, the further one counts. */
    public TribeKnowledge<K> pool(TribeKnowledge<K> other) {
        Set<K> known = new HashSet<>(this.known);
        known.addAll(other.known);
        SequencedMap<K, Integer> ideas = new LinkedHashMap<>(this.ideas);
        other.ideas.forEach((idea, thoughts) -> ideas.merge(idea, thoughts, Math::max));
        ideas.keySet().removeAll(known);
        return new TribeKnowledge<>(known, ideas);
    }
}
