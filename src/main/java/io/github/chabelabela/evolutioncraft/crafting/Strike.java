package io.github.chabelabela.evolutioncraft.crafting;

import org.jspecify.annotations.Nullable;

/** One strike on an edge cell. The flake that breaks off is 3 cells wide and runs in the direction dx, dy, away from the side that was hit. */
public record Strike(int x, int y, int dx, int dy, int depth) {
    /** How deep a normal strike goes, and a light one. */
    public static final int NORMAL = 2;
    public static final int LIGHT = 1;

    /** A strike at a point on the stone, measured in cells from the upper left. It comes from the nearest open side of the cell there. */
    public static @Nullable Strike at(Cells stone, double x, double y, int depth) {
        int cellX = (int) Math.floor(x);
        int cellY = (int) Math.floor(y);
        if (!stone.has(cellX, cellY)) {
            return null;
        }
        double left = x - cellX;
        double top = y - cellY;
        Strike nearest = null;
        double distance = 1;
        for (Strike strike : new Strike[] {
                new Strike(cellX, cellY, 1, 0, depth), new Strike(cellX, cellY, -1, 0, depth),
                new Strike(cellX, cellY, 0, 1, depth), new Strike(cellX, cellY, 0, -1, depth)}) {
            double fromSide = strike.dx > 0 ? left : strike.dx < 0 ? 1 - left : strike.dy > 0 ? top : 1 - top;
            if (!stone.has(cellX - strike.dx, cellY - strike.dy) && fromSide <= distance) {
                nearest = strike;
                distance = fromSide;
            }
        }
        return nearest;
    }
}
