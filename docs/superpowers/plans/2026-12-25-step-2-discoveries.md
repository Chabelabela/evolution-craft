# Step 2: Discoveries Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Every player belongs to a tribe, a discovery grows from a hint into something the whole tribe knows, and the Chronicle shows all of it on a painted cave wall.

**Architecture:** The rules (what's hinted, telling, thinking, putting two tribes' knowledge together) are plain Java and tested without the game. A tribe is one entry in a saved file, and other parts can attach their own data to it, so `tribe` doesn't need to know what a discovery is. Discoveries are data files, and Minecraft's own hidden advancements notice when one happens. The server decides everything and sends each player only what their own Chronicle shows.

**Tech Stack:** As in step 1 (Minecraft 26.4.1, NeoForge 26.4.1.5-beta, Java 25, Python 3 with Pillow), and new: JUnit 6.1.3.

**Spec:** `docs/superpowers/specs/2026-12-25-stone-age-design.md`, section 2 and step 2 of section 17. From sections 7, 8, 9, 11, 12, 14 and 16 only what's about tribes of players, what they know, and how it's saved and tested.

---

## Before you start

- All code here ran in a throwaway copy first, one task after the other, so copy it exactly. If something doesn't fit, look the name up in the game's source (`docs/DEV_NOTES.md` says where it is), not in a guide.
- Run everything from the root of the repository. `java` should be 21 (for Gradle), and Java 25 has to be installed (for the game).
- `./gradlew test` runs the plain tests in a few seconds. `./gradlew runGameTestServer` runs the tests inside the game in about 30 seconds, and with `-Ptests='evolutioncraft:knowledge/*'` only one class, here `KnowledgeTest`. The pattern only understands `*` and `?`, so it can't list two classes.
- Where a step says how many tests pass in the game, one of them is Minecraft's own `minecraft:always_pass`.
- A test that only failed to compile hasn't proved anything yet. That's why most tasks have a table "Break it once": change that one thing, see the named test fail, and change it back.
- Blocks marked `diff` show a change to a file that exists already. All others are complete files.

## How this plan reads the spec

| The spec says | Built as |
|---|---|
| Tribes with players only | Whoever comes into the world founds a tribe of their own. Only an operator can move a player to another one, with `/evolutioncraft join` |
| Tried out with the test commands | `/evolutioncraft discover`, `tell`, `think`, `learn` and `join`. `discover` keeps to the rules, as if it had really happened. `learn` is the command from section 12 and skips them |
| It happens when you … | The game notices two by itself now: Cooked Meat, because Minecraft has meat, and Hands on the Wall, because step 1 has the ochre. Both build on earlier discoveries that only the commands can give so far. The others wait for the step that brings what they need. Each is then one more hidden advancement, or one call of `Knowledge.discover` |
| Eat cooked meat | Beef, pork, mutton, chicken or rabbit. Fish doesn't count, because hint and page are about meat |
| If the trigger happens while something it needs is missing, it's reset | The hidden advancement is taken back every time, also when it counted. Someone who dies before telling has to be able to discover it again |
| Everything your tribe knows is pooled with theirs | What a player hasn't told yet isn't. It stays theirs until they tell it |
| Strange finds | Nothing hints at them. They can happen at any time, but only once |
| The first page, and one more when all three finds are told | A fourth kind of entry, `page`. It needs no telling and is there as soon as the tribe knows what it needs |
| At the bottom is what's still needed to end the age | The three things from section 11: ten discoveries with Hands on the Wall among them, three members, and a hand print near home. Nobody can paint a hand print before step 9, so that one is always listed |
| How far the thinking is | One stroke for every thought the idea takes, red once it's done |
| A short line on the screen the first time it matters | "Press J to open your Chronicle", until it has been opened once in this world. Whatever else is written in that place stays for two seconds first |
| 15 drawings | 17. The first and the last page need something to click on too |

The spec leaves these open. They're decided here, and Task 9 puts them where the owner sees them:

- A discovery writes its name above the hotbar: "Sharp Edge: new in your Chronicle (J)". There's no sound.
- A red dot marks what a player hasn't looked at yet, and the Chronicle opens at the first of them. The player's own computer remembers that, not the server.
- What's not finished has a line that says what to do with it: "Only I know this. If I die, it is gone. I will tell it at the fire." and "We think about it in the evening, at the fire."
- When you play alone, the game pauses while the Chronicle is open, as it does with Minecraft's own books.

**Not in this step:** stone shapes next to the hints (step 3), telling at the fire and the home (step 4), evenings, choosing an idea, the fire screen and names of tribes (step 6), asking to join, accepting and leaving (step 7), the finds themselves (step 8), hand prints and ending the age (step 9).

## Files

Java packages start with `io.github.chabelabela.evolutioncraft`, in `src/main/java` for the mod, `src/test/java` for the plain tests and `src/gametest/java` for the tests in the game.

| File | Does |
|---|---|
| `knowledge/Kind`, `DiscoveryState`, `Definition`, `TribeKnowledge`, `PlayerKnowledge`, `StillNeeded` | The rules, in plain Java |
| `tribe/Tribe`, `tribe/Tribes` | One tribe, and all tribes of a world in one saved file |
| `tribe/JoinedTribeEvent` | Tells other parts that a player has moved to another tribe |
| `tribe/TribeCommands` | `/evolutioncraft join` |
| `knowledge/Discovery` | One entry of the Chronicle, read from a data file |
| `knowledge/KnowledgeContent`, `knowledge/TribeView` | What this package registers, saves and sends |
| `knowledge/Knowledge` | What players and tribes know, and how it grows. Other parts only need this one |
| `knowledge/DiscoveryWatcher` | Turns hidden advancements into discoveries |
| `knowledge/KnowledgeCommands` | `/evolutioncraft discover`, `tell`, `think` and `learn` |
| `client/ChronicleContent` | What the Chronicle tells a player right now |
| `client/ChronicleScreen` | The cave wall |
| `client/OpenChronicle` | The key, the button in the inventory, and the line that names the key |
| `client/Seen` | What the player has looked at already |
| `mixin/HudAccessor` | How long the line above the hotbar still stays |
| `src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/` | The 17 entries |
| `src/main/resources/data/evolutioncraft/advancement/knowledge/` | The hidden advancements |
| `src/main/resources/assets/evolutioncraft/lang/en_us.json` | All words |
| `src/main/resources/assets/evolutioncraft/textures/gui/` | All pictures. `tools/chronicle_art.py` paints them |
| `src/test/java/…/knowledge/` | Plain tests of the rules |
| `test/Players` | Players for tests in the game |
| `test/TribesTest`, `KnowledgeTest`, `CommandsTest`, `ChronicleTest` | Tests in the game |
| `test/client/ScenePlayer`, `tools/play.sh`, `tools/scenes/` | New steps for scenes (keys, mouse, window size) and two new scenes |

---

## Task 1: The rules, in plain Java

**Files:**
- Modify: `build.gradle`
- Create: `src/test/java/io/github/chabelabela/evolutioncraft/knowledge/TribeKnowledgeTest.java`, `PlayerKnowledgeTest.java`, `StillNeededTest.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Kind.java`, `DiscoveryState.java`, `Definition.java`, `TribeKnowledge.java`, `PlayerKnowledge.java`, `StillNeeded.java`

- [x] **Step 1: Add JUnit**

These rules don't touch Minecraft, so they don't need the game to be tested. `./gradlew build` runs the plain tests too, and that's what GitHub calls, so the checks there need no change.

`build.gradle`:

```diff
@@ -10,4 +10,14 @@
 java.toolchain.languageVersion = JavaLanguageVersion.of(25)
 
+repositories {
+    mavenCentral() // for JUnit. Everything else comes from the repositories that the NeoForge plugin adds
+}
+
+dependencies {
+    testImplementation platform('org.junit:junit-bom:6.1.3')
+    testImplementation 'org.junit.jupiter:junit-jupiter'
+    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
+}
+
 sourceSets {
     gametest {
@@ -57,2 +67,6 @@
     options.encoding = 'UTF-8'
 }
+
+tasks.named('test') {
+    useJUnitPlatform()
+}
```

- [x] **Step 2: Write the tests**

`src/test/java/io/github/chabelabela/evolutioncraft/knowledge/TribeKnowledgeTest.java`:

```java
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
```

`src/test/java/io/github/chabelabela/evolutioncraft/knowledge/PlayerKnowledgeTest.java`:

```java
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
```

`src/test/java/io/github/chabelabela/evolutioncraft/knowledge/StillNeededTest.java`:

```java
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
```

- [x] **Step 3: See them fail**

Run: `./gradlew test`
Expected: `BUILD FAILED`, with `error: cannot find symbol` for `Kind`, `TribeKnowledge` and the others

- [x] **Step 4: Write the rules**

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Kind.java`:

```java
package io.github.chabelabela.evolutioncraft.knowledge;

/** The kinds of things the Chronicle tells about. */
public enum Kind {
    /** Works for whoever made it from that moment on. The others know it once they've been told. */
    HANDS_ON,
    /** Has to be told and then thought through before anyone can use it. */
    IDEA,
    /** Something the last humanity left behind. Nothing hints at it, and it's known once it's told. */
    FIND,
    /** Only a text. It's there as soon as the tribe knows everything the page needs. */
    PAGE
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/DiscoveryState.java`:

```java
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
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Definition.java`:

```java
package io.github.chabelabela.evolutioncraft.knowledge;

import java.util.Collection;

/** What the rules have to know about a discovery. K is what names one: a ResourceKey in the game, a word in the plain tests. */
public interface Definition<K> {
    Kind kind();

    Collection<K> needs();

    /** How many thoughts an idea takes. 0 for everything else. */
    int thoughts();
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/TribeKnowledge.java`:

```java
package io.github.chabelabela.evolutioncraft.knowledge;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SequencedMap;
import java.util.Set;

/**
 * What a tribe knows, and the ideas it has heard but not finished, each with the thoughts that went into it so far.
 * The ideas are in the order in which the tribe heard them. It never changes: every step gives a new one.
 */
public record TribeKnowledge<K>(Set<K> known, SequencedMap<K, Integer> ideas) {
    public TribeKnowledge {
        known = Set.copyOf(known);
        ideas = Collections.unmodifiableSequencedMap(new LinkedHashMap<>(ideas));
    }

    public static <K> TribeKnowledge<K> nothing() {
        return new TribeKnowledge<>(Set.of(), new LinkedHashMap<>());
    }

    public TribeKnowledge<K> learn(K discovery) {
        return this.pool(new TribeKnowledge<>(Set.of(discovery), new LinkedHashMap<>()));
    }

    public TribeKnowledge<K> hear(K idea) {
        return this.pool(new TribeKnowledge<>(Set.of(), new LinkedHashMap<>(Map.of(idea, 0))));
    }

    /** Thinks about an idea that the tribe has heard. Once enough thoughts are together, the tribe knows it. */
    public TribeKnowledge<K> think(K idea, int thoughts, int needed) {
        if (!this.ideas.containsKey(idea)) {
            return this;
        }
        int together = this.ideas.get(idea) + thoughts;
        return together >= needed ? this.learn(idea) : this.pool(new TribeKnowledge<>(Set.of(), new LinkedHashMap<>(Map.of(idea, together))));
    }

    /** Everything that either of the two knows. For an idea that both are thinking about, the further one counts. */
    public TribeKnowledge<K> pool(TribeKnowledge<K> other) {
        Set<K> known = new HashSet<>(this.known);
        known.addAll(other.known);
        SequencedMap<K, Integer> ideas = new LinkedHashMap<>(this.ideas);
        other.ideas.forEach((idea, thoughts) -> ideas.merge(idea, thoughts, Math::max));
        ideas.keySet().removeAll(known);
        return new TribeKnowledge<>(known, ideas);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/PlayerKnowledge.java`:

```java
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
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/StillNeeded.java`:

```java
package io.github.chabelabela.evolutioncraft.knowledge;

/** What a tribe still needs before it can end the Stone Age. 0 and false mean that it has enough. */
public record StillNeeded(int discoveries, boolean handsOnTheWall, int members, boolean handPrint) {
    private static final int DISCOVERIES = 10;
    private static final int MEMBERS = 3;

    public static StillNeeded with(int discoveries, boolean handsOnTheWall, int members, boolean handPrint) {
        return new StillNeeded(Math.max(0, DISCOVERIES - discoveries), !handsOnTheWall, Math.max(0, MEMBERS - members), !handPrint);
    }
}
```

- [x] **Step 5: See them pass**

Run: `./gradlew test && grep -ho 'tests="[0-9]*"' build/test-results/test/*.xml`
Expected: `BUILD SUCCESSFUL`, then 11, 2 and 6 tests

- [x] **Step 6: Break it once**

| Change | Must fail |
|---|---|
| In `PlayerKnowledge.state`, `definition.needs().stream().allMatch(this::canUse)` to `true` | `theRestIsHiddenUntilEverythingItNeedsCanBeUsed` |
| In `PlayerKnowledge.canUse`, `definition.kind() == Kind.HANDS_ON` to `true` | `ideasOnlyWorkOnceTheTribeKnowsThem` |
| In `PlayerKnowledge.state`, take away `definition.kind() != Kind.FIND &&` | `nothingHintsAtFindsButTheyCanAlwaysHappenOnce` |
| In `TribeKnowledge.pool`, `Math::max` to `Math::min` | `thoughtsAddUpUntilTheTribeKnows` |
| In `TribeKnowledge.pool`, take away `ideas.keySet().removeAll(known);` | `poolingKeepsEverythingAndTheFurtherThoughts` |
| In `TribeKnowledge.think`, `together >= needed` to `together > needed` | `thoughtsAddUpUntilTheTribeKnows` |
| In `StillNeeded`, `DISCOVERIES = 10` to `9` | `aNewTribeNeedsEverything` |

- [x] **Step 7: Commit**

```bash
git add -A && git commit -m "feat: add the rules for discoveries, telling and thinking"
```

## Task 2: Tribes

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`, `TribesTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/tribe/Tribe.java`, `Tribes.java`, `JoinedTribeEvent.java`

- [x] **Step 1: Write the tests**

Minecraft's own `makeMockServerPlayerInLevel` is about to be removed and gives everyone the same name, so commands couldn't tell two players apart. That's why there's a helper of our own.

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;

/** Players who came into the world like real ones, only that nobody sits behind them. */
final class Players {
    private static int count;

    private Players() {
    }

    static ServerPlayer join(GameTestHelper helper) {
        var cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "Tester" + ++count), false);
        var player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), cookie.gameProfile(), cookie.clientInformation());
        var connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        helper.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        return player;
    }

