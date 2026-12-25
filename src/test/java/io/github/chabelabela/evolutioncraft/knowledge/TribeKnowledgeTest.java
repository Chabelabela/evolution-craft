package io.github.chabelabela.evolutioncraft.knowledge;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TribeKnowledgeTest {
    private static final TribeKnowledge<String> NOTHING = TribeKnowledge.nothing();

    @Test
    void thoughtsAddUpUntilTheTribeKnows() {
        TribeKnowledge<String> after = NOTHING.hear("hides").think("hides", 2, 6).think("hides", 3, 6);
        assertEquals(Map.of("hides", 5), after.ideas());
        assertEquals(Set.of(), after.known());

        after = after.think("hides", 1, 6);
        assertEquals(Map.of(), after.ideas());
        assertEquals(Set.of("hides"), after.known());
    }

    @Test
    void thoughtsThatAreLeftOverDontHelpAnotherIdea() {
        TribeKnowledge<String> after = NOTHING.hear("hides").hear("spears").think("hides", 50, 6);
        assertEquals(Set.of("hides"), after.known());
        assertEquals(Map.of("spears", 0), after.ideas());
    }

    @Test
    void aTribeCantThinkAboutWhatItHasNotHeard() {
        assertEquals(NOTHING, NOTHING.think("hides", 50, 6));
        TribeKnowledge<String> knows = NOTHING.learn("hides");
        assertEquals(knows, knows.think("hides", 50, 6));
    }

    @Test
    void hearingAnIdeaAgainChangesNothing() {
        TribeKnowledge<String> thinking = NOTHING.hear("hides").think("hides", 2, 6);
        assertEquals(thinking, thinking.hear("hides"));
        assertEquals(NOTHING.learn("hides"), NOTHING.learn("hides").hear("hides"));
    }

    @Test
    void ideasStayInTheOrderTheyWereHeard() {
        TribeKnowledge<String> after = NOTHING.hear("spears").hear("hides").hear("clothes").think("hides", 2, 6).think("spears", 1, 6);
        assertEquals(List.of("spears", "hides", "clothes"), List.copyOf(after.ideas().keySet()));
    }

    @Test
    void poolingKeepsEverythingAndTheFurtherThoughts() {
        TribeKnowledge<String> one = NOTHING.learn("edge").hear("hides").think("hides", 4, 6).hear("spears").think("spears", 1, 6);
        TribeKnowledge<String> other = NOTHING.learn("cord").learn("hides").hear("spears").think("spears", 3, 6).hear("clothes");
        TribeKnowledge<String> both = new TribeKnowledge<>(Set.of("edge", "cord", "hides"), NOTHING.hear("spears").think("spears", 3, 6).hear("clothes").ideas());
        assertEquals(both, one.pool(other));
        assertEquals(both, other.pool(one));
    }
}
