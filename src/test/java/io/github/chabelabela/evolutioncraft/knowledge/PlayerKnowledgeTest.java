package io.github.chabelabela.evolutioncraft.knowledge;

import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HIDDEN;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HINTED;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.KNOWN;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.TOLD;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.YOURS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PlayerKnowledgeTest {
    private record Thing(Kind kind, int thoughts, List<String> needs) implements Definition<String> {
        Thing(Kind kind, int thoughts, String... needs) {
            this(kind, thoughts, List.of(needs));
        }
    }

    private static final Map<String, Thing> THINGS = Map.of(
            "edge", new Thing(Kind.HANDS_ON, 0),
            "fire", new Thing(Kind.HANDS_ON, 0, "edge"),
            "hides", new Thing(Kind.IDEA, 6, "edge", "fire"),
            "clothes", new Thing(Kind.IDEA, 8, "hides"),
            "stone", new Thing(Kind.FIND, 0),
            "glass", new Thing(Kind.FIND, 0),
            "hen", new Thing(Kind.HANDS_ON, 0, "egg"),
            "egg", new Thing(Kind.HANDS_ON, 0, "hen"),
            "first page", new Thing(Kind.PAGE, 0),
            "last page", new Thing(Kind.PAGE, 0, "stone", "glass"));

    private static final TribeKnowledge<String> NOTHING = TribeKnowledge.nothing();

    @Test
    void whatNeedsNothingIsHintedFromTheStart() {
        assertEquals(HINTED, player(NOTHING).state("edge"));
    }

    @Test
    void theRestIsHiddenUntilEverythingItNeedsCanBeUsed() {
        assertEquals(HIDDEN, player(NOTHING).state("fire"));
        assertEquals(HINTED, player(NOTHING, "edge").state("fire"));
        assertEquals(HIDDEN, player(NOTHING.learn("edge")).state("hides"));
        assertEquals(HINTED, player(NOTHING.learn("edge"), "fire").state("hides"));
    }

    @Test
    void whatNeedsItselfInTheEndStaysHidden() {
        assertEquals(HIDDEN, player(NOTHING).state("hen"));
        assertEquals(HIDDEN, player(NOTHING).state("egg"));
    }

    @Test
    void handsOnDiscoveriesWorkFromTheMomentTheyHappen() {
        assertEquals(YOURS, player(NOTHING, "edge").state("edge"));
        assertTrue(player(NOTHING, "edge").canUse("edge"));
        assertFalse(player(NOTHING).canUse("edge"));
    }

    @Test
    void ideasOnlyWorkOnceTheTribeKnowsThem() {
        PlayerKnowledge<String> before = player(NOTHING.learn("edge").learn("fire"), "hides");
        assertEquals(YOURS, before.state("hides"));
        assertFalse(before.canUse("hides"));

        PlayerKnowledge<String> told = player(before.tell());
        assertEquals(TOLD, told.state("hides"));
        assertFalse(told.canUse("hides"));
        assertEquals(HIDDEN, told.state("clothes"));

        PlayerKnowledge<String> after = player(told.tribe().think("hides", 6, 6));
        assertEquals(KNOWN, after.state("hides"));
        assertTrue(after.canUse("hides"));
        assertEquals(HINTED, after.state("clothes"));
    }

    @Test
    void theTribeKnowsHandsOnDiscoveriesAndFindsOnceTheyAreTold() {
        TribeKnowledge<String> tribe = player(NOTHING, "edge", "fire", "stone").tell();
        assertEquals(Set.of("edge", "fire", "stone"), tribe.known());
    }

    @Test
    void whatTheTribeHeardFromSomeoneElseIsNotYoursAnyMore() {
        assertEquals(KNOWN, player(NOTHING.learn("edge"), "edge").state("edge"));
        assertEquals(TOLD, player(NOTHING.hear("hides"), "hides").state("hides"));
    }

    @Test
    void discoveriesOnlyHappenWhileTheyAreHinted() {
        assertTrue(player(NOTHING).canHappen("edge"));
        assertFalse(player(NOTHING).canHappen("fire"));
        assertFalse(player(NOTHING, "edge").canHappen("edge"));
        assertFalse(player(NOTHING.learn("edge")).canHappen("edge"));
        assertFalse(player(NOTHING.learn("edge").learn("fire").hear("hides")).canHappen("hides"));
    }

    @Test
    void nothingHintsAtFindsButTheyCanAlwaysHappenOnce() {
        assertEquals(HIDDEN, player(NOTHING).state("stone"));
        assertTrue(player(NOTHING).canHappen("stone"));
        assertEquals(YOURS, player(NOTHING, "stone").state("stone"));
        assertFalse(player(NOTHING, "stone").canHappen("stone"));
        assertFalse(player(NOTHING.learn("stone")).canHappen("stone"));
    }

    @Test
    void pagesAppearWhenTheTribeKnowsWhatTheyNeed() {
        assertEquals(KNOWN, player(NOTHING).state("first page"));
        assertEquals(HIDDEN, player(NOTHING.learn("stone"), "glass").state("last page"));
        assertEquals(KNOWN, player(NOTHING.learn("stone").learn("glass")).state("last page"));
        assertFalse(player(NOTHING).canHappen("last page"));
    }

    @Test
    void namesFromAnOldWorldThatNoLongerExistDoNothing() {
        PlayerKnowledge<String> player = player(NOTHING.learn("magic").hear("spells"), "wands");
        for (String name : List.of("magic", "spells", "wands")) {
            assertEquals(HIDDEN, player.state(name));
            assertFalse(player.canUse(name));
            assertFalse(player.canHappen(name));
        }
        assertEquals(player.tribe(), player.tell());
    }

    private static PlayerKnowledge<String> player(TribeKnowledge<String> tribe, String... untold) {
        return new PlayerKnowledge<>(THINGS::get, new LinkedHashSet<>(List.of(untold)), tribe);
    }
}