    /** The end of a test with players. */
    static void leaveAndSucceed(GameTestHelper helper, ServerPlayer... players) {
        for (ServerPlayer player : players) {
            helper.getLevel().getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/TribesTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.tribe.Tribe;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.Set;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.SavedDataStorage;

final class TribesTest {
    static void everyoneFoundsTheirOwnTribe(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        helper.assertValueEqual(Tribes.of(one).players(), Set.of(one.getUUID()), "the first player's tribe");
        helper.assertValueEqual(Tribes.of(other).players(), Set.of(other.getUUID()), "the second player's tribe");
        Players.leaveAndSucceed(helper, one, other);
    }

    static void joiningMovesAPlayer(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        Tribe before = Tribes.of(one);
        Tribes.join(one, Tribes.of(other));
        helper.assertValueEqual(Tribes.of(one), Tribes.of(other), "the tribe of both");
        helper.assertValueEqual(Tribes.of(one).players(), Set.of(one.getUUID(), other.getUUID()), "players in it");
        helper.assertValueEqual(before.players(), Set.of(), "players in the tribe they left");
        Players.leaveAndSucceed(helper, one, other);
    }

    static void tribesAreSaved(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        MinecraftServer server = helper.getLevel().getServer();
        server.getDataStorage().saveAndJoin(); // The first save always works. What changes after it has to be saved too

        Tribes.join(one, Tribes.of(other));
        server.getDataStorage().saveAndJoin();

        var file = new SavedDataStorage(server.getWorldPath(LevelResource.DATA), server.getFixerUpper(), server.registryAccess());
        Tribe loaded = file.get(Tribes.TYPE).of(one.getUUID());
        helper.assertValueEqual(loaded.players(), Set.of(one.getUUID(), other.getUUID()), "players after loading");
        Players.leaveAndSucceed(helper, one, other);
    }
}
```

`GameTests` finds the new class, and no longer takes private helper methods for tests:

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -4,4 +4,5 @@
 import java.lang.reflect.InvocationTargetException;
 import java.lang.reflect.Method;
+import java.lang.reflect.Modifier;
 import java.util.List;
 import java.util.Locale;
@@ -23,5 +24,5 @@
 
 /**
- * Every static method in {@link #CLASSES} that takes a GameTestHelper is a test, named after the class and the method.
+ * Every method in {@link #CLASSES} that takes only a GameTestHelper and isn't private is a test, named after the class and the method.
  * They only exist in development. Run them with ./gradlew runGameTestServer.
  */
@@ -40,4 +41,5 @@
             RemovedFromLandTest.class,
             StartingLandTest.class,
+            TribesTest.class,
             WorldOriginTest.class);
 
@@ -64,5 +66,6 @@
         for (Class<?> type : CLASSES) {
             Stream.of(type.getDeclaredMethods())
-                    .filter(method -> List.of(method.getParameterTypes()).equals(List.of(GameTestHelper.class)) && !method.isSynthetic())
+                    .filter(method -> List.of(method.getParameterTypes()).equals(List.of(GameTestHelper.class)))
+                    .filter(method -> !Modifier.isPrivate(method.getModifiers()) && !method.isSynthetic())
                     .forEach(method -> action.accept(name(method), helper -> run(method, helper)));
         }
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:tribes/*'`
Expected: `BUILD FAILED`, with `error: package io.github.chabelabela.evolutioncraft.tribe does not exist`

- [x] **Step 3: Write the tribes**

A tribe is an `AttachmentHolder`, like a player or a chunk. So `knowledge`, and later `fire` and `people`, can keep their own data on it and have it saved, without `tribe` knowing about them.

`src/main/java/io/github/chabelabela/evolutioncraft/tribe/Tribe.java`:

```java
package io.github.chabelabela.evolutioncraft.tribe;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

/** Players who belong together and share what they know. Other parts of the mod keep what they need to know about a tribe on it, as attachments. */
public final class Tribe extends AttachmentHolder {
    private static final Logger LOGGER = LogUtils.getLogger();
    static final Codec<Tribe> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    UUIDUtil.CODEC.listOf().fieldOf("players").forGetter(tribe -> List.copyOf(tribe.players)),
                    CompoundTag.CODEC.fieldOf("data").forGetter(Tribe::writeData))
            .apply(instance, Tribe::new));

    final Set<UUID> players = new LinkedHashSet<>();

    Tribe(UUID founder) {
        this.players.add(founder);
    }

    private Tribe(List<UUID> players, CompoundTag data) {
        this.players.addAll(players);
        try (var problems = new ProblemReporter.ScopedCollector(LOGGER)) {
            this.deserializeAttachments(TagValueInput.create(problems, registries(), data));
        }
    }

    private CompoundTag writeData() {
        try (var problems = new ProblemReporter.ScopedCollector(LOGGER)) {
            var data = TagValueOutput.createWithContext(problems, registries());
            this.serializeAttachments(data);
            return data.buildResult();
        }
    }

    private static RegistryAccess registries() {
        return ServerLifecycleHooks.getCurrentServer().registryAccess();
    }

    /** Everyone who belongs to it, whether they're in the game right now or not. */
    public Set<UUID> players() {
        return Collections.unmodifiableSet(this.players);
    }

    public Stream<ServerPlayer> playersOnline(MinecraftServer server) {
        return this.players.stream().map(server.getPlayerList()::getPlayer).filter(Objects::nonNull);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/tribe/Tribes.java`:

```java
package io.github.chabelabela.evolutioncraft.tribe;

import com.mojang.serialization.Codec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.common.NeoForge;

/** All tribes of a world. Every player belongs to exactly one, and founds it by coming into the world. */
public final class Tribes extends SavedData {
    private static final Codec<Tribes> CODEC = Tribe.CODEC.listOf().fieldOf("tribes").xmap(Tribes::new, tribes -> tribes.all).codec();
    public static final SavedDataType<Tribes> TYPE = new SavedDataType<>(EvolutionCraft.id("tribes"), () -> new Tribes(List.of()), CODEC);

    private final List<Tribe> all;

    private Tribes(List<Tribe> all) {
        this.all = new ArrayList<>(all);
    }

    private static Tribes in(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public static Tribe of(ServerPlayer player) {
        return in(player.level().getServer()).of(player.getUUID());
    }

    public Tribe of(UUID player) {
        return this.all.stream().filter(tribe -> tribe.players.contains(player)).findFirst().orElseGet(() -> {
            Tribe founded = new Tribe(player);
            this.all.add(founded);
            return founded;
        });
    }

    /** Moves a player to another tribe. The one they leave is gone if nobody else belongs to it. */
    public static void join(ServerPlayer player, Tribe tribe) {
        Tribe before = of(player);
        if (before == tribe) {
            return;
        }
        before.players.remove(player.getUUID());
        tribe.players.add(player.getUUID());
        if (before.players.isEmpty()) {
            in(player.level().getServer()).all.remove(before);
        }
        NeoForge.EVENT_BUS.post(new JoinedTribeEvent(player, before, tribe));
    }

    /** Always saved, because other parts change their data on a tribe without telling us. */
    @Override
    public boolean isDirty() {
        return true;
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/tribe/JoinedTribeEvent.java`:

```java
package io.github.chabelabela.evolutioncraft.tribe;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;

/** A player has moved from one tribe to another. The old one can still be read here, even if it has just lost its last player. */
public final class JoinedTribeEvent extends Event {
    private final ServerPlayer player;
    private final Tribe before;
    private final Tribe tribe;

    JoinedTribeEvent(ServerPlayer player, Tribe before, Tribe tribe) {
        this.player = player;
        this.before = before;
        this.tribe = tribe;
    }

    public ServerPlayer player() {
        return this.player;
    }

    public Tribe before() {
        return this.before;
    }

    public Tribe tribe() {
        return this.tribe;
    }
}
```

- [x] **Step 4: See them pass**

Run: `./gradlew runGameTestServer`
Expected: `All 40 required tests passed`

- [x] **Step 5: Break it once**

| Change in `Tribes` | Must fail |
|---|---|
| In `of(UUID)`, `tribe.players.contains(player)` to `true` | `tribes/everyone_founds_their_own_tribe` |
| In `join`, take away `before.players.remove(player.getUUID());` | `tribes/joining_moves_a_player` |
| Take away `isDirty()` | `tribes/tribes_are_saved`. New data always counts as changed, so the test saves once before the change |

- [x] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: add tribes"
```

## Task 3: The discoveries and their words

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/ChronicleTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/ContentTest.java`, `GameTests.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Discovery.java`, `KnowledgeContent.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/EvolutionCraft.java`
- Create: 17 files in `src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/`
- Modify: `src/main/resources/assets/evolutioncraft/lang/en_us.json`

- [x] **Step 1: Write the tests**

They also help later ages: whoever adds a discovery and forgets its words, or puts it on top of another one, gets told.

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/ChronicleTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Kind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTestHelper;

/** Things that are easy to forget when adding a discovery. */
final class ChronicleTest {
    static void everythingHasItsWords(GameTestHelper helper) {
        List<String> missing = new ArrayList<>();
        all(helper).listElements().forEach(discovery -> {
            List<String> needed = switch (discovery.value().kind()) {
                case HANDS_ON -> List.of("title", "hint", "page");
                case IDEA -> List.of("title", "hint", "idea", "page");
                case FIND, PAGE -> List.of("title", "page");
            };
            for (String which : List.of("title", "hint", "idea", "page")) {
                String key = discovery.key().identifier().toLanguageKey("knowledge", which);
                if (ContentTest.names().has(key) != needed.contains(which)) {
                    missing.add(key);
                }
            }
        });
        helper.assertValueEqual(missing, List.of(), "texts in en_us.json that are missing or never shown");
        helper.succeed();
    }

    static void everythingHasItsOwnPlaceOnTheWall(GameTestHelper helper) {
        List<Integer> places = all(helper).stream().map(Discovery::place).sorted().toList();
        helper.assertValueEqual(places, places.stream().distinct().toList(), "places");
        helper.succeed();
    }

    static void theStoneAgeHasTwelveDiscoveriesAndThreeFinds(GameTestHelper helper) {
        List<Kind> kinds = all(helper).stream().map(Discovery::kind).toList();
        helper.assertValueEqual(kinds.stream().filter(kind -> kind == Kind.HANDS_ON || kind == Kind.IDEA).count(), 12L, "discoveries");
        helper.assertValueEqual(kinds.stream().filter(kind -> kind == Kind.FIND).count(), 3L, "finds");
        helper.assertValueEqual(all(helper).stream().mapToInt(Discovery::thoughts).sum(), 34, "thoughts for all ideas");
        helper.succeed();
    }

    private static Registry<Discovery> all(GameTestHelper helper) {
        return helper.getLevel().registryAccess().lookupOrThrow(Discovery.REGISTRY);
    }
}
```

`ContentTest` already reads the language file. `ChronicleTest` needs it too, so that becomes a method:

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/ContentTest.java`:

```diff
@@ -6,4 +6,5 @@
 import java.io.IOException;
 import java.io.InputStreamReader;
+import java.io.UncheckedIOException;
 import java.nio.charset.StandardCharsets;
 import java.util.List;
@@ -18,9 +19,6 @@
 /** Things that are easy to forget when adding a block or an item. */
 final class ContentTest {
-    static void everythingHasAName(GameTestHelper helper) throws IOException {
-        JsonObject names;
-        try (var file = ContentTest.class.getResourceAsStream("/assets/evolutioncraft/lang/en_us.json")) {
-            names = JsonParser.parseReader(new InputStreamReader(file, StandardCharsets.UTF_8)).getAsJsonObject();
-        }
+    static void everythingHasAName(GameTestHelper helper) {
+        JsonObject names = names();
         List<String> missing = Stream.concat(
                         ours(BuiltInRegistries.BLOCK.listElements()).map(block -> block.value().getDescriptionId()),
@@ -51,4 +49,13 @@
     }
 
+    /** Everything in en_us.json. */
+    static JsonObject names() {
+        try (var file = ContentTest.class.getResourceAsStream("/assets/evolutioncraft/lang/en_us.json")) {
+            return JsonParser.parseReader(new InputStreamReader(file, StandardCharsets.UTF_8)).getAsJsonObject();
+        } catch (IOException e) {
+            throw new UncheckedIOException(e);
+        }
+    }
+
     private static <T> Stream<Holder.Reference<T>> ours(Stream<Holder.Reference<T>> all) {
         return all.filter(entry -> entry.key().identifier().getNamespace().equals(EvolutionCraft.ID));
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -31,4 +31,5 @@
     private static final List<Class<?>> CLASSES = List.of(
             BanishedTest.class,
+            ChronicleTest.class,
             ContentTest.class,
             DimensionsTest.class,
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:chronicle/*'`
Expected: `BUILD FAILED`, with `error: cannot find symbol` for `Discovery`

- [x] **Step 3: Say what a discovery is**

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Discovery.java`:

```java
package io.github.chabelabela.evolutioncraft.knowledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;

/**
 * One entry in the Chronicle: a file in data/evolutioncraft/evolutioncraft/knowledge.
 * Its texts are in the language file, its picture is textures/gui/chronicle, and the hidden advancement that notices when it happens is advancement/knowledge.
 *
 * @param place its place on the cave wall, counted from the upper left, row by row
 */
public record Discovery(int place, Kind kind, int thoughts, List<ResourceKey<Discovery>> needs) implements Definition<ResourceKey<Discovery>> {
    public static final ResourceKey<Registry<Discovery>> REGISTRY = ResourceKey.createRegistryKey(EvolutionCraft.id("knowledge"));

    /** How many places the cave wall has. */
    public static final int ROWS = 4;
    public static final int PLACES_IN_A_ROW = 5;

    public static final ResourceKey<Discovery> HANDS_ON_THE_WALL = ResourceKey.create(REGISTRY, EvolutionCraft.id("hands_on_the_wall"));

    static final Codec<Discovery> CODEC = RecordCodecBuilder.<Discovery>create(instance -> instance.group(
                    Codec.intRange(0, ROWS * PLACES_IN_A_ROW - 1).fieldOf("place").forGetter(Discovery::place),
                    ExtraCodecs.<Kind>legacyEnum(name -> Kind.valueOf(name.toUpperCase(Locale.ROOT))).fieldOf("kind").forGetter(Discovery::kind),
                    ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("thoughts", 0).forGetter(Discovery::thoughts),
                    ResourceKey.codec(REGISTRY).listOf().optionalFieldOf("needs", List.of()).forGetter(Discovery::needs))
            .apply(instance, Discovery::new)).validate(discovery -> discovery.kind == Kind.IDEA == discovery.thoughts > 0
                    ? DataResult.success(discovery)
                    : DataResult.error(() -> "An idea takes thoughts, and nothing else does"));

    /** One of its texts: title, hint, idea or page. */
    public static Component text(ResourceKey<Discovery> discovery, String which) {
        return Component.translatable(discovery.identifier().toLanguageKey("knowledge", which));
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/KnowledgeContent.java`:

```java
package io.github.chabelabela.evolutioncraft.knowledge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;

/** Everything the knowledge part registers. */
public final class KnowledgeContent {
    private KnowledgeContent() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(NewDatapackRegistryEvent.class, event -> event.worldRegistry(Discovery.REGISTRY, Discovery.CODEC, Discovery.CODEC));
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/EvolutionCraft.java`:

```diff
@@ -1,4 +1,5 @@
 package io.github.chabelabela.evolutioncraft;
 
+import io.github.chabelabela.evolutioncraft.knowledge.KnowledgeContent;
 import io.github.chabelabela.evolutioncraft.world.WorldContent;
 import net.minecraft.core.registries.BuiltInRegistries;
@@ -23,4 +24,5 @@
     public EvolutionCraft(IEventBus modBus) {
         WorldContent.register(modBus);
+        KnowledgeContent.register(modBus);
         TABS.register(modBus);
     }
```

- [x] **Step 4: Write the 17 files**

Place 0 is the first page, 1 to 12 are the discoveries in the order of the spec, 15 to 17 the finds, and 18 the last page. 13, 14 and 19 stay empty. Run this once from the root of the repository. It isn't kept, later changes are made in the files themselves.

```python
import json
from pathlib import Path

ENTRIES = {
    "awake": (0, "page", 0, []),
    "sharp_edge": (1, "hands_on", 0, []),
    "hand_axe": (2, "hands_on", 0, ["sharp_edge"]),
    "cord": (3, "hands_on", 0, ["sharp_edge"]),
    "carried_fire": (4, "hands_on", 0, ["sharp_edge"]),
    "cooked_meat": (5, "hands_on", 0, ["carried_fire"]),
    "others_like_us": (6, "hands_on", 0, ["carried_fire"]),
    "kindling": (7, "idea", 4, ["carried_fire"]),
    "bound_stone": (8, "idea", 6, ["hand_axe", "cord"]),
    "hides": (9, "idea", 6, ["sharp_edge", "carried_fire"]),
    "second_skin": (10, "idea", 8, ["cord", "hides"]),
    "great_beast": (11, "hands_on", 0, ["others_like_us", "bound_stone"]),
    "hands_on_the_wall": (12, "idea", 10, ["others_like_us", "kindling"]),
    "straight_stone": (15, "find", 0, []),
    "red_bone": (16, "find", 0, []),
    "hard_water": (17, "find", 0, []),
    "not_the_first": (18, "page", 0, ["straight_stone", "red_bone", "hard_water"]),
}
folder = Path("src/main/resources/data/evolutioncraft/evolutioncraft/knowledge")
folder.mkdir(parents=True, exist_ok=True)
for name, (place, kind, thoughts, needs) in ENTRIES.items():
    entry = {"place": place, "kind": kind}
    if thoughts:
        entry["thoughts"] = thoughts
    if needs:
        entry["needs"] = [f"evolutioncraft:{need}" for need in needs]
    (folder / f"{name}.json").write_text(json.dumps(entry, indent=2) + "\n")
```

- [x] **Step 5: Write the words**

Exactly those from section 2 of the spec. "Awake" and "Not the First" are only names for commands, the Chronicle doesn't show them.

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -8,4 +8,55 @@
   "item.evolutioncraft.loose_stone": "Loose Stone",
   "item.evolutioncraft.red_ochre": "Red Ochre",
+  "knowledge.evolutioncraft.awake.title": "Awake",
+  "knowledge.evolutioncraft.awake.page": "I am awake. It is cold. There is no one.",
+  "knowledge.evolutioncraft.sharp_edge.title": "Sharp Edge",
+  "knowledge.evolutioncraft.sharp_edge.hint": "Some stones ring when you hit them. Put one down and strike it with another.",
+  "knowledge.evolutioncraft.sharp_edge.page": "The stone broke. The broken side bit my hand. It bites grass. It bites skin. It bites everything.",
+  "knowledge.evolutioncraft.hand_axe.title": "Hand Axe",
+  "knowledge.evolutioncraft.hand_axe.hint": "One bite is small. Keep breaking the stone until it fills the hand.",
+  "knowledge.evolutioncraft.hand_axe.page": "It fits my hand. Now the tree feels me.",
+  "knowledge.evolutioncraft.cord.title": "Cord",
+  "knowledge.evolutioncraft.cord.hint": "Long grass caught my foot and held it. One is weak. Many, twisted, are not.",
+  "knowledge.evolutioncraft.cord.page": "Twisted grass forgets that it was grass. It holds.",
+  "knowledge.evolutioncraft.carried_fire.title": "Carried Fire",
+  "knowledge.evolutioncraft.carried_fire.hint": "When the sky shouts, it throws fire into the trees. Dry grass would take a little of it.",
+  "knowledge.evolutioncraft.carried_fire.page": "I carried a small piece of it away. I hid it from the wind and fed it, and it stayed with me. It will leave if I forget it.",
+  "knowledge.evolutioncraft.cooked_meat.title": "Cooked Meat",
+  "knowledge.evolutioncraft.cooked_meat.hint": "Fire changes wood. What does it do to meat?",
+  "knowledge.evolutioncraft.cooked_meat.page": "The meat fell in. I was angry. Then I ate it, and I was not angry.",
+  "knowledge.evolutioncraft.others_like_us.title": "Others Like Us",
+  "knowledge.evolutioncraft.others_like_us.hint": "The smoke stands tall in the evening. I am not the only one with eyes.",
+  "knowledge.evolutioncraft.others_like_us.page": "They stood where the light ends. I held out food. They have hands like mine.",
+  "knowledge.evolutioncraft.kindling.title": "Kindling",
+  "knowledge.evolutioncraft.kindling.hint": "Keep the fire alive through a whole night, and watch how it lives.",
+  "knowledge.evolutioncraft.kindling.idea": "My hands get warm when I rub them. Wood could do that, if it were fast enough.",
+  "knowledge.evolutioncraft.kindling.page": "Wood on wood, fast, until it smokes. We do not wait for the sky any more.",
+  "knowledge.evolutioncraft.bound_stone.title": "Bound Stone",
+  "knowledge.evolutioncraft.bound_stone.hint": "The wolf's teeth reach me before my hand reaches the wolf. A narrow stone. A long stick.",
+  "knowledge.evolutioncraft.bound_stone.idea": "A stick, a stone, a cord. They belong together. We do not see how yet.",
+  "knowledge.evolutioncraft.bound_stone.page": "Three things became one thing. It reaches further than teeth.",
+  "knowledge.evolutioncraft.hides.title": "Hides",
+  "knowledge.evolutioncraft.hides.hint": "The animal was warm inside its skin.",
+  "knowledge.evolutioncraft.hides.idea": "The skin went hard and it smells. On the animal it was soft.",
+  "knowledge.evolutioncraft.hides.page": "Scrape it clean. Hang it in the smoke. It stays soft, and it stays.",
+  "knowledge.evolutioncraft.second_skin.title": "Second Skin",
+  "knowledge.evolutioncraft.second_skin.hint": "The cold goes through me. It does not go through the beasts.",
+  "knowledge.evolutioncraft.second_skin.idea": "The wolf sleeps in the snow. I have what the wolf has. It is just not on me yet.",
+  "knowledge.evolutioncraft.second_skin.page": "We tied the skins around us. The winter looked at us and did not know us.",
+  "knowledge.evolutioncraft.great_beast.title": "The Great Beast",
+  "knowledge.evolutioncraft.great_beast.hint": "Where it is coldest, the ground shakes when they walk. One of us is not enough.",
+  "knowledge.evolutioncraft.great_beast.page": "It fell like a hill falls. We told it again every night, and every night it was bigger.",
+  "knowledge.evolutioncraft.hands_on_the_wall.title": "Hands on the Wall",
+  "knowledge.evolutioncraft.hands_on_the_wall.hint": "The red earth by the water stays on the hands for days.",
+  "knowledge.evolutioncraft.hands_on_the_wall.idea": "The old ones will stop one day. Who will say that we were here?",
+  "knowledge.evolutioncraft.hands_on_the_wall.page": "We put our hands on the stone and blew red earth over them. We took our hands away, and our hands stayed.",
+  "knowledge.evolutioncraft.straight_stone.title": "The Straight Stone",
+  "knowledge.evolutioncraft.straight_stone.page": "No river made this. It has one face, flat like still water. We tried to make another. We could not.",
+  "knowledge.evolutioncraft.red_bone.title": "The Red Bone",
+  "knowledge.evolutioncraft.red_bone.page": "There was a bone inside the stone. It was red, and it came off as dust. No animal has bones like that.",
+  "knowledge.evolutioncraft.hard_water.title": "The Hard Water",
+  "knowledge.evolutioncraft.hard_water.page": "A piece of water that does not melt. It bites better than any stone we have broken. We did not break this one.",
+  "knowledge.evolutioncraft.not_the_first.title": "Not the First",
+  "knowledge.evolutioncraft.not_the_first.page": "We thought that we were the first.",
   "message.evolutioncraft.other_world": "This world wasn't made for Evolution Craft. Please open it without the mod."
 }
```

- [x] **Step 6: See them pass**

Run: `./gradlew runGameTestServer`
Expected: `All 43 required tests passed`

- [x] **Step 7: Break it once**

| Change | Must fail |
|---|---|
| In `en_us.json`, `cord.hint` to `cord.hnt` | `chronicle/everything_has_its_words` |
| In `cord.json`, place 3 to 4 | `chronicle/everything_has_its_own_place_on_the_wall` |

- [x] **Step 8: Commit**

```bash
git add -A && git commit -m "feat: add the discoveries of the Stone Age and their words"
```

## Task 4: What players and tribes know

**Files:**
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`, `TribesTest.java`, `ChronicleTest.java`, `GameTests.java`
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/KnowledgeTest.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/knowledge/TribeView.java`, `Knowledge.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/knowledge/KnowledgeContent.java`
- Modify: `src/main/resources/assets/evolutioncraft/lang/en_us.json`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`:

```diff
@@ -2,4 +2,8 @@
 
 import com.mojang.authlib.GameProfile;
+import io.github.chabelabela.evolutioncraft.EvolutionCraft;
+import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
+import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
+import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
 import io.netty.channel.embedded.EmbeddedChannel;
 import java.util.UUID;
@@ -7,4 +11,5 @@
 import net.minecraft.network.Connection;
 import net.minecraft.network.protocol.PacketFlow;
+import net.minecraft.resources.ResourceKey;
 import net.minecraft.server.level.ServerPlayer;
 import net.minecraft.server.network.CommonListenerCookie;
@@ -33,3 +38,17 @@
         helper.succeed();
     }
+
+    static ResourceKey<Discovery> discovery(String name) {
+        return ResourceKey.create(Discovery.REGISTRY, EvolutionCraft.id(name));
+    }
+
+    static void learn(ServerPlayer player, String... names) {
+        for (String name : names) {
+            Knowledge.learn(player, discovery(name));
+        }
+    }
+
+    static void assertState(GameTestHelper helper, ServerPlayer player, String name, DiscoveryState expected) {
+        helper.assertValueEqual(Knowledge.of(player).state(discovery(name)), expected, name);
+    }
 }
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/KnowledgeTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HIDDEN;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HINTED;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.KNOWN;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.TOLD;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.YOURS;
import static io.github.chabelabela.evolutioncraft.test.Players.assertState;
import static io.github.chabelabela.evolutioncraft.test.Players.discovery;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.knowledge.StillNeeded;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.List;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

final class KnowledgeTest {
    static void aNewPlayerHasOneHintAndTheFirstPage(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        assertState(helper, player, "awake", KNOWN);
        assertState(helper, player, "sharp_edge", HINTED);
        assertState(helper, player, "hand_axe", HIDDEN);
        helper.assertValueEqual(Knowledge.stillNeeded(player), new StillNeeded(10, true, 2, true), "what's needed to end the age");
        Players.leaveAndSucceed(helper, player);
    }

    static void whatOnePlayerTellsEveryoneInTheTribeKnows(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        Tribes.join(one, Tribes.of(other));
        helper.assertTrue(Knowledge.discover(one, discovery("sharp_edge")), "Sharp Edge didn't happen");
        assertState(helper, one, "sharp_edge", YOURS);
        assertState(helper, one, "hand_axe", HINTED);
        assertState(helper, other, "sharp_edge", HINTED);
        assertState(helper, other, "hand_axe", HIDDEN);
        Object shownBefore = shown(other);

        helper.assertValueEqual(Knowledge.tell(one), List.of(discovery("sharp_edge")), "what was told");
        assertState(helper, one, "sharp_edge", KNOWN);
        assertState(helper, other, "sharp_edge", KNOWN);
        assertState(helper, other, "hand_axe", HINTED);
        helper.assertValueEqual(Knowledge.stillNeeded(other), new StillNeeded(9, true, 1, true), "what's needed to end the age");
        helper.assertFalse(shown(other).equals(shownBefore), "The other player's Chronicle still shows what it did before");
        helper.assertValueEqual(shown(other), shown(one), "what both Chronicles show about the tribe");
        Players.leaveAndSucceed(helper, one, other);
    }

    static void joiningPoolsWhatBothTribesKnow(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        Players.learn(one, "sharp_edge", "carried_fire");
        Knowledge.discover(one, discovery("hides"));
        Knowledge.tell(one);
        Knowledge.discover(one, discovery("hand_axe"));
        Players.learn(other, "cord");
        Tribes.join(one, Tribes.of(other));
        for (ServerPlayer player : List.of(one, other)) {
            assertState(helper, player, "sharp_edge", KNOWN);
            assertState(helper, player, "cord", KNOWN);
            assertState(helper, player, "hides", TOLD);
        }
        assertState(helper, one, "hand_axe", YOURS); // nobody has told this yet
        assertState(helper, other, "hand_axe", HINTED);
        helper.assertValueEqual(shown(other), shown(one), "what both Chronicles show about the tribe");
        Players.leaveAndSucceed(helper, one, other);
    }

    static void dyingLosesOnlyWhatWasNotTold(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "sharp_edge");
        Knowledge.discover(player, discovery("cord"));
        assertState(helper, player, "cord", YOURS);

        ServerPlayer after = helper.getLevel().getServer().getPlayerList().respawn(player, false, Entity.RemovalReason.KILLED);
        assertState(helper, after, "sharp_edge", KNOWN);
        assertState(helper, after, "cord", HINTED);
        helper.assertTrue(Knowledge.discover(after, discovery("cord")), "Cord can't be discovered again");
        Players.leaveAndSucceed(helper, after);
    }

    static void leavingTheWorldKeepsWhatWasNotTold(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Knowledge.discover(player, discovery("sharp_edge"));
        var file = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, player.registryAccess());
        player.saveWithoutId(file);

        ServerPlayer back = Players.join(helper);
        assertState(helper, back, "sharp_edge", HINTED);
        back.load(TagValueInput.create(ProblemReporter.DISCARDING, player.registryAccess(), file.buildResult()));
        assertState(helper, back, "sharp_edge", YOURS);
        Players.leaveAndSucceed(helper, player, back);
    }

    /** What the server has sent to the player's own computer about their tribe. */
    private static Object shown(ServerPlayer player) {
        return player.getData(NeoForgeRegistries.ATTACHMENT_TYPES.getValue(EvolutionCraft.id("tribe_view")));
    }
}
```

Tribes are saved with what they know, and the ideas stay in the order in which the tribe heard them:

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/TribesTest.java`:

```diff
@@ -1,4 +1,9 @@
 package io.github.chabelabela.evolutioncraft.test;
 
+import static io.github.chabelabela.evolutioncraft.test.Players.assertState;
+import static io.github.chabelabela.evolutioncraft.test.Players.discovery;
+
+import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
+import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
 import io.github.chabelabela.evolutioncraft.tribe.Tribe;
 import io.github.chabelabela.evolutioncraft.tribe.Tribes;
@@ -30,5 +35,5 @@
     }
 
-    static void tribesAreSaved(GameTestHelper helper) {
+    static void tribesAreSavedWithWhatTheyKnow(GameTestHelper helper) {
         ServerPlayer one = Players.join(helper);
         ServerPlayer other = Players.join(helper);
@@ -37,4 +42,11 @@
 
         Tribes.join(one, Tribes.of(other));
+        Players.learn(one, "sharp_edge", "carried_fire");
+        Knowledge.discover(one, discovery("kindling"));
+        Knowledge.discover(one, discovery("hides"));
+        Knowledge.tell(one);
+        Knowledge.think(one, discovery("kindling"), 3);
+        var knowledge = Knowledge.of(one).tribe();
+        assertState(helper, one, "kindling", DiscoveryState.TOLD);
         server.getDataStorage().saveAndJoin();
 
@@ -42,4 +54,6 @@
         Tribe loaded = file.get(Tribes.TYPE).of(one.getUUID());
         helper.assertValueEqual(loaded.players(), Set.of(one.getUUID(), other.getUUID()), "players after loading");
+        helper.assertValueEqual(Knowledge.of(loaded), knowledge, "knowledge after loading");
+        helper.assertValueEqual(Knowledge.of(loaded).ideas().firstEntry().getKey(), discovery("kindling"), "the idea it heard first");
         Players.leaveAndSucceed(helper, one, other);
     }
```

The new test here plays the whole age: it discovers whatever is possible until nothing is left.

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/ChronicleTest.java`:

```diff
@@ -1,13 +1,33 @@
 package io.github.chabelabela.evolutioncraft.test;
 
+import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.KNOWN;
+
 import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
 import io.github.chabelabela.evolutioncraft.knowledge.Kind;
+import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
 import java.util.ArrayList;
 import java.util.List;
 import net.minecraft.core.Registry;
 import net.minecraft.gametest.framework.GameTestHelper;
+import net.minecraft.resources.ResourceKey;
+import net.minecraft.server.level.ServerPlayer;
 
 /** Things that are easy to forget when adding a discovery. */
 final class ChronicleTest {
+    /** Also finds needs that are misspelled, or that go round in a circle. */
+    static void everythingCanBeDiscovered(GameTestHelper helper) {
+        ServerPlayer player = Players.join(helper);
+        List<ResourceKey<Discovery>> possible;
+        do {
+            possible = all(helper).registryKeySet().stream().filter(discovery -> Knowledge.of(player).canHappen(discovery)).toList();
+            possible.forEach(discovery -> Knowledge.learn(player, discovery));
+        } while (!possible.isEmpty());
+        List<ResourceKey<Discovery>> never = all(helper).registryKeySet().stream()
+                .filter(discovery -> Knowledge.of(player).state(discovery) != KNOWN)
+                .toList();
+        helper.assertValueEqual(never, List.of(), "what nobody can ever discover");
+        Players.leaveAndSucceed(helper, player);
+    }
+
     static void everythingHasItsWords(GameTestHelper helper) {
         List<String> missing = new ArrayList<>();
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -35,4 +35,5 @@
             DimensionsTest.class,
             GroundTest.class,
+            KnowledgeTest.class,
             LocatorBarTest.class,
             LyingBlockTest.class,
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:knowledge/*'`
Expected: `BUILD FAILED`, with `error: cannot find symbol` for `Knowledge`

- [x] **Step 3: Save and send it**

A tribe has one attachment, a player has two: what they haven't told yet, and a copy of what their tribe knows. The copy is only for the player's own screen. The server never reads it, because it can be missing for a moment while someone comes into the world.

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/TribeView.java`:

```java
package io.github.chabelabela.evolutioncraft.knowledge;

import net.minecraft.resources.ResourceKey;

/** What the Chronicle says about a player's tribe. */
record TribeView(TribeKnowledge<ResourceKey<Discovery>> knowledge, int members) {
}
```

`KnowledgeContent.java`, now complete:

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/KnowledgeContent.java`:

```java
package io.github.chabelabela.evolutioncraft.knowledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;
import java.util.SequencedSet;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;

/** Everything the knowledge part registers, and how it's saved and sent. */
public final class KnowledgeContent {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EvolutionCraft.ID);

    private static final Codec<ResourceKey<Discovery>> KEY = ResourceKey.codec(Discovery.REGISTRY);
    private static final Codec<SequencedSet<ResourceKey<Discovery>>> KEYS = KEY.listOf().xmap(LinkedHashSet::new, List::copyOf);
    // A list, because a map would forget the order in which the tribe heard them
    private static final Codec<SequencedMap<ResourceKey<Discovery>, Integer>> IDEAS = RecordCodecBuilder.<Map.Entry<ResourceKey<Discovery>, Integer>>create(
            instance -> instance.group(
                            KEY.fieldOf("idea").forGetter(Map.Entry::getKey),
                            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("thoughts").forGetter(Map.Entry::getValue))
                    .apply(instance, Map::entry)).listOf().xmap(KnowledgeContent::inOrder, ideas -> List.copyOf(ideas.entrySet()));
    private static final Codec<TribeKnowledge<ResourceKey<Discovery>>> TRIBE_KNOWLEDGE = RecordCodecBuilder.create(instance -> instance.group(
                    KEYS.fieldOf("known").forGetter(knowledge -> new LinkedHashSet<>(knowledge.known())),
                    IDEAS.fieldOf("ideas").forGetter(TribeKnowledge::ideas))
            .apply(instance, TribeKnowledge::new));
    private static final Codec<TribeView> TRIBE_VIEW_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    TRIBE_KNOWLEDGE.fieldOf("knowledge").forGetter(TribeView::knowledge),
                    Codec.INT.fieldOf("members").forGetter(TribeView::members))
            .apply(instance, TribeView::new));

    /** On a tribe: what it knows. */
    static final Supplier<AttachmentType<TribeKnowledge<ResourceKey<Discovery>>>> TRIBE = ATTACHMENTS.register("knowledge",
            () -> AttachmentType.builder(() -> TribeKnowledge.<ResourceKey<Discovery>>nothing())
                    .serialize(TRIBE_KNOWLEDGE.fieldOf("knowledge"))
                    .build());

    /** On a player: what happened to them that the tribe hasn't heard yet. It isn't copied when they die, so it's lost. */
    static final Supplier<AttachmentType<SequencedSet<ResourceKey<Discovery>>>> UNTOLD = ATTACHMENTS.register("untold",
            () -> AttachmentType.<SequencedSet<ResourceKey<Discovery>>>builder(() -> new LinkedHashSet<>())
                    .serialize(KEYS.fieldOf("discoveries"))
                    .sync((holder, to) -> holder == to, ByteBufCodecs.fromCodecWithRegistriesTrusted(KEYS))
                    .build());

    /** On a player: what their own screen shows about their tribe. Never saved, the server fills it in. */
    static final Supplier<AttachmentType<TribeView>> TRIBE_VIEW = ATTACHMENTS.register("tribe_view",
            () -> AttachmentType.builder(() -> new TribeView(TribeKnowledge.nothing(), 1))
                    .sync((holder, to) -> holder == to, ByteBufCodecs.fromCodecWithRegistriesTrusted(TRIBE_VIEW_CODEC))
                    .build());

    private KnowledgeContent() {
    }

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        modBus.addListener(NewDatapackRegistryEvent.class, event -> event.worldRegistry(Discovery.REGISTRY, Discovery.CODEC, Discovery.CODEC));
    }

    private static <K, V> SequencedMap<K, V> inOrder(List<Map.Entry<K, V>> entries) {
        SequencedMap<K, V> map = new LinkedHashMap<>();
        entries.forEach(entry -> map.put(entry.getKey(), entry.getValue()));
        return map;
    }
}
```

- [x] **Step 4: Let it grow**

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Knowledge.java`:

```java
package io.github.chabelabela.evolutioncraft.knowledge;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.tribe.JoinedTribeEvent;
import io.github.chabelabela.evolutioncraft.tribe.Tribe;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedSet;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** What players and their tribes know, and how it grows. Asking works on both sides, on the client only about its own player. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class Knowledge {
    private Knowledge() {
    }

    public static PlayerKnowledge<ResourceKey<Discovery>> of(Player player) {
        return new PlayerKnowledge<>(discoveries(player)::getValue, player.getData(KnowledgeContent.UNTOLD), tribeView(player).knowledge());
    }

    public static TribeKnowledge<ResourceKey<Discovery>> of(Tribe tribe) {
        return tribe.getData(KnowledgeContent.TRIBE);
    }

    /** What the player's tribe still needs to end the age. */
    public static StillNeeded stillNeeded(Player player) {
        TribeView tribe = tribeView(player);
        int discoveries = (int) discoveries(player).listElements()
                .filter(discovery -> discovery.value().kind() == Kind.HANDS_ON || discovery.value().kind() == Kind.IDEA)
                .filter(discovery -> tribe.knowledge().known().contains(discovery.key()))
                .count();
        // Nobody can paint a hand print yet, that comes in a later step
        return StillNeeded.with(discoveries, tribe.knowledge().known().contains(Discovery.HANDS_ON_THE_WALL), tribe.members(), false);
    }

    /** Something happened to this player. Whether it counts depends on what they know already. */
    public static boolean discover(ServerPlayer player, ResourceKey<Discovery> discovery) {
        if (!of(player).canHappen(discovery)) {
            return false;
        }
        SequencedSet<ResourceKey<Discovery>> untold = new LinkedHashSet<>(player.getData(KnowledgeContent.UNTOLD));
        untold.add(discovery);
        player.setData(KnowledgeContent.UNTOLD, untold);
        player.sendOverlayMessage(Component.translatable("message.evolutioncraft.discovered",
                Discovery.text(discovery, "title"), Component.keybind("key.evolutioncraft.chronicle")));
        return true;
    }

    /** The player tells the tribe everything it hasn't heard yet. Returns what that was. */
    public static List<ResourceKey<Discovery>> tell(ServerPlayer player) {
        List<ResourceKey<Discovery>> told = List.copyOf(player.getData(KnowledgeContent.UNTOLD));
        change(player, of(player).tell());
        player.removeData(KnowledgeContent.UNTOLD);
        return told;
    }

    /** The player's tribe thinks about an idea that it has heard. */
    public static void think(ServerPlayer player, ResourceKey<Discovery> idea, int thoughts) {
        change(player, of(player).tribe().think(idea, thoughts, discoveries(player).getValueOrThrow(idea).thoughts()));
    }

    /** The player's tribe knows this from now on, whatever it needs. */
    public static void learn(ServerPlayer player, ResourceKey<Discovery> discovery) {
        change(player, of(player).tribe().learn(discovery));
    }

    private static void change(ServerPlayer player, TribeKnowledge<ResourceKey<Discovery>> knowledge) {
        Tribe tribe = Tribes.of(player);
        tribe.setData(KnowledgeContent.TRIBE, knowledge);
        show(player.level().getServer(), tribe);
    }

    private static Registry<Discovery> discoveries(Player player) {
        return player.registryAccess().lookupOrThrow(Discovery.REGISTRY);
    }

    private static TribeView tribeView(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            Tribe tribe = Tribes.of(serverPlayer);
            return new TribeView(of(tribe), tribe.players().size());
        }
        return player.getData(KnowledgeContent.TRIBE_VIEW);
    }

    private static void show(MinecraftServer server, Tribe tribe) {
        tribe.playersOnline(server).forEach(Knowledge::show);
    }

    private static void show(ServerPlayer player) {
        player.setData(KnowledgeContent.TRIBE_VIEW, tribeView(player));
    }

    @SubscribeEvent
    static void showAfterLogin(PlayerEvent.PlayerLoggedInEvent event) {
        show(event.getEntity());
    }

    @SubscribeEvent
    static void showAfterDying(PlayerEvent.PlayerRespawnEvent event) {
        show(event.getEntity());
    }

    /** Whoever joins a tribe brings everything their old one knows. */
    @SubscribeEvent
    static void poolWhatBothTribesKnow(JoinedTribeEvent event) {
        MinecraftServer server = event.player().level().getServer();
        event.tribe().setData(KnowledgeContent.TRIBE, of(event.tribe()).pool(of(event.before())));
        show(server, event.tribe());
        show(server, event.before());
    }
}
```

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -59,4 +59,5 @@
   "knowledge.evolutioncraft.not_the_first.title": "Not the First",
   "knowledge.evolutioncraft.not_the_first.page": "We thought that we were the first.",
+  "message.evolutioncraft.discovered": "%s: new in your Chronicle (%s)",
   "message.evolutioncraft.other_world": "This world wasn't made for Evolution Craft. Please open it without the mod."
 }
```

- [x] **Step 5: See them pass**

Run: `./gradlew runGameTestServer`
Expected: `All 49 required tests passed`

- [x] **Step 6: Break it once**

| Change | Must fail |
|---|---|
| In `KnowledgeContent`, add `.copyOnDeath()` after `.serialize(KEYS.fieldOf("discoveries"))` | `knowledge/dying_loses_only_what_was_not_told` |
| In `KnowledgeContent`, take away `.serialize(KEYS.fieldOf("discoveries"))` | `knowledge/leaving_the_world_keeps_what_was_not_told` |
| In `KnowledgeContent`, `List.copyOf(ideas.entrySet())` to `List.copyOf(ideas.reversed().entrySet())` | `tribes/tribes_are_saved_with_what_they_know` |
| In `Tribe.writeData`, take away `this.serializeAttachments(data);` | `tribes/tribes_are_saved_with_what_they_know` |
| In `Knowledge.poolWhatBothTribesKnow`, take away `.pool(of(event.before()))` | `knowledge/joining_pools_what_both_tribes_know` |
| In `Knowledge.show(MinecraftServer, Tribe)`, add `.limit(1)` before `.forEach` | `knowledge/what_one_player_tells_everyone_in_the_tribe_knows` |
| In `great_beast.json`, `bound_stone` to `bond_stone` | `chronicle/everything_can_be_discovered` |

- [x] **Step 7: Commit**

```bash
git add -A && git commit -m "feat: remember what players and their tribes know"
```

## Task 5: Notice when it happens

**Files:**
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/KnowledgeTest.java`, `ChronicleTest.java`
- Create: `src/main/resources/data/evolutioncraft/advancement/knowledge/cooked_meat.json`, `hands_on_the_wall.json`
- Create: `src/main/resources/data/evolutioncraft/tags/item/cooked_meat.json`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/knowledge/DiscoveryWatcher.java`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/KnowledgeTest.java`:

```diff
@@ -13,4 +13,5 @@
 import io.github.chabelabela.evolutioncraft.knowledge.StillNeeded;
 import io.github.chabelabela.evolutioncraft.tribe.Tribes;
+import io.github.chabelabela.evolutioncraft.world.WorldContent;
 import java.util.List;
 import net.minecraft.gametest.framework.GameTestHelper;
@@ -18,4 +19,7 @@
 import net.minecraft.util.ProblemReporter;
 import net.minecraft.world.entity.Entity;
+import net.minecraft.world.item.Item;
+import net.minecraft.world.item.ItemStack;
+import net.minecraft.world.item.Items;
 import net.minecraft.world.level.storage.TagValueInput;
 import net.minecraft.world.level.storage.TagValueOutput;
@@ -99,7 +103,41 @@
     }
 
+    static void eatingCookedMeatIsADiscovery(GameTestHelper helper) {
+        ServerPlayer player = Players.join(helper);
+        eat(player, Items.COOKED_BEEF);
+        assertState(helper, player, "cooked_meat", HIDDEN); // too early, without Carried Fire
+
+        Players.learn(player, "carried_fire");
+        assertState(helper, player, "cooked_meat", HINTED);
+        eat(player, Items.BEEF);
+        eat(player, Items.COOKED_COD);
+        assertState(helper, player, "cooked_meat", HINTED);
+        eat(player, Items.COOKED_BEEF); // the time before didn't use it up
+        assertState(helper, player, "cooked_meat", YOURS);
+        Players.leaveAndSucceed(helper, player);
+    }
+
+    static void pickingUpRedOchreIsADiscovery(GameTestHelper helper) {
+        ServerPlayer player = Players.join(helper);
+        Players.learn(player, "others_like_us", "kindling");
+        pickUp(player, WorldContent.LOOSE_STONE_ITEM.get());
+        assertState(helper, player, "hands_on_the_wall", HINTED);
+        pickUp(player, WorldContent.RED_OCHRE_ITEM.get());
+        assertState(helper, player, "hands_on_the_wall", YOURS);
+        Players.leaveAndSucceed(helper, player);
+    }
+
     /** What the server has sent to the player's own computer about their tribe. */
     private static Object shown(ServerPlayer player) {
         return player.getData(NeoForgeRegistries.ATTACHMENT_TYPES.getValue(EvolutionCraft.id("tribe_view")));
     }
+
+    private static void eat(ServerPlayer player, Item food) {
+        new ItemStack(food).finishUsingItem(player.level(), player);
+    }
+
+    private static void pickUp(ServerPlayer player, Item item) {
+        player.getInventory().add(new ItemStack(item));
+        player.inventoryMenu.broadcastChanges();
+    }
 }
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/ChronicleTest.java`:

```diff
@@ -3,4 +3,5 @@
 import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.KNOWN;
 
+import io.github.chabelabela.evolutioncraft.EvolutionCraft;
 import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
 import io.github.chabelabela.evolutioncraft.knowledge.Kind;
@@ -10,4 +11,5 @@
 import net.minecraft.core.Registry;
 import net.minecraft.gametest.framework.GameTestHelper;
+import net.minecraft.resources.Identifier;
 import net.minecraft.resources.ResourceKey;
 import net.minecraft.server.level.ServerPlayer;
@@ -55,4 +57,14 @@
     }
 
