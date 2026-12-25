package io.github.chabelabela.evolutioncraft.knowledge;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class StillNeededTest {
    @Test
    void aNewTribeNeedsEverything() {
        assertEquals(new StillNeeded(10, true, 2, true), StillNeeded.with(0, false, 1, false));
    }

    @Test
    void moreThanEnoughIsEnough() {
        assertEquals(new StillNeeded(0, false, 0, false), StillNeeded.with(12, true, 5, true));
    }
}
