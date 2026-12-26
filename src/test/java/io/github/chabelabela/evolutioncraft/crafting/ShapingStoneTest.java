package io.github.chabelabela.evolutioncraft.crafting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class ShapingStoneTest {
    private static final Cells CORNER = Cells.parse(List.of(
            "###.....",
            "#.......",
            "........",
            "........",
            "........",
            "........",
            "........",
            "........"));

    @Test
    void aStoneHas52CellsAndLooksTheSameFromAllSides() {
        assertEquals(52, Cells.STONE.count());
        assertEquals(Cells.STONE, Cells.STONE.turn(1));
    }

    @Test
    void turningGoesClockwise() {
        assertEquals(Cells.parse(List.of(
                "......##",
                ".......#",
                ".......#",
                "........",
                "........",
                "........",
                "........",
                "........")), CORNER.turn(1));
        assertEquals(CORNER.turn(2), CORNER.turn(1).turn(1));
        assertEquals(CORNER, CORNER.turn(3).turn(1));
    }

    @Test
    void onlyEightRowsOfEightCellsAreAStone() {
        assertThrows(IllegalArgumentException.class, () -> Cells.parse(List.of("########")));
        assertThrows(IllegalArgumentException.class, () -> Cells.parse(List.of("#", "#", "#", "#", "#", "#", "#", "#")));
        assertThrows(IllegalArgumentException.class, () -> Cells.parse(List.of("xxxxxxxx", "", "", "", "", "", "", "")));
    }

    @Test
    void aStrikeBreaksOffThreeCellsNextToEachOtherAndTwoDeep() {
        assertEquals(List.of(
                "..#.....",
                ".##...#.",
                "########",
                "########",
                "########",
                "########",
                ".######.",
                "..####.."), after(new Strike(4, 0, 0, 1, Strike.NORMAL)));
        assertEquals(List.of(
                "..####..",
                ".######.",
                "..######",
                "..######",
                "..######",
                "########",
                ".######.",
                "..####.."), after(new Strike(0, 3, 1, 0, Strike.NORMAL)));
    }

    @Test
    void aLightStrikeIsOnlyOneDeep() {
        assertEquals(List.of(
                "..####..",
                ".######.",
                "########",
                "########",
                "########",
                "########",
                ".######.",
                "..#....."), after(new Strike(4, 7, 0, -1, Strike.LIGHT)));
    }

    @Test
    void theNearestOpenSideIsHit() {
        // The upper left cell of the third row is open above and to the left
        assertEquals(new Strike(0, 2, 1, 0, 2), Strike.at(Cells.STONE, 0.1, 2.3, 2));
        assertEquals(new Strike(0, 2, 0, 1, 2), Strike.at(Cells.STONE, 0.3, 2.1, 2));
        // Only one side is open here, so it doesn't matter where the cell is hit
        assertEquals(new Strike(7, 4, -1, 0, 1), Strike.at(Cells.STONE, 7.1, 4.05, 1));
        assertEquals(new Strike(3, 7, 0, -1, 1), Strike.at(Cells.STONE, 3.5, 7.1, 1));
    }

    @Test
    void theMiddleAndTheGroundCannotBeHit() {
        assertNull(Strike.at(Cells.STONE, 4.5, 4.5, 2));
        assertNull(Strike.at(Cells.STONE, 0.5, 0.5, 2));
        assertNull(Strike.at(Cells.STONE, -0.5, 4.5, 2));
        assertNull(Strike.at(Cells.STONE, 8, 4.5, 2));
    }

    private static List<String> after(Strike strike) {
        return Cells.STONE.without(Cells.STONE.hitBy(strike)).rows();
    }
}