+    static void everyHiddenAdvancementBelongsToADiscovery(GameTestHelper helper) {
+        List<Identifier> wrong = helper.getLevel().getServer().getAdvancements().getAllAdvancements().stream()
+                .map(advancement -> advancement.id())
+                .filter(id -> id.getNamespace().equals(EvolutionCraft.ID))
+                .filter(id -> !all(helper).containsKey(id.withPath(path -> path.replaceFirst("^knowledge/", ""))))
+                .toList();
+        helper.assertValueEqual(wrong, List.of(), "advancements without a discovery");
+        helper.succeed();
+    }
+
     static void theStoneAgeHasTwelveDiscoveriesAndThreeFinds(GameTestHelper helper) {
         List<Kind> kinds = all(helper).stream().map(Discovery::kind).toList();
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:knowledge/*'`
Expected: `2 required tests failed`, `eating_cooked_meat_is_a_discovery` and `picking_up_red_ochre_is_a_discovery`

- [x] **Step 3: Write the hidden advancements**

An advancement without a `display` stays hidden: no message, no sound, and players' computers never hear of it.

`src/main/resources/data/evolutioncraft/tags/item/cooked_meat.json`:

```json
{
  "values": [
    "minecraft:cooked_beef",
    "minecraft:cooked_chicken",
    "minecraft:cooked_mutton",
    "minecraft:cooked_porkchop",
    "minecraft:cooked_rabbit"
  ]
}
```

`src/main/resources/data/evolutioncraft/advancement/knowledge/cooked_meat.json`:

```json
{
  "criteria": {
    "eaten": {
      "trigger": "minecraft:consume_item",
      "conditions": {
        "item": {
          "items": "#evolutioncraft:cooked_meat"
        }
      }
    }
  }
}
```

`src/main/resources/data/evolutioncraft/advancement/knowledge/hands_on_the_wall.json`:

```json
{
  "criteria": {
    "picked_up": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": "evolutioncraft:red_ochre"
          }
        ]
      }
    }
  }
}
```

- [x] **Step 4: Turn them into discoveries**

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/DiscoveryWatcher.java`:

```java
package io.github.chabelabela.evolutioncraft.knowledge;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent.AdvancementProgressEvent;

/** Notices when a discovery happens. The hidden advancement knowledge/(name) says when that is, so most discoveries need no code. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class DiscoveryWatcher {
    private static final String FOLDER = "knowledge/";

    private DiscoveryWatcher() {
    }

    // AdvancementEarnEvent would be the obvious one, but it never comes for hidden advancements
    @SubscribeEvent
    static void notice(AdvancementProgressEvent event) {
        Identifier advancement = event.getAdvancement().id();
        if (event.getProgressType() != AdvancementProgressEvent.ProgressType.GRANT || !event.getAdvancementProgress().isDone()
                || !advancement.getPath().startsWith(FOLDER)) {
            return;
        }
        ServerPlayer player = event.getEntity();
        ResourceKey<Discovery> discovery = ResourceKey.create(Discovery.REGISTRY, advancement.withPath(path -> path.substring(FOLDER.length())));
        if (!player.registryAccess().lookupOrThrow(Discovery.REGISTRY).containsKey(discovery)) {
            return;
        }
        // Always taken back: it may have come too early, or the player may die before they tell anyone. Then it has to happen again
        for (String criterion : event.getAdvancementProgress().getCompletedCriteria()) {
            player.getAdvancements().revoke(event.getAdvancement(), criterion);
        }
        Knowledge.discover(player, discovery);
    }
}
```

- [x] **Step 5: See them pass**

Run: `./gradlew runGameTestServer`
Expected: `All 52 required tests passed`

- [x] **Step 6: Break it once**

| Change | Must fail |
|---|---|
| In `DiscoveryWatcher`, take away the line with `revoke` | `knowledge/eating_cooked_meat_is_a_discovery` |
| In `Knowledge.discover`, `!of(player).canHappen(discovery)` to `false` | `knowledge/eating_cooked_meat_is_a_discovery` |
| In `tags/item/cooked_meat.json`, add `"minecraft:cooked_cod"` | `knowledge/eating_cooked_meat_is_a_discovery` |
| Rename `advancement/knowledge/cooked_meat.json` to `cooked_flesh.json` | `chronicle/every_hidden_advancement_belongs_to_a_discovery` |

- [x] **Step 7: Commit**

```bash
git add -A && git commit -m "feat: notice eating cooked meat and picking up red ochre"
```

## Task 6: Commands to try it out

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/CommandsTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/knowledge/KnowledgeCommands.java`, `src/main/java/io/github/chabelabela/evolutioncraft/tribe/TribeCommands.java`
- Modify: `src/main/resources/assets/evolutioncraft/lang/en_us.json`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/CommandsTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HINTED;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.KNOWN;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.TOLD;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.YOURS;
import static io.github.chabelabela.evolutioncraft.test.Players.assertState;

import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;

final class CommandsTest {
    static void anIdeaCanBeTriedOutFromBeginningToEnd(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        String name = player.getGameProfile().name();
        assertFails(helper, "discover evolutioncraft:kindling " + name); // something it needs is missing
        run(helper, "discover evolutioncraft:sharp_edge " + name);
        run(helper, "learn evolutioncraft:carried_fire " + name);
        run(helper, "discover evolutioncraft:kindling " + name);
        assertState(helper, player, "kindling", YOURS);
        assertFails(helper, "think evolutioncraft:kindling 1 " + name); // nobody has told the tribe

        run(helper, "tell " + name);
        assertState(helper, player, "sharp_edge", KNOWN);
        assertState(helper, player, "kindling", TOLD);
        assertFails(helper, "tell " + name); // nothing left to tell

        run(helper, "think evolutioncraft:kindling 3 " + name);
        assertState(helper, player, "kindling", TOLD);
        run(helper, "think evolutioncraft:kindling 1 " + name);
        assertState(helper, player, "kindling", KNOWN);
        assertFails(helper, "learn evolutioncraft:kindling " + name);
        Players.leaveAndSucceed(helper, player);
    }

    static void aTribeCanLearnEverythingAtOnce(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        run(helper, "learn everything " + player.getGameProfile().name());
        player.registryAccess().lookupOrThrow(Discovery.REGISTRY).registryKeySet()
                .forEach(discovery -> assertState(helper, player, discovery.identifier().getPath(), KNOWN));
        Players.leaveAndSucceed(helper, player);
    }

    static void aPlayerCanBeMovedToAnotherTribe(GameTestHelper helper) {
        ServerPlayer one = Players.join(helper);
        ServerPlayer other = Players.join(helper);
        String join = "join " + one.getGameProfile().name() + " " + other.getGameProfile().name();
        run(helper, join);
        helper.assertValueEqual(Tribes.of(one), Tribes.of(other), "the tribe of both");
        assertFails(helper, join);
        Players.leaveAndSucceed(helper, one, other);
    }

    static void theyAreOnlyForOperators(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        assertFails(helper, "learn evolutioncraft:sharp_edge", player.createCommandSourceStack());
        assertState(helper, player, "sharp_edge", HINTED);
        Players.leaveAndSucceed(helper, player);
    }

    private static void run(GameTestHelper helper, String command) {
        helper.assertTrue(works(helper, command, operator(helper)), "/evolutioncraft " + command + " doesn't work");
    }

    private static void assertFails(GameTestHelper helper, String command) {
        assertFails(helper, command, operator(helper));
    }

    private static void assertFails(GameTestHelper helper, String command, CommandSourceStack source) {
        helper.assertFalse(works(helper, command, source), "/evolutioncraft " + command + " works, but shouldn't");
    }

    private static boolean works(GameTestHelper helper, String command, CommandSourceStack source) {
        var worked = new AtomicBoolean();
        helper.getLevel().getServer().getCommands()
                .performPrefixedCommand(source.withCallback((success, result) -> worked.set(success)), "evolutioncraft " + command);
        return worked.get();
    }

    private static CommandSourceStack operator(GameTestHelper helper) {
        return helper.getLevel().getServer().createCommandSourceStack();
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -32,4 +32,5 @@
             BanishedTest.class,
             ChronicleTest.class,
+            CommandsTest.class,
             ContentTest.class,
             DimensionsTest.class,
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:commands/*'`
Expected: `3 required tests failed`. `they_are_only_for_operators` passes already, because nobody can use a command that doesn't exist. Step 5 proves that one.

- [x] **Step 3: Write the commands**

Both classes start with `/evolutioncraft`, and Minecraft puts them together. So each part of the mod can bring its own commands.

`src/main/java/io/github/chabelabela/evolutioncraft/tribe/TribeCommands.java`:

```java
package io.github.chabelabela.evolutioncraft.tribe;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /evolutioncraft join, for operators. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class TribeCommands {
    private static final Dynamic2CommandExceptionType SAME_TRIBE = new Dynamic2CommandExceptionType((player, other) ->
            Component.translatable("commands.evolutioncraft.join.failed", player, other));

    private TribeCommands() {
    }

    @SubscribeEvent
    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EvolutionCraft.ID)
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("join")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("other", EntityArgument.player())
                                        .executes(context -> join(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                EntityArgument.getPlayer(context, "other")))))));
    }

    private static int join(CommandSourceStack source, ServerPlayer player, ServerPlayer other) throws CommandSyntaxException {
        Tribe tribe = Tribes.of(other);
        if (Tribes.of(player) == tribe) {
            throw SAME_TRIBE.create(player.getDisplayName(), other.getDisplayName());
        }
        Tribes.join(player, tribe);
        source.sendSuccess(() -> Component.translatable("commands.evolutioncraft.join", player.getDisplayName(), other.getDisplayName()), true);
        return tribe.players().size();
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/KnowledgeCommands.java`:

```java
package io.github.chabelabela.evolutioncraft.knowledge;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.List;
import java.util.Locale;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /evolutioncraft discover, tell, think and learn, for operators. Without a player at the end they're about whoever types them. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class KnowledgeCommands {
    private interface Action {
        Component run(CommandContext<CommandSourceStack> context, ServerPlayer player) throws CommandSyntaxException;
    }

    private KnowledgeCommands() {
    }

    @SubscribeEvent
    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EvolutionCraft.ID)
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("discover")
                        .then(forPlayer(Commands.argument("discovery", ResourceArgument.resource(Discovery.REGISTRY)), KnowledgeCommands::discover)))
                .then(forPlayer(Commands.literal("tell"), KnowledgeCommands::tell))
                .then(Commands.literal("think")
                        .then(Commands.argument("discovery", ResourceArgument.resource(Discovery.REGISTRY))
                                .then(forPlayer(Commands.argument("thoughts", IntegerArgument.integer(1)), KnowledgeCommands::think))))
                .then(Commands.literal("learn")
                        .then(forPlayer(Commands.literal("everything"), KnowledgeCommands::learnEverything))
                        .then(forPlayer(Commands.argument("discovery", ResourceArgument.resource(Discovery.REGISTRY)), KnowledgeCommands::learn))));
    }

    private static <T extends ArgumentBuilder<CommandSourceStack, T>> T forPlayer(T command, Action action) {
        return command
                .executes(context -> run(context, context.getSource().getPlayerOrException(), action))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(context -> run(context, EntityArgument.getPlayer(context, "player"), action)));
    }

    private static int run(CommandContext<CommandSourceStack> context, ServerPlayer player, Action action) throws CommandSyntaxException {
        Component result = action.run(context, player);
        context.getSource().sendSuccess(() -> result, true);
        return 1;
    }

    private static Component discover(CommandContext<CommandSourceStack> context, ServerPlayer player) throws CommandSyntaxException {
        ResourceKey<Discovery> discovery = discovery(context);
        if (!Knowledge.discover(player, discovery)) {
            throw failed("discover." + Knowledge.of(player).state(discovery).name().toLowerCase(Locale.ROOT), player, title(discovery));
        }
        return message("discover", player, title(discovery));
    }

    private static Component tell(CommandContext<CommandSourceStack> context, ServerPlayer player) throws CommandSyntaxException {
        List<ResourceKey<Discovery>> told = Knowledge.tell(player);
        if (told.isEmpty()) {
            throw failed("tell.nothing", player);
        }
        return message("tell", player, ComponentUtils.formatList(told, KnowledgeCommands::title));
    }

    private static Component think(CommandContext<CommandSourceStack> context, ServerPlayer player) throws CommandSyntaxException {
        ResourceKey<Discovery> idea = discovery(context);
        if (Knowledge.of(player).state(idea) != DiscoveryState.TOLD) {
            throw failed("think.not_told", player, title(idea));
        }
        Knowledge.think(player, idea, IntegerArgument.getInteger(context, "thoughts"));
        Integer thoughts = Knowledge.of(player).tribe().ideas().get(idea);
        return thoughts == null ? message("learn", player, title(idea)) : message("think", player, title(idea), thoughts);
    }

    private static Component learn(CommandContext<CommandSourceStack> context, ServerPlayer player) throws CommandSyntaxException {
        ResourceKey<Discovery> discovery = discovery(context);
        if (Knowledge.of(player).state(discovery) == DiscoveryState.KNOWN) {
            throw failed("discover.known", player, title(discovery));
        }
        Knowledge.learn(player, discovery);
        return message("learn", player, title(discovery));
    }

    private static Component learnEverything(CommandContext<CommandSourceStack> context, ServerPlayer player) {
        player.registryAccess().lookupOrThrow(Discovery.REGISTRY).registryKeySet().forEach(discovery -> Knowledge.learn(player, discovery));
        return message("learn.everything", player);
    }

    private static ResourceKey<Discovery> discovery(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return ResourceArgument.getResource(context, "discovery", Discovery.REGISTRY).key();
    }

    private static Component title(ResourceKey<Discovery> discovery) {
        return Discovery.text(discovery, "title");
    }

    private static Component message(String key, ServerPlayer player, Object... details) {
        Object[] all = new Object[details.length + 1];
        all[0] = player.getDisplayName();
        System.arraycopy(details, 0, all, 1, details.length);
        return Component.translatable("commands.evolutioncraft." + key, all);
    }

    private static CommandSyntaxException failed(String key, ServerPlayer player, Object... details) {
        return new SimpleCommandExceptionType(message(key, player, details)).create();
    }
}
```

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -8,4 +8,17 @@
   "item.evolutioncraft.loose_stone": "Loose Stone",
   "item.evolutioncraft.red_ochre": "Red Ochre",
+  "commands.evolutioncraft.discover": "%s discovered %s",
+  "commands.evolutioncraft.discover.hidden": "%s can't discover %s yet. Something it needs is missing",
+  "commands.evolutioncraft.discover.known": "The tribe of %s already knows %s",
+  "commands.evolutioncraft.discover.told": "The tribe of %s is already thinking about %s",
+  "commands.evolutioncraft.discover.yours": "%s has already discovered %s",
+  "commands.evolutioncraft.join": "%s now belongs to the tribe of %s",
+  "commands.evolutioncraft.join.failed": "%s and %s are already in the same tribe",
+  "commands.evolutioncraft.learn": "The tribe of %s now knows %s",
+  "commands.evolutioncraft.learn.everything": "The tribe of %s now knows everything",
+  "commands.evolutioncraft.tell": "%s told the tribe about %s",
+  "commands.evolutioncraft.tell.nothing": "%s has nothing to tell",
+  "commands.evolutioncraft.think": "The tribe of %s thought about %s. Thoughts so far: %s",
+  "commands.evolutioncraft.think.not_told": "The tribe of %s can't think about %s. It hasn't heard the idea, or knows it already",
   "knowledge.evolutioncraft.awake.title": "Awake",
   "knowledge.evolutioncraft.awake.page": "I am awake. It is cold. There is no one.",
```

- [x] **Step 4: See them pass**

Run: `./gradlew runGameTestServer`
Expected: `All 56 required tests passed`

- [x] **Step 5: Break it once**

| Change | Must fail |
|---|---|
| Take away `.requires(…)` in both classes. Doing it in one may change nothing, because Minecraft keeps the rule of whichever class comes first. That's also why both need it | `commands/they_are_only_for_operators` |

- [x] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: add commands to try out discoveries and tribes"
```

## Task 7: The drawings

**Files:**
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/ChronicleTest.java`
- Create: `tools/chronicle_art.py`
- Create: everything in `src/main/resources/assets/evolutioncraft/textures/gui/` (made by the script)

- [x] **Step 1: Write the test**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/ChronicleTest.java`:

```diff
@@ -51,4 +51,13 @@
     }
 
+    static void everythingHasAPicture(GameTestHelper helper) {
+        List<String> missing = all(helper).registryKeySet().stream()
+                .map(discovery -> discovery.identifier().getPath())
+                .filter(name -> ChronicleTest.class.getResource("/assets/evolutioncraft/textures/gui/chronicle/" + name + ".png") == null)
+                .toList();
+        helper.assertValueEqual(missing, List.of(), "missing pictures");
+        helper.succeed();
+    }
+
     static void everythingHasItsOwnPlaceOnTheWall(GameTestHelper helper) {
         List<Integer> places = all(helper).stream().map(Discovery::place).sorted().toList();
```

- [x] **Step 2: See it fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:chronicle/*'`
Expected: `1 required tests failed`, with the names of all 17 entries

- [x] **Step 3: Paint them**

Every drawing is a list of lines and coloured areas. The script makes its four stages from them: a smudge for a hint, half of the lines for what only this player knows, all of them for an idea the tribe is thinking about, and all of them with colour for what the tribe knows.

`tools/chronicle_art.py`:

```python
#!/usr/bin/env python3
"""Paints the Chronicle: the cave wall, the drawings on it and the button in the inventory. Needs Pillow.

Usage: python3 tools/chronicle_art.py      (writes into src/main/resources, and the results are committed)
"""
import math
import random
from array import array
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageFilter

GUI = Path(__file__).resolve().parent.parent / "src/main/resources/assets/evolutioncraft/textures/gui"

CHARCOAL = "#2b1c16"
RED = "#9c3a20"
YELLOW = "#bd7424"
WHITE = "#f2e6cd"

SIZE = 32  # a drawing is 32 by 32 pixels
FINE = 8  # and is drawn this many times larger first


# Lines. Each is a list of points and a width

def points(text):
    return [tuple(float(number) for number in point.split(",")) for point in text.split()]


def straight(text, width=1.5):
    return points(text), width


def curve(text, width=1.5):
    """A line that bends smoothly through all of its points."""
    through = points(text)
    ends = [through[-2], *through, through[1]] if through[0] == through[-1] else [through[0], *through, through[-1]]
    line = []
    for a, b, c, d in zip(ends, ends[1:], ends[2:], ends[3:]):
        for step in range(8):
            t = step / 8
            line.append(tuple(0.5 * (2 * q + (r - p) * t + (2 * p - 5 * q + 4 * r - s) * t ** 2 + (3 * q - p - 3 * r + s) * t ** 3)
                              for p, q, r, s in zip(a, b, c, d)))
    return [*line, through[-1]], width


def circle(x, y, radius, width=1.5):
    return [(x + radius * math.cos(i * math.pi / 8), y + radius * math.sin(i * math.pi / 8)) for i in range(17)], width


# Paint

def mask(lines=(), areas=()):
    """What these lines and filled areas cover, from 0 to 255."""
    image = Image.new("L", (SIZE * FINE, SIZE * FINE))
    pen = ImageDraw.Draw(image)
    for area, _ in areas:
        pen.polygon([(x * FINE, y * FINE) for x, y in area], fill=255)
    for line, width in lines:
        radius = width * FINE / 2
        fine = [(x * FINE, y * FINE) for x, y in line]
        pen.line(fine, fill=255, width=round(width * FINE))
        for x, y in fine:
            pen.ellipse((x - radius, y - radius, x + radius, y + radius), fill=255)
    return image.resize((SIZE, SIZE), Image.Resampling.BOX)


def rough(cover, dice, weakest):
    """Stone is rough, so paint doesn't stick everywhere."""
    grain = Image.new("L", cover.size)
    grain.putdata([round(255 * dice.uniform(weakest, 1)) for _ in range(cover.width * cover.height)])
    return ImageChops.multiply(cover, grain)


def colour(text, cover):
    image = Image.new("RGBA", cover.size, text)
    image.putalpha(cover)
    return image


def drawing(name, lines, paint, bare=None):
    """Four pictures next to each other: a smudge, half of the lines, all of the lines, and all of it with colour.
    With a bare area, the last one has no lines. The paint was blown around that area instead, as people did with their hands."""
    sheet = Image.new("RGBA", (4 * SIZE, SIZE))
    smudge = mask(lines, [area for _, area in paint]).filter(ImageFilter.GaussianBlur(2.2)).point(lambda value: value * 0.5)
    stages = [
        [(CHARCOAL, smudge, 0.55)],
        [(CHARCOAL, mask(lines[:(len(lines) + 1) // 2]), 0.6)],
        [(CHARCOAL, mask(lines), 0.6)],
        [(pigment, mask(areas=[area]), 0.45) for pigment, area in paint] + [(CHARCOAL, mask(lines), 0.75)],
    ]
    if bare:
        blown = [(pigment, mask(areas=[area]).filter(ImageFilter.GaussianBlur(1.6))) for pigment, area in paint]
        stages[3] = [(pigment, ImageChops.subtract(cover, mask(areas=[bare])), 0.5) for pigment, cover in blown]
    for stage, layers in enumerate(stages):
        dice = random.Random(name)
        image = Image.new("RGBA", (SIZE, SIZE))
        for pigment, cover, weakest in layers:
            image.alpha_composite(colour(pigment, rough(cover, dice, weakest)))
        sheet.paste(image, (stage * SIZE, 0))
    save(f"chronicle/{name}", sheet)


def save(name, image):
    path = GUI / f"{name}.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, optimize=True)


# The drawings

def person(x, y, height, arms, legs=2.2):
    """A small figure whose feet stand at this point. Arms are the points where the hands are."""
    head, hip = y - height, y - height * 0.42
    neck = head + height * 0.2
    lines = [circle(x, head + height * 0.09, height * 0.085), straight(f"{x},{neck} {x},{hip}", 2)]
    lines += [curve(f"{x},{neck + height * 0.07} {hand}", 1.3) for hand in arms]
    return lines + [curve(f"{x},{hip} {x + side},{(hip + y) / 2 - 0.5} {x + side * 1.15},{y}", 1.4) for side in (-legs, legs)]


drawing("awake", [
    *person(16, 27, 17, ["12.5,17 11.5,20.5", "19.5,17 20.5,20.5"]),
    curve("5,28 12,27.4 20,28.2 27,27.6", 1.2),
], [(YELLOW, curve("4,28 12,27 20,28 28,27 27,30 16,30.5 5,30 4,28"))])

drawing("sharp_edge", [
    straight("18,2 24,10 25,17 21,25 13,30 8,23 7,15 11,7 18,2", 1.7),
    straight("18,2 16,11 18,20 13,30", 1.3),
    straight("16,11 11,7", 1.1),
    straight("18,20 25,17", 1.1),
    straight("10,13 12,19 10,24", 1),
], [(YELLOW, straight("18,2 24,10 25,17 21,25 13,30 18,20 16,11 18,2")), (RED, straight("7,15 11,7 16,11 18,20 13,30 8,23 7,15"))])

drawing("hand_axe", [
    straight("16,1 20,7 24,14 25,21 22,27 16,31 10,27 7,21 8,14 12,7 16,1", 1.8),
    straight("16,1 15,9 18,16 15,23 16,31", 1.3),
    straight("12,7 15,9 20,7", 1.1),
    straight("8,14 13,15 15,23", 1.1),
    straight("24,14 18,16", 1.1),
    straight("7,21 12,21 10,27", 1.1),
    straight("25,21 20,21 22,27", 1.1),
], [(YELLOW, straight("16,1 20,7 24,14 18,16 15,9 12,7 16,1")), (YELLOW, straight("8,14 13,15 15,23 16,31 10,27 7,21 8,14")),
    (RED, straight("24,14 25,21 22,27 16,31 15,23 18,16 24,14")), (RED, straight("12,7 15,9 18,16 15,23 13,15 8,14 12,7"))])

drawing("cord", [
    curve("9,2 13,4 19,9 13,14 19,19 13,24 11,27 7,30", 2),
    curve("23,2 19,4 13,9 19,14 13,19 19,24 21,27 25,30", 2),
    curve("11,27 11,29 10,31", 1.1),
    curve("21,27 21,29 22,31", 1.1),
    curve("16,27 16,30", 1),
], [(YELLOW, curve("13,4 19,4 17,6.5 19,9 17,11.5 19,14 17,16.5 19,19 17,21.5 19,24 13,24 15,21.5 13,19 15,16.5 13,14 15,11.5 13,9 15,6.5 13,4"))])

drawing("carried_fire", [
    curve("5,20 9,25 16,27 23,25 27,20", 1.8),
    curve("5,20 8,21 11,22 16,22.5 21,22 24,21 27,20", 1.3),
    curve("16,27 15.5,30", 2.4),
    curve("12,21 10,16 13,12 13,8 17,11 18,15 20,13 21,17 19,21", 1.5),
    curve("15,21 14.5,18 16,15.5 17.5,18 17,21", 1.1),
], [(YELLOW, curve("12,21 10,16 13,12 13,8 17,11 18,15 20,13 21,17 19,21 12,21")), (RED, curve("14,21 14,18 16,15 18,18 17,21 14,21")),
    (RED, curve("5,20 16,23 27,20 23,25 16,27 9,25 5,20"))])

drawing("cooked_meat", [
    curve("8,13 8,7 13,3 20,4 23,9 20,14 13,16 8,13", 1.7),
    straight("21,12 25,15", 2.6),
    circle(26.5, 14, 1.3, 1.4),
    circle(24.8, 16.6, 1.3, 1.4),
    curve("12,8 15,6.5 18,7.5", 1),
    curve("7,31 5,27 8,21 10,25 11,28", 1.3),
    curve("13,31 11.5,26 15,19 18,25 18,31", 1.3),
    curve("20,29 20,26 23,21 26,26 24,31", 1.3),
], [(RED, curve("8,13 8,7 13,3 20,4 23,9 20,14 13,16 8,13")),
    (YELLOW, curve("7,31 5,27 8,21 10.5,26 15,19 19,26 23,21 26,26 24,31 7,31"))])

drawing("others_like_us", [
    *person(16, 28, 18, ["12,16 10,19", "20,16 22,19"]),
    *person(6.5, 28, 14, ["8.5,20 10,19", "4,20 3,23"], 1.8),
    *person(25.5, 28, 15, ["23.5,19.5 22,19", "28,20 29,23"], 1.8),
], [(YELLOW, curve("1,28 8,27.5 16,28.5 24,27.5 31,28 30,30.5 16,31 2,30.5 1,28")), (RED, curve("14.5,14 17.5,14 18,20 14,20 14.5,14")),
    (RED, curve("5,18 8,18 8,22 5,22 5,18")), (RED, curve("24,17 27,17 27,22 24,22 24,17"))])

drawing("kindling", [
    straight("3,27 29,27 29,30 3,30 3,27", 1.4),
    straight("16,2 16,26", 2.2),
    curve("12,9 11,12 16,13.6 21,12 20,9", 1.3),
    straight("20,9 18.4,10.6", 1.2),
    straight("20,9 21.8,10.4", 1.2),
    curve("20,25 19,22 22,20 21,17 24,14", 1.2),
    curve("12,25 13,22 10,20 11,17 8,15", 1.2),
    curve("25,25 24,22 27,20", 1),
], [(YELLOW, straight("3,27 29,27 29,30 3,30 3,27")), (RED, curve("11,27 13,23 16,21 19,23 21,27 11,27"))])

drawing("bound_stone", [
    straight("30,1 28,10 23,15 17,9 22,4 30,1", 1.6),
    straight("20,12 3,29", 2.8),
    straight("30,1 23,8 20,12", 1.1),
    straight("23,8 28,10", 1),
    straight("16,10 22,16", 1.4),
    straight("13.6,12.4 19.6,18.4", 1.4),
    straight("11.2,14.8 17.2,20.8", 1.4),
    curve("17,21 20,23 19,27", 1.1),
    curve("11,15 8,14 6,16", 1.1),
], [(YELLOW, straight("19,10 22,13 5,30 2,27 19,10")), (RED, straight("30,1 28,10 23,15 17,9 22,4 30,1"))])

drawing("hides", [
    straight("4,3 5,30", 1.8),
    straight("28,3 27,30", 1.8),
    straight("2,5 30,4", 1.8),
    straight("2,28 30,28", 1.8),
    curve("10,9 14,11 16,9 18,11 22,9 21,14 22,19 23,24 18,22 16,24 14,22 9,24 10,19 11,14 10,9", 1.5),
    *[straight(line, 0.9) for line in ("10,9 5,5", "22,9 27,5", "9,24 5,28", "23,24 27,28", "11,15 5,16", "21,15 27,16")],
], [(YELLOW, curve("10,9 14,11 16,9 18,11 22,9 21,14 22,19 23,24 18,22 16,24 14,22 9,24 10,19 11,14 10,9"))])

drawing("second_skin", [
    circle(16, 5.5, 2.9, 1.6),
    curve("13,9 9,12 7,18 5,25", 1.7),
    curve("19,9 23,12 25,18 27,25", 1.7),
    straight("5,25 8,24 9,26.5 12,25 14,27 16,25 18,27 20,25 23,26.5 24,24 27,25", 1.3),
    straight("16,10 16,25", 1.2),
    straight("12.5,27 12,31", 1.8),
    straight("19.5,27 20,31", 1.8),
    *[straight(line, 1) for line in ("12.5,12 11.5,15", "19.5,12 20.5,15", "10,17 9,20", "13.5,17 13,20", "18.5,17 19,20", "22,17 23,20", "11.5,21 11,23", "20.5,21 21,23")],
], [(YELLOW, curve("13,9 9,12 7,18 5,25 9,26 14,26 16,25 18,26 23,26 27,25 25,18 23,12 19,9 16,10 13,9")),
    (RED, curve("12,8 16,11 20,8 23,12 19,13 16,14 13,13 9,12 12,8"))])

drawing("great_beast", [
    curve("10,10 9,5 13,2.5 17,7 22,6 28,10 30,17 29,22", 1.8),
    curve("10,10 7,13 6,19 5,24 3,26", 1.7),
    curve("10,16 9.5,20 8.5,25 6,28", 1.4),
    curve("11,17 9,24 4,30 0.8,26.5", 1.7),
    curve("13,17 12,22 13,29", 1.6),
    straight("13,29.5 17,29.5", 1.7),
    curve("17,29 17.5,24 23,24 23.5,29", 1.5),
    straight("23.5,29.5 28,29.5", 1.7),
    curve("29,22 28.5,26 28,29", 1.6),
    curve("14,9 16,11 15,14.5 13,13", 1.1),
    circle(11.2, 9.6, 0.5, 0.9),
    *[straight(line, 1) for line in ("19,10 18.5,14", "22,9 22,13", "25,11 25.5,15", "20,16 19.5,20", "23,16 23,20", "26,17 26.5,21")],
], [(RED, curve("10,10 9,5 13,2.5 17,7 22,6 28,10 30,17 29,22 28,29 23.5,29 23,24 17.5,24 17,29 13,29 12,20 9.5,19 8.5,25 5,28 3,26 6,19 7,13 10,10")),
    (WHITE, curve("11,17 9,24 4,30 0.8,26.5 4,28 7.5,22 11,17"))])

HAND = "11,31 11,26 8,23 4,19 2.5,15.5 4.5,14.5 9.5,19 8.4,11 8,6 10,5.6 11.6,10 12.4,16 13,9 13.2,3 15.6,3 15.6,9 16,16 17.8,9 19,4.6 21,5.2 20.4,10 19.4,17 22,12.4 23.8,9.4 25.6,10.4 24.2,15 22,22 20,26.5 20,31"
drawing("hands_on_the_wall", [
    curve("11,31 11,26 8,23 4,19 2.5,15.5 4.5,14.5 9.5,19", 1.5),
    curve("9.5,19 8.4,11 8,6 10,5.6 11.6,10 12.4,16", 1.5),
    curve("12.4,16 13,9 13.2,3 15.6,3 15.6,9 16,16", 1.5),
    curve("16,16 17.8,9 19,4.6 21,5.2 20.4,10 19.4,17", 1.5),
    curve("19.4,17 22,12.4 23.8,9.4 25.6,10.4 24.2,15 22,22 20,26.5 20,31", 1.5),
], [(RED, curve("3,29 1,18 2,8 9,1 18,0 27,5 30,14 28,24 25,30 3,29"))], bare=straight(HAND))

drawing("straight_stone", [
    straight("5,12 19,9 19,26 5,29 5,12", 1.6),
    straight("5,12 13,5 27,2 19,9", 1.6),
    straight("27,2 27,19 19,26", 1.6),
    straight("9,17 10,17", 1),
    straight("14,22 15,22", 1),
    straight("13,14 14,14", 1),
], [(WHITE, straight("5,12 19,9 19,26 5,29 5,12")), (YELLOW, straight("19,9 27,2 27,19 19,26 19,9"))])

drawing("red_bone", [
    curve("2,21 7,16 14,18 20,16 24,21 29,24 27,30 15,31 4,30 2,21", 1.7),
    straight("14.5,18 22.5,2", 1.3),
    straight("17.5,18.5 25.3,3.2", 1.3),
    *[straight(f"{x},{y} {x + 3.4},{y - 1}", 1.2) for x, y in ((21.6, 5), (20.2, 7.8), (18.8, 10.6), (17.4, 13.4), (16, 16.2))],
    curve("8,22 11,24 10,27", 1.1),
    curve("20,22 23,25", 1.1),
], [(YELLOW, curve("2,21 7,16 14,18 20,16 24,21 29,24 27,30 15,31 4,30 2,21")), (RED, straight("14.5,19 22.5,2 25.6,3.2 17.6,19.5 14.5,19"))])

drawing("hard_water", [
    straight("6,2 27,8 23,17 25,24 12,30 9,17 6,2", 1.6),
    straight("12,9 19,16", 1.2),
    straight("12.5,14 15.5,17", 1.2),
    straight("17,20 21,24", 1.2),
], [(WHITE, straight("6,2 27,8 23,17 25,24 12,30 9,17 6,2"))])

drawing("not_the_first", [
    *person(11, 28, 13, ["8.5,20 7.5,23", "13.5,20 14.5,23"], 1.7),
    curve("4,29 12,28.4 20,29.2 28,28.6", 1.2),
    circle(20, 5.5, 2.6, 1),
    curve("17,11 15.5,16 15,20", 1),
    curve("23,11 24.5,16 25,20", 1),
    curve("18,20 17.5,24 17,28", 1),
    curve("22,20 22.5,24 23,28", 1),
], [(RED, circle(20, 5.5, 3)), (RED, curve("17.5,10 22.5,10 23,20 23,28 21,28 20,21 19,28 17,28 17,20 17.5,10")),
    (YELLOW, curve("3,29 12,28 20,29 29,28 28,31 16,31.4 4,31 3,29"))])


# The wall

def patches(size, across, seed):
    """Soft random spots from 0 to 1 on a square, which fit together at its edges. Across is how many there are side by side."""
    dice = random.Random(seed)
    spots = Image.new("F", (across, across))
    spots.putdata([dice.random() for _ in range(across * across)])
    tiled = Image.new("F", (3 * across, 3 * across))
    for i in range(9):
        tiled.paste(spots, (i % 3 * across, i // 3 * across))
    return array("f", tiled.resize((3 * size, 3 * size), Image.Resampling.BICUBIC).crop((size, size, 2 * size, 2 * size)).tobytes())


def together(size, layers):
    parts = [(patches(size, across, seed=across), weight) for across, weight in layers.items()]
    return [sum(part[i] * weight for part, weight in parts) for i in range(size * size)]


def wall(size=512, shades=12):
    stains = together(size, {6: 0.45, 14: 0.35, 38: 0.2})
    height = together(size, {26: 3.2, 58: 1.8, 122: 0.9, 256: 0.45, 512: 0.18})
    dice = random.Random(8)
    for _ in range(36):  # cracks
        x, y, angle = dice.uniform(0, size), dice.uniform(0, size), dice.uniform(0, math.tau)
        for _ in range(dice.randint(30, 120)):
            angle += dice.uniform(-0.5, 0.5)
            x, y = x + math.cos(angle), y + math.sin(angle)
            height[int(y) % size * size + int(x) % size] -= 0.45
    image = Image.new("P", (size, size))
    dark, light = (150, 119, 82), (226, 204, 165)
    image.putpalette([round(a + (b - a) * i / (shades - 1)) for i in range(shades) for a, b in zip(dark, light)])
    for y in range(size):
        for x in range(size):
            # Light falls from the upper left, so whatever rises towards it is bright
            rise = height[y * size + x] - height[(y - 1) % size * size + (x - 1) % size]
            bright = 0.56 + 0.4 * (stains[y * size + x] - 0.5) + 0.42 * rise
            image.putpixel((x, y), min(shades - 1, max(0, int(bright * shades))))
    save("chronicle/wall", image)


def shadow(size=64):
    """Darkness that comes in from the edges, as if a small fire lit the wall."""
    image = Image.new("RGBA", (size, size))
    for y in range(size):
        for x in range(size):
            across, down = abs(2 * (x + 0.5) / size - 1), abs(2 * (y + 0.5) / size - 1)
            far = (across ** 4 + down ** 4) ** (1 / 4)
            image.putpixel((x, y), (28, 14, 8, round(215 * min(1, max(0, far - 0.66) / 0.5) ** 1.6)))
    save("chronicle/shadow", image)
    (GUI / "chronicle/shadow.png.mcmeta").write_text('{\n  "texture": {\n    "blur": true\n  }\n}\n')


def marks():
    dice = random.Random(3)
    chosen = mask([curve("2,3 9,2 17,3.2 25,2.2 30,2.8", 2.4)])
    save("chronicle/chosen", colour(RED, rough(chosen, dice, 0.6)).crop((0, 0, 32, 6)))
    new = mask([circle(3, 3, 0.9, 1.8)])
    save("chronicle/new", colour(RED, rough(new, dice, 0.85)).crop((0, 0, 6, 6)))


def button(name, outline, edge, face, shade, print_colour):
    """The size and shape of Minecraft's recipe book button."""
    image = Image.new("RGBA", (20, 18))
    pen = ImageDraw.Draw(image)
    pen.rounded_rectangle((0, 0, 19, 17), 2, fill=edge, outline=outline)
    pen.line((2, 16, 18, 16), fill=shade)
    pen.line((18, 2, 18, 16), fill=shade)
    pen.rectangle((2, 2, 17, 15), fill=face)
    hand = """
        ...r.r.r...
        .r.r.r.r...
        .r.r.r.r...
        .r.r.r.r..r
        .rrrrrrr.rr
        .rrrrrrrrrr
        .rrrrrrrrr.
        ..rrrrrrr..
        ..rrrrrr...
        ...rrrrr...
        ...rrrr....""".split()
    for y, row in enumerate(hand):
        for x, letter in enumerate(row):
            if letter == "r":
                image.putpixel((x + 4, y + 4), print_colour)
    save(f"sprites/chronicle/{name}", image)


wall()
shadow()
marks()
button("button", "#000000", "#efe0c0", "#c8ae84", "#6f5838", (156, 58, 32, 255))
button("button_highlighted", "#00073e", "#ffffff", "#e6d3ac", "#6f5838", (181, 66, 34, 255))
```

Run: `python3 tools/chronicle_art.py`
Expected: 17 drawings, `wall.png`, `shadow.png` with its `.mcmeta`, `chosen.png` and `new.png` in `textures/gui/chronicle`, and two buttons in `textures/gui/sprites/chronicle`. Running it again changes nothing.

- [x] **Step 4: See it pass**

Run: `./gradlew runGameTestServer`
Expected: `All 57 required tests passed`

- [x] **Step 5: Break it once**

| Change | Must fail |
|---|---|
| Rename `cord.png` to `rope.png` | `chronicle/everything_has_a_picture` |

- [x] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: paint the cave wall and its drawings"
```

## Task 8: The Chronicle

Tests in the game can't see the screen, so this part is checked with pictures.

**Files:**
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/client/ScenePlayer.java`, `tools/play.sh`
- Create: `tools/scenes/chronicle.txt`, `tools/scenes/discoveries.txt`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/client/Seen.java`, `ChronicleContent.java`, `ChronicleScreen.java`, `OpenChronicle.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/mixin/HudAccessor.java`
- Modify: `src/main/resources/evolutioncraft.mixins.json`, `src/main/resources/assets/evolutioncraft/lang/en_us.json`

- [x] **Step 1: Let scenes use keys, the mouse and other window sizes**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/client/ScenePlayer.java`:

```diff
@@ -1,4 +1,5 @@
 package io.github.chabelabela.evolutioncraft.test.client;
 
+import com.mojang.blaze3d.platform.InputConstants;
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
 import java.io.IOException;
@@ -13,4 +14,6 @@
 import net.minecraft.client.Screenshot;
 import net.minecraft.client.gui.screens.TitleScreen;
+import net.minecraft.client.input.KeyEvent;
+import net.minecraft.client.input.MouseButtonInfo;
 import net.minecraft.client.multiplayer.ClientLevel;
 import net.minecraft.client.tutorial.TutorialSteps;
@@ -26,4 +29,5 @@
 import net.neoforged.neoforge.client.event.ClientTickEvent;
 import net.neoforged.neoforge.client.event.RenderFrameEvent;
+import org.lwjgl.sdl.SDLKeyboard;
 
 /** Plays scenes in the real game and takes pictures of them. tools/play.sh starts it and explains the steps of a scene. */
@@ -149,4 +153,22 @@
                 pause = (int) (Float.parseFloat(words[2]) * 20);
             }
