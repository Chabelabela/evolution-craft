package io.github.chabelabela.evolutioncraft.crafting;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Which of the 8 by 8 cells of a stone are there, one bit for each, row by row from the upper left. */
public record Cells(long bits) {
    /** How many cells are in a row, and how many rows there are. */
    public static final int SIZE = 8;

    public static final Cells NONE = new Cells(0);
    /** A stone that nobody has struck yet. It looks the same from all four sides. */
    public static final Cells STONE = parse(List.of(
            "..####..",
            ".######.",
            "########",
            "########",
            "########",
            "########",
            ".######.",
            "..####.."));

    /** Reads rows of # for a cell and . for none. */
    public static Cells parse(List<String> rows) {
        if (rows.size() != SIZE || !rows.stream().allMatch(row -> row.matches("[.#]{" + SIZE + "}"))) {
            throw new IllegalArgumentException("Not " + SIZE + " rows of " + SIZE + " cells, each # or .: " + rows);
        }
        long bits = 0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                bits |= rows.get(y).charAt(x) == '#' ? bit(x, y) : 0;
            }
        }
        return new Cells(bits);
    }

    /** The same rows that {@link #parse} reads. */
    public List<String> rows() {
        return IntStream.range(0, SIZE)
                .mapToObj(y -> IntStream.range(0, SIZE).mapToObj(x -> this.has(x, y) ? "#" : ".").collect(Collectors.joining()))
                .toList();
    }

    private static long bit(int x, int y) {
        return 1L << y * SIZE + x;
    }

    public boolean has(int x, int y) {
        return x >= 0 && x < SIZE && y >= 0 && y < SIZE && (this.bits & bit(x, y)) != 0;
    }

    public int count() {
        return Long.bitCount(this.bits);
    }

    public boolean contains(Cells other) {
        return (other.bits & ~this.bits) == 0;
    }

    public Cells without(Cells other) {
        return new Cells(this.bits & ~other.bits);
    }

    /** Turns it clockwise by this many quarters. */
    public Cells turn(int quarters) {
        Cells turned = this;
        for (int i = 0; i < quarters; i++) {
            long bits = 0;
            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {
                    bits |= turned.has(x, y) ? bit(SIZE - 1 - y, x) : 0;
                }
            }
            turned = new Cells(bits);
        }
        return turned;
    }

    /** The cells that this strike breaks off. */
    public Cells hitBy(Strike strike) {
        long broken = 0;
        for (int inwards = 0; inwards < strike.depth(); inwards++) {
            for (int sideways = -1; sideways <= 1; sideways++) {
                // One of dx and dy is always 0, so swapping them gives the direction along the side
                int x = strike.x() + inwards * strike.dx() + sideways * strike.dy();
                int y = strike.y() + inwards * strike.dy() + sideways * strike.dx();
                broken |= this.has(x, y) ? bit(x, y) : 0;
            }
        }
        return new Cells(broken);
    }
}
