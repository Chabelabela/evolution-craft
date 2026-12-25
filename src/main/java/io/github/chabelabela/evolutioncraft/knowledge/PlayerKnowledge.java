package io.github.chabelabela.evolutioncraft.knowledge;

import java.util.SequencedSet;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * Everything one player knows: what their tribe knows, and what happened to them that the tribe hasn't heard yet, in that order.
 * These are the rules in section 2 of the spec, in plain Java so that they can be tested without the game.
 */
public record PlayerKnowledge<K>(Function<K, @Nullable Definition<K>> definitions, SequencedSet<K> untold, TribeKnowledge<K> tribe) {
    public DiscoveryState state(K discovery) {
        Definition<K> definition = this.definitions.apply(discovery);
        if (definition == null) { // an old world can know something that a newer version doesn't have any more
            return DiscoveryState.HIDDEN;
        }
        if (this.tribe.known().contains(discovery)) {
            return DiscoveryState.KNOWN;
        }
        if (definition.kind() == Kind.PAGE) {
            return this.tribe.known().containsAll(definition.needs()) ? DiscoveryState.KNOWN : DiscoveryState.HIDDEN;
        }
        if (this.tribe.ideas().containsKey(discovery)) {
            return DiscoveryState.TOLD;
        }
        if (this.untold.contains(discovery)) {
            return DiscoveryState.YOURS;
        }
        return definition.kind() != Kind.FIND && definition.needs().stream().allMatch(this::canUse) ? DiscoveryState.HINTED : DiscoveryState.HIDDEN;
    }

    /** Whether this player can use it. That's also what counts when another discovery needs it. */
    public boolean canUse(K discovery) {
        Definition<K> definition = this.definitions.apply(discovery);
        return definition != null && (this.tribe.known().contains(discovery)
                || definition.kind() == Kind.HANDS_ON && this.untold.contains(discovery));
    }

    /** Whether it counts if it happens to this player now. */
    public boolean canHappen(K discovery) {
        Definition<K> definition = this.definitions.apply(discovery);
        return switch (this.state(discovery)) {
            case HINTED -> true;
            case HIDDEN -> definition != null && definition.kind() == Kind.FIND;
            default -> false;
        };
    }

    /** What the tribe knows after this player has told everything. */
    public TribeKnowledge<K> tell() {
        TribeKnowledge<K> after = this.tribe;
        for (K discovery : this.untold) {
            Definition<K> definition = this.definitions.apply(discovery);
            if (definition != null) {
                after = definition.kind() == Kind.IDEA ? after.hear(discovery) : after.learn(discovery);
            }
        }
        return after;
    }
}