+            case "press" -> {
+                int scancode = InputConstants.getKey("key.keyboard." + words[1]).getValue();
+                var key = new KeyEvent(scancode, SDLKeyboard.SDL_GetKeyFromScancode(scancode, (short) 0, false), 0, false);
+                minecraft.keyboardHandler.keyPress(minecraft.getWindow().handle(), 1, key);
+                minecraft.keyboardHandler.keyPress(minecraft.getWindow().handle(), 0, key);
+            }
+            case "mouse" -> {
+                minecraft.mouseHandler.onMove(minecraft.getWindow().handle(), Double.parseDouble(words[1]), Double.parseDouble(words[2]), 0, 0);
+                pause = 2; // it has to arrive on the screen before a click
+            }
+            case "click" -> {
+                minecraft.mouseHandler.onButton(minecraft.getWindow().handle(), new MouseButtonInfo(1, 0), 1);
+                minecraft.mouseHandler.onButton(minecraft.getWindow().handle(), new MouseButtonInfo(1, 0), 0);
+            }
+            case "window" -> {
+                minecraft.getWindow().setWindowed(Integer.parseInt(words[1]), Integer.parseInt(words[2]));
+                pause = 10;
+            }
             case "shot" -> Screenshot.grab(minecraft.gameDirectory, words[1] + ".png", minecraft.gameRenderer.mainRenderTarget(), 1, message -> {
             });
