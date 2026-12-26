package io.github.chabelabela.evolutioncraft.crafting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ShapesTest {
    private static final Path FOLDER = Path.of("src/main/resources/data/evolutioncraft/evolutioncraft/knapping_shape");
    private static final int LIMIT = 8;
    private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    @Test
    void everyShapeCanBeFinishedInAtMostEightStrikes() throws IOException {
        Map<String, Integer> strikes = new TreeMap<>();
        for (Path file : files()) {
            strikes.put(file.getFileName().toString().replace(".json", ""), fewestStrikes(cells(file)));
        }
        assertTrue(strikes.values().stream().allMatch(count -> count <= LIMIT), strikes.toString());
        // The numbers in section 3 of the spec
        assertEquals(5, strikes.get("hand_axe"));
        assertEquals(4, strikes.get("scraper"));
        assertEquals(7, strikes.get("spear_point"));
    }

    private static List<Path> files() throws IOException {
        try (var files = Files.list(FOLDER)) {
            return files.toList();
        }
    }

    private static Cells cells(Path file) throws IOException {
        return Cells.parse(Pattern.compile("(?<=\")[.#]+(?=\")").matcher(Files.readString(file)).results().map(MatchResult::group).toList());
    }

    /** Tries every strike that leaves the shape whole, then every second one, and so on. */
    private static int fewestStrikes(Cells shape) {
        Set<Cells> stones = Set.of(Cells.STONE);
        for (int strikes = 0; strikes <= LIMIT; strikes++) {
            if (stones.stream().anyMatch(stone -> stone.without(shape).count() <= KnappingShape.TOO_MANY)) {
                return strikes;
            }
            stones = stones.parallelStream().flatMap(stone -> afterOneStrike(stone, shape)).collect(Collectors.toSet());
        }
        return LIMIT + 1;
    }

    private static Stream<Cells> afterOneStrike(Cells stone, Cells shape) {
        Stream.Builder<Cells> after = Stream.builder();
        for (int cell = 0; cell < Cells.SIZE * Cells.SIZE; cell++) {
            int x = cell % Cells.SIZE;
            int y = cell / Cells.SIZE;
            for (int[] side : SIDES) {
                if (stone.has(x, y) && !stone.has(x - side[0], y - side[1])) {
                    for (int depth : new int[] {Strike.LIGHT, Strike.NORMAL}) {
                        after.add(stone.without(stone.hitBy(new Strike(x, y, side[0], side[1], depth))));
                    }
                }
            }
        }
        return after.build().filter(cells -> cells.contains(shape));
    }
}
