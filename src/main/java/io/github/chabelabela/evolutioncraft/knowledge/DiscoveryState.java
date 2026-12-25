package io.github.chabelabela.evolutioncraft.knowledge;

/** How far one player has come with a discovery. */
public enum DiscoveryState {
    /** Something it needs is still missing. */
    HIDDEN,
    /** It could happen now. */
    HINTED,
    /** It happened to this player, but the tribe hasn't heard of it. If they die, it's lost. */
    YOURS,
    /** An idea that the tribe has heard and can think about. */
    TOLD,
    /** Everyone in the tribe knows it. */
    KNOWN
}