```

`tools/play.sh`:

```diff
@@ -12,4 +12,8 @@
 #   hold attack 3      hold a key for 3 seconds: attack, use, forward, sneak, jump, inventory, ...
 #   hold use 0.1       one right-click. From 0.2 seconds on, Minecraft clicks again and again
+#   press j            press a key once: j, e, escape, tab, right, enter, ... This also works while a screen is open
+#   mouse 640 360      move the mouse to this point of the picture, while a screen is open
+#   click              click with the left mouse button there
+#   window 640 480     change the size of the window
 #   /time set noon     any command. If it changes something you want to see, put a wait after it
 #   shot name          save a picture as name.png
```

- [x] **Step 2: Write two scenes**

After `press j` there's always a `wait 1`. Opening a screen moves the mouse to the middle, and a click before that is lost.

`tools/scenes/chronicle.txt`:

```text
# The Chronicle on the first day, every kind of entry, and other window sizes
world 1 survival
wait 5
/gamerule send_command_feedback false
/time set noon
wait 1
shot chronicle-line
press j
wait 1
shot chronicle-first
press j
/evolutioncraft discover evolutioncraft:sharp_edge
wait 1
shot chronicle-discovered
/evolutioncraft tell
/evolutioncraft discover evolutioncraft:hand_axe
/evolutioncraft discover evolutioncraft:carried_fire
/evolutioncraft discover evolutioncraft:kindling
/evolutioncraft discover evolutioncraft:straight_stone
/evolutioncraft tell
/evolutioncraft think evolutioncraft:kindling 3
/evolutioncraft discover evolutioncraft:cord
/evolutioncraft discover evolutioncraft:hides
/evolutioncraft discover evolutioncraft:hard_water
wait 1
press j
wait 1
mouse 270 265
click
wait 1
shot chronicle-hint
mouse 540 125
click
mouse 663 265 # only points at it, and gives it a faint line
wait 1
shot chronicle-untold
click
wait 1
shot chronicle-untold-idea
mouse 376 285
click
wait 1
shot chronicle-thinking
press right
press right
wait 1
press enter
wait 1
shot chronicle-keyboard
window 640 480
wait 1
shot chronicle-smallest
window 854 480
wait 1
shot chronicle-default
```

`tools/scenes/discoveries.txt`:

```text
# Two discoveries that really happen, what's left after dying and after a break, and the button in the inventory
world 1 survival
wait 5
/gamerule send_command_feedback false
/gamerule immediate_respawn true
/time set noon
/evolutioncraft learn evolutioncraft:sharp_edge
/evolutioncraft learn evolutioncraft:carried_fire
/give @s cooked_beef
/effect give @s hunger 2 250
look 0 -40
wait 2
hold use 2 # eats
shot discoveries-meat
/evolutioncraft tell
/evolutioncraft learn evolutioncraft:others_like_us
/evolutioncraft learn evolutioncraft:kindling
/fill ~-2 ~-1 ~1 ~2 ~-1 ~3 grass_block
/fill ~-2 ~ ~1 ~2 ~2 ~3 air
/setblock ~ ~ ~2 evolutioncraft:red_ochre
look 0 37
wait 1
hold use 0.1 # picks it up
wait 1
shot discoveries-ochre
wait 3
shot discoveries-line
press j
wait 1
shot discoveries-before-dying
press escape
/clear @s
/kill @s # nobody has heard of the red earth
wait 3
press j
wait 1
shot discoveries-after-dying
press escape
press e
wait 1
shot discoveries-inventory
mouse 692 334 # the recipe book, which moves everything
click
wait 1
mouse 890 334
wait 1
shot discoveries-inventory-moved
click
wait 1
shot discoveries-from-inventory
press escape
wait 1
shot discoveries-back-in-inventory
press escape
/evolutioncraft learn everything
wait 1
leave
wait 1
open
wait 3
shot discoveries-no-line
press j
wait 1
shot discoveries-everything
```

- [x] **Step 3: Remember what the player has looked at**

`src/main/java/io/github/chabelabela/evolutioncraft/client/Seen.java`:

```java
package io.github.chabelabela.evolutioncraft.client;

