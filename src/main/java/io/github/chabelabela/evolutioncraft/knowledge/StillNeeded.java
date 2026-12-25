package io.github.chabelabela.evolutioncraft.knowledge;

/** What a tribe still needs before it can end the Stone Age. 0 and false mean that it has enough. */
public record StillNeeded(int discoveries, boolean handsOnTheWall, int members, boolean handPrint) {
    private static final int DISCOVERIES = 10;
    private static final int MEMBERS = 3;

    public static StillNeeded with(int discoveries, boolean handsOnTheWall, int members, boolean handPrint) {
        return new StillNeeded(Math.max(0, DISCOVERIES - discoveries), !handsOnTheWall, Math.max(0, MEMBERS - members), !handPrint);
    }
}