import com.mojang.serialization.Codec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/** What the player has already looked at in the Chronicle of this world. Kept on their own computer, the server doesn't need it. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class Seen {
    private static final Codec<DiscoveryState> STATE = ExtraCodecs.legacyEnum(DiscoveryState::valueOf);
    private static final Codec<Map<ResourceKey<Discovery>, DiscoveryState>> STATES =
            Codec.unboundedMap(ResourceKey.codec(Discovery.REGISTRY), STATE).xmap(HashMap::new, states -> states);
    private static final AttachmentType<Map<ResourceKey<Discovery>, DiscoveryState>> TYPE =
            AttachmentType.<Map<ResourceKey<Discovery>, DiscoveryState>>builder(() -> new HashMap<>())
                    .serialize(STATES.fieldOf("states"))
                    .build();

    private Seen() {
    }

    @SubscribeEvent
    static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EvolutionCraft.id("seen"), () -> TYPE);
    }

    static boolean nothing() {
        return states().isEmpty();
    }

    static boolean isNew(ResourceKey<Discovery> discovery, DiscoveryState state) {
        return states().get(discovery) != state;
    }

    static void look(ResourceKey<Discovery> discovery, DiscoveryState state) {
        states().put(discovery, state);
    }

    private static Map<ResourceKey<Discovery>, DiscoveryState> states() {
        return Minecraft.getInstance().getConnection().getSessionData().getData(TYPE);
    }
}
```

- [x] **Step 4: Decide what the Chronicle says**

`src/main/java/io/github/chabelabela/evolutioncraft/client/ChronicleContent.java`:

```java
package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.knowledge.Kind;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.knowledge.PlayerKnowledge;
import io.github.chabelabela.evolutioncraft.knowledge.StillNeeded;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/** What the Chronicle tells a player right now. The entries are in the order of their places on the wall. */
record ChronicleContent(List<Entry> entries, StillNeeded stillNeeded) {
    static ChronicleContent of(Player player) {
        PlayerKnowledge<ResourceKey<Discovery>> knowledge = Knowledge.of(player);
        List<Entry> entries = player.registryAccess().lookupOrThrow(Discovery.REGISTRY).listElements()
                .map(discovery -> new Entry(discovery.key(), discovery.value(), knowledge.state(discovery.key()),
                        knowledge.tribe().ideas().getOrDefault(discovery.key(), 0)))
                .filter(entry -> entry.state != DiscoveryState.HIDDEN)
                .sorted(Comparator.comparingInt(entry -> entry.discovery.place()))
                .toList();
        return new ChronicleContent(entries, Knowledge.stillNeeded(player));
    }

    /** The line at the bottom: what the tribe still needs to end the age. */
    Component needed() {
        List<Component> parts = new ArrayList<>();
        if (this.stillNeeded.discoveries() > 0) {
            parts.add(count("discovery", "discoveries", this.stillNeeded.discoveries()));
        }
        if (this.stillNeeded.handsOnTheWall()) {
            parts.add(Discovery.text(Discovery.HANDS_ON_THE_WALL, "title"));
        }
        if (this.stillNeeded.members() > 0) {
            parts.add(count("member", "members", this.stillNeeded.members()));
        }
        if (this.stillNeeded.handPrint()) {
            parts.add(line("needed.hand_print"));
        }
        return parts.isEmpty() ? Component.empty() : line("needed", ComponentUtils.formatList(parts, Component.literal(", ")));
    }

    private static Component count(String one, String many, int number) {
        return line("needed." + (number == 1 ? one : many), number);
    }

    private static Component line(String name, Object... details) {
        return Component.translatable("screen.evolutioncraft.chronicle." + name, details);
    }

    /** A discovery as it looks to this player. */
    record Entry(ResourceKey<Discovery> key, Discovery discovery, DiscoveryState state, int thoughts) {
        /** Nothing for a hint, because the name comes with the discovery, and nothing for the first and the last page. */
        @Nullable Component title() {
            return this.state == DiscoveryState.HINTED || this.discovery.kind() == Kind.PAGE ? null : Discovery.text(this.key, "title");
        }

        List<Component> words() {
            List<Component> words = new ArrayList<>();
            switch (this.state) {
                case HIDDEN -> {
                }
                case HINTED -> words.add(Discovery.text(this.key, "hint"));
                case YOURS, TOLD -> {
                    if (this.discovery.kind() == Kind.IDEA) {
                        words.add(Discovery.text(this.key, "idea"));
                    }
                    words.add(line(this.state == DiscoveryState.YOURS ? "yours" : "told"));
                }
                case KNOWN -> words.add(Discovery.text(this.key, "page"));
            }
            return words;
        }

        /** What the narrator reads out. */
        Component spoken() {
            List<Component> all = this.words();
            if (this.title() != null) {
                all.addFirst(this.title());
            }
            return CommonComponents.joinForNarration(all.toArray(Component[]::new));
        }
    }
}
```

- [x] **Step 5: Paint the wall**

`src/main/java/io/github/chabelabela/evolutioncraft/client/ChronicleScreen.java`:

```java
package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.client.ChronicleContent.Entry;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/** A painted cave wall. On the left are the drawings, on the right the words for the chosen one, and at the bottom what's needed to end the age. */
final class ChronicleScreen extends Screen {
    private static final Identifier WALL = texture(EvolutionCraft.id("wall"));
    private static final Identifier SHADOW = texture(EvolutionCraft.id("shadow"));
    private static final Identifier CHOSEN = texture(EvolutionCraft.id("chosen"));
    private static final Identifier NEW = texture(EvolutionCraft.id("new"));
    private static final int DRAWING = 32;
    private static final int CHARCOAL = 0xFF2B1C16;
    private static final int FAINT_CHARCOAL = 0x502B1C16;
    private static final int RED = 0xFF8A2C14;

    /** Stays when the screen closes, so that it opens again in the same place. */
    private static @Nullable ResourceKey<Discovery> chosen;

    private ChronicleContent content;
    private int margin;
    private int wordsX;
    private int neededY;

    ChronicleScreen() {
        super(Component.translatable("screen.evolutioncraft.chronicle"));
        this.content = ChronicleContent.of(this.minecraft.player);
        // Something new comes first, then whatever was open the last time
        chosen = this.content.entries().stream()
                .filter(entry -> Seen.isNew(entry.key(), entry.state()))
                .findFirst().orElseGet(this::chosen).key();
    }

    private static Identifier texture(Identifier name) {
        return name.withPath(path -> "textures/gui/chronicle/" + path + ".png");
    }

    private Entry chosen() {
        return this.content.entries().stream()
                .filter(entry -> entry.key().equals(chosen))
                .findFirst().orElseGet(this.content.entries()::getFirst);
    }

    private static void choose(Entry entry) {
        chosen = entry.key();
        Seen.look(entry.key(), entry.state());
    }

    @Override
    protected void init() {
        this.margin = Math.max(12, this.width / 24);
        this.neededY = this.height - this.margin - this.font.lineHeight * this.font.split(this.content.needed(), this.width - 2 * this.margin).size();
        int wallWidth = (this.width - 3 * this.margin) * 3 / 5;
        this.wordsX = 2 * this.margin + wallWidth;

        float cellWidth = (float) wallWidth / Discovery.PLACES_IN_A_ROW;
        float cellHeight = (float) (this.neededY - 6 - this.margin) / Discovery.ROWS;
        // With some room around it, but so that every pixel of a drawing becomes a whole number of pixels on the screen.
        // It's never smaller than its own size, which just fits on a screen of 320 by 180.
        float pixel = 1F / this.minecraft.getWindow().getGuiScale();
        float scale = Math.max(1, (int) (0.9F * Math.min(cellWidth, cellHeight) / DRAWING / pixel) * pixel);
        float size = DRAWING * scale;
        for (Entry entry : this.content.entries()) {
            int place = entry.discovery().place();
            // Nobody paints a cave in straight rows
            double x = (place % Discovery.PLACES_IN_A_ROW + 0.5) * cellWidth + Math.sin(place * 2.4) * 0.4 * (cellWidth - size) - size / 2;
            double y = (place / Discovery.PLACES_IN_A_ROW + 0.5) * cellHeight + Math.cos(place * 3.7) * 0.4 * (cellHeight - size) - size / 2;
            this.addRenderableWidget(new Drawing(entry, this.margin + (int) x, this.margin + (int) y, scale));
        }
        choose(this.chosen());
    }

    /** With several players the game goes on meanwhile, and someone else in the tribe may tell something. */
    @Override
    public void tick() {
        ChronicleContent now = ChronicleContent.of(this.minecraft.player);
        if (!now.equals(this.content)) {
            this.content = now;
            this.rebuildWidgets();
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        graphics.blit(GuiPipeline.TEXTURED, WALL, 0, 0, 0, 0, this.width, this.height, 512, 512);
        graphics.blit(GuiPipeline.TEXTURED, SHADOW, 0, 0, 0, 0, this.width, this.height, 64, 64, 64, 64);
        this.minecraft.gui.hud.extractDeferredSubtitles();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        Entry entry = this.chosen();
        int wordsWidth = this.width - this.margin - this.wordsX;
        int y = this.margin + 8;
        if (entry.title() != null) {
            y = graphics.textWithWordWrap(this.font, entry.title(), this.wordsX, y, wordsWidth, RED, false) + 5;
        }
        for (Component words : entry.words()) {
            y = graphics.textWithWordWrap(this.font, words, this.wordsX, y, wordsWidth, CHARCOAL, false) + 8;
        }
        if (entry.state() == DiscoveryState.TOLD) { // a stroke for every thought, in groups of five
            for (int i = 0; i < entry.discovery().thoughts(); i++) {
                int x = this.wordsX + i * 8 + i / 5 * 6;
                graphics.fill(x, y, x + 3, y + 12, i < entry.thoughts() ? RED : FAINT_CHARCOAL);
            }
        }
        graphics.textWithWordWrap(this.font, this.content.needed(), this.margin, this.neededY, this.width - 2 * this.margin, CHARCOAL, false);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (OpenChronicle.KEY.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    /** Its picture shows the same drawing four times, side by side: as a smudge, half finished, finished, and with colour. */
    private static final class Drawing extends Button {
        private final Entry entry;
        private final float scale;

        private Drawing(Entry entry, int x, int y, float scale) {
            super(x, y, Math.round(DRAWING * scale), Math.round(DRAWING * scale), entry.spoken(), button -> choose(entry), DEFAULT_NARRATION);
            this.entry = entry;
            this.scale = scale;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics) {
            int stage = switch (this.entry.state()) {
                case HIDDEN, HINTED -> 0;
                case YOURS -> 1;
                case TOLD -> 2;
                case KNOWN -> 3;
            };
            graphics.pose().pushMatrix();
            graphics.pose().translate(this.getX(), this.getY());
            graphics.pose().scale(this.scale);
            graphics.blit(GuiPipeline.TEXTURED, texture(this.entry.key().identifier()), 0, 0, stage * DRAWING, 0, DRAWING, DRAWING, 4 * DRAWING, DRAWING);
            boolean isChosen = this.entry.key().equals(chosen);
            if (isChosen || this.isHighlighted()) {
                graphics.blit(GuiPipeline.TEXTURED, CHOSEN, 0, DRAWING, 0, 0, DRAWING, 6, DRAWING, 6, isChosen ? 0xFFFFFFFF : 0x70FFFFFF);
            }
            if (Seen.isNew(this.entry.key(), this.entry.state())) {
                graphics.blit(GuiPipeline.TEXTURED, NEW, DRAWING - 3, 0, 0, 0, 6, 6, 6, 6);
            }
            graphics.pose().popMatrix();
        }
    }
}
```

- [x] **Step 6: Open it**

Minecraft keeps to itself how long the line above the hotbar still stays. Without knowing that, "Press J …" would wipe away the name of a discovery, sometimes after a blink.

`src/main/java/io/github/chabelabela/evolutioncraft/mixin/HudAccessor.java`:

```java
package io.github.chabelabela.evolutioncraft.mixin;

import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** How many ticks the line above the hotbar still stays. */
@Mixin(Hud.class)
public interface HudAccessor {
    @Accessor("overlayMessageTime")
    int evolutioncraft$overlayMessageTime();
}
```

`src/main/resources/evolutioncraft.mixins.json`:

```diff
@@ -10,4 +10,5 @@
   ],
   "client": [
+    "HudAccessor",
     "MultiPlayerGameModeMixin",
     "TutorialStepsMixin"
```

`src/main/java/io/github/chabelabela/evolutioncraft/client/OpenChronicle.java`:

```java
package io.github.chabelabela.evolutioncraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.mixin.HudAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

/** The ways into the Chronicle: a key, a button in the inventory, and a line that names the key until the first time. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class OpenChronicle {
    private static final KeyMapping.Category KEYS = new KeyMapping.Category(EvolutionCraft.id("keys"));
    static final KeyMapping KEY = new KeyMapping("key.evolutioncraft.chronicle", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD, InputConstants.KEY_J, KEYS);
    private static final WidgetSprites BUTTON = new WidgetSprites(EvolutionCraft.id("chronicle/button"), EvolutionCraft.id("chronicle/button_highlighted"));

    private OpenChronicle() {
    }

    @SubscribeEvent
    static void registerKey(RegisterKeyMappingsEvent event) {
        event.registerCategory(KEYS);
        event.register(KEY);
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        while (KEY.consumeClick()) {
            minecraft.gui.setScreen(new ChronicleScreen());
        }
        // A line begins to fade in its last 20 ticks. Writing ours only then keeps it steady, and gives every other line two seconds
        if (minecraft.gui.screen() == null && ((HudAccessor) minecraft.gui.hud).evolutioncraft$overlayMessageTime() <= 20 && Seen.nothing()) {
            minecraft.gui.hud.setOverlayMessage(Component.translatable("message.evolutioncraft.open_chronicle", KEY.getTranslatedKeyMessage()), false);
        }
    }

    @SubscribeEvent
    static void addButton(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof InventoryScreen inventory) {
            Component name = Component.translatable("screen.evolutioncraft.chronicle");
            var button = new ImageButton(0, inventory.height / 2 - 22, 20, 18, BUTTON,
                    pressed -> Minecraft.getInstance().gui.pushScreenLayer(new ChronicleScreen()), name) {
                @Override
                public int getX() { // next to the recipe book's button, which moves when the book opens
                    return inventory.getLeftPos() + 126;
                }
            };
            button.setTooltip(Tooltip.create(name));
            event.addListener(button);
        }
    }
}
```

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -21,4 +21,6 @@
   "commands.evolutioncraft.think": "The tribe of %s thought about %s. Thoughts so far: %s",
   "commands.evolutioncraft.think.not_told": "The tribe of %s can't think about %s. It hasn't heard the idea, or knows it already",
+  "key.category.evolutioncraft.keys": "Evolution Craft",
+  "key.evolutioncraft.chronicle": "Open the Chronicle",
   "knowledge.evolutioncraft.awake.title": "Awake",
   "knowledge.evolutioncraft.awake.page": "I am awake. It is cold. There is no one.",
@@ -73,4 +75,14 @@
   "knowledge.evolutioncraft.not_the_first.page": "We thought that we were the first.",
   "message.evolutioncraft.discovered": "%s: new in your Chronicle (%s)",
-  "message.evolutioncraft.other_world": "This world wasn't made for Evolution Craft. Please open it without the mod."
+  "message.evolutioncraft.open_chronicle": "Press %s to open your Chronicle",
+  "message.evolutioncraft.other_world": "This world wasn't made for Evolution Craft. Please open it without the mod.",
+  "screen.evolutioncraft.chronicle": "Chronicle",
+  "screen.evolutioncraft.chronicle.needed": "Still needed to end this age: %s",
+  "screen.evolutioncraft.chronicle.needed.discoveries": "%s more discoveries",
+  "screen.evolutioncraft.chronicle.needed.discovery": "1 more discovery",
+  "screen.evolutioncraft.chronicle.needed.hand_print": "a hand print near home",
+  "screen.evolutioncraft.chronicle.needed.member": "1 more member",
+  "screen.evolutioncraft.chronicle.needed.members": "%s more members",
+  "screen.evolutioncraft.chronicle.told": "We think about it in the evening, at the fire.",
+  "screen.evolutioncraft.chronicle.yours": "Only I know this. If I die, it is gone. I will tell it at the fire."
 }
```

- [x] **Step 7: See that everything still works**

Run: `./gradlew build runGameTestServer`
Expected: `BUILD SUCCESSFUL` and `All 57 required tests passed`

- [x] **Step 8: Play both scenes**

Run: `tools/play.sh tools/scenes/chronicle.txt`, then the same with `tools/scenes/discoveries.txt`
Expected: 10 and 11 pictures in `build/scene/screenshots`

- [x] **Step 9: Look at every picture**

| Picture | Must show |
|---|---|
| `chronicle-line` | "Press J to open your Chronicle" above the hotbar |
| `chronicle-first` | The first page in words, one smudge with a red dot, and at the bottom everything that's needed to end the age |
| `chronicle-discovered` | "Sharp Edge: new in your Chronicle (J)" |
| `chronicle-hint` | A smudge is chosen, with its hint and without a title |
| `chronicle-untold` | Cord is chosen, with "Only I know this". Hides has a faint line, because the mouse points at it |
| `chronicle-untold-idea` | Hides, with its idea and "Only I know this" |
| `chronicle-thinking` | Kindling, with its idea and four strokes, three of them red |
| `chronicle-keyboard` | Hides, chosen with the arrow keys and Enter |
| `chronicle-smallest`, `chronicle-default` | The same in the smallest window and in the one the game starts with. Nothing overlaps |
| `discoveries-meat` | "Cooked Meat: new in your Chronicle (J)" right after eating |
| `discoveries-ochre` | "Hands on the Wall: new in your Chronicle (J)" right after picking up the ochre |
| `discoveries-line` | "Press J to open your Chronicle" is back, because nobody has opened it yet |
| `discoveries-before-dying`, `discoveries-after-dying` | A half-finished hand, and then only a smudge in its place. Everything that was told is still there |
| `discoveries-inventory`, `discoveries-inventory-moved` | A button with a red hand next to the recipe book. It moves along when the book opens |
| `discoveries-from-inventory`, `discoveries-back-in-inventory` | The button opens the Chronicle, and Escape leads back to the inventory |
| `discoveries-no-line` | Nothing above the hotbar after coming back to this world |
| `discoveries-everything` | All 17 drawings, finished and in colour |

Then check the log: `grep -iE "error\]|missing (model|texture)|evolutioncraft.*(not found|failed)" build/scene/game.log` should only find two lines, about Vulkan and about sound. Those are normal on a machine without a graphics card and speakers.

- [x] **Step 10: Commit**

```bash
git add -A && git commit -m "feat: open the Chronicle"
```

## Task 9: Leave it ready for the next session

**Files:**
- Modify: `README.md`, `docs/STATUS.md`, `docs/DEV_NOTES.md`, `docs/GAME_DESIGN.md`, `docs/superpowers/specs/2026-12-25-stone-age-design.md`

- [x] **Step 1: README**

There's something to try now: say what works, and how to try it with the commands.

- [x] **Step 2: Developer notes**

Correct what turned out wrong, and add what this step found out:

- `AdvancementEarnEvent` never comes for hidden advancements. `AdvancementProgressEvent` does.
- How to add a discovery: data file, words, drawing, and a hidden advancement or a call of `Knowledge.discover`. `ChronicleTest` finds whatever is missing.
- How a tribe keeps the data of other parts, and how to save something on the player's own computer (`getSessionData`).
- Plain tests: JUnit without the game, `./gradlew test`.
- In tests in the game: `Players.join`, running commands with a callback, saving and loading again, and that private methods aren't tests.
- `-Ptests=` only understands `*` and `?`.
- Screens: which methods to override, `pushScreenLayer`, sizes from 320 by 180 up, buttons that draw themselves.
- A record that holds a lambda is never equal to another one.
- The new steps for scenes, and the `wait 1` after `press`.

- [x] **Step 3: Game design and spec**

What this plan decided because the spec leaves it open goes into the table of decisions as "Default". The number of drawings in section 14 of the spec becomes 17.

- [x] **Step 4: Status**

Step 2 is done, next is the plan for step 3 (stone, cord and wood). Point the owner to the new rows in the table of decisions, and ask whether a discovery should make a sound.

- [x] **Step 5: Run everything once more, commit and push**

```bash
./gradlew build runGameTestServer
git add -A && git commit -m "docs: record that build step 2 is done"
git push -u origin HEAD
```

Expected: `BUILD SUCCESSFUL`, `All 57 required tests passed`, and a green run on GitHub.
