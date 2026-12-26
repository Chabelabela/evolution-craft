# Step 3: Stone, Cord and Wood Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A player can strike a flint into tools, twist grass into cord, make the first things in their hands and fell trees, and so make the first four discoveries without any command.

**Architecture:** What a strike breaks off a stone is plain Java and tested without the game. A flint on the ground is a block that keeps its cells. The shapes it can get are data files, and so are the recipes and which discovery opens them. How often a tribe has made a shape is kept on the tribe, the same way as what it knows. The server decides everything, and the player's own computer only works out what's about to break off, so it can light it up.

**Tech Stack:** As in step 2 (Minecraft 26.4.1, NeoForge 26.4.1.5-beta, Java 25, JUnit 6.1.3, Python 3 with Pillow). Nothing new.

**Spec:** `docs/superpowers/specs/2026-12-25-stone-age-design.md`, section 3 and step 3 of section 17. From section 2, the discoveries Sharp Edge, Hand Axe, Cord and Bound Stone, and the last sentence about tooltips and the short line. From sections 14 and 16, only what's about shapes, strikes, recipes and felling.

---

## Before you start

- All code here ran in a throwaway copy first, one task after the other, so copy it exactly. If something doesn't fit, look the name up in the game's source (`docs/DEV_NOTES.md` says where it is), not in a guide.
- Run everything from the root of the repository. `java` should be 21 (for Gradle), and Java 25 has to be installed (for the game).
- `./gradlew test` runs the plain tests in a few seconds. `./gradlew runGameTestServer` runs the tests inside the game in about 30 seconds, and with `-Ptests='evolutioncraft:flint_core/*'` only one class, here `FlintCoreTest`.
- Where a step says how many tests pass in the game, one of them is Minecraft's own `minecraft:always_pass`.
- A test that only failed to compile hasn't proved anything yet. That's why most tasks have a table "Break it once": change that one thing, see the named test fail, and change it back.
- Blocks marked `diff` show a change to a file that exists already. All others are complete files.
- `tools/art.py` makes all pictures, models and blockstates. It grows in Tasks 2, 4 and 6. Running it again changes nothing that was there before.

## How this plan reads the spec

| The spec says | Built as |
|---|---|
| Sneak and right-click the ground with a flint to put it down | A block of its own, `flint_core`. It needs a whole block below it. Whoever breaks it before striking it gets the flint back |
| Right-click an edge cell with a loose stone | The strike comes from the open side that's nearest to where you point. In the middle of the stone it only makes a sound. The loose stone isn't used up |
| The cells you're about to remove light up first | On your own screen, as long as you hold a loose stone |
| When at most 2 cells too many are left around a shape | Around any shape, turned in any of the four directions. That's the moment that counts as making it: the discovery happens and the tribe's number goes up, once per stone |
| You can pick up the finished tool with an empty hand | Breaking the stone gives the tool too |
| The stone shatters into 2 flakes | A stone that has been struck but isn't a tool gives the same when somebody breaks it |
| Every flint also gives a flake on the first strike and on every third one after it | Strikes 1, 4, 7 and so on |
| Shows its outline and switches between the shapes that still fit | The outline points away from the player if the stone still allows that. After the last shape comes no outline |
| The first time, you work from the drawing in the Chronicle | The 8 by 8 cells are drawn next to the words of Hand Axe, Bound Stone and Hides |
| Once a tribe has finished a shape three times by hand, its players can hold the strike button for 2 seconds to finish it | With the outline of that shape on the stone. It then counts like any other |
| Toolmakers can make it too | The number is there for them. The people themselves come in step 6 |
| "Needs" in the table of recipes | The three ideas lock their recipes until the tribe has thought them through. The grid stays empty. Everything else can be made without knowing it, because making it is how the discovery happens |
| Wears | The tool stays in the grid with one use less |
| Breaking a trunk with a hand axe brings down every connected log above it, up to 128 | Logs of the same kind, also slanting ones, and 128 besides the one that was cut |
| Flint spear, 80 uses, damage 6, jabs and charges like vanilla spears | Minecraft's own spear with those two numbers. The others are those of its stone spear |
| Which button does what is said plainly in the item tooltips, and in a short line on the screen the first time it matters | Tooltips for flint, loose stone, flint flake, hand axe and both spears. Six lines: put the flint down, strike it, pick up the tool, show the outline, hold to finish, cut the grass |

The spec leaves these open. They're decided here, and Task 10 puts them where the owner sees them:

- An outline can be switched off again. While it shows a shape that the tribe has mastered, strikes that would spoil this shape do nothing.
- The recipe book shows what your discoveries open, and nothing else. It never pops up with a new recipe, because that comes with a sound.
- Only real trees fall: there have to be leaves on them that nobody put there. A house made of logs stays up. The whole tree falls even if the axe breaks on the way, and everything it drops lands at its foot.
- The hand axe cuts one log as fast as Minecraft's wooden axe.
- How often you can hit with each tool: 2 times per second with the flake and the scraper, 1.2 times with the hand axe.
- Ferns and dry grass give fibre too, not only green grass.
- A basket keeps nothing inside when it's broken, what's in it falls out. Baskets and thatch burn.

**Not in this step:** fire pit, fire drill and telling at the fire (step 4), everything made of hides (steps 4 and 5), toolmakers and thinking in the evening (step 6). Until then `/evolutioncraft tell`, `think` and `learn` help out.

## Files

Java packages start with `io.github.chabelabela.evolutioncraft`, in `src/main/java` for the mod, `src/test/java` for the plain tests and `src/gametest/java` for the tests in the game.

| File | Does |
|---|---|
| `crafting/Cells`, `Strike` | Which cells a stone has, and which ones a strike breaks off, in plain Java |
| `crafting/KnappingShape` | A shape that a stone can get, read from a data file |
| `crafting/Outline` | A shape on a stone, turned in one of four directions, and what a stone can still become |
| `crafting/FlintCore`, `FlintCoreBlock` | The flint on the ground |
| `crafting/PutDownFlint`, `LooseStoneItem` | How it gets there, and striking it |
| `crafting/ShapesMade` | How often each tribe has made a shape |
| `crafting/StoneTool`, `FlintFlakeItem`, `HandAxeItem` | Wearing in the grid, cutting grass, felling trees |
| `crafting/Basket`, `BasketBlock` | The basket |
| `crafting/Recipes` | What a player can make, and what the recipe book shows |
| `crafting/CraftingContent` | Everything this package registers |
| `knowledge/KnowledgeChangedEvent` | Tells other parts that a player knows something else now |
| `mixin/CraftingMenuMixin`, `InventoryMixin` | Keep the grid empty for unknown things, and let the recipe book use worn tools |
| `client/FlintCoreRenderer` | Draws the flint on the ground |
| `client/HowTo`, `ShortLine` | Which button does what, in tooltips and above the hotbar |
| `src/main/resources/data/evolutioncraft/evolutioncraft/knapping_shape/` | The three shapes |
| `src/main/resources/data/evolutioncraft/recipe/` | The nine recipes |
| `src/main/resources/data/evolutioncraft/loot_modifiers/`, `loot_table/` | Fibre from grass, and what blocks drop |
| `src/test/java/…/crafting/` | Plain tests of strikes and shapes |
| `test/ToolsTest`, `FlintCoreTest`, `BasketAndThatchTest`, `MadeInTheHandsTest`, `FellingTest` | Tests in the game |
| `tools/scenes/first-hour.txt`, `flint.txt`, `mastering.txt`, `stone-tools.txt`, `felling.txt` | Scenes to look at |

---

## Task 1: The rules of a strike

**Files:**
- Create: `src/test/java/io/github/chabelabela/evolutioncraft/crafting/ShapingStoneTest.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/Cells.java`, `Strike.java`

- [x] **Step 1: Write the tests**

`src/test/java/io/github/chabelabela/evolutioncraft/crafting/ShapingStoneTest.java`:

```java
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
```

- [x] **Step 2: See them fail**

Run: `./gradlew test`
Expected: `BUILD FAILED`, with `error: cannot find symbol` for `Cells` and `Strike`

- [x] **Step 3: Write the rules**

The 64 cells fit into one `long`, so a stone is small to save and to send, and comparing two is quick.

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/Cells.java`:

```java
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
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/Strike.java`:

```java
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
```

- [x] **Step 4: See them pass**

Run: `./gradlew test && grep -ho 'tests="[0-9]*"' build/test-results/test/*.xml`
Expected: `BUILD SUCCESSFUL`, then 7, 11, 2 and 6 tests

- [x] **Step 5: Break it once**

| Change | Must fail |
|---|---|
| In `Cells.turn`, `bit(SIZE - 1 - y, x)` to `bit(y, SIZE - 1 - x)` | `turningGoesClockwise` |
| In `Cells.hitBy`, `inwards < strike.depth()` to `inwards < 2` | `aLightStrikeIsOnlyOneDeep` |
| In `Strike.at`, take away `&& fromSide <= distance` | `theNearestOpenSideIsHit` |
| In `Strike.at`, take away `!stone.has(cellX - strike.dx, cellY - strike.dy) &&` | `theMiddleAndTheGroundCannotBeHit` |

- [x] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: add the rules for striking a stone"
```

## Task 2: The stone tools

They come before the shaping, so that a finished shape has something to become.

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/ToolsTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`, `KnowledgeTest.java`, `LyingBlockTest.java`, `GameTests.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/CraftingContent.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/world/WorldContent.java`, `EvolutionCraft.java`
- Create: `src/main/resources/data/evolutioncraft/tags/item/repairs_flint_tools.json`, `src/main/resources/data/minecraft/tags/item/spears.json`
- Modify: `src/main/resources/assets/evolutioncraft/lang/en_us.json`, `tools/art.py`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/ToolsTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

final class ToolsTest {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    static void usesAndDamageAreThoseOfTheSpec(GameTestHelper helper) {
        assertTool(helper, CraftingContent.FLINT_FLAKE, 20, 2);
        assertTool(helper, CraftingContent.HAND_AXE, 60, 4);
        assertTool(helper, CraftingContent.SCRAPER, 30, 1);
        assertTool(helper, CraftingContent.FLINT_SPEAR, 80, 6);
        helper.succeed();
    }

    private static void assertTool(GameTestHelper helper, DeferredItem<Item> tool, int uses, double damage) {
        ItemStack stack = tool.toStack();
        helper.assertValueEqual(stack.getMaxDamage(), uses, "uses of " + tool.getId());
        helper.assertValueEqual(stack.getAttributeModifiers().compute(Attributes.ATTACK_DAMAGE, 1, EquipmentSlot.MAINHAND), damage, "damage of " + tool.getId());
    }

    static void hittingAnAnimalWearsThem(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        for (DeferredItem<Item> tool : List.of(CraftingContent.FLINT_FLAKE, CraftingContent.HAND_AXE, CraftingContent.SCRAPER)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, tool.toStack());
            player.attack(helper.spawn(EntityTypes.COW, POS));
            helper.assertValueEqual(player.getMainHandItem().getDamageValue(), 1, "uses lost by " + tool.getId());
        }
        Players.leaveAndSucceed(helper, player);
    }
}
```

The world of the tests is a creative one, and in creative mode nothing wears. So from now on the players in tests play in survival mode, like real ones:

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`:

```diff
@@ -14,4 +14,5 @@
 import net.minecraft.server.level.ServerPlayer;
 import net.minecraft.server.network.CommonListenerCookie;
+import net.minecraft.world.level.GameType;
 
 /** Players who came into the world like real ones, only that nobody sits behind them. */
@@ -28,4 +29,5 @@
         new EmbeddedChannel(connection);
         helper.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
+        player.setGameMode(GameType.SURVIVAL); // the world of the tests is a creative one
         return player;
     }
```

The loose stone moves from `world` to `crafting`, because only `crafting` can say what it does to a flint. It keeps its id, so nothing changes in worlds that exist already.

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/KnowledgeTest.java`:

```diff
@@ -10,4 +10,5 @@
 
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
+import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
 import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
 import io.github.chabelabela.evolutioncraft.knowledge.StillNeeded;
@@ -121,5 +122,5 @@
         ServerPlayer player = Players.join(helper);
         Players.learn(player, "others_like_us", "kindling");
-        pickUp(player, WorldContent.LOOSE_STONE_ITEM.get());
+        pickUp(player, CraftingContent.LOOSE_STONE.get());
         assertState(helper, player, "hands_on_the_wall", HINTED);
         pickUp(player, WorldContent.RED_OCHRE_ITEM.get());
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/LyingBlockTest.java`:

```diff
@@ -1,4 +1,5 @@
 package io.github.chabelabela.evolutioncraft.test;
 
+import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
 import io.github.chabelabela.evolutioncraft.world.LyingBlock;
 import io.github.chabelabela.evolutioncraft.world.WorldContent;
@@ -20,5 +21,5 @@
     private static final BlockPos POS = GROUND.above();
     private static final Map<Supplier<LyingBlock>, Supplier<Item>> ITEMS = Map.of(
-            WorldContent.LOOSE_STONE, WorldContent.LOOSE_STONE_ITEM,
+            WorldContent.LOOSE_STONE, CraftingContent.LOOSE_STONE,
             WorldContent.LOOSE_FLINT, () -> Items.FLINT,
             WorldContent.FALLEN_BRANCH, () -> Items.STICK,
@@ -49,5 +50,5 @@
         helper.useBlock(POS, player);
         helper.assertBlockPresent(Blocks.AIR, POS); // the same click mustn't put down the dirt in the player's hand
-        helper.succeedWhen(() -> helper.assertItemEntityPresent(WorldContent.LOOSE_STONE_ITEM.get(), POS, 3));
+        helper.succeedWhen(() -> helper.assertItemEntityPresent(CraftingContent.LOOSE_STONE.get(), POS, 3));
     }
 
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -44,4 +44,5 @@
             RemovedFromLandTest.class,
             StartingLandTest.class,
+            ToolsTest.class,
             TribesTest.class,
             WorldOriginTest.class);
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:tools/*'`
Expected: `BUILD FAILED`, with `error: cannot find symbol` for `CraftingContent`

- [x] **Step 3: Register the tools**

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/CraftingContent.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Weapon;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Everything the crafting part registers. */
public final class CraftingContent {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);

    private static final ToolMaterial FLINT = new ToolMaterial(BlockTags.INCORRECT_FOR_STONE_TOOL, 80, 1, 5, 5,
            TagKey.create(Registries.ITEM, EvolutionCraft.id("repairs_flint_tools")));

    // Shaping stone
    public static final DeferredItem<Item> LOOSE_STONE = ITEMS.registerSimpleItem("loose_stone");

    // Tools
    public static final DeferredItem<Item> FLINT_FLAKE = ITEMS.registerSimpleItem("flint_flake", () -> tool(20, 2, 2));
    public static final DeferredItem<Item> HAND_AXE = ITEMS.registerSimpleItem("hand_axe", () -> tool(60, 4, 1.2));
    public static final DeferredItem<Item> SCRAPER = ITEMS.registerSimpleItem("scraper", () -> tool(30, 1, 2));
    public static final DeferredItem<Item> SPEAR_POINT = ITEMS.registerSimpleItem("spear_point");
    // The numbers for jabbing and charging are those of Minecraft's stone spear
    public static final DeferredItem<Item> FLINT_SPEAR = ITEMS.registerSimpleItem("flint_spear",
            () -> new Item.Properties().spear(FLINT, 0.75F, 0.82F, 0.7F, 4.5F, 13, 9, 5.1F, 13.75F, 4.6F));

    private CraftingContent() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }

    private static Item.Properties tool(int uses, double damage, double attacksPerSecond) {
        // An empty hand does 1 damage, 4 times per second. The rest is what the tool adds
        var moreDamage = new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage - 1, AttributeModifier.Operation.ADD_VALUE);
        var moreSpeed = new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attacksPerSecond - 4, AttributeModifier.Operation.ADD_VALUE);
        return new Item.Properties().durability(uses)
                .component(DataComponents.WEAPON, new Weapon(1))
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE, moreDamage, EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED, moreSpeed, EquipmentSlotGroup.MAINHAND)
                        .build());
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/world/WorldContent.java`:

```diff
@@ -27,6 +27,5 @@
     private static final DeferredRegister<MapCodec<? extends Feature>> FEATURE_TYPES = DeferredRegister.create(Registries.FEATURE_TYPE, EvolutionCraft.ID);
 
-    // Not block items: later, right-clicking with them does other things than putting them back down
-    public static final DeferredItem<Item> LOOSE_STONE_ITEM = ITEMS.registerSimpleItem("loose_stone");
+    // Not a block item: later, right-clicking with it does other things than putting it back down
     public static final DeferredItem<Item> RED_OCHRE_ITEM = ITEMS.registerSimpleItem("red_ochre");
 
```

`src/main/java/io/github/chabelabela/evolutioncraft/EvolutionCraft.java`:

```diff
@@ -1,4 +1,5 @@
 package io.github.chabelabela.evolutioncraft;
 
+import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
 import io.github.chabelabela.evolutioncraft.knowledge.KnowledgeContent;
 import io.github.chabelabela.evolutioncraft.world.WorldContent;
@@ -25,4 +26,5 @@
         WorldContent.register(modBus);
         KnowledgeContent.register(modBus);
+        CraftingContent.register(modBus);
         TABS.register(modBus);
     }
@@ -36,5 +38,5 @@
         return CreativeModeTab.builder()
                 .title(Component.translatable("itemGroup.evolutioncraft"))
-                .icon(WorldContent.LOOSE_STONE_ITEM::toStack)
+                .icon(CraftingContent.HAND_AXE::toStack)
                 .displayItems((parameters, output) -> BuiltInRegistries.ITEM.stream()
                         .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(ID))
```

A spear's material has to name what repairs it, and the tag has to exist. Nothing repairs stone tools, so it's empty:

`src/main/resources/data/evolutioncraft/tags/item/repairs_flint_tools.json`:

```json
{
  "values": []
}
```

`src/main/resources/data/minecraft/tags/item/spears.json`:

```json
{
  "values": ["evolutioncraft:flint_spear"]
}
```

- [x] **Step 4: Names and pictures**

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -6,6 +6,11 @@
   "block.evolutioncraft.loose_stone": "Loose Stone",
   "block.evolutioncraft.red_ochre": "Red Ochre",
+  "item.evolutioncraft.flint_flake": "Flint Flake",
+  "item.evolutioncraft.flint_spear": "Flint Spear",
+  "item.evolutioncraft.hand_axe": "Hand Axe",
   "item.evolutioncraft.loose_stone": "Loose Stone",
   "item.evolutioncraft.red_ochre": "Red Ochre",
+  "item.evolutioncraft.scraper": "Scraper",
+  "item.evolutioncraft.spear_point": "Spear Point",
   "commands.evolutioncraft.discover": "%s discovered %s",
   "commands.evolutioncraft.discover.hidden": "%s can't discover %s yet. Something it needs is missing",
```

A spear has two pictures, a small one for the inventory and a bigger one for the hand, as Minecraft's own spears do.

`tools/art.py`:

```diff
@@ -18,4 +18,7 @@
 SOOT = ["#151515", "#1f1e1e", "#2b2723", "#33302c", "#422e1f"]
 
+# The letters in the drawings of stone tools, from the outline to the light on the sharp edge
+KNAPPED = {"o": "#0e0e0e", "d": "#222020", "m": "#2e2d2d", "n": "#3d3c3c", "l": "#565656", "h": "#7f7f7f", "w": "#b4b4b4"}
+
 
 # Textures
@@ -40,16 +43,43 @@
 
 
-def drawing(name, colours, rows):
-    """An item: one letter per pixel, and a dot for nothing."""
-    image = Image.new("RGBA", (16, 16))
-    for y, row in enumerate(rows.split()):
+def picture(colours, rows):
+    """One letter per pixel, and a dot for nothing."""
+    rows = rows.split()
+    image = Image.new("RGBA", (len(rows[0]), len(rows)))
+    for y, row in enumerate(rows):
         for x, letter in enumerate(row):
             if letter != ".":
                 image.putpixel((x, y), rgba(colours[letter]))
-    save_texture(f"item/{name}", image)
+    return image
+
+
+def drawing(name, colours, rows):
+    """An item with a drawn picture."""
+    save_texture(f"item/{name}", picture(colours, rows))
     save_json(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": f"evolutioncraft:item/{name}"}})
     save_json(f"items/{name}", {"model": {"type": "minecraft:model", "model": f"evolutioncraft:item/{name}"}})
 
 
+def spear(name, colours, rows, wood):
+    """A spear, from a drawing of its head that points to the upper right. In the hand it has a longer shaft, like Minecraft's spears."""
+    head = picture(colours, rows)
+    for size, texture in ((16, name), (32, f"{name}_in_hand")):
+        image = Image.new("RGBA", (size, size))
+        for x in range(size - 7):
+            y = size - 1 - x
+            image.putpixel((x, y), rgba(wood[2 + (x * 7 % 5 == 0)]))
+            image.putpixel((x + 1, y), rgba(wood[0]))
+            if x > 0:
+                image.putpixel((x - 1, y), rgba(wood[1]))
+        image.alpha_composite(head, (size - head.width, 0))
+        save_texture(f"item/{texture}", image if size == 16 else image.transpose(Image.Transpose.FLIP_LEFT_RIGHT))
+        parent = "minecraft:item/generated" if size == 16 else "minecraft:item/spear_in_hand"
+        save_json(f"models/item/{texture}", {"parent": parent, "textures": {"layer0": f"evolutioncraft:item/{texture}"}})
+    flat = {"model": {"type": "minecraft:model", "model": f"evolutioncraft:item/{name}"}, "when": ["gui", "ground", "fixed", "on_shelf"]}
+    in_hand = {"type": "minecraft:model", "model": f"evolutioncraft:item/{name}_in_hand"}
+    model = {"type": "minecraft:select", "property": "minecraft:display_context", "cases": [flat], "fallback": in_hand}
+    save_json(f"items/{name}", {"model": model, "swap_animation_scale": 1.95})
+
+
 # Models
 
@@ -172,2 +202,86 @@
 ................
 """)
+
+CORD = {"o": "#3d3118", "d": "#6b5728", "m": "#8f783a", "l": "#b39a55", "h": "#cdb878"}
+drawing("flint_flake", KNAPPED, """
+................
+................
+..........oo....
+........oohwo...
+.......olnhwo...
+......olmnlho...
+.....olnmmlwo...
+.....onmdnhwo...
+....olmdmnlo....
+....onmdmlwo....
+....omdmnho.....
+.....odmlwo.....
+.....oodho......
+.......oo.......
+................
+................
+""")
+drawing("hand_axe", KNAPPED, """
+................
+............ooo.
+..........oolwo.
+........oolnhwo.
+......oolnmlhmo.
+....oolnnmlnmo..
+...ollnmmllnmo..
+..ollnmmnlnmdo..
+.olhnmmnlnmmo...
+.ollnmnlnmmdo...
+.olnnnlmnmddo...
+.olnnlmmmddo....
+.onnlnmmddoo....
+..onnmmddo......
+...oddddo.......
+....oooo........
+""")
+drawing("scraper", KNAPPED, """
+................
+................
+................
+....oooooooo....
+...onmmdmmmmo...
+..olnmmmdmmndo..
+.olnmmdmmnmmndo.
+.olnmmmmnmmmmdo.
+.ollnmdmmmmnmmo.
+.ohlnnmmmdnmnlo.
+..ohllnmmnnllo..
+..owhhllnllhho..
+...owwhhhhhwo...
+....oowwwwoo....
+......oooo......
+................
+""")
+drawing("spear_point", KNAPPED, """
+................
+.............oo.
+...........oowo.
+.........oolhwo.
+........olnlho..
+.......olnlhmo..
+......olnmlho...
+.....olnmlhmo...
+.....onnmlmo....
+....olnmlndo....
+....onnmndo.....
+...olnmmdo......
+...onmmoo.......
+..olmdo.........
+..oddo..........
+..ooo...........
+""")
+spear("flint_spear", KNAPPED | {"c": CORD["m"], "k": CORD["h"], "b": CORD["o"]}, """
+......oo
+....oohw
+...olnho
+..olnlwo
+..onmho.
+.bkmlo..
+bckcoo..
+.cbk....
+""", wood=["#281e0b", "#493615", "#755821", "#896727"])
```

Run: `python3 tools/art.py`
Expected: pictures and models of `flint_flake`, `hand_axe`, `scraper`, `spear_point` and `flint_spear`

- [x] **Step 5: See them pass**

Run: `./gradlew runGameTestServer`
Expected: `All 59 required tests passed`

- [x] **Step 6: Break it once**

| Change in `CraftingContent` | Must fail |
|---|---|
| In `tool`, `damage - 1` to `damage` | `tools/uses_and_damage_are_those_of_the_spec` |
| In `FLINT`, 80 to 60 | `tools/uses_and_damage_are_those_of_the_spec` |
| In `tool`, take away the line with `Weapon` | `tools/hitting_an_animal_wears_them` |

- [x] **Step 7: Commit**

```bash
git add -A && git commit -m "feat: add the stone tools"
```

## Task 3: What a stone can become

**Files:**
- Create: `src/test/java/io/github/chabelabela/evolutioncraft/crafting/ShapesTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/ChronicleTest.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/KnappingShape.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/CraftingContent.java`
- Create: `hand_axe.json`, `scraper.json` and `spear_point.json` in `src/main/resources/data/evolutioncraft/evolutioncraft/knapping_shape/`

- [x] **Step 1: Write the tests**

The first one tries every possible strike and counts the fewest that finish each shape. It also helps later ages: whoever adds a shape that takes more than 8 strikes gets told.

`src/test/java/io/github/chabelabela/evolutioncraft/crafting/ShapesTest.java`:

```java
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
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/ChronicleTest.java`:

```diff
@@ -4,4 +4,5 @@
 
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
+import io.github.chabelabela.evolutioncraft.crafting.KnappingShape;
 import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
 import io.github.chabelabela.evolutioncraft.knowledge.Kind;
@@ -9,4 +10,5 @@
 import java.util.ArrayList;
 import java.util.List;
+import java.util.stream.Stream;
 import net.minecraft.core.Registry;
 import net.minecraft.gametest.framework.GameTestHelper;
@@ -76,4 +78,13 @@
     }
 
+    static void everyShapeOfStoneBelongsToADiscovery(GameTestHelper helper) {
+        List<Identifier> wrong = helper.getLevel().registryAccess().lookupOrThrow(KnappingShape.REGISTRY).stream()
+                .flatMap(shape -> Stream.concat(Stream.of(shape.drawnAt()), shape.discovery().stream()))
+                .filter(discovery -> !all(helper).containsKey(discovery))
+                .map(ResourceKey::identifier).toList();
+        helper.assertValueEqual(wrong, List.of(), "discoveries that a shape names but that don't exist");
+        helper.succeed();
+    }
+
     static void theStoneAgeHasTwelveDiscoveriesAndThreeFinds(GameTestHelper helper) {
         List<Kind> kinds = all(helper).stream().map(Discovery::kind).toList();
```

- [x] **Step 2: See them fail**

Run: `./gradlew test`
Expected: `BUILD FAILED`, with `error: cannot find symbol` for `KnappingShape`

- [x] **Step 3: Say what a shape is**

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/KnappingShape.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

/**
 * Something that a stone can be shaped into: a file in data/evolutioncraft/evolutioncraft/knapping_shape.
 *
 * @param cells     what has to be left of the stone. The top of the drawing is the top in the Chronicle too
 * @param makes     the tool
 * @param discovery what the player discovers by finishing it, if it's anything
 * @param drawnAt   the entry in the Chronicle where it's drawn
 */
public record KnappingShape(Cells cells, Holder<Item> makes, Optional<ResourceKey<Discovery>> discovery, ResourceKey<Discovery> drawnAt) {
    public static final ResourceKey<Registry<KnappingShape>> REGISTRY = ResourceKey.createRegistryKey(EvolutionCraft.id("knapping_shape"));

    /** So many cells may be left around a shape when it's finished. */
    static final int TOO_MANY = 2;

    private static final Codec<Cells> CELLS = Codec.STRING.listOf().comapFlatMap(KnappingShape::read, Cells::rows);
    static final Codec<KnappingShape> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    CELLS.fieldOf("cells").forGetter(KnappingShape::cells),
                    Item.CODEC.fieldOf("makes").forGetter(KnappingShape::makes),
                    ResourceKey.codec(Discovery.REGISTRY).optionalFieldOf("discovery").forGetter(KnappingShape::discovery),
                    ResourceKey.codec(Discovery.REGISTRY).fieldOf("drawn_at").forGetter(KnappingShape::drawnAt))
            .apply(instance, KnappingShape::new));

    private static DataResult<Cells> read(List<String> rows) {
        try {
            Cells cells = Cells.parse(rows);
            return Cells.STONE.contains(cells) ? DataResult.success(cells) : DataResult.error(() -> "This shape is bigger than a stone: " + rows);
        } catch (IllegalArgumentException e) {
            return DataResult.error(e::getMessage);
        }
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/CraftingContent.java`:

```diff
@@ -16,4 +16,5 @@
 import net.neoforged.neoforge.registries.DeferredItem;
 import net.neoforged.neoforge.registries.DeferredRegister;
+import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;
 
 /** Everything the crafting part registers. */
@@ -41,4 +42,5 @@
     public static void register(IEventBus modBus) {
         ITEMS.register(modBus);
+        modBus.addListener(NewDatapackRegistryEvent.class, event -> event.worldRegistry(KnappingShape.REGISTRY, KnappingShape.CODEC, KnappingShape.CODEC));
     }
 
```

- [x] **Step 4: Write the three shapes**

The scraper has no `discovery`. Hides only happens when somebody picks up a raw hide, but the drawing is next to its hint.

`src/main/resources/data/evolutioncraft/evolutioncraft/knapping_shape/hand_axe.json`:

```json
{
  "cells": [
    "...##...",
    "...##...",
    "..####..",
    "..####..",
    ".######.",
    ".######.",
    ".######.",
    "..####.."
  ],
  "makes": "evolutioncraft:hand_axe",
  "drawn_at": "evolutioncraft:hand_axe",
  "discovery": "evolutioncraft:hand_axe"
}
```

`src/main/resources/data/evolutioncraft/evolutioncraft/knapping_shape/scraper.json`:

```json
{
  "cells": [
    "........",
    "........",
    "........",
    ".######.",
    "########",
    "########",
    ".######.",
    "..####.."
  ],
  "makes": "evolutioncraft:scraper",
  "drawn_at": "evolutioncraft:hides"
}
```

`src/main/resources/data/evolutioncraft/evolutioncraft/knapping_shape/spear_point.json`:

```json
{
  "cells": [
    "...##...",
    "...##...",
    "..####..",
    "..####..",
    "..####..",
    "..####..",
    "...##...",
    "...##..."
  ],
  "makes": "evolutioncraft:spear_point",
  "drawn_at": "evolutioncraft:bound_stone",
  "discovery": "evolutioncraft:bound_stone"
}
```

- [x] **Step 5: See them pass**

Run: `./gradlew test runGameTestServer && grep -ho 'tests="[0-9]*"' build/test-results/test/*.xml`
Expected: `All 60 required tests passed`, `BUILD SUCCESSFUL`, then 1, 7, 11, 2 and 6 tests

- [x] **Step 6: Break it once**

| Change | Must fail |
|---|---|
| In `hand_axe.json`, the last row to `...##...` | `everyShapeCanBeFinishedInAtMostEightStrikes`, because the numbers aren't those of the spec any more |
| In `scraper.json`, `hides` to `hide` | `chronicle/every_shape_of_stone_belongs_to_a_discovery` |

- [x] **Step 7: Commit**

```bash
git add -A && git commit -m "feat: add the shapes that a stone can get"
```

## Task 4: A flint on the ground

**Files:**
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`, `GameTests.java`
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/FlintCoreTest.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/Outline.java`, `FlintCore.java`, `FlintCoreBlock.java`, `PutDownFlint.java`, `LooseStoneItem.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/CraftingContent.java`, `src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Discovery.java`
- Modify: `src/main/resources/assets/evolutioncraft/lang/en_us.json`, `tools/art.py`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`:

```diff
@@ -8,4 +8,6 @@
 import io.netty.channel.embedded.EmbeddedChannel;
 import java.util.UUID;
+import net.minecraft.core.BlockPos;
+import net.minecraft.core.Direction;
 import net.minecraft.gametest.framework.GameTestHelper;
 import net.minecraft.network.Connection;
@@ -14,5 +16,8 @@
 import net.minecraft.server.level.ServerPlayer;
 import net.minecraft.server.network.CommonListenerCookie;
+import net.minecraft.world.InteractionHand;
 import net.minecraft.world.level.GameType;
+import net.minecraft.world.phys.BlockHitResult;
+import net.minecraft.world.phys.Vec3;
 
 /** Players who came into the world like real ones, only that nobody sits behind them. */
@@ -41,4 +46,11 @@
     }
 
+    /** A right-click with what's in the main hand, on a point of the block that's measured from its lowest corner. */
+    static void click(GameTestHelper helper, ServerPlayer player, BlockPos block, Vec3 point, Direction side) {
+        BlockPos pos = helper.absolutePos(block);
+        BlockHitResult hit = new BlockHitResult(Vec3.atLowerCornerOf(pos).add(point), side, pos, false);
+        player.gameMode.useItemOn(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
+    }
+
     static ResourceKey<Discovery> discovery(String name) {
         return ResourceKey.create(Discovery.REGISTRY, EvolutionCraft.id(name));
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/FlintCoreTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HIDDEN;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HINTED;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.YOURS;
import static io.github.chabelabela.evolutioncraft.test.Players.assertState;
import static io.github.chabelabela.evolutioncraft.test.Players.click;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.crafting.Cells;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.crafting.FlintCore;
import io.github.chabelabela.evolutioncraft.crafting.KnappingShape;
import io.github.chabelabela.evolutioncraft.crafting.Strike;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;

final class FlintCoreTest {
    private static final BlockPos GROUND = new BlockPos(2, 1, 2);
    private static final BlockPos POS = GROUND.above();

    /** The fewest strikes for each shape: the column and row of a cell, and the side it's hit from. A small letter is a light strike. */
    private static final String HAND_AXE = "20w 50e 02W 72E 04w";
    private static final String SCRAPER = "11W 31W 51W 02w";
    private static final String SPEAR_POINT = "20w 50e 11E 72E 04W 75E 16N";
    private static final Map<Character, Direction> SIDES = Map.of('N', Direction.NORTH, 'E', Direction.EAST, 'S', Direction.SOUTH, 'W', Direction.WEST);

    static void sneakingPutsAFlintDown(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        helper.setBlock(GROUND.west(), Blocks.GRASS_BLOCK);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FLINT, 2));
        click(helper, player, GROUND, new Vec3(0.5, 1, 0.5), Direction.UP);
        helper.assertBlockPresent(Blocks.AIR, POS); // not without sneaking

        player.setShiftKeyDown(true);
        click(helper, player, GROUND, new Vec3(0.5, 1, 0.5), Direction.UP);
        helper.assertValueEqual(core(helper).cells(), Cells.STONE, "the stone");
        helper.assertValueEqual(player.getMainHandItem().getCount(), 1, "flints left");

        click(helper, player, POS, new Vec3(FlintCore.MARGIN / 16, 0.06, 0.5), Direction.WEST);
        helper.assertBlockPresent(Blocks.AIR, POS.west()); // a click on the one that lies there doesn't put down another
        click(helper, player, GROUND, new Vec3(1, 0.5, 0.5), Direction.EAST);
        helper.assertBlockPresent(Blocks.AIR, GROUND.east()); // there's no ground below it
        Players.leaveAndSucceed(helper, player);
    }

    static void theFirstStrikeAndEveryThirdOneAfterItGiveAFlake(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        int[] flakes = {1, 1, 1, 2, 2};
        for (int i = 0; i < flakes.length; i++) {
            strike(helper, player, HAND_AXE.split(" ")[i]);
            helper.assertItemEntityCountIs(CraftingContent.FLINT_FLAKE.get(), POS, 2, flakes[i]);
        }
        helper.assertValueEqual(player.getMainHandItem().getCount(), 1, "loose stones, which aren't used up");
        Players.leaveAndSucceed(helper, player);
    }

    static void aStrikeIsTheDiscoveryOfTheSharpEdge(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        strike(helper, player, "33N"); // in the middle, where nothing breaks off
        helper.assertValueEqual(core(helper).cells(), Cells.STONE, "the stone");
        assertState(helper, player, "sharp_edge", HINTED);

        strike(helper, player, "02w");
        helper.assertValueEqual(core(helper).cells().count(), Cells.STONE.count() - 2, "cells after a light strike"); // the third one would be on the cut corner
        assertState(helper, player, "sharp_edge", YOURS);
        Players.leaveAndSucceed(helper, player);
    }

    static void itsSidesCanBeHitToo(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        click(helper, player, POS, new Vec3(1 - FlintCore.MARGIN / 16, 0.06, 0.55), Direction.EAST);
        Cells broken = Cells.STONE.hitBy(new Strike(7, 4, -1, 0, Strike.NORMAL));
        helper.assertValueEqual(core(helper).cells(), Cells.STONE.without(broken), "the stone");
        Players.leaveAndSucceed(helper, player);
    }

    static void aFinishedHandAxeCanBePickedUp(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        strike(helper, player, HAND_AXE.substring(0, HAND_AXE.lastIndexOf(' ')));
        helper.assertTrue(core(helper).finished().isEmpty(), "Finished too early");
        assertState(helper, player, "hand_axe", HINTED);
        strike(helper, player, HAND_AXE.substring(HAND_AXE.lastIndexOf(' ') + 1));
        helper.assertTrue(core(helper).finished().isPresent(), "Not finished");
        assertState(helper, player, "hand_axe", YOURS);

        clickWithEmptyHand(helper, player);
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.assertValueEqual(player.getInventory().countItem(CraftingContent.HAND_AXE.get()), 1, "hand axes");
        Players.leaveAndSucceed(helper, player);
    }

    static void aFinishedSpearPointIsAnIdeaOnceItsNeedsAreMet(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        strike(helper, player, SPEAR_POINT);
        assertState(helper, player, "bound_stone", HIDDEN);
        Players.learn(player, "sharp_edge", "hand_axe", "cord");
        helper.destroyBlock(POS);
        helper.setBlock(POS, CraftingContent.FLINT_CORE.get());
        strike(helper, player, SPEAR_POINT);
        assertState(helper, player, "bound_stone", YOURS);
        clickWithEmptyHand(helper, player);
        helper.assertValueEqual(player.getInventory().countItem(CraftingContent.SPEAR_POINT.get()), 1, "spear points");
        Players.leaveAndSucceed(helper, player);
    }

    static void aShapeCountsFromAllSides(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        strike(helper, player, "66E 46E 26E 75e"); // the scraper upside down
        helper.assertValueEqual(core(helper).finished().map(outline -> outline.shape().unwrapKey().orElseThrow()).orElse(null), key("scraper"), "what it became");
        Players.leaveAndSucceed(helper, player);
    }

    static void aSpoiledStoneShatters(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        strike(helper, player, "30N 37S");
        helper.assertBlockPresent(CraftingContent.FLINT_CORE.get(), POS); // a spear point still fits
        strike(helper, player, "32N");
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.assertItemEntityCountIs(CraftingContent.FLINT_FLAKE.get(), POS, 2, 1 + 2); // one from the first strike
        Players.leaveAndSucceed(helper, player);
    }

    static void whatItGivesWhenSomebodyBreaksIt(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        assertDrops(helper, player, Items.FLINT, 1);
        strike(helper, player, "20w");
        helper.killAllEntitiesOfClass(ItemEntity.class);
        assertDrops(helper, player, CraftingContent.FLINT_FLAKE.get(), 2);
        strike(helper, player, SCRAPER);
        helper.killAllEntitiesOfClass(ItemEntity.class);
        assertDrops(helper, player, CraftingContent.SCRAPER.get(), 1);
        Players.leaveAndSucceed(helper, player);
    }

    private static void assertDrops(GameTestHelper helper, ServerPlayer player, Item item, int count) {
        player.gameMode.destroyBlock(helper.absolutePos(POS));
        List<ItemEntity> drops = helper.getEntities(EntityTypes.ITEM, POS, 2);
        helper.assertValueEqual(drops.stream().map(drop -> drop.getItem().getItem()).distinct().toList(), List.of(item), "what it dropped");
        helper.assertValueEqual(drops.stream().mapToInt(drop -> drop.getItem().getCount()).sum(), count, "how many of " + item);
        helper.killAllEntitiesOfClass(ItemEntity.class);
        helper.setBlock(POS, CraftingContent.FLINT_CORE.get());
    }

    static void itFallsApartWhenTheGroundGoes(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        helper.setBlock(GROUND, Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.assertItemEntityCountIs(Items.FLINT, POS, 2, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void theStoneStaysAsItIsWhenTheWorldIsClosed(GameTestHelper helper) {
        ServerPlayer player = knapper(helper);
        strike(helper, player, "20w 50e");
        FlintCore before = core(helper);
        var saved = before.saveWithFullMetadata(helper.getLevel().registryAccess());
        helper.setBlock(POS, Blocks.AIR);
        helper.setBlock(POS, CraftingContent.FLINT_CORE.get());
        core(helper).loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
        helper.assertValueEqual(core(helper).cells(), before.cells(), "the stone");
        helper.killAllEntitiesOfClass(ItemEntity.class);
        strike(helper, player, "02w"); // the third one, without a flake
        helper.assertItemEntityNotPresent(CraftingContent.FLINT_FLAKE.get());
        Players.leaveAndSucceed(helper, player);
    }

    /** A player with a loose stone in their hand, and a flint in front of them. */
    private static ServerPlayer knapper(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.LOOSE_STONE.toStack());
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        helper.setBlock(POS, CraftingContent.FLINT_CORE.get());
        return player;
    }

    private static void strike(GameTestHelper helper, ServerPlayer player, String strikes) {
        for (String strike : strikes.split(" ")) {
            char side = strike.charAt(2);
            Direction from = SIDES.get(Character.toUpperCase(side));
            double x = strike.charAt(0) - '0' + 0.5 + 0.4 * from.getStepX();
            double y = strike.charAt(1) - '0' + 0.5 + 0.4 * from.getStepZ();
            player.setShiftKeyDown(Character.isLowerCase(side));
            click(helper, player, POS, new Vec3((FlintCore.MARGIN + x * FlintCore.CELL) / 16, FlintCore.HEIGHT / 16, (FlintCore.MARGIN + y * FlintCore.CELL) / 16), Direction.UP);
        }
        player.setShiftKeyDown(false);
    }

    private static void clickWithEmptyHand(GameTestHelper helper, ServerPlayer player) {
        ItemStack stone = player.getMainHandItem();
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        click(helper, player, POS, new Vec3(0.5, FlintCore.HEIGHT / 16, 0.5), Direction.UP);
        if (!player.getMainHandItem().isEmpty()) { // it picked something up
            player.getInventory().setItem(20, player.getMainHandItem());
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, stone);
    }

    private static FlintCore core(GameTestHelper helper) {
        return helper.getBlockEntity(POS, FlintCore.class);
    }

    private static ResourceKey<KnappingShape> key(String name) {
        return ResourceKey.create(KnappingShape.REGISTRY, EvolutionCraft.id(name));
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -35,4 +35,5 @@
             ContentTest.class,
             DimensionsTest.class,
+            FlintCoreTest.class,
             GroundTest.class,
             KnowledgeTest.class,
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:flint_core/*'`
Expected: `BUILD FAILED`, with `error: cannot find symbol` for `FlintCore`

- [x] **Step 3: Work out what a stone can still become**

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/Outline.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;

/** A shape as it lies on a stone, turned clockwise by some quarters. */
public record Outline(Holder<KnappingShape> shape, int turn) {
    public Cells cells() {
        return this.shape.value().cells().turn(this.turn);
    }

    private int tooMany(Cells stone) {
        return stone.without(this.cells()).count();
    }

    /** Everything that this stone can still become, in every direction in which it fits. */
    static List<Outline> on(Cells stone, RegistryAccess registries) {
        return registries.lookupOrThrow(KnappingShape.REGISTRY).listElements()
                .flatMap(shape -> IntStream.range(0, 4).mapToObj(turn -> new Outline(shape, turn)))
                .filter(outline -> stone.contains(outline.cells()))
                .toList();
    }

    /** What this stone is already, if it's finished. */
    static Optional<Outline> finished(Cells stone, RegistryAccess registries) {
        return on(stone, registries).stream()
                .filter(outline -> outline.tooMany(stone) <= KnappingShape.TOO_MANY)
                .min(Comparator.comparingInt(outline -> outline.tooMany(stone)));
    }
}
```

- [x] **Step 4: Put the flint on the ground**

The block entity keeps the cells and does the striking. The block only passes clicks on to it.

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/FlintCore.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A flint that lies on the ground to be shaped. */
public final class FlintCore extends BlockEntity {
    /** In pixels: how wide one cell is, how high the stone is, and how far it is from the edge of the block. */
    public static final double CELL = 1.5;
    public static final double HEIGHT = 2;
    public static final double MARGIN = (16 - Cells.SIZE * CELL) / 2;

    static final VoxelShape WHOLE = shapeOf(Cells.STONE);
    /** The first strike gives a flake, and every third one after it. */
    private static final int STRIKES_FOR_A_FLAKE = 3;
    private static final int FLAKES_FROM_A_BROKEN_STONE = 2;

    private Cells cells = Cells.STONE;
    private int strikes;
    private VoxelShape shape = WHOLE;

    public FlintCore(BlockPos pos, BlockState state) {
        super(CraftingContent.FLINT_CORE_ENTITY.get(), pos, state);
    }

    public Cells cells() {
        return this.cells;
    }

    /** What the stone is, once it can be picked up as a tool. */
    public Optional<Outline> finished() {
        return Outline.finished(this.cells, this.level.registryAccess());
    }

    VoxelShape shape() {
        return this.shape;
    }

    private static VoxelShape shapeOf(Cells cells) {
        VoxelShape shape = Shapes.empty();
        for (int y = 0; y < Cells.SIZE; y++) {
            for (int x = 0; x < Cells.SIZE; x++) {
                if (cells.has(x, y)) {
                    double left = MARGIN + x * CELL;
                    double top = MARGIN + y * CELL;
                    shape = Shapes.or(shape, Block.box(left, 0, top, left + CELL, HEIGHT, top + CELL));
                }
            }
        }
        return shape;
    }

    /** The cells that this player would break off here: none in the middle of the stone. */
    public Cells aim(Player player, Vec3 point, Direction side) {
        // A point on a side lies exactly between two cells, so it's moved a little into the stone
        double x = (point.x - this.worldPosition.getX() - side.getStepX() * 0.001) * 16 - MARGIN;
        double y = (point.z - this.worldPosition.getZ() - side.getStepZ() * 0.001) * 16 - MARGIN;
        Strike strike = Strike.at(this.cells, x / CELL, y / CELL, player.isSecondaryUseActive() ? Strike.LIGHT : Strike.NORMAL);
        return strike == null ? Cells.NONE : this.cells.hitBy(strike);
    }

    /** One strike that breaks these cells off, and everything that comes from it. */
    void strike(ServerPlayer player, Cells broken) {
        ServerLevel level = player.level();
        this.knock(broken);
        this.cells = this.cells.without(broken);
        if (this.strikes++ % STRIKES_FOR_A_FLAKE == 0) {
            this.drop(CraftingContent.FLINT_FLAKE.toStack(), broken);
        }
        Knowledge.discover(player, Discovery.SHARP_EDGE);
        if (Outline.on(this.cells, level.registryAccess()).isEmpty()) {
            level.destroyBlock(this.worldPosition, true, player);
            return;
        }
        this.finished().flatMap(outline -> outline.shape().value().discovery()).ifPresent(discovery -> Knowledge.discover(player, discovery));
        this.changed();
    }

    /** The sound and the dust of a strike. */
    void knock(Cells broken) {
        if (this.level instanceof ServerLevel serverLevel) {
            BlockSoundSet sounds = this.getBlockState().getSounds(serverLevel, this.worldPosition, null);
            Vec3 middle = this.middleOf(broken);
            (broken.count() > 0 ? sounds.breakSound() : sounds.hitSound()).ifPresent(sound -> serverLevel.playSound(null, middle.x, middle.y, middle.z,
                    sound, SoundSource.BLOCKS, 0.7F, 1.1F + 0.3F * serverLevel.getRandom().nextFloat()));
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.getBlockState()), middle.x, middle.y, middle.z,
                    2 * broken.count(), 0.08, 0.02, 0.08, 0.05);
        }
    }

    private void drop(ItemStack stack, Cells from) {
        Vec3 middle = this.middleOf(from);
        this.level.addFreshEntity(new ItemEntity(this.level, middle.x, middle.y, middle.z, stack));
    }

    private Vec3 middleOf(Cells some) {
        double x = 0;
        double z = 0;
        for (int row = 0; row < Cells.SIZE; row++) {
            for (int column = 0; column < Cells.SIZE; column++) {
                if (some.has(column, row)) {
                    x += column + 0.5;
                    z += row + 0.5;
                }
            }
        }
        double middle = Cells.SIZE / 2.0;
        x = some.count() == 0 ? middle : x / some.count();
        z = some.count() == 0 ? middle : z / some.count();
        return Vec3.atLowerCornerOf(this.worldPosition).add((MARGIN + x * CELL) / 16, HEIGHT / 16, (MARGIN + z * CELL) / 16);
    }

    /** Somebody takes it as a finished tool. */
    void pickUp(ServerPlayer player, Outline tool) {
        ServerLevel level = player.level();
        level.removeBlock(this.worldPosition, false);
        player.getInventory().placeItemBackInInventory(new ItemStack(tool.shape().value().makes()), Prediction.SERVER_ONLY);
        level.playSound(null, this.worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.0F + level.getRandom().nextFloat());
    }

    /** What's left when somebody breaks it. */
    ItemStack whatItGives() {
        return this.finished().map(outline -> new ItemStack(outline.shape().value().makes()))
                .orElseGet(() -> this.strikes == 0 ? new ItemStack(Items.FLINT) : CraftingContent.FLINT_FLAKE.toStack(FLAKES_FROM_A_BROKEN_STONE));
    }

    private void changed() {
        this.shape = shapeOf(this.cells);
        this.setChanged();
        this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("cells", this.cells.bits());
        output.putInt("strikes", this.strikes);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.cells = new Cells(input.getLongOr("cells", Cells.STONE.bits()));
        this.strikes = input.getIntOr("strikes", 0);
        this.shape = shapeOf(this.cells);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/FlintCoreBlock.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The block of a {@link FlintCore}. */
public final class FlintCoreBlock extends BaseEntityBlock {
    public FlintCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FlintCore(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE; // FlintCoreRenderer draws it
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return level.getBlockEntity(pos) instanceof FlintCore core ? core.shape() : FlintCore.WHOLE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // Minecraft also asks this when there's something in the hand that does nothing here
        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof FlintCore core) || core.finished().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            core.pickUp(serverPlayer, core.finished().get());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof FlintCore core ? core.whatItGives() : new ItemStack(Items.FLINT));
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(Items.FLINT);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/PutDownFlint.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

/** Whoever sneaks can put a flint on the ground to shape it. The flint is Minecraft's own item, so this is an event. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class PutDownFlint {
    private PutDownFlint() {
    }

    @SubscribeEvent
    static void putDown(UseItemOnBlockEvent event) {
        Player player = event.getPlayer();
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK || !event.getItemStack().is(Items.FLINT)
                || player == null || !player.isSecondaryUseActive()) {
            return;
        }
        Level level = event.getLevel();
        BlockPlaceContext place = new BlockPlaceContext(event.getUseOnContext());
        BlockPos pos = place.getClickedPos();
        BlockState core = CraftingContent.FLINT_CORE.get().defaultBlockState();
        // A click on a flint that lies there already is meant for that one, for example with a loose stone in the other hand
        if (level.getBlockState(event.getPos()).is(core.getBlock()) || !place.canPlace() || !core.canSurvive(level, pos)
                || !player.mayUseItemAt(pos, place.getClickedFace(), event.getItemStack())) {
            return;
        }
        level.setBlock(pos, core, Block.UPDATE_ALL_IMMEDIATE);
        BlockSoundSet sounds = core.getSounds(level, pos, player);
        sounds.placeSound().ifPresent(sound -> level.playSound(player, pos, sound, SoundSource.BLOCKS, 0.7F, sounds.pitch()));
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, core));
        event.getItemStack().consume(1, player);
        event.cancelWithResult(InteractionResult.SUCCESS);
    }
}
```

- [x] **Step 5: Strike it**

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/LooseStoneItem.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** A loose stone, for striking a flint on the ground. */
final class LooseStoneItem extends Item {
    LooseStoneItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof FlintCore core)) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            Cells broken = core.aim(player, context.getClickLocation(), context.getClickedFace());
            if (broken.count() > 0) {
                core.strike(serverPlayer, broken);
            } else {
                core.knock(broken);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/CraftingContent.java`:

```diff
@@ -2,4 +2,5 @@
 
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
+import java.util.function.Supplier;
 import net.minecraft.core.component.DataComponents;
 import net.minecraft.core.registries.Registries;
@@ -13,5 +14,11 @@
 import net.minecraft.world.item.component.ItemAttributeModifiers;
 import net.minecraft.world.item.component.Weapon;
+import net.minecraft.world.level.block.entity.BlockEntityType;
+import net.minecraft.world.level.block.sounds.BlockSoundSets;
+import net.minecraft.world.level.block.state.BlockBehaviour;
+import net.minecraft.world.level.material.MapColor;
+import net.minecraft.world.level.material.PushReaction;
 import net.neoforged.bus.api.IEventBus;
+import net.neoforged.neoforge.registries.DeferredBlock;
 import net.neoforged.neoforge.registries.DeferredItem;
 import net.neoforged.neoforge.registries.DeferredRegister;
@@ -20,5 +27,7 @@
 /** Everything the crafting part registers. */
 public final class CraftingContent {
+    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EvolutionCraft.ID);
     private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
+    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EvolutionCraft.ID);
 
     private static final ToolMaterial FLINT = new ToolMaterial(BlockTags.INCORRECT_FOR_STONE_TOOL, 80, 1, 5, 5,
@@ -26,5 +35,14 @@
 
     // Shaping stone
-    public static final DeferredItem<Item> LOOSE_STONE = ITEMS.registerSimpleItem("loose_stone");
+    public static final DeferredItem<Item> LOOSE_STONE = ITEMS.registerItem("loose_stone", LooseStoneItem::new);
+    public static final DeferredBlock<FlintCoreBlock> FLINT_CORE = BLOCKS.registerBlock("flint_core", FlintCoreBlock::new, () -> BlockBehaviour.Properties.of()
+            .mapColor(MapColor.COLOR_GRAY)
+            .sound(BlockSoundSets.CALCITE)
+            .strength(0.5F)
+            .noCollision()
+            .dynamicShape()
+            .pushReaction(PushReaction.POPPED));
+    static final Supplier<BlockEntityType<FlintCore>> FLINT_CORE_ENTITY = BLOCK_ENTITIES.register("flint_core",
+            () -> new BlockEntityType<>(FlintCore::new, FLINT_CORE.get()));
 
     // Tools
@@ -41,5 +59,7 @@
 
     public static void register(IEventBus modBus) {
+        BLOCKS.register(modBus);
         ITEMS.register(modBus);
+        BLOCK_ENTITIES.register(modBus);
         modBus.addListener(NewDatapackRegistryEvent.class, event -> event.worldRegistry(KnappingShape.REGISTRY, KnappingShape.CODEC, KnappingShape.CODEC));
     }
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Discovery.java`:

```diff
@@ -25,4 +25,5 @@
     public static final int PLACES_IN_A_ROW = 5;
 
+    public static final ResourceKey<Discovery> SHARP_EDGE = ResourceKey.create(REGISTRY, EvolutionCraft.id("sharp_edge"));
     public static final ResourceKey<Discovery> HANDS_ON_THE_WALL = ResourceKey.create(REGISTRY, EvolutionCraft.id("hands_on_the_wall"));
 
```

- [x] **Step 6: Name and picture**

The flint isn't drawn from a model but from its cells (Task 9), so its model only says what its dust looks like. The picture is what the cells are drawn with.

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -3,4 +3,5 @@
   "block.evolutioncraft.dark_earth": "Dark Earth",
   "block.evolutioncraft.fallen_branch": "Fallen Branch",
+  "block.evolutioncraft.flint_core": "Flint Core",
   "block.evolutioncraft.loose_flint": "Flint",
   "block.evolutioncraft.loose_stone": "Loose Stone",
```

`tools/art.py`:

```diff
@@ -17,4 +17,5 @@
 OCHRE = ["#7f3e2c", "#8e4631", "#a8502f", "#bf6721"]
 SOOT = ["#151515", "#1f1e1e", "#2b2723", "#33302c", "#422e1f"]
+CHALK = ["#a39c8c", "#b3ac9b", "#c2bbaa", "#cfc9b9"]
 
 # The letters in the drawings of stone tools, from the outline to the light on the sharp edge
@@ -82,4 +83,29 @@
 
 
+def flint_core():
+    """
+    What the flint on the ground is drawn with, two pixels for each of its cells. Left: the top of the stone, below it its sides:
+    first the crust of an untouched flint, then a fresh break. Right: the same top, as bright as it gets.
+    """
+    dice = random.Random(6)
+    image = Image.new("RGBA", (32, 32))
+    for y in range(8):
+        for x in range(8):
+            shade = dice.choice([1, 2, 2, 3])
+            for dx, dy, step in ((0, 0, 1), (1, 0, 0), (0, 1, 0), (1, 1, -1)):  # each cell is a small dent
+                dark = ["#1b1a1a", *FLINT, "#6b6b6b"][shade + step]
+                light = ["#6f747a", "#858a90", "#9a9fa5", "#afb4b9", "#c5c9cd", "#dadde0"][shade + step]
+                image.putpixel((2 * x + dx, 2 * y + dy), rgba(dark))
+                image.putpixel((2 * x + dx + 16, 2 * y + dy), rgba(light))
+    for x in range(16):
+        for y in range(3):
+            image.putpixel((x, 16 + y), rgba(dice.choice(CHALK)))
+            image.putpixel((x, 20 + y), rgba(dice.choice(FLINT)))
+    for x in range(16, 32):
+        for y in range(16, 32):
+            image.putpixel((x, y), (255, 255, 255, 255))
+    save_texture("entity/flint_core", image)
+
+
 # Models
 
@@ -286,2 +312,6 @@
 .cbk....
 """, wood=["#281e0b", "#493615", "#755821", "#896727"])
+
+flint_core()
+save_json("models/block/flint_core", {"textures": {"particle": "evolutioncraft:block/loose_flint"}})
+save_json("blockstates/flint_core", {"variants": {"": {"model": "evolutioncraft:block/flint_core"}}})
```

Run: `python3 tools/art.py`
Expected: `textures/entity/flint_core.png`, a model and a blockstate

- [x] **Step 7: See them pass**

Run: `./gradlew runGameTestServer`
Expected: `All 71 required tests passed`

- [x] **Step 8: Break it once**

| Change | Must fail |
|---|---|
| In `FlintCore`, `STRIKES_FOR_A_FLAKE = 3` to 2 | `flint_core/the_first_strike_and_every_third_one_after_it_give_a_flake` |
| In `KnappingShape`, `TOO_MANY = 2` to 4 (3 changes nothing for the hand axe) | `flint_core/a_finished_hand_axe_can_be_picked_up` |
| In `Outline.on`, `IntStream.range(0, 4)` to `(0, 1)` | `flint_core/a_shape_counts_from_all_sides` |
| In `FlintCore.strike`, `Outline.on(…).isEmpty()` to `false` | `flint_core/a_spoiled_stone_shatters` |
| In `FlintCore.aim`, `player.isSecondaryUseActive() ? Strike.LIGHT : Strike.NORMAL` to `Strike.NORMAL` | `flint_core/a_strike_is_the_discovery_of_the_sharp_edge` |
| In `FlintCore.aim`, take away `- side.getStepX() * 0.001` | `flint_core/its_sides_can_be_hit_too` |
| In `FlintCore.whatItGives`, `this.strikes == 0` to `true` | `flint_core/what_it_gives_when_somebody_breaks_it` |
| In `FlintCore.saveAdditional`, take away the line with `strikes` | `flint_core/the_stone_stays_as_it_is_when_the_world_is_closed` |
| In `FlintCoreBlock.canSurvive`, return `true` | `flint_core/it_falls_apart_when_the_ground_goes` |
| In `PutDownFlint`, take away `\|\| !player.isSecondaryUseActive()` | `flint_core/sneaking_puts_a_flint_down` |
| In `PutDownFlint`, take away `level.getBlockState(event.getPos()).is(core.getBlock()) \|\|` | `flint_core/sneaking_puts_a_flint_down` |
| In `spear_point.json`, take away `discovery` | `flint_core/a_finished_spear_point_is_an_idea_once_its_needs_are_met` |

- [x] **Step 9: Commit**

```bash
git add -A && git commit -m "feat: shape a flint on the ground"
```

## Task 5: Outlines and mastering

**Files:**
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`, `TribesTest.java`, `FlintCoreTest.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/knowledge/KnowledgeChangedEvent.java`, `src/main/java/io/github/chabelabela/evolutioncraft/crafting/ShapesMade.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Knowledge.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/CraftingContent.java`, `Outline.java`, `FlintCore.java`, `FlintCoreBlock.java`, `LooseStoneItem.java`

- [x] **Step 1: Write the tests**

Saving a tribe and loading it again is needed in two places now, so it moves to `Players`:

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`:

```diff
@@ -6,4 +6,6 @@
 import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
 import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
+import io.github.chabelabela.evolutioncraft.tribe.Tribe;
+import io.github.chabelabela.evolutioncraft.tribe.Tribes;
 import io.netty.channel.embedded.EmbeddedChannel;
 import java.util.UUID;
@@ -14,8 +16,11 @@
 import net.minecraft.network.protocol.PacketFlow;
 import net.minecraft.resources.ResourceKey;
+import net.minecraft.server.MinecraftServer;
 import net.minecraft.server.level.ServerPlayer;
 import net.minecraft.server.network.CommonListenerCookie;
 import net.minecraft.world.InteractionHand;
 import net.minecraft.world.level.GameType;
+import net.minecraft.world.level.storage.LevelResource;
+import net.minecraft.world.level.storage.SavedDataStorage;
 import net.minecraft.world.phys.BlockHitResult;
 import net.minecraft.world.phys.Vec3;
@@ -53,4 +58,12 @@
     }
 
+    /** The player's tribe, as it comes back when the world is closed and opened again. */
+    static Tribe savedAndLoadedTribe(GameTestHelper helper, ServerPlayer player) {
+        MinecraftServer server = helper.getLevel().getServer();
+        server.getDataStorage().saveAndJoin();
+        var file = new SavedDataStorage(server.getWorldPath(LevelResource.DATA), server.getFixerUpper(), server.registryAccess());
+        return file.get(Tribes.TYPE).of(player.getUUID());
+    }
+
     static ResourceKey<Discovery> discovery(String name) {
         return ResourceKey.create(Discovery.REGISTRY, EvolutionCraft.id(name));
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/TribesTest.java`:

```diff
@@ -10,8 +10,5 @@
 import java.util.Set;
 import net.minecraft.gametest.framework.GameTestHelper;
-import net.minecraft.server.MinecraftServer;
 import net.minecraft.server.level.ServerPlayer;
-import net.minecraft.world.level.storage.LevelResource;
-import net.minecraft.world.level.storage.SavedDataStorage;
 
 final class TribesTest {
@@ -38,6 +35,5 @@
         ServerPlayer one = Players.join(helper);
         ServerPlayer other = Players.join(helper);
-        MinecraftServer server = helper.getLevel().getServer();
-        server.getDataStorage().saveAndJoin(); // The first save always works. What changes after it has to be saved too
+        helper.getLevel().getServer().getDataStorage().saveAndJoin(); // The first save always works. What changes after it has to be saved too
 
         Tribes.join(one, Tribes.of(other));
@@ -49,8 +45,6 @@
         var knowledge = Knowledge.of(one).tribe();
         assertState(helper, one, "kindling", DiscoveryState.TOLD);
-        server.getDataStorage().saveAndJoin();
 
-        var file = new SavedDataStorage(server.getWorldPath(LevelResource.DATA), server.getFixerUpper(), server.registryAccess());
-        Tribe loaded = file.get(Tribes.TYPE).of(one.getUUID());
+        Tribe loaded = Players.savedAndLoadedTribe(helper, one);
         helper.assertValueEqual(loaded.players(), Set.of(one.getUUID(), other.getUUID()), "players after loading");
         helper.assertValueEqual(Knowledge.of(loaded), knowledge, "knowledge after loading");
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/FlintCoreTest.java`:

```diff
@@ -12,9 +12,12 @@
 import io.github.chabelabela.evolutioncraft.crafting.FlintCore;
 import io.github.chabelabela.evolutioncraft.crafting.KnappingShape;
+import io.github.chabelabela.evolutioncraft.crafting.ShapesMade;
 import io.github.chabelabela.evolutioncraft.crafting.Strike;
+import io.github.chabelabela.evolutioncraft.tribe.Tribes;
 import java.util.List;
 import java.util.Map;
 import net.minecraft.core.BlockPos;
 import net.minecraft.core.Direction;
+import net.minecraft.core.Holder;
 import net.minecraft.gametest.framework.GameTestHelper;
 import net.minecraft.resources.ResourceKey;
@@ -22,4 +25,5 @@
 import net.minecraft.util.ProblemReporter;
 import net.minecraft.world.InteractionHand;
+import net.minecraft.world.entity.Entity;
 import net.minecraft.world.entity.EntityTypes;
 import net.minecraft.world.entity.item.ItemEntity;
@@ -30,4 +34,6 @@
 import net.minecraft.world.level.storage.TagValueInput;
 import net.minecraft.world.phys.Vec3;
+import net.neoforged.neoforge.attachment.AttachmentType;
+import net.neoforged.neoforge.registries.NeoForgeRegistries;
 
 final class FlintCoreTest {
@@ -167,7 +173,139 @@
     }
 
+    static void anEmptyHandShowsWhatTheTribeHasMade(GameTestHelper helper) {
+        ServerPlayer player = knapper(helper);
+        clickWithEmptyHand(helper, player);
+        helper.assertValueEqual(outline(helper), "nothing", "outline before anybody has made anything");
+
+        make(helper, player, SCRAPER, "scraper", 1);
+        make(helper, player, HAND_AXE, "hand_axe", 1);
+        for (String next : List.of("hand_axe", "scraper", "nothing", "hand_axe")) {
+            clickWithEmptyHand(helper, player);
+            helper.assertValueEqual(outline(helper), next, "outline");
+        }
+        Players.leaveAndSucceed(helper, player);
+    }
+
+    static void goingOnWithAFinishedStoneDoesNotCountTwice(GameTestHelper helper) {
+        ServerPlayer player = knapper(helper);
+        strike(helper, player, HAND_AXE + " 74e"); // the last one takes away what was left over
+        helper.assertValueEqual(core(helper).cells(), shape(helper, "hand_axe").value().cells(), "the stone");
+        helper.assertValueEqual(ShapesMade.count(player, shape(helper, "hand_axe")), 1, "hand axes made");
+        strike(helper, player, "15w 65e 27w"); // now it's a spear point
+        helper.assertValueEqual(ShapesMade.count(player, shape(helper, "spear_point")), 1, "spear points made");
+        Players.leaveAndSucceed(helper, player);
+    }
+
+    static void anOutlineTurnsTheWayThePlayerLooks(GameTestHelper helper) {
+        ServerPlayer player = knapper(helper);
+        make(helper, player, HAND_AXE, "hand_axe", 1);
+        player.setYRot(Direction.SOUTH.toYRot());
+        clickWithEmptyHand(helper, player);
+        helper.assertValueEqual(core(helper).outline().turn(), 2, "quarters");
+        clickWithEmptyHand(helper, player);
+        player.setYRot(Direction.EAST.toYRot());
+        clickWithEmptyHand(helper, player);
+        helper.assertValueEqual(core(helper).outline().turn(), 1, "quarters");
+        Players.leaveAndSucceed(helper, player);
+    }
+
+    static void anOutlineThatNoLongerFitsTurnsOrGoes(GameTestHelper helper) {
+        ServerPlayer player = knapper(helper);
+        make(helper, player, HAND_AXE, "hand_axe", 1);
+        player.setYRot(Direction.NORTH.toYRot());
+        clickWithEmptyHand(helper, player);
+        helper.assertValueEqual(core(helper).outline().turn(), 0, "quarters");
+        strike(helper, player, "30n"); // this breaks its tip off
+        helper.assertValueEqual(core(helper).outline().turn(), 1, "quarters");
+        strike(helper, player, "02w"); // now only a scraper fits
+        helper.assertValueEqual(outline(helper), "nothing", "outline");
+        Players.leaveAndSucceed(helper, player);
+    }
+
+    static void whoMasteredAShapeCanHoldTheButton(GameTestHelper helper) {
+        ServerPlayer player = knapper(helper);
+        make(helper, player, HAND_AXE, "hand_axe", 2);
+        player.setYRot(Direction.NORTH.toYRot());
+        clickWithEmptyHand(helper, player);
+        hold(helper, player, 60);
+        helper.assertTrue(core(helper).finished().isEmpty(), "Finished after making it only twice");
+
+        make(helper, player, HAND_AXE, "hand_axe", 1);
+        clickWithEmptyHand(helper, player);
+        hold(helper, player, 39);
+        helper.assertTrue(core(helper).finished().isEmpty(), "Finished in less than two seconds");
+        hold(helper, player, 41);
+        helper.assertTrue(core(helper).finished().isPresent(), "Not finished after two seconds");
+        helper.assertValueEqual(ShapesMade.count(player, shape(helper, "hand_axe")), 4, "hand axes made");
+        Players.leaveAndSucceed(helper, player);
+    }
+
+    static void holdingTheButtonAlsoWorksOnAnotherFinishedTool(GameTestHelper helper) {
+        ServerPlayer player = knapper(helper);
+        make(helper, player, SPEAR_POINT, "spear_point", 3);
+        player.setYRot(Direction.NORTH.toYRot());
+        clickWithEmptyHand(helper, player); // the outline of a spear point
+        strike(helper, player, HAND_AXE);
+        helper.assertValueEqual(core(helper).finished().orElseThrow().shape(), shape(helper, "hand_axe"), "tool");
+        hold(helper, player, 41);
+        helper.assertValueEqual(core(helper).finished().orElseThrow().shape(), shape(helper, "spear_point"), "tool");
+        Players.leaveAndSucceed(helper, player);
+    }
+
+    static void theOutlineOfAMasteredShapeCannotBeSpoiled(GameTestHelper helper) {
+        ServerPlayer player = knapper(helper);
+        make(helper, player, HAND_AXE, "hand_axe", 3);
+        player.setYRot(Direction.NORTH.toYRot());
+        clickWithEmptyHand(helper, player);
+        strike(helper, player, "30N"); // where its tip is
+        helper.assertValueEqual(core(helper).cells(), Cells.STONE, "the stone");
+        strike(helper, player, "20w");
+        helper.assertFalse(core(helper).cells().has(2, 0), "Nothing broke off next to the shape");
+        clickWithEmptyHand(helper, player); // without an outline
+        strike(helper, player, "30N");
+        helper.assertFalse(core(helper).cells().has(3, 0), "The stone is still protected");
+        Players.leaveAndSucceed(helper, player);
+    }
+
+    static void joiningATribeKeepsTheHigherNumber(GameTestHelper helper) {
+        ServerPlayer one = knapper(helper);
+        ServerPlayer other = Players.join(helper);
+        make(helper, one, SCRAPER, "scraper", 2);
+        make(helper, one, HAND_AXE, "hand_axe", 1);
+        other.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.LOOSE_STONE.toStack());
+        make(helper, other, SCRAPER, "scraper", 1);
+        Tribes.join(one, Tribes.of(other));
+        for (ServerPlayer player : List.of(one, other)) {
+            assertMade(helper, player, Map.of(key("scraper"), 2, key("hand_axe"), 1));
+        }
+        Players.leaveAndSucceed(helper, one, other);
+    }
+
+    static void dyingForgetsNothingThatTheTribeHasMade(GameTestHelper helper) {
+        ServerPlayer player = knapper(helper);
+        make(helper, player, HAND_AXE, "hand_axe", 1);
+        ServerPlayer after = helper.getLevel().getServer().getPlayerList().respawn(player, false, Entity.RemovalReason.KILLED);
+        assertMade(helper, after, Map.of(key("hand_axe"), 1));
+        Players.leaveAndSucceed(helper, after);
+    }
+
+    static void whatATribeHasMadeStaysWhenTheWorldIsClosed(GameTestHelper helper) {
+        ServerPlayer player = knapper(helper);
+        make(helper, player, HAND_AXE, "hand_axe", 2);
+        helper.assertValueEqual(Players.savedAndLoadedTribe(helper, player).getData(shapesMade()), Map.of(key("hand_axe"), 2), "what the tribe has made after loading");
+        Players.leaveAndSucceed(helper, player);
+    }
+
+    /** What the player's tribe has made, and the copy of it on the player's own computer. */
+    private static void assertMade(GameTestHelper helper, ServerPlayer player, Map<ResourceKey<KnappingShape>, Integer> expected) {
+        expected.forEach((shape, times) -> helper.assertValueEqual(ShapesMade.count(player, helper.getLevel().registryAccess().getOrThrow(shape)), times, shape.identifier() + " made"));
+        helper.assertValueEqual(player.getData(shapesMade()), expected, "what the player's own computer was told");
+    }
+
     static void theStoneStaysAsItIsWhenTheWorldIsClosed(GameTestHelper helper) {
         ServerPlayer player = knapper(helper);
+        make(helper, player, HAND_AXE, "hand_axe", 1);
         strike(helper, player, "20w 50e");
+        clickWithEmptyHand(helper, player);
         FlintCore before = core(helper);
         var saved = before.saveWithFullMetadata(helper.getLevel().registryAccess());
@@ -176,4 +314,5 @@
         core(helper).loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
         helper.assertValueEqual(core(helper).cells(), before.cells(), "the stone");
+        helper.assertValueEqual(core(helper).outline(), before.outline(), "the outline");
         helper.killAllEntitiesOfClass(ItemEntity.class);
         strike(helper, player, "02w"); // the third one, without a flake
@@ -186,4 +325,6 @@
         ServerPlayer player = Players.join(helper);
         player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.LOOSE_STONE.toStack());
+        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(POS)).add(0, 1, 0));
+        player.setXRot(90); // straight down
         helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
         helper.setBlock(POS, CraftingContent.FLINT_CORE.get());
@@ -191,4 +332,22 @@
     }
 
+    private static AttachmentType<?> shapesMade() {
+        return NeoForgeRegistries.ATTACHMENT_TYPES.getValue(EvolutionCraft.id("shapes_made"));
+    }
+
+    /** Makes a tool so many times, and puts down a new flint after each. */
+    private static void make(GameTestHelper helper, ServerPlayer player, String strikes, String shape, int times) {
+        for (int i = 0; i < times; i++) {
+            int before = ShapesMade.count(player, shape(helper, shape));
+            helper.setBlock(POS, Blocks.AIR);
+            helper.setBlock(POS, CraftingContent.FLINT_CORE.get());
+            strike(helper, player, strikes);
+            helper.assertValueEqual(ShapesMade.count(player, shape(helper, shape)), before + 1, shape + " made");
+            clickWithEmptyHand(helper, player);
+            helper.assertBlockPresent(Blocks.AIR, POS);
+            helper.setBlock(POS, CraftingContent.FLINT_CORE.get());
+        }
+    }
+
     private static void strike(GameTestHelper helper, ServerPlayer player, String strikes) {
         for (String strike : strikes.split(" ")) {
@@ -199,8 +358,18 @@
             player.setShiftKeyDown(Character.isLowerCase(side));
             click(helper, player, POS, new Vec3((FlintCore.MARGIN + x * FlintCore.CELL) / 16, FlintCore.HEIGHT / 16, (FlintCore.MARGIN + y * FlintCore.CELL) / 16), Direction.UP);
+            player.releaseUsingItem();
         }
         player.setShiftKeyDown(false);
     }
 
+    /** Holds the button down over the middle of the stone. */
+    private static void hold(GameTestHelper helper, ServerPlayer player, int ticks) {
+        click(helper, player, POS, new Vec3(0.5, FlintCore.HEIGHT / 16, 0.5), Direction.UP);
+        for (int i = 0; i < ticks; i++) {
+            player.doTick();
+        }
+        player.releaseUsingItem();
+    }
+
     private static void clickWithEmptyHand(GameTestHelper helper, ServerPlayer player) {
         ItemStack stone = player.getMainHandItem();
@@ -217,4 +386,12 @@
     }
 
+    private static String outline(GameTestHelper helper) {
+        return core(helper).outline() == null ? "nothing" : core(helper).outline().shape().unwrapKey().orElseThrow().identifier().getPath();
+    }
+
+    private static Holder<KnappingShape> shape(GameTestHelper helper, String name) {
+        return helper.getLevel().registryAccess().getOrThrow(key(name));
+    }
+
     private static ResourceKey<KnappingShape> key(String name) {
         return ResourceKey.create(KnappingShape.REGISTRY, EvolutionCraft.id(name));
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:flint_core/*'`
Expected: `BUILD FAILED`, with `error: cannot find symbol` for `ShapesMade`

- [x] **Step 3: Tell other parts when knowledge changes**

A player's own computer needs the tribe's numbers whenever the player comes in, wakes up after dying or changes tribe. `Knowledge` notices all of that already, so it says so to whoever wants to know. Task 7 needs it for the recipe book too.

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/KnowledgeChangedEvent.java`:

```java
package io.github.chabelabela.evolutioncraft.knowledge;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;

/** What a player can use may have changed. This also comes when they enter the world, and when they wake up after dying. */
public final class KnowledgeChangedEvent extends Event {
    private final ServerPlayer player;

    KnowledgeChangedEvent(ServerPlayer player) {
        this.player = player;
    }

    public ServerPlayer player() {
        return this.player;
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Knowledge.java`:

```diff
@@ -16,4 +16,5 @@
 import net.neoforged.bus.api.SubscribeEvent;
 import net.neoforged.fml.common.EventBusSubscriber;
+import net.neoforged.neoforge.common.NeoForge;
 import net.neoforged.neoforge.event.entity.player.PlayerEvent;
 
@@ -53,4 +54,5 @@
         player.sendOverlayMessage(Component.translatable("message.evolutioncraft.discovered",
                 Discovery.text(discovery, "title"), Component.keybind("key.evolutioncraft.chronicle")));
+        NeoForge.EVENT_BUS.post(new KnowledgeChangedEvent(player));
         return true;
     }
@@ -98,4 +100,5 @@
     private static void show(ServerPlayer player) {
         player.setData(KnowledgeContent.TRIBE_VIEW, tribeView(player));
+        NeoForge.EVENT_BUS.post(new KnowledgeChangedEvent(player));
     }
 
```

- [x] **Step 4: Count what a tribe has made**

One kind of attachment, on the tribe as the truth and on each player as a copy for their screen.

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/CraftingContent.java`:

```diff
@@ -1,10 +1,15 @@
 package io.github.chabelabela.evolutioncraft.crafting;
 
+import com.mojang.serialization.Codec;
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
+import java.util.Map;
 import java.util.function.Supplier;
 import net.minecraft.core.component.DataComponents;
 import net.minecraft.core.registries.Registries;
+import net.minecraft.network.codec.ByteBufCodecs;
+import net.minecraft.resources.ResourceKey;
 import net.minecraft.tags.BlockTags;
 import net.minecraft.tags.TagKey;
+import net.minecraft.util.ExtraCodecs;
 import net.minecraft.world.entity.EquipmentSlotGroup;
 import net.minecraft.world.entity.ai.attributes.AttributeModifier;
@@ -20,7 +25,9 @@
 import net.minecraft.world.level.material.PushReaction;
 import net.neoforged.bus.api.IEventBus;
+import net.neoforged.neoforge.attachment.AttachmentType;
 import net.neoforged.neoforge.registries.DeferredBlock;
 import net.neoforged.neoforge.registries.DeferredItem;
 import net.neoforged.neoforge.registries.DeferredRegister;
+import net.neoforged.neoforge.registries.NeoForgeRegistries;
 import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;
 
@@ -30,4 +37,5 @@
     private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
     private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EvolutionCraft.ID);
+    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EvolutionCraft.ID);
 
     private static final ToolMaterial FLINT = new ToolMaterial(BlockTags.INCORRECT_FOR_STONE_TOOL, 80, 1, 5, 5,
@@ -55,4 +63,13 @@
             () -> new Item.Properties().spear(FLINT, 0.75F, 0.82F, 0.7F, 4.5F, 13, 9, 5.1F, 13.75F, 4.6F));
 
+    /** On a tribe: how often it has made each shape. A player has a copy of it, for their own screen. */
+    static final Supplier<AttachmentType<Map<ResourceKey<KnappingShape>, Integer>>> SHAPES_MADE = ATTACHMENTS.register("shapes_made", () -> {
+        Codec<Map<ResourceKey<KnappingShape>, Integer>> codec = Codec.unboundedMap(ResourceKey.codec(KnappingShape.REGISTRY), ExtraCodecs.NON_NEGATIVE_INT);
+        return AttachmentType.<Map<ResourceKey<KnappingShape>, Integer>>builder(() -> Map.of())
+                .serialize(codec.fieldOf("shapes"))
+                .sync((holder, to) -> holder == to, ByteBufCodecs.fromCodecWithRegistriesTrusted(codec))
+                .build();
+    });
+
     private CraftingContent() {
     }
@@ -62,4 +79,5 @@
         ITEMS.register(modBus);
         BLOCK_ENTITIES.register(modBus);
+        ATTACHMENTS.register(modBus);
         modBus.addListener(NewDatapackRegistryEvent.class, event -> event.worldRegistry(KnappingShape.REGISTRY, KnappingShape.CODEC, KnappingShape.CODEC));
     }
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/ShapesMade.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.KnowledgeChangedEvent;
import io.github.chabelabela.evolutioncraft.tribe.JoinedTribeEvent;
import io.github.chabelabela.evolutioncraft.tribe.Tribe;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** How often each tribe has finished a shape by hand. Asking works on both sides, on the client only about its own player. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class ShapesMade {
    /** After so many times, the tribe's players can finish it by holding the button. */
    public static final int MASTERED = 3;

    private ShapesMade() {
    }

    private static Map<ResourceKey<KnappingShape>, Integer> all(Player player) {
        // The server never reads the copy on the player, that's only for their own screen
        return player instanceof ServerPlayer serverPlayer
                ? Tribes.of(serverPlayer).getData(CraftingContent.SHAPES_MADE)
                : player.getData(CraftingContent.SHAPES_MADE);
    }

    public static int count(Player player, Holder<KnappingShape> shape) {
        return all(player).getOrDefault(shape.unwrapKey().orElseThrow(), 0);
    }

    /** All shapes together. */
    public static int total(Player player) {
        return all(player).values().stream().mapToInt(count -> count).sum();
    }

    public static boolean isMastered(Player player, Holder<KnappingShape> shape) {
        return count(player, shape) >= MASTERED;
    }

    static void add(ServerPlayer player, Holder<KnappingShape> shape) {
        pool(Tribes.of(player), Map.of(shape.unwrapKey().orElseThrow(), count(player, shape) + 1));
        show(player);
    }

    /** For a shape that both tribes have made, the higher number counts. */
    private static void pool(Tribe tribe, Map<ResourceKey<KnappingShape>, Integer> other) {
        Map<ResourceKey<KnappingShape>, Integer> made = new HashMap<>(tribe.getData(CraftingContent.SHAPES_MADE));
        other.forEach((shape, count) -> made.merge(shape, count, Math::max));
        tribe.setData(CraftingContent.SHAPES_MADE, made);
    }

    private static void show(ServerPlayer player) {
        Tribe tribe = Tribes.of(player);
        tribe.playersOnline(player.level().getServer())
                .forEach(member -> member.setData(CraftingContent.SHAPES_MADE, tribe.getData(CraftingContent.SHAPES_MADE)));
    }

    @SubscribeEvent
    static void poolWhatBothTribesHaveMade(JoinedTribeEvent event) {
        pool(event.tribe(), event.before().getData(CraftingContent.SHAPES_MADE));
        show(event.player());
    }

    @SubscribeEvent
    static void showAfterComingIn(KnowledgeChangedEvent event) {
        show(event.player());
    }
}
```

- [x] **Step 5: Show the outline, and protect it**

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/Outline.java`:

```diff
@@ -1,4 +1,6 @@
 package io.github.chabelabela.evolutioncraft.crafting;
 
+import com.mojang.serialization.Codec;
+import com.mojang.serialization.codecs.RecordCodecBuilder;
 import java.util.Comparator;
 import java.util.List;
@@ -7,7 +9,13 @@
 import net.minecraft.core.Holder;
 import net.minecraft.core.RegistryAccess;
+import net.minecraft.core.registries.codec.RegistryFixedCodec;
 
 /** A shape as it lies on a stone, turned clockwise by some quarters. */
 public record Outline(Holder<KnappingShape> shape, int turn) {
+    static final Codec<Outline> CODEC = RecordCodecBuilder.create(instance -> instance.group(
+                    RegistryFixedCodec.create(KnappingShape.REGISTRY).fieldOf("shape").forGetter(Outline::shape),
+                    Codec.intRange(0, 3).fieldOf("turn").forGetter(Outline::turn))
+            .apply(instance, Outline::new));
+
     public Cells cells() {
         return this.shape.value().cells().turn(this.turn);
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/FlintCore.java`:

```diff
@@ -3,7 +3,12 @@
 import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
 import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
+import java.util.Comparator;
+import java.util.LinkedHashMap;
+import java.util.List;
+import java.util.Map;
 import java.util.Optional;
 import net.minecraft.core.BlockPos;
 import net.minecraft.core.Direction;
+import net.minecraft.core.Holder;
 import net.minecraft.core.HolderGetter;
 import net.minecraft.core.particles.BlockParticleOption;
@@ -31,4 +36,5 @@
 import net.minecraft.world.phys.shapes.Shapes;
 import net.minecraft.world.phys.shapes.VoxelShape;
+import org.jspecify.annotations.Nullable;
 
 /** A flint that lies on the ground to be shaped. */
@@ -46,4 +52,5 @@
     private Cells cells = Cells.STONE;
     private int strikes;
+    private @Nullable Outline outline;
     private VoxelShape shape = WHOLE;
 
@@ -56,4 +63,9 @@
     }
 
+    /** The shape that a player has chosen to see on the stone. */
+    public @Nullable Outline outline() {
+        return this.outline;
+    }
+
     /** What the stone is, once it can be picked up as a tool. */
     public Optional<Outline> finished() {
@@ -79,5 +91,8 @@
     }
 
-    /** The cells that this player would break off here: none in the middle of the stone. */
+    /**
+     * The cells that this player would break off here: none in the middle of the stone.
+     * Whoever looks at the outline of a shape that their tribe has mastered can't spoil it by mistake.
+     */
     public Cells aim(Player player, Vec3 point, Direction side) {
         // A point on a side lies exactly between two cells, so it's moved a little into the stone
@@ -85,5 +100,19 @@
         double y = (point.z - this.worldPosition.getZ() - side.getStepZ() * 0.001) * 16 - MARGIN;
         Strike strike = Strike.at(this.cells, x / CELL, y / CELL, player.isSecondaryUseActive() ? Strike.LIGHT : Strike.NORMAL);
-        return strike == null ? Cells.NONE : this.cells.hitBy(strike);
+        Cells broken = strike == null ? Cells.NONE : this.cells.hitBy(strike);
+        return this.isMasteredBy(player) && !this.cells.without(broken).contains(this.outline.cells()) ? Cells.NONE : broken;
+    }
+
+    private boolean isMasteredBy(Player player) {
+        return this.outline != null && ShapesMade.isMastered(player, this.outline.shape());
+    }
+
+    /** Whether this player can make the shape of the outline by holding the button. */
+    public boolean canBeFinishedBy(Player player) {
+        return this.isMasteredBy(player) && this.finished().filter(tool -> tool.shape().equals(this.outline.shape())).isEmpty();
+    }
+
+    void finish(ServerPlayer player) {
+        this.strike(player, this.cells.without(this.outline.cells()));
     }
 
@@ -91,4 +120,5 @@
     void strike(ServerPlayer player, Cells broken) {
         ServerLevel level = player.level();
+        Optional<Holder<KnappingShape>> before = this.finished().map(Outline::shape);
         this.knock(broken);
         this.cells = this.cells.without(broken);
@@ -97,9 +127,18 @@
         }
         Knowledge.discover(player, Discovery.SHARP_EDGE);
-        if (Outline.on(this.cells, level.registryAccess()).isEmpty()) {
+        List<Outline> possible = Outline.on(this.cells, level.registryAccess());
+        if (possible.isEmpty()) {
             level.destroyBlock(this.worldPosition, true, player);
             return;
         }
-        this.finished().flatMap(outline -> outline.shape().value().discovery()).ifPresent(discovery -> Knowledge.discover(player, discovery));
+        // Going on with a finished stone doesn't make it a second time, unless it becomes something else
+        this.finished().map(Outline::shape).filter(shape -> !before.equals(Optional.of(shape))).ifPresent(shape -> {
+            ShapesMade.add(player, shape);
+            shape.value().discovery().ifPresent(discovery -> Knowledge.discover(player, discovery));
+        });
+        if (this.outline != null && !possible.contains(this.outline)) {
+            Holder<KnappingShape> shape = this.outline.shape();
+            this.outline = possible.stream().filter(outline -> outline.shape().equals(shape)).findFirst().orElse(null);
+        }
         this.changed();
     }
@@ -139,6 +178,25 @@
     }
 
-    /** Somebody takes it as a finished tool. */
-    void pickUp(ServerPlayer player, Outline tool) {
+    /** What this player can choose from with an empty hand: one outline for every shape that their tribe has made and that still fits. */
+    private List<Outline> outlinesFor(Player player) {
+        int away = player.getDirection().get2DDataValue() + 2; // the top of the drawing points away from the player
+        Map<Holder<KnappingShape>, Outline> outlines = new LinkedHashMap<>();
+        Outline.on(this.cells, this.level.registryAccess()).stream()
+                .filter(outline -> ShapesMade.count(player, outline.shape()) > 0)
+                .sorted(Comparator.comparingInt(outline -> Math.floorMod(outline.turn() - away, 4)))
+                .forEach(outline -> outlines.putIfAbsent(outline.shape(), outline));
+        return outlines.values().stream().sorted(Comparator.comparing(outline -> outline.shape().unwrapKey().orElseThrow().identifier())).toList();
+    }
+
+    /** Whether an empty hand can do anything here. */
+    public boolean hasSomethingForAnEmptyHand(Player player) {
+        return this.finished().isPresent() || !this.outlinesFor(player).isEmpty();
+    }
+
+    void useEmptyHand(ServerPlayer player) {
+        this.finished().ifPresentOrElse(tool -> this.pickUp(player, tool), () -> this.showNextOutline(player));
+    }
+
+    private void pickUp(ServerPlayer player, Outline tool) {
         ServerLevel level = player.level();
         level.removeBlock(this.worldPosition, false);
@@ -147,4 +205,12 @@
     }
 
+    /** After the last outline comes none. */
+    private void showNextOutline(ServerPlayer player) {
+        List<Outline> outlines = this.outlinesFor(player);
+        int shown = this.outline == null ? -1 : outlines.stream().map(Outline::shape).toList().indexOf(this.outline.shape());
+        this.outline = shown + 1 < outlines.size() ? outlines.get(shown + 1) : null;
+        this.changed();
+    }
+
     /** What's left when somebody breaks it. */
     ItemStack whatItGives() {
@@ -164,4 +230,5 @@
         output.putLong("cells", this.cells.bits());
         output.putInt("strikes", this.strikes);
+        output.storeNullable("outline", Outline.CODEC, this.outline);
     }
 
@@ -171,4 +238,5 @@
         this.cells = new Cells(input.getLongOr("cells", Cells.STONE.bits()));
         this.strikes = input.getIntOr("strikes", 0);
+        this.outline = input.read("outline", Outline.CODEC).orElse(null);
         this.shape = shapeOf(this.cells);
     }
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/FlintCoreBlock.java`:

```diff
@@ -49,9 +49,9 @@
     protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
         // Minecraft also asks this when there's something in the hand that does nothing here
-        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof FlintCore core) || core.finished().isEmpty()) {
+        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof FlintCore core) || !core.hasSomethingForAnEmptyHand(player)) {
             return InteractionResult.PASS;
         }
         if (player instanceof ServerPlayer serverPlayer) {
-            core.pickUp(serverPlayer, core.finished().get());
+            core.useEmptyHand(serverPlayer);
         }
         return InteractionResult.SUCCESS;
```

- [x] **Step 6: Finish it by holding the button**

The stone in the hand counts as "in use" while the button is held, like a bow. That also stops Minecraft from clicking again and again, so holding the button a little too long never strikes twice.

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/LooseStoneItem.java`:

```diff
@@ -3,10 +3,18 @@
 import net.minecraft.server.level.ServerPlayer;
 import net.minecraft.world.InteractionResult;
+import net.minecraft.world.entity.LivingEntity;
 import net.minecraft.world.entity.player.Player;
 import net.minecraft.world.item.Item;
+import net.minecraft.world.item.ItemStack;
+import net.minecraft.world.item.ItemUseAnimation;
 import net.minecraft.world.item.context.UseOnContext;
+import net.minecraft.world.level.Level;
+import net.minecraft.world.phys.BlockHitResult;
 
 /** A loose stone, for striking a flint on the ground. */
 final class LooseStoneItem extends Item {
+    private static final int TICKS_TO_FINISH = 40;
+    private static final int TICKS_PER_KNOCK = 6;
+
     LooseStoneItem(Properties properties) {
         super(properties);
@@ -19,4 +27,9 @@
             return InteractionResult.PASS;
         }
+        // The stone stays in use until the button is let go. Otherwise Minecraft would click again every 4 ticks.
+        // The server only joins in when that can finish a tool, because its late answer can swallow the player's next click
+        if (context.getLevel().isClientSide() || core.canBeFinishedBy(player)) {
+            player.startUsingItem(context.getHand());
+        }
         if (player instanceof ServerPlayer serverPlayer) {
             Cells broken = core.aim(player, context.getClickLocation(), context.getClickedFace());
@@ -29,3 +42,28 @@
         return InteractionResult.SUCCESS;
     }
+
+    @Override
+    public int getUseDuration(ItemStack stack, LivingEntity user) {
+        return 72000; // as long as anyone wants to hold it, like a bow
+    }
+
+    @Override
+    public ItemUseAnimation getUseAnimation(ItemStack stack) {
+        return ItemUseAnimation.BUNDLE; // the only one that shows the arm swinging while the button is held
+    }
+
+    @Override
+    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksLeft) {
+        int ticks = this.getUseDuration(stack, user) - ticksLeft;
+        if (user instanceof ServerPlayer player && ticks > 0 && ticks <= TICKS_TO_FINISH
+                && player.pick(player.blockInteractionRange(), 1, false) instanceof BlockHitResult hit
+                && level.getBlockEntity(hit.getBlockPos()) instanceof FlintCore core && core.canBeFinishedBy(player)) {
+            if (ticks == TICKS_TO_FINISH) {
+                core.finish(player);
+            } else if (ticks % TICKS_PER_KNOCK == 0) {
+                core.knock(Cells.NONE);
+                player.swing(player.getUsedItemHand(), stack.getInteractAnimation(), true);
+            }
+        }
+    }
 }
```

- [x] **Step 7: See them pass**

Run: `./gradlew runGameTestServer`
Expected: `All 81 required tests passed`

- [x] **Step 8: Break it once**

| Change | Must fail |
|---|---|
| In `ShapesMade.pool`, `Math::max` to `Integer::sum` | `flint_core/joining_a_tribe_keeps_the_higher_number` |
| In `ShapesMade`, `MASTERED = 3` to 2 | `flint_core/who_mastered_a_shape_can_hold_the_button` |
| In `ShapesMade.showAfterComingIn`, take away `show(…)` | `flint_core/dying_forgets_nothing_that_the_tribe_has_made` |
| In `CraftingContent`, take away `.serialize(codec.fieldOf("shapes"))` | `flint_core/what_a_tribe_has_made_stays_when_the_world_is_closed` |
| In `LooseStoneItem`, `TICKS_TO_FINISH = 40` to 30 | `flint_core/who_mastered_a_shape_can_hold_the_button` |
| In `FlintCore.canBeFinishedBy`, take away the `filter(…)` | `flint_core/holding_the_button_also_works_on_another_finished_tool` |
| In `FlintCore.aim`, return `broken` without asking who has mastered it | `flint_core/the_outline_of_a_mastered_shape_cannot_be_spoiled` |
| In `FlintCore.outlinesFor`, take away `- away` | `flint_core/an_outline_turns_the_way_the_player_looks` |
| In `FlintCore.outlinesFor`, `ShapesMade.count(player, outline.shape()) > 0` to `true` | `flint_core/an_empty_hand_shows_what_the_tribe_has_made` |
| In `FlintCore.strike`, take away `.filter(shape -> !before.equals(Optional.of(shape)))` | `flint_core/going_on_with_a_finished_stone_does_not_count_twice` |
| In `FlintCore.strike`, `!possible.contains(this.outline)` to `false` | `flint_core/an_outline_that_no_longer_fits_turns_or_goes` |
| In `FlintCore.saveAdditional`, take away the line with `outline` | `flint_core/the_stone_stays_as_it_is_when_the_world_is_closed` |

- [x] **Step 9: Commit**

```bash
git add -A && git commit -m "feat: show the outline of a shape, and let a tribe master it"
```

## Task 6: Grass, basket and thatch

**Files:**
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/ToolsTest.java`, `GameTests.java`
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/BasketAndThatchTest.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/FlintFlakeItem.java`, `Basket.java`, `BasketBlock.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/CraftingContent.java`
- Create: `tags/block/gives_fibre.json`, `loot_modifiers/fibre_from_grass.json`, `loot_table/fibre.json` and four files in `loot_table/blocks/`, all in `src/main/resources/data/evolutioncraft/`
- Create: `src/main/resources/data/neoforge/data_maps/block/flammable.json`
- Modify: `src/main/resources/assets/evolutioncraft/lang/en_us.json`, `tools/art.py`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/ToolsTest.java`:

```diff
@@ -10,10 +10,15 @@
 import net.minecraft.world.entity.EquipmentSlot;
 import net.minecraft.world.entity.ai.attributes.Attributes;
+import net.minecraft.world.entity.item.ItemEntity;
 import net.minecraft.world.item.Item;
 import net.minecraft.world.item.ItemStack;
+import net.minecraft.world.level.block.Block;
+import net.minecraft.world.level.block.Blocks;
+import net.minecraft.world.level.block.DoublePlantBlock;
 import net.neoforged.neoforge.registries.DeferredItem;
 
 final class ToolsTest {
-    private static final BlockPos POS = new BlockPos(2, 1, 2);
+    private static final BlockPos GROUND = new BlockPos(2, 1, 2);
+    private static final BlockPos POS = GROUND.above();
 
     static void usesAndDamageAreThoseOfTheSpec(GameTestHelper helper) {
@@ -40,3 +45,39 @@
         Players.leaveAndSucceed(helper, player);
     }
+
+    static void aFlakeCutsFibreFromGrass(GameTestHelper helper) {
+        ServerPlayer player = Players.join(helper);
+        List<Block> plants = List.of(Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.SHORT_DRY_GRASS, Blocks.TALL_DRY_GRASS, Blocks.FERN, Blocks.LARGE_FERN);
+        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.FLINT_FLAKE.toStack());
+        for (Block plant : plants) {
+            int fibre = cut(helper, player, plant);
+            helper.assertTrue(fibre == 1 || fibre == 2, plant + " gave " + fibre + " fibre");
+        }
+        helper.assertValueEqual(player.getMainHandItem().getDamageValue(), plants.size(), "uses lost");
+        helper.assertValueEqual(cut(helper, player, Blocks.POPPY), 0, "fibre from a flower");
+
+        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.HAND_AXE.toStack());
+        for (Block plant : plants) {
+            helper.assertValueEqual(cut(helper, player, plant), 0, "fibre from " + plant + " without a flake");
+        }
+        Players.leaveAndSucceed(helper, player);
+    }
+
+    private static int cut(GameTestHelper helper, ServerPlayer player, Block plant) {
+        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
+        if (plant instanceof DoublePlantBlock) {
+            DoublePlantBlock.placeAt(helper.getLevel(), plant.defaultBlockState(), helper.absolutePos(POS), Block.UPDATE_ALL);
+        } else {
+            helper.setBlock(POS, plant);
+        }
+        player.gameMode.destroyBlock(helper.absolutePos(POS));
+        helper.assertBlockPresent(Blocks.AIR, POS);
+        int fibre = helper.getEntities(EntityTypes.ITEM, POS, 2).stream()
+                .map(ItemEntity::getItem)
+                .filter(stack -> stack.is(CraftingContent.PLANT_FIBRE))
+                .mapToInt(ItemStack::getCount)
+                .sum();
+        helper.killAllEntitiesOfClass(ItemEntity.class);
+        return fibre;
+    }
 }
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/BasketAndThatchTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.crafting.Basket;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;

final class BasketAndThatchTest {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    static void aBasketHoldsEighteenStacks(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        helper.setBlock(POS, CraftingContent.BASKET.get());
        Players.click(helper, player, POS, new Vec3(0.5, 0.6, 0.5), Direction.UP);
        helper.assertTrue(player.containerMenu instanceof ChestMenu menu && menu.getContainer() == basket(helper), "The basket didn't open");
        helper.assertValueEqual(basket(helper).getContainerSize(), 18, "slots");
        Players.leaveAndSucceed(helper, player);
    }

    static void whatIsInABasketFallsOutWhenItBreaks(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        helper.setBlock(POS, CraftingContent.BASKET.get());
        basket(helper).setItem(0, new ItemStack(Items.STICK, 3));
        basket(helper).setItem(17, new ItemStack(Items.FLINT, 5));
        player.gameMode.destroyBlock(helper.absolutePos(POS));
        helper.assertItemEntityCountIs(Items.STICK, POS, 2, 3);
        helper.assertItemEntityCountIs(Items.FLINT, POS, 2, 5);
        helper.assertItemEntityCountIs(CraftingContent.BASKET_ITEM.get(), POS, 2, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void whatIsInABasketStaysWhenTheWorldIsClosed(GameTestHelper helper) {
        helper.setBlock(POS, CraftingContent.BASKET.get());
        basket(helper).setItem(17, new ItemStack(Items.FLINT, 5));
        var saved = basket(helper).saveWithFullMetadata(helper.getLevel().registryAccess());
        basket(helper).clearContent();
        basket(helper).loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
        helper.assertValueEqual(basket(helper).getItem(17).getCount(), 5, "flints in the last slot");
        helper.succeed();
    }

    static void twoThatchSlabsGiveTwo(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        helper.setBlock(POS, CraftingContent.THATCH_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE));
        player.gameMode.destroyBlock(helper.absolutePos(POS));
        helper.assertItemEntityCountIs(CraftingContent.THATCH_SLAB_ITEM.get(), POS, 2, 2);
        Players.leaveAndSucceed(helper, player);
    }

    static void theyBurnLikeHay(GameTestHelper helper) {
        for (Block block : List.of(CraftingContent.BASKET.get(), CraftingContent.THATCH.get(), CraftingContent.THATCH_SLAB.get(), CraftingContent.THATCH_STAIRS.get())) {
            helper.setBlock(POS, block);
            helper.assertTrue(helper.getBlockState(POS).isFlammable(helper.getLevel(), helper.absolutePos(POS), Direction.UP), block + " doesn't burn");
        }
        helper.setBlock(POS, Blocks.AIR);
        helper.succeed();
    }

    private static Basket basket(GameTestHelper helper) {
        return helper.getBlockEntity(POS, Basket.class);
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -31,4 +31,5 @@
     private static final List<Class<?>> CLASSES = List.of(
             BanishedTest.class,
+            BasketAndThatchTest.class,
             ChronicleTest.class,
             CommandsTest.class,
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:basket_and_thatch/*'`
Expected: `BUILD FAILED`, with `error: cannot find symbol` for `Basket`

- [x] **Step 3: Cut fibre from grass**

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/FlintFlakeItem.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Cuts grass. The fibre comes from the loot modifier fibre_from_grass. */
final class FlintFlakeItem extends Item {
    FlintFlakeItem(Properties properties) {
        super(properties);
    }

    // Minecraft's tools don't wear on anything that breaks at a touch, like grass
    @Override
    public boolean mineBlock(ItemStack flake, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (state.is(CraftingContent.GIVES_FIBRE)) {
            flake.hurtAndBreak(1, miner, EquipmentSlot.MAINHAND);
            return true;
        }
        return super.mineBlock(flake, level, state, pos, miner);
    }
}
```

`src/main/resources/data/evolutioncraft/tags/block/gives_fibre.json`:

```json
{
  "values": [
    "minecraft:short_grass",
    "minecraft:tall_grass",
    "minecraft:short_dry_grass",
    "minecraft:tall_dry_grass",
    "minecraft:fern",
    "minecraft:large_fern"
  ]
}
```

Grass is Minecraft's own, so its drops aren't replaced. A loot modifier adds to them, which also gets along with other mods:

`src/main/resources/data/evolutioncraft/loot_modifiers/fibre_from_grass.json`:

```json
{
  "type": "neoforge:add_table",
  "condition": {
    "type": "minecraft:all_of",
    "terms": [
      {"type": "minecraft:match_block", "blocks": "#evolutioncraft:gives_fibre"},
      {"type": "minecraft:match_tool", "predicate": {"items": "evolutioncraft:flint_flake"}}
    ]
  },
  "table": "evolutioncraft:fibre"
}
```

`src/main/resources/data/evolutioncraft/loot_table/fibre.json`:

```json
{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [
        {
          "type": "minecraft:item",
          "name": "evolutioncraft:plant_fibre",
          "modifier": [{"type": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 2}}]
        }
      ]
    }
  ],
  "random_sequence": "evolutioncraft:fibre"
}
```

- [x] **Step 4: Add the basket and thatch**

The basket is a container like Minecraft's barrel and opens its screen with two rows.

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/Basket.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** What's in a basket. */
public final class Basket extends RandomizableContainerBlockEntity {
    private static final int ROWS = 2;

    private NonNullList<ItemStack> items = NonNullList.withSize(ROWS * 9, ItemStack.EMPTY);

    public Basket(BlockPos pos, BlockState state) {
        super(CraftingContent.BASKET_ENTITY.get(), pos, state);
    }

    @Override
    public int getContainerSize() {
        return ROWS * 9;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected Component getDefaultName() {
        return CraftingContent.BASKET.get().getName();
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new ChestMenu(MenuType.GENERIC_9x2, id, inventory, this, ROWS);
    }

    @Override
    public void startOpen(ContainerUser user) {
        this.level.playSound(null, this.worldPosition, SoundEvents.BUNDLE_DROP_CONTENTS, SoundSource.BLOCKS, 0.5F, 1);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!this.trySaveLootTable(output)) {
            ContainerHelper.saveAllItems(output, this.items);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, this.items);
        }
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/BasketBlock.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A woven basket for 18 stacks. */
public final class BasketBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Block.column(12, 0, 10);

    public BasketBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Basket(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof Basket basket) {
            player.openMenu(basket);
        }
        return InteractionResult.SUCCESS;
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/CraftingContent.java`:

```diff
@@ -15,8 +15,12 @@
 import net.minecraft.world.entity.ai.attributes.AttributeModifier;
 import net.minecraft.world.entity.ai.attributes.Attributes;
+import net.minecraft.world.item.BlockItem;
 import net.minecraft.world.item.Item;
 import net.minecraft.world.item.ToolMaterial;
 import net.minecraft.world.item.component.ItemAttributeModifiers;
 import net.minecraft.world.item.component.Weapon;
+import net.minecraft.world.level.block.Block;
+import net.minecraft.world.level.block.SlabBlock;
+import net.minecraft.world.level.block.StairBlock;
 import net.minecraft.world.level.block.entity.BlockEntityType;
 import net.minecraft.world.level.block.sounds.BlockSoundSets;
@@ -55,5 +59,5 @@
 
     // Tools
-    public static final DeferredItem<Item> FLINT_FLAKE = ITEMS.registerSimpleItem("flint_flake", () -> tool(20, 2, 2));
+    public static final DeferredItem<Item> FLINT_FLAKE = ITEMS.registerItem("flint_flake", FlintFlakeItem::new, () -> tool(20, 2, 2));
     public static final DeferredItem<Item> HAND_AXE = ITEMS.registerSimpleItem("hand_axe", () -> tool(60, 4, 1.2));
     public static final DeferredItem<Item> SCRAPER = ITEMS.registerSimpleItem("scraper", () -> tool(30, 1, 2));
@@ -63,4 +67,23 @@
             () -> new Item.Properties().spear(FLINT, 0.75F, 0.82F, 0.7F, 4.5F, 13, 9, 5.1F, 13.75F, 4.6F));
 
+    // Grass and what's made of it
+    public static final TagKey<Block> GIVES_FIBRE = TagKey.create(Registries.BLOCK, EvolutionCraft.id("gives_fibre"));
+    public static final DeferredItem<Item> PLANT_FIBRE = ITEMS.registerSimpleItem("plant_fibre");
+    public static final DeferredItem<Item> CORD = ITEMS.registerSimpleItem("cord");
+    public static final DeferredBlock<BasketBlock> BASKET = BLOCKS.registerBlock("basket", BasketBlock::new, () -> BlockBehaviour.Properties.of()
+            .mapColor(MapColor.COLOR_YELLOW)
+            .sound(BlockSoundSets.SCAFFOLDING)
+            .strength(0.5F));
+    public static final DeferredItem<BlockItem> BASKET_ITEM = ITEMS.registerSimpleBlockItem(BASKET);
+    static final Supplier<BlockEntityType<Basket>> BASKET_ENTITY = BLOCK_ENTITIES.register("basket",
+            () -> new BlockEntityType<>(Basket::new, BASKET.get()));
+    public static final DeferredBlock<Block> THATCH = BLOCKS.registerSimpleBlock("thatch", CraftingContent::thatch);
+    public static final DeferredItem<BlockItem> THATCH_ITEM = ITEMS.registerSimpleBlockItem(THATCH);
+    public static final DeferredBlock<SlabBlock> THATCH_SLAB = BLOCKS.registerBlock("thatch_slab", SlabBlock::new, CraftingContent::thatch);
+    public static final DeferredItem<BlockItem> THATCH_SLAB_ITEM = ITEMS.registerSimpleBlockItem(THATCH_SLAB);
+    public static final DeferredBlock<StairBlock> THATCH_STAIRS = BLOCKS.registerBlock("thatch_stairs",
+            properties -> new StairBlock(THATCH.get().defaultBlockState(), properties), CraftingContent::thatch);
+    public static final DeferredItem<BlockItem> THATCH_STAIRS_ITEM = ITEMS.registerSimpleBlockItem(THATCH_STAIRS);
+
     /** On a tribe: how often it has made each shape. A player has a copy of it, for their own screen. */
     static final Supplier<AttachmentType<Map<ResourceKey<KnappingShape>, Integer>>> SHAPES_MADE = ATTACHMENTS.register("shapes_made", () -> {
@@ -94,3 +117,7 @@
                         .build());
     }
+
+    private static BlockBehaviour.Properties thatch() {
+        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).sound(BlockSoundSets.GRASS).strength(0.5F);
+    }
 }
```

`src/main/resources/data/evolutioncraft/loot_table/blocks/basket.json`:

```json
{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [{"type": "minecraft:item", "name": "evolutioncraft:basket"}],
      "condition": {"type": "minecraft:survives_explosion"}
    }
  ],
  "random_sequence": "evolutioncraft:blocks/basket"
}
```

`src/main/resources/data/evolutioncraft/loot_table/blocks/thatch.json`:

```json
{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [{"type": "minecraft:item", "name": "evolutioncraft:thatch"}],
      "condition": {"type": "minecraft:survives_explosion"}
    }
  ],
  "random_sequence": "evolutioncraft:blocks/thatch"
}
```

`src/main/resources/data/evolutioncraft/loot_table/blocks/thatch_slab.json`:

```json
{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [
        {
          "type": "minecraft:item",
          "name": "evolutioncraft:thatch_slab",
          "modifier": [
            {
              "type": "minecraft:set_count",
              "count": 2,
              "condition": {"type": "minecraft:match_block", "blocks": "evolutioncraft:thatch_slab", "state": {"type": "double"}}
            },
            {"type": "minecraft:explosion_decay"}
          ]
        }
      ]
    }
  ],
  "random_sequence": "evolutioncraft:blocks/thatch_slab"
}
```

`src/main/resources/data/evolutioncraft/loot_table/blocks/thatch_stairs.json`:

```json
{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [{"type": "minecraft:item", "name": "evolutioncraft:thatch_stairs"}],
      "condition": {"type": "minecraft:survives_explosion"}
    }
  ],
  "random_sequence": "evolutioncraft:blocks/thatch_stairs"
}
```

Thatch burns like Minecraft's hay, and the basket like its scaffolding:

`src/main/resources/data/neoforge/data_maps/block/flammable.json`:

```json
{
  "values": {
    "evolutioncraft:basket": {"ignite_odds": 60, "burn_odds": 60},
    "evolutioncraft:thatch": {"ignite_odds": 60, "burn_odds": 20},
    "evolutioncraft:thatch_slab": {"ignite_odds": 60, "burn_odds": 20},
    "evolutioncraft:thatch_stairs": {"ignite_odds": 60, "burn_odds": 20}
  }
}
```

- [x] **Step 5: Names and pictures**

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -1,4 +1,5 @@
 {
   "itemGroup.evolutioncraft": "Evolution Craft",
+  "block.evolutioncraft.basket": "Basket",
   "block.evolutioncraft.dark_earth": "Dark Earth",
   "block.evolutioncraft.fallen_branch": "Fallen Branch",
@@ -7,8 +8,13 @@
   "block.evolutioncraft.loose_stone": "Loose Stone",
   "block.evolutioncraft.red_ochre": "Red Ochre",
+  "block.evolutioncraft.thatch": "Thatch",
+  "block.evolutioncraft.thatch_slab": "Thatch Slab",
+  "block.evolutioncraft.thatch_stairs": "Thatch Stairs",
+  "item.evolutioncraft.cord": "Cord",
   "item.evolutioncraft.flint_flake": "Flint Flake",
   "item.evolutioncraft.flint_spear": "Flint Spear",
   "item.evolutioncraft.hand_axe": "Hand Axe",
   "item.evolutioncraft.loose_stone": "Loose Stone",
+  "item.evolutioncraft.plant_fibre": "Plant Fibre",
   "item.evolutioncraft.red_ochre": "Red Ochre",
   "item.evolutioncraft.scraper": "Scraper",
```

`tools/art.py`:

```diff
@@ -17,4 +17,6 @@
 OCHRE = ["#7f3e2c", "#8e4631", "#a8502f", "#bf6721"]
 SOOT = ["#151515", "#1f1e1e", "#2b2723", "#33302c", "#422e1f"]
+STRAW = ["#6a5423", "#8c7330", "#ab903d", "#c4a94c", "#d9c268"]
+REED = ["#64512a", "#7d6733", "#94803f", "#ab954e", "#c3ad63"]
 CHALK = ["#a39c8c", "#b3ac9b", "#c2bbaa", "#cfc9b9"]
 
@@ -44,4 +46,32 @@
 
 
+def straw(name, palette, seed):
+    """Two layers of straws that hang down. The ragged ends of each layer throw a shadow on the one below it."""
+    dice = random.Random(seed)
+    image = Image.new("RGBA", (16, 16))
+    layers = [[(dice.choice([3, 3, 4] if x % 2 else [1, 2, 2]), dice.randrange(3)) for x in range(16)] for _ in range(2)]
+    for top, layer in zip((0, 8), layers):
+        for x, (shade, longer) in enumerate(layer):
+            for y in range(top + 3, top + 8):
+                image.putpixel((x, y), rgba(palette[max(1, shade - (dice.random() < 0.15))]))
+    for top, layer, below in zip((0, 8), layers, reversed(layers)):
+        for x, (shade, longer) in enumerate(layer):
+            end = top + 8 + longer
+            for y in range(top + 8, top + 11):
+                image.putpixel((x, y % 16), rgba(palette[shade if y < end else 0 if y == end else max(1, below[x][0] - 1)]))
+    save_texture(f"block/{name}", image)
+
+
+def weave(name, palette):
+    """Flat strands that go over and under each other, two pixels high and four wide."""
+    image = Image.new("RGBA", (16, 16))
+    for y in range(16):
+        for x in range(16):
+            along = (x + 4 * (y // 2 % 2)) % 8  # every second strand goes over where the one above it goes under
+            shade = [2, 3, 3, 2, 1, 0, 0, 1][along] + (1 if y % 2 == 0 and along < 4 else 0)
+            image.putpixel((x, y), rgba(palette[shade]))
+    save_texture(f"block/{name}", image)
+
+
 def picture(colours, rows):
     """One letter per pixel, and a dot for nothing."""
@@ -140,4 +170,26 @@
 
 
+def slab_and_stairs(name):
+    """Both have the texture of the full block. The angles are the same as in Minecraft's own stairs."""
+    full = f"evolutioncraft:block/{name}"
+    for kind in ("slab", "slab_top", "stairs", "inner_stairs", "outer_stairs"):
+        save_json(f"models/block/{name}_{kind}", {"parent": f"minecraft:block/{kind}", "textures": dict.fromkeys(("bottom", "top", "side"), full)})
+    slab = {"bottom": f"{full}_slab", "top": f"{full}_slab_top", "double": full}
+    save_json(f"blockstates/{name}_slab", {"variants": {f"type={kind}": {"model": model} for kind, model in slab.items()}})
+    variants = {}
+    for turn, facing in enumerate(("east", "south", "west", "north")):
+        for half in ("bottom", "top"):
+            for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
+                corner = {"straight": 0, "left": -1 if half == "bottom" else 0, "right": 0 if half == "bottom" else 1}[shape.split("_")[-1]]
+                model = {"model": f"{full}_{shape.split('_')[0]}_stairs" if "_" in shape else f"{full}_stairs"}
+                angles = {"x": 180 if half == "top" else 0, "y": (turn + corner) % 4 * 90}
+                if any(angles.values()):
+                    model |= {axis: angle for axis, angle in angles.items() if angle} | {"uvlock": True}
+                variants[f"facing={facing},half={half},shape={shape}"] = model
+    save_json(f"blockstates/{name}_stairs", {"variants": variants})
+    block_item(f"{name}_slab")
+    block_item(f"{name}_stairs")
+
+
 def block_item(name):
     save_json(f"items/{name}", {"model": {"type": "minecraft:model", "model": f"evolutioncraft:block/{name}"}})
@@ -229,5 +281,41 @@
 """)
 
+drawing("plant_fibre", {"o": "#2f3d1a", "d": "#4a5f27", "m": "#658036", "l": "#86a04a", "h": "#a9bd6a"}, """
+................
+..........o..o..
+.....o...olo.lo.
+....olo..omoolo.
+.....olo.omoomo.
+..o...omoomomo..
+.olo..odmhmomo..
+..olo..omlmdo...
+...omo.odmmo....
+....odoommdo....
+.....oddmdo.....
+......omddo.....
+.....omdodo.....
+....omdo.odo....
+....odo...o.....
+.....o..........
+""")
 CORD = {"o": "#3d3118", "d": "#6b5728", "m": "#8f783a", "l": "#b39a55", "h": "#cdb878"}
+drawing("cord", CORD, """
+................
+................
+.....oooooo.....
+...oolhdlhdoo...
+..olhdoooooldo..
+..ohdo.....ohlo.
+.oldo.......odo.
+.ohlo.......olo.
+.olhdo.....ohdo.
+..odlhooooolho..
+...oodhldhldo...
+....oooooolhdo..
+..........oolho.
+............odlo
+.............oo.
+................
+""")
 drawing("flint_flake", KNAPPED, """
 ................
@@ -313,4 +401,24 @@
 """, wood=["#281e0b", "#493615", "#755821", "#896727"])
 
+straw("thatch", STRAW, seed=6)
+save_json("models/block/thatch", {"parent": "minecraft:block/cube_all", "textures": {"all": "evolutioncraft:block/thatch"}})
+save_json("blockstates/thatch", {"variants": {"": {"model": "evolutioncraft:block/thatch"}}})
+block_item("thatch")
+slab_and_stairs("thatch")
+
+weave("basket", REED)
+block("basket", [
+    box((3, 0, 3), (13, 1, 13)),
+    box((2, 0, 2), (14, 9, 3)),
+    box((2, 0, 13), (14, 9, 14)),
+    box((2, 0, 3), (3, 9, 13)),
+    box((13, 0, 3), (14, 9, 13)),
+    box((1.5, 8, 1.5), (14.5, 10, 3)),
+    box((1.5, 8, 13), (14.5, 10, 14.5)),
+    box((1.5, 8, 3), (3, 10, 13)),
+    box((13, 8, 3), (14.5, 10, 13)),
+])
+block_item("basket")
+
 flint_core()
 save_json("models/block/flint_core", {"textures": {"particle": "evolutioncraft:block/loose_flint"}})
```

Run: `python3 tools/art.py`
Expected: pictures of `plant_fibre`, `cord`, `thatch` and `basket`, and the models and blockstates of the basket and of thatch, its slab and its stairs

- [x] **Step 6: See them pass**

Run: `./gradlew runGameTestServer`
Expected: `All 87 required tests passed`

- [x] **Step 7: Break it once**

| Change | Must fail |
|---|---|
| In `FlintFlakeItem`, take away the line with `hurtAndBreak` | `tools/a_flake_cuts_fibre_from_grass` |
| In `fibre_from_grass.json`, `flint_flake` to `hand_axe` | `tools/a_flake_cuts_fibre_from_grass` |
| In `gives_fibre.json`, take away `minecraft:fern` | `tools/a_flake_cuts_fibre_from_grass` |
| In `Basket`, `ROWS = 2` to 1 | `basket_and_thatch/a_basket_holds_eighteen_stacks` |
| In `Basket.saveAdditional`, take away the line with `saveAllItems` | `basket_and_thatch/what_is_in_a_basket_stays_when_the_world_is_closed` |
| Rename `loot_table/blocks/basket.json` to `bag.json` | `basket_and_thatch/what_is_in_a_basket_falls_out_when_it_breaks` |
| In `loot_table/blocks/thatch_slab.json`, `"count": 2` to 1 | `basket_and_thatch/two_thatch_slabs_give_two` |
| In `flammable.json`, take away the basket | `basket_and_thatch/they_burn_like_hay` |

- [x] **Step 8: Commit**

```bash
git add -A && git commit -m "feat: cut fibre from grass, and add cord, basket and thatch"
```

## Task 7: Made in the hands

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/MadeInTheHandsTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/StoneTool.java`, `Recipes.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/FlintFlakeItem.java`, `CraftingContent.java`
- Create: nine files in `src/main/resources/data/evolutioncraft/recipe/`
- Create: `src/main/resources/data/evolutioncraft/advancement/knowledge/cord.json`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Discovery.java`
- Modify: `sharp_edge.json`, `hand_axe.json`, `cord.json` and `bound_stone.json` in `src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/mixin/CraftingMenuMixin.java`, `InventoryMixin.java`
- Modify: `src/main/resources/evolutioncraft.mixins.json`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/MadeInTheHandsTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.BASKET_ITEM;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.CORD;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.FLINT_FLAKE;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.FLINT_SPEAR;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.HAND_AXE;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.PLANT_FIBRE;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.SPEAR_POINT;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.THATCH_ITEM;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.THATCH_SLAB_ITEM;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.THATCH_STAIRS_ITEM;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HIDDEN;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HINTED;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.TOLD;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.YOURS;
import static io.github.chabelabela.evolutioncraft.test.Players.assertState;
import static io.github.chabelabela.evolutioncraft.test.Players.discovery;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

final class MadeInTheHandsTest {
    static void everythingInTheSpecCanBeMade(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "bound_stone");
        assertMakes(helper, player, CORD, 1, PLANT_FIBRE, PLANT_FIBRE, PLANT_FIBRE);
        assertMakes(helper, player, BASKET_ITEM, 1, CORD, CORD, CORD, CORD);
        assertMakes(helper, player, THATCH_ITEM, 1, PLANT_FIBRE, PLANT_FIBRE, PLANT_FIBRE, PLANT_FIBRE);
        assertMakes(helper, player, THATCH_SLAB_ITEM, 4, THATCH_ITEM, THATCH_ITEM);
        assertMakes(helper, player, THATCH_STAIRS_ITEM, 3, THATCH_ITEM, THATCH_ITEM, THATCH_ITEM);
        assertMakes(helper, player, Items.STRAW_BED, 2, THATCH_ITEM, THATCH_ITEM, CORD);
        assertMakes(helper, player, Items.STICK, 4, Items.OAK_LOG, HAND_AXE);
        assertMakes(helper, player, Items.WOODEN_SPEAR, 1, Items.STICK, FLINT_FLAKE);
        assertMakes(helper, player, FLINT_SPEAR, 1, Items.STICK, SPEAR_POINT, CORD);
        Players.leaveAndSucceed(helper, player);
    }

    private static void assertMakes(GameTestHelper helper, ServerPlayer player, ItemLike result, int count, ItemLike... from) {
        put(player, Stream.of(from).map(ItemStack::new).toArray(ItemStack[]::new));
        ItemStack made = player.inventoryMenu.getResultSlot().getItem();
        helper.assertValueEqual(made.getItem(), result.asItem(), "what " + List.of(from) + " make");
        helper.assertValueEqual(made.getCount(), count, "how many " + made + " they make");
    }

    static void toolsWearInTheGrid(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        ItemStack axe = HAND_AXE.toStack();
        put(player, new ItemStack(Items.OAK_LOG), axe);
        take(player);
        helper.assertTrue(inGrid(player, 0).isEmpty(), "The log is still there");
        helper.assertValueEqual(inGrid(player, 1).getDamageValue(), 1, "uses lost");

        axe.setDamageValue(axe.getMaxDamage() - 1);
        put(player, new ItemStack(Items.OAK_LOG), axe);
        take(player);
        helper.assertTrue(inGrid(player, 1).isEmpty(), "The axe is still there after its last use");
        Players.leaveAndSucceed(helper, player);
    }

    static void theRecipeBookTakesWornToolsToo(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        ItemStack axe = HAND_AXE.toStack();
        axe.setDamageValue(5);
        player.getInventory().add(axe);
        player.getInventory().add(new ItemStack(Items.OAK_LOG));
        RecipeHolder<?> sticks = helper.getLevel().getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, EvolutionCraft.id("sticks"))).orElseThrow();
        player.inventoryMenu.handlePlacement(false, false, sticks, helper.getLevel(), player.getInventory());
        helper.assertValueEqual(player.inventoryMenu.getResultSlot().getItem().getItem(), Items.STICK, "what's in the result slot");
        Players.leaveAndSucceed(helper, player);
    }

    static void twistingCordIsADiscovery(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        ItemStack fibre = PLANT_FIBRE.toStack();
        put(player, fibre, fibre, fibre);
        take(player);
        assertState(helper, player, "cord", HIDDEN); // too early, without Sharp Edge

        Players.learn(player, "sharp_edge");
        put(player, fibre, fibre, fibre, fibre);
        take(player);
        assertState(helper, player, "cord", HINTED); // that was thatch
        put(player, fibre, fibre, fibre);
        take(player);
        assertState(helper, player, "cord", YOURS);
        Players.leaveAndSucceed(helper, player);
    }

    static void aFlintSpearNeedsTheIdeaThoughtThrough(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "sharp_edge", "hand_axe", "cord");
        assertSpear(helper, player, false);
        Knowledge.discover(player, discovery("bound_stone"));
        assertSpear(helper, player, false);
        Knowledge.tell(player);
        assertState(helper, player, "bound_stone", TOLD);
        assertSpear(helper, player, false);
        Players.learn(player, "bound_stone");
        assertSpear(helper, player, true);
        Players.leaveAndSucceed(helper, player);
    }

    private static void assertSpear(GameTestHelper helper, ServerPlayer player, boolean works) {
        put(player, new ItemStack(Items.STICK), SPEAR_POINT.toStack(), CORD.toStack());
        helper.assertValueEqual(player.inventoryMenu.getResultSlot().hasItem(), works, "whether a spear can be made");
    }

    static void theRecipeBookShowsWhatTheDiscoveriesOpen(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        assertBook(helper, player);
        Knowledge.discover(player, discovery("sharp_edge"));
        assertBook(helper, player, "thatch", "thatch_slab", "thatch_stairs", "wooden_spear");
        Knowledge.tell(player);
        Knowledge.discover(player, discovery("hand_axe"));
        assertBook(helper, player, "sticks", "thatch", "thatch_slab", "thatch_stairs", "wooden_spear");

        // Whoever dies before telling has never known how to make sticks
        ServerPlayer after = helper.getLevel().getServer().getPlayerList().respawn(player, false, Entity.RemovalReason.KILLED);
        assertBook(helper, after, "thatch", "thatch_slab", "thatch_stairs", "wooden_spear");
        Players.leaveAndSucceed(helper, after);
    }

    private static void assertBook(GameTestHelper helper, ServerPlayer player, String... names) {
        List<String> shown = recipes(helper).filter(recipe -> player.getRecipeBook().contains(recipe.id())).map(recipe -> recipe.id().identifier().getPath()).sorted().toList();
        helper.assertValueEqual(shown, List.of(names), "the recipe book");
    }

    static void everyRecipeIsOpenedByOneDiscovery(GameTestHelper helper) {
        List<Identifier> opened = helper.getLevel().registryAccess().lookupOrThrow(Discovery.REGISTRY).stream()
                .flatMap(discovery -> discovery.opens().stream()).map(ResourceKey::identifier).sorted().toList();
        List<Identifier> all = recipes(helper).map(recipe -> recipe.id().identifier()).sorted().toList();
        helper.assertValueEqual(opened, all, "recipes that a discovery opens");
        helper.succeed();
    }

    /** A new recipe says so with a sound otherwise, and a discovery makes no sound. */
    static void noRecipeAnnouncesItself(GameTestHelper helper) {
        List<Identifier> loud = recipes(helper).filter(recipe -> recipe.value().showNotification()).map(recipe -> recipe.id().identifier()).toList();
        helper.assertValueEqual(loud, List.of(), "recipes with a notification");
        helper.succeed();
    }

    private static Stream<RecipeHolder<?>> recipes(GameTestHelper helper) {
        return helper.getLevel().getServer().getRecipeManager().getRecipes().stream()
                .filter(recipe -> recipe.id().identifier().getNamespace().equals(EvolutionCraft.ID));
    }

    /** Puts one of each into the 2 by 2 grid of the inventory, and takes out what was there before. */
    private static void put(ServerPlayer player, ItemStack... stacks) {
        for (int slot = 0; slot < InventoryMenu.CRAFT_SLOT_COUNT; slot++) {
            player.inventoryMenu.getInputGridSlots().get(slot).set(slot < stacks.length ? stacks[slot].copy() : ItemStack.EMPTY);
        }
    }

    private static ItemStack inGrid(ServerPlayer player, int slot) {
        return player.inventoryMenu.getInputGridSlots().get(slot).getItem();
    }

    /** Clicks on what the grid makes. */
    private static void take(ServerPlayer player) {
        player.inventoryMenu.setCarried(ItemStack.EMPTY);
        player.inventoryMenu.clicked(InventoryMenu.RESULT_SLOT, 0, ContainerInput.PICKUP, player);
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -41,4 +41,5 @@
             LocatorBarTest.class,
             LyingBlockTest.class,
+            MadeInTheHandsTest.class,
             NeedsToolTest.class,
             NoExperienceTest.class,
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:made_in_the_hands/*'`
Expected: `BUILD FAILED`, with `error: cannot find symbol` for `opens()`

- [x] **Step 3: Let tools wear in the grid**

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/StoneTool.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.jspecify.annotations.Nullable;

/** A tool that can be put into the crafting grid too. There it loses one use instead of being used up. */
public class StoneTool extends Item {
    public StoneTool(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemInstance tool) {
        ItemStack worn = tool instanceof ItemStack stack ? stack.copyWithCount(1) : ((ItemStackTemplate) tool).create();
        worn.setDamageValue(worn.getDamageValue() + 1);
        return worn.isBroken() ? null : ItemStackTemplate.fromStack(worn);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/FlintFlakeItem.java`:

```diff
@@ -4,5 +4,4 @@
 import net.minecraft.world.entity.EquipmentSlot;
 import net.minecraft.world.entity.LivingEntity;
-import net.minecraft.world.item.Item;
 import net.minecraft.world.item.ItemStack;
 import net.minecraft.world.level.Level;
@@ -10,5 +9,5 @@
 
 /** Cuts grass. The fibre comes from the loot modifier fibre_from_grass. */
-final class FlintFlakeItem extends Item {
+final class FlintFlakeItem extends StoneTool {
     FlintFlakeItem(Properties properties) {
         super(properties);
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/CraftingContent.java`:

```diff
@@ -60,6 +60,6 @@
     // Tools
     public static final DeferredItem<Item> FLINT_FLAKE = ITEMS.registerItem("flint_flake", FlintFlakeItem::new, () -> tool(20, 2, 2));
-    public static final DeferredItem<Item> HAND_AXE = ITEMS.registerSimpleItem("hand_axe", () -> tool(60, 4, 1.2));
-    public static final DeferredItem<Item> SCRAPER = ITEMS.registerSimpleItem("scraper", () -> tool(30, 1, 2));
+    public static final DeferredItem<Item> HAND_AXE = ITEMS.registerItem("hand_axe", StoneTool::new, () -> tool(60, 4, 1.2));
+    public static final DeferredItem<Item> SCRAPER = ITEMS.registerItem("scraper", StoneTool::new, () -> tool(30, 1, 2));
     public static final DeferredItem<Item> SPEAR_POINT = ITEMS.registerSimpleItem("spear_point");
     // The numbers for jabbing and charging are those of Minecraft's stone spear
```

- [x] **Step 4: Write the recipes**

None of them has a shape, so it doesn't matter where in the grid things lie. `show_notification` is off everywhere, because Minecraft would announce a new recipe with a sound, and a discovery makes no sound.

`src/main/resources/data/evolutioncraft/recipe/cord.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "misc",
  "ingredients": ["evolutioncraft:plant_fibre", "evolutioncraft:plant_fibre", "evolutioncraft:plant_fibre"],
  "result": {"id": "evolutioncraft:cord"},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/basket.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "misc",
  "ingredients": ["evolutioncraft:cord", "evolutioncraft:cord", "evolutioncraft:cord", "evolutioncraft:cord"],
  "result": {"id": "evolutioncraft:basket"},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/thatch.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "building",
  "ingredients": ["evolutioncraft:plant_fibre", "evolutioncraft:plant_fibre", "evolutioncraft:plant_fibre", "evolutioncraft:plant_fibre"],
  "result": {"id": "evolutioncraft:thatch"},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/thatch_slab.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "building",
  "ingredients": ["evolutioncraft:thatch", "evolutioncraft:thatch"],
  "result": {"id": "evolutioncraft:thatch_slab", "count": 4},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/thatch_stairs.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "building",
  "ingredients": ["evolutioncraft:thatch", "evolutioncraft:thatch", "evolutioncraft:thatch"],
  "result": {"id": "evolutioncraft:thatch_stairs", "count": 3},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/straw_bed.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "misc",
  "ingredients": ["evolutioncraft:thatch", "evolutioncraft:thatch", "evolutioncraft:cord"],
  "result": {"id": "minecraft:straw_bed", "count": 2},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/sticks.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "misc",
  "ingredients": ["#minecraft:logs", "evolutioncraft:hand_axe"],
  "result": {"id": "minecraft:stick", "count": 4},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/wooden_spear.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "equipment",
  "ingredients": ["minecraft:stick", "evolutioncraft:flint_flake"],
  "result": {"id": "minecraft:wooden_spear"},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/flint_spear.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "equipment",
  "ingredients": ["minecraft:stick", "evolutioncraft:spear_point", "evolutioncraft:cord"],
  "result": {"id": "evolutioncraft:flint_spear"},
  "show_notification": false
}
```

- [x] **Step 5: Notice when somebody twists cord**

The key is `recipes`, and it can also take a list or a tag. With a wrong key the whole world doesn't start.

`src/main/resources/data/evolutioncraft/advancement/knowledge/cord.json`:

```json
{
  "criteria": {
    "twisted": {
      "trigger": "minecraft:recipe_crafted",
      "conditions": {
        "recipes": "evolutioncraft:cord"
      }
    }
  }
}
```

- [x] **Step 6: Say which discovery opens which recipe**

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Discovery.java`:

```diff
@@ -8,7 +8,9 @@
 import java.util.Locale;
 import net.minecraft.core.Registry;
+import net.minecraft.core.registries.Registries;
 import net.minecraft.network.chat.Component;
 import net.minecraft.resources.ResourceKey;
 import net.minecraft.util.ExtraCodecs;
+import net.minecraft.world.item.crafting.Recipe;
 
 /**
@@ -17,6 +19,8 @@
  *
  * @param place its place on the cave wall, counted from the upper left, row by row
+ * @param opens the recipes that the recipe book shows from then on
  */
-public record Discovery(int place, Kind kind, int thoughts, List<ResourceKey<Discovery>> needs) implements Definition<ResourceKey<Discovery>> {
+public record Discovery(int place, Kind kind, int thoughts, List<ResourceKey<Discovery>> needs, List<ResourceKey<Recipe<?>>> opens)
+        implements Definition<ResourceKey<Discovery>> {
     public static final ResourceKey<Registry<Discovery>> REGISTRY = ResourceKey.createRegistryKey(EvolutionCraft.id("knowledge"));
 
@@ -32,5 +36,6 @@
                     ExtraCodecs.<Kind>legacyEnum(name -> Kind.valueOf(name.toUpperCase(Locale.ROOT))).fieldOf("kind").forGetter(Discovery::kind),
                     ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("thoughts", 0).forGetter(Discovery::thoughts),
-                    ResourceKey.codec(REGISTRY).listOf().optionalFieldOf("needs", List.of()).forGetter(Discovery::needs))
+                    ResourceKey.codec(REGISTRY).listOf().optionalFieldOf("needs", List.of()).forGetter(Discovery::needs),
+                    ResourceKey.codec(Registries.RECIPE).listOf().optionalFieldOf("opens", List.of()).forGetter(Discovery::opens))
             .apply(instance, Discovery::new)).validate(discovery -> discovery.kind == Kind.IDEA == discovery.thoughts > 0
                     ? DataResult.success(discovery)
```

`src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/sharp_edge.json`:

```diff
@@ -1,4 +1,10 @@
 {
   "place": 1,
-  "kind": "hands_on"
+  "kind": "hands_on",
+  "opens": [
+    "evolutioncraft:wooden_spear",
+    "evolutioncraft:thatch",
+    "evolutioncraft:thatch_slab",
+    "evolutioncraft:thatch_stairs"
+  ]
 }
```

`src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/hand_axe.json`:

```diff
@@ -4,4 +4,7 @@
   "needs": [
     "evolutioncraft:sharp_edge"
+  ],
+  "opens": [
+    "evolutioncraft:sticks"
   ]
 }
```

`src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/cord.json`:

```diff
@@ -4,4 +4,9 @@
   "needs": [
     "evolutioncraft:sharp_edge"
+  ],
+  "opens": [
+    "evolutioncraft:cord",
+    "evolutioncraft:basket",
+    "evolutioncraft:straw_bed"
   ]
 }
```

`src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/bound_stone.json`:

```diff
@@ -6,4 +6,7 @@
     "evolutioncraft:hand_axe",
     "evolutioncraft:cord"
+  ],
+  "opens": [
+    "evolutioncraft:flint_spear"
   ]
 }
```

- [x] **Step 7: Keep to it**

Neither NeoForge nor Minecraft has an event for "this grid makes nothing for this player", so it takes a mixin. The grid in the inventory and a crafting table both go through the same method. The second mixin is needed because the recipe book passes over everything that's a little worn, and after the first use every stone tool is.

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/Recipes.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Kind;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.knowledge.KnowledgeChangedEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** What a player can make with what they know. Each discovery lists the recipes that it opens. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class Recipes {
    private Recipes() {
    }

    /** What an idea opens can't be made before the tribe has thought it through. Everything else can, because making it is how some discoveries happen. */
    public static boolean canMake(ServerPlayer player, ResourceKey<Recipe<?>> recipe) {
        List<ResourceKey<Discovery>> ideas = player.registryAccess().lookupOrThrow(Discovery.REGISTRY).listElements()
                .filter(discovery -> discovery.value().kind() == Kind.IDEA && discovery.value().opens().contains(recipe))
                .map(discovery -> discovery.key())
                .toList();
        return ideas.isEmpty() || ideas.stream().anyMatch(Knowledge.of(player)::canUse);
    }

    /** The recipe book shows what the player's discoveries open, and nothing else. */
    @SubscribeEvent
    static void fillRecipeBook(KnowledgeChangedEvent event) {
        ServerPlayer player = event.player();
        Set<ResourceKey<Recipe<?>>> open = new HashSet<>();
        Set<ResourceKey<Recipe<?>>> closed = new HashSet<>();
        player.registryAccess().lookupOrThrow(Discovery.REGISTRY).listElements()
                .forEach(discovery -> (Knowledge.of(player).canUse(discovery.key()) ? open : closed).addAll(discovery.value().opens()));
        closed.removeAll(open);
        player.awardRecipes(find(player, open));
        player.resetRecipes(find(player, closed));
    }

    private static List<RecipeHolder<?>> find(ServerPlayer player, Set<ResourceKey<Recipe<?>>> recipes) {
        return recipes.stream().map(player.level().getServer().getRecipeManager()::byKey).<RecipeHolder<?>>flatMap(Optional::stream).toList();
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/mixin/CraftingMenuMixin.java`:

```java
package io.github.chabelabela.evolutioncraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.chabelabela.evolutioncraft.crafting.Recipes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The crafting grid, also the one in the inventory, stays empty for something that the player's tribe doesn't know how to make. */
@Mixin(CraftingMenu.class)
abstract class CraftingMenuMixin {
    @WrapOperation(method = "slotChangedCraftingGrid", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/ResultContainer;setRecipeUsed(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/item/crafting/RecipeHolder;)Z"))
    private static boolean evolutioncraft$onlyWhatTheyCanMake(ResultContainer result, ServerPlayer player, RecipeHolder<?> recipe, Operation<Boolean> original) {
        return Recipes.canMake(player, recipe.id()) && original.call(result, player, recipe);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/mixin/InventoryMixin.java`:

```java
package io.github.chabelabela.evolutioncraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.chabelabela.evolutioncraft.crafting.StoneTool;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The recipe book leaves out everything that's damaged. Our tools are only a little more worn after crafting, so it may use them. */
@Mixin(Inventory.class)
abstract class InventoryMixin {
    @ModifyReturnValue(method = "isUsableForCrafting", at = @At("RETURN"))
    private static boolean evolutioncraft$wornToolsToo(boolean usable, ItemStack stack) {
        return usable || stack.getItem() instanceof StoneTool;
    }
}
```

`src/main/resources/evolutioncraft.mixins.json`:

```diff
@@ -4,6 +4,8 @@
   "compatibilityLevel": "JAVA_25",
   "mixins": [
+    "CraftingMenuMixin",
     "EntityTypeMixin",
     "GameRulesMixin",
+    "InventoryMixin",
     "OverworldBiomeBuilderMixin",
     "WorldDimensionsMixin"
```

- [x] **Step 8: See them pass**

Run: `./gradlew runGameTestServer`
Expected: `All 95 required tests passed`

- [x] **Step 9: Break it once**

| Change | Must fail |
|---|---|
| In `StoneTool`, `worn.getDamageValue() + 1` to `worn.getDamageValue()` | `made_in_the_hands/tools_wear_in_the_grid` |
| In `evolutioncraft.mixins.json`, take away `InventoryMixin` | `made_in_the_hands/the_recipe_book_takes_worn_tools_too` |
| In `Recipes.canMake`, return `true` | `made_in_the_hands/a_flint_spear_needs_the_idea_thought_through` |
| In `Recipes.fillRecipeBook`, take away the line with `resetRecipes` | `made_in_the_hands/the_recipe_book_shows_what_the_discoveries_open` |
| In `advancement/knowledge/cord.json`, `cord` to `thatch` | `made_in_the_hands/twisting_cord_is_a_discovery` |
| In `sharp_edge.json`, take away `evolutioncraft:thatch` | `made_in_the_hands/every_recipe_is_opened_by_one_discovery` |
| In `recipe/cord.json`, take away `show_notification` | `made_in_the_hands/no_recipe_announces_itself` |
| In `recipe/thatch_slab.json`, `"count": 4` to 2 | `made_in_the_hands/everything_in_the_spec_can_be_made` |

- [x] **Step 10: Commit**

```bash
git add -A && git commit -m "feat: make things in the hands, once the tribe knows how"
```

## Task 8: Felling trees

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/FellingTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/HandAxeItem.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/CraftingContent.java`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/FellingTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;

final class FellingTest {
    private static final BlockPos STUMP = new BlockPos(2, 1, 2);
    private static final BlockPos CUT = STUMP.above();
    private static final BlockPos BRANCH = CUT.offset(1, 2, 1);
    private static final BlockPos LEAVES = CUT.above(2);

    static void everyLogAboveTheCutComesDown(GameTestHelper helper) {
        ServerPlayer player = woodcutter(helper);
        growTree(helper);
        cut(helper, player);
        helper.assertBlockPresent(Blocks.OAK_LOG, STUMP);
        assertGone(helper, CUT, CUT.above(), BRANCH);
        helper.assertItemEntityCountIs(Items.OAK_LOG, CUT, 0, 3); // all at the foot of the tree, also from the branch
        helper.assertValueEqual(player.getMainHandItem().getDamageValue(), 3, "uses lost");
        Players.leaveAndSucceed(helper, player);
    }

    static void whatSomebodyBuiltStaysUp(GameTestHelper helper) {
        ServerPlayer player = woodcutter(helper);
        growTree(helper);
        helper.setBlock(LEAVES, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true)); // put there by a player
        cut(helper, player);
        assertGone(helper, CUT);
        helper.assertBlockPresent(Blocks.OAK_LOG, CUT.above());
        helper.assertValueEqual(player.getMainHandItem().getDamageValue(), 1, "uses lost");
        Players.leaveAndSucceed(helper, player);
    }

    static void aTreeOfAnotherKindStaysUp(GameTestHelper helper) {
        ServerPlayer player = woodcutter(helper);
        growTree(helper);
        helper.setBlock(BRANCH, Blocks.BIRCH_LOG);
        cut(helper, player);
        assertGone(helper, CUT, CUT.above());
        helper.assertBlockPresent(Blocks.BIRCH_LOG, BRANCH);
        Players.leaveAndSucceed(helper, player);
    }

    static void everyFurtherLogTakesAFifthLonger(GameTestHelper helper) {
        ServerPlayer player = woodcutter(helper);
        growTree(helper);
        float whole = speed(helper, player);
        helper.setBlock(LEAVES, Blocks.AIR);
        float single = speed(helper, player);
        helper.assertTrue(Math.abs(single / whole - 1.4F) < 0.001F, "Three logs take " + single / whole + " times as long as one");
        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.FLINT_FLAKE.toStack());
        helper.assertValueEqual(speed(helper, player), 0F, "speed with a flake");
        Players.leaveAndSucceed(helper, player);
    }

    private static float speed(GameTestHelper helper, ServerPlayer player) {
        return helper.getBlockState(CUT).getDestroyProgress(player, helper.getLevel(), helper.absolutePos(CUT));
    }

    static void atMost128FurtherLogsComeDown(GameTestHelper helper) {
        ServerPlayer player = woodcutter(helper);
        BlockPos top = new BlockPos(4, 8, 4);
        fill(helper, top, Blocks.OAK_LOG); // 6 layers of 25 above the cut
        helper.setBlock(STUMP.west(), Blocks.OAK_LEAVES);
        cut(helper, player);
        int left = 0;
        for (BlockPos pos : BlockPos.betweenClosed(CUT.offset(-2, 1, -2), top)) {
            left += helper.getBlockState(pos).is(Blocks.OAK_LOG) ? 1 : 0;
        }
        helper.assertValueEqual(left, 150 - 128, "logs that stayed up");
        helper.assertTrue(player.getMainHandItem().isEmpty(), "The axe is still whole after more logs than it has uses");
        fill(helper, top, Blocks.AIR); // it's higher than the area that's cleaned up between tests
        Players.leaveAndSucceed(helper, player);
    }

    private static void fill(GameTestHelper helper, BlockPos top, Block block) {
        BlockPos.betweenClosed(CUT.offset(-2, 0, -2), top).forEach(pos -> helper.setBlock(pos, block));
    }

    static void inCreativeModeOnlyOneLogGoes(GameTestHelper helper) {
        ServerPlayer player = woodcutter(helper);
        player.setGameMode(GameType.CREATIVE);
        growTree(helper);
        cut(helper, player);
        assertGone(helper, CUT);
        helper.assertBlockPresent(Blocks.OAK_LOG, CUT.above());
        Players.leaveAndSucceed(helper, player);
    }

    private static ServerPlayer woodcutter(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.HAND_AXE.toStack());
        return player;
    }

    /** A trunk of three logs with a slanting branch, and leaves that weren't put there by a player. */
    private static void growTree(GameTestHelper helper) {
        for (BlockPos pos : new BlockPos[] {STUMP, CUT, CUT.above(), BRANCH}) {
            helper.setBlock(pos, Blocks.OAK_LOG);
        }
        helper.setBlock(LEAVES, Blocks.OAK_LEAVES);
    }

    private static void cut(GameTestHelper helper, ServerPlayer player) {
        player.gameMode.destroyBlock(helper.absolutePos(CUT));
    }

    private static void assertGone(GameTestHelper helper, BlockPos... logs) {
        for (BlockPos log : logs) {
            helper.assertBlockPresent(Blocks.AIR, log);
        }
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -36,4 +36,5 @@
             ContentTest.class,
             DimensionsTest.class,
+            FellingTest.class,
             FlintCoreTest.class,
             GroundTest.class,
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:felling/*'`
Expected: `5 required tests failed`. `in_creative_mode_only_one_log_goes` passes already, because that's what Minecraft does by itself.

- [x] **Step 3: Fell trees**

Minecraft calls `mineBlock` just before it takes the block away, and only in survival mode. The search for logs starts from the block that's being cut, also on the player's own computer, because both sides have to agree on how long it takes.

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/HandAxeItem.java`:

```java
package io.github.chabelabela.evolutioncraft.crafting;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Fells trees: everything above the place where it cuts comes down with it. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class HandAxeItem extends StoneTool {
    private static final int MOST_LOGS = 128;
    /** How much longer it takes for every further log, compared to a single one. */
    private static final float LONGER_PER_LOG = 0.2F;

    HandAxeItem(Properties properties) {
        super(properties);
    }

    /** The logs that come down when this one is cut. None if no natural leaves grow on them, because then somebody has built with them. */
    static Set<BlockPos> logsAbove(BlockGetter level, BlockPos trunk) {
        BlockState log = level.getBlockState(trunk);
        Set<BlockPos> logs = new LinkedHashSet<>();
        if (!log.is(BlockTags.LOGS)) {
            return logs;
        }
        boolean grows = false;
        Deque<BlockPos> next = new ArrayDeque<>(List.of(trunk));
        while (!next.isEmpty()) {
            BlockPos from = next.remove();
            for (BlockPos pos : BlockPos.betweenClosed(from.offset(-1, -1, -1), from.offset(1, 1, 1))) {
                BlockState state = level.getBlockState(pos);
                if (state.is(log.getBlock()) && pos.getY() > trunk.getY() && logs.size() < MOST_LOGS && logs.add(pos.immutable())) {
                    next.add(pos.immutable());
                }
                grows |= state.getBlock() instanceof LeavesBlock && !state.getValue(LeavesBlock.PERSISTENT);
            }
        }
        return grows ? logs : Set.of();
    }

    @SubscribeEvent
    static void takeLongerForWholeTrees(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (player.getMainHandItem().getItem() instanceof HandAxeItem) {
            event.getPosition().ifPresent(pos -> event.setNewSpeed(event.getNewSpeed() / (1 + LONGER_PER_LOG * logsAbove(player.level(), pos).size())));
        }
    }

    // Minecraft asks this just before it takes the block away, and not at all in creative mode
    @Override
    public boolean mineBlock(ItemStack axe, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (level instanceof ServerLevel serverLevel) {
            Set<BlockPos> logs = logsAbove(level, pos);
            ItemStack tool = axe.copy();
            logs.forEach(log -> bringDown(serverLevel, log, pos, miner, tool));
            axe.hurtAndBreak(logs.size(), miner, EquipmentSlot.MAINHAND);
            if (!logs.isEmpty()) { // one deep crack for all of them, because so many normal sounds at once would be far too loud
                state.getSounds(level, pos, miner).breakSound().ifPresent(sound -> level.playSound(null, pos, sound, SoundSource.BLOCKS, 1, 0.5F));
            }
        }
        return super.mineBlock(axe, level, state, pos, miner);
    }

    /** Takes one log away. What it drops lands at the foot of the tree. */
    private static void bringDown(ServerLevel level, BlockPos log, BlockPos foot, LivingEntity miner, ItemStack axe) {
        BlockState state = level.getBlockState(log);
        Block.getDrops(state, level, log, null, miner, axe).forEach(drop -> Block.popResource(level, foot, drop));
        level.removeBlock(log, false);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), log.getX() + 0.5, log.getY() + 0.5, log.getZ() + 0.5, 12, 0.25, 0.25, 0.25, 0.05);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/CraftingContent.java`:

```diff
@@ -3,4 +3,5 @@
 import com.mojang.serialization.Codec;
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
+import java.util.List;
 import java.util.Map;
 import java.util.function.Supplier;
@@ -19,4 +20,5 @@
 import net.minecraft.world.item.ToolMaterial;
 import net.minecraft.world.item.component.ItemAttributeModifiers;
+import net.minecraft.world.item.component.Tool;
 import net.minecraft.world.item.component.Weapon;
 import net.minecraft.world.level.block.Block;
@@ -60,5 +62,7 @@
     // Tools
     public static final DeferredItem<Item> FLINT_FLAKE = ITEMS.registerItem("flint_flake", FlintFlakeItem::new, () -> tool(20, 2, 2));
-    public static final DeferredItem<Item> HAND_AXE = ITEMS.registerItem("hand_axe", StoneTool::new, () -> tool(60, 4, 1.2));
+    public static final DeferredItem<Item> HAND_AXE = ITEMS.registerItem("hand_axe", HandAxeItem::new, () -> tool(60, 4, 1.2)
+            .delayedComponent(DataComponents.TOOL, context -> new Tool(
+                    List.of(Tool.Rule.minesAndDrops(context.getOrThrow(BlockTags.MINEABLE_WITH_AXE), 2)), 1, 1, true)));
     public static final DeferredItem<Item> SCRAPER = ITEMS.registerItem("scraper", StoneTool::new, () -> tool(30, 1, 2));
     public static final DeferredItem<Item> SPEAR_POINT = ITEMS.registerSimpleItem("spear_point");
```

- [x] **Step 4: See them pass**

Run: `./gradlew runGameTestServer`
Expected: `All 101 required tests passed`

- [x] **Step 5: Break it once**

| Change in `HandAxeItem` | Must fail |
|---|---|
| `MOST_LOGS = 128` to 64 | `felling/at_most128_further_logs_come_down` |
| `LONGER_PER_LOG = 0.2F` to 0.1F | `felling/every_further_log_takes_a_fifth_longer` |
| In `logsAbove`, take away `&& !state.getValue(LeavesBlock.PERSISTENT)` | `felling/what_somebody_built_stays_up` |
| In `logsAbove`, `state.is(log.getBlock())` to `state.is(BlockTags.LOGS)` | `felling/a_tree_of_another_kind_stays_up` |
| In `logsAbove`, take away `&& pos.getY() > trunk.getY()` | `felling/every_log_above_the_cut_comes_down` |
| In `mineBlock`, take away `axe.hurtAndBreak(logs.size(), …)` | `felling/every_log_above_the_cut_comes_down` |
| In `bringDown`, `popResource(level, foot, drop)` to `popResource(level, log, drop)` | `felling/every_log_above_the_cut_comes_down` |

- [x] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: fell trees with a hand axe"
```

## Task 9: What the player sees

Tests in the game can't see the screen, so this part is checked with pictures.

**Files:**
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/client/ScenePlayer.java`, `tools/play.sh`
- Create: `tools/scenes/first-hour.txt`, `flint.txt`, `mastering.txt`, `stone-tools.txt`, `felling.txt`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/client/FlintCoreRenderer.java`, `HowTo.java`, `ShortLine.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/client/ChronicleContent.java`, `ChronicleScreen.java`, `OpenChronicle.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/mixin/HudAccessor.java`, `src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Discovery.java`
- Modify: `src/main/resources/assets/evolutioncraft/lang/en_us.json`

- [x] **Step 1: Let scenes keep a key down, and click with the right button**

A light strike needs two keys at once. And in the inventory, the right button puts down one item of a stack.

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/client/ScenePlayer.java`:

```diff
@@ -128,4 +128,5 @@
                     minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
                 }
+                minecraft.getWindow().setWindowed(1280, 720); // the scene before may have changed it, and every mouse step counts on this size
                 worlds++;
                 var settings = new LevelSettings(world(), GameType.byName(words[2]), LevelSettings.DifficultySettings.DEFAULT, true, WorldDataConfiguration.DEFAULT);
@@ -153,4 +154,8 @@
                 pause = (int) (Float.parseFloat(words[2]) * 20);
             }
+            case "down", "up" -> {
+                KeyMapping.get("key." + words[1]).setDown(words[0].equals("down"));
+                pause = 3; // the server has to hear of it too
+            }
             case "press" -> {
                 int scancode = InputConstants.getKey("key.keyboard." + words[1]).getValue();
@@ -164,6 +169,7 @@
             }
             case "click" -> {
-                minecraft.mouseHandler.onButton(minecraft.getWindow().handle(), new MouseButtonInfo(1, 0), 1);
-                minecraft.mouseHandler.onButton(minecraft.getWindow().handle(), new MouseButtonInfo(1, 0), 0);
+                var button = new MouseButtonInfo(words.length > 1 && words[1].equals("right") ? InputConstants.MOUSE_BUTTON_RIGHT : InputConstants.MOUSE_BUTTON_LEFT, 0);
+                minecraft.mouseHandler.onButton(minecraft.getWindow().handle(), button, 1);
+                minecraft.mouseHandler.onButton(minecraft.getWindow().handle(), button, 0);
             }
             case "window" -> {
```

`tools/play.sh`:

```diff
@@ -12,8 +12,11 @@
 #   hold attack 3      hold a key for 3 seconds: attack, use, forward, sneak, jump, inventory, ...
 #   hold use 0.1       one right-click. From 0.2 seconds on, Minecraft clicks again and again
+#   down sneak         press a key and keep it down, for example while other keys are held
+#   up sneak           let it go again
 #   press j            press a key once: j, e, escape, tab, right, enter, ... This also works while a screen is open
 #   mouse 640 360      move the mouse to this point of the picture, while a screen is open
 #   click              click with the left mouse button there
-#   window 640 480     change the size of the window
+#   click right        the same with the right button, which puts down only one item of a stack
+#   window 640 480     change the size of the window. The next world starts with 1280 by 720 again
 #   /time set noon     any command. If it changes something you want to see, put a wait after it
 #   shot name          save a picture as name.png
```

- [x] **Step 2: Write five scenes**

Animals push the player, and then every look misses, so each scene sends them away first. The looks aim at single cells of the stone and were worked out for a player who stands in the middle of the block next to it. The first scene plays everything one after the other, with nothing given by command. The others look closer at one thing each.

`tools/scenes/first-hour.txt`:

```text
# The first hour as the README tells it, from picking up a flint to the flint spear. No item is given by command
world 1 survival
wait 5
/gamerule send_command_feedback false
/gamerule spawn_mobs false
/kill @e[type=!player]
/time set noon
# Always the same place. Flints lie a little to one side, how far depends on the place, and new worlds don't always start at the same one
/execute positioned 171 0 159 positioned over motion_blocking_no_leaves align xyz run tp @s ~0.5 ~ ~0.5 180 56
wait 1
/fill ~-8 ~-1 ~-8 ~8 ~-1 ~8 grass_block
/fill ~-8 ~ ~-8 ~8 ~9 ~8 air
wait 1
# A stone and two flints
/setblock ~ ~ ~-1 evolutioncraft:loose_stone
wait 1
hold use 0.1
/setblock ~ ~ ~-1 evolutioncraft:loose_flint
wait 1
hold use 0.1
/setblock ~ ~ ~-1 evolutioncraft:loose_flint
wait 1
hold use 0.1
wait 1
shot hour-1-picked-up
# A hand axe, with a look at its shape after the first strike
hold hotbar.2 0.1
down sneak
look 180 48.9
hold use 0.1
up sneak
hold hotbar.1 0.1
down sneak
look 172.6 40.5
hold use 0.1
up sneak
press j
wait 1
mouse 370 130
click
wait 1
shot hour-2-chronicle
press escape
down sneak
look 187.4 40.5
hold use 0.1
up sneak
look 162.4 51.3
hold use 0.1
look 197.6 51.3
hold use 0.1
down sneak
look 159.3 48.3
hold use 0.1
up sneak
hold hotbar.9 0.1
look 180 56.2
wait 1
hold use 0.1
wait 1
shot hour-3-hand-axe
# Fibre from grass at the player's feet, so that none of it falls out of reach
hold hotbar.3 0.1
look 180 90
/setblock ~ ~ ~ short_grass
wait 1
hold attack 0.1
/setblock ~ ~ ~ short_grass
wait 1
hold attack 0.1
/setblock ~ ~ ~ short_grass
wait 1
hold attack 0.1
wait 1
# Cord: pick the fibres up, put one into each of three places, and the rest back
press e
wait 1
mouse 676 494
click
mouse 676 246
click right
mouse 712 246
click right
mouse 676 282
click right
mouse 676 494
click
wait 1
shot hour-4-cord
mouse 788 266
click
mouse 712 494
click
# Put a flake away. They don't stack, and the spear point needs an empty hand later
mouse 604 494
click
mouse 496 378
click
press escape
wait 1
# A spear point from the second flint
hold hotbar.2 0.1
down sneak
look 180 48.9
hold use 0.1
up sneak
hold hotbar.1 0.1
down sneak
look 172.6 40.5
hold use 0.1
look 187.4 40.5
hold use 0.1
up sneak
look 170.7 50.1
hold use 0.1
look 197.6 51.3
hold use 0.1
look 159.3 55.7
hold use 0.1
look 202.8 58.1
hold use 0.1
look 163.6 60.9
hold use 0.1
hold hotbar.9 0.1
look 180 56.2
wait 1
shot hour-5-spear-point
hold use 0.1
wait 1
# The two commands that stand in for the fire
/evolutioncraft tell
/evolutioncraft think evolutioncraft:bound_stone 6
# A tree. Its logs lie around the stump, so jump over it
/fill ~ ~ ~-4 ~ ~5 ~-4 oak_log
/fill ~-2 ~3 ~-6 ~2 ~4 ~-2 oak_leaves[distance=1] keep
/fill ~-1 ~5 ~-5 ~1 ~6 ~-3 oak_leaves[distance=1] keep
hold hotbar.5 0.1
look 180 0
wait 1
hold attack 4.5
down jump
hold forward 1.5
up jump
wait 2
shot hour-6-logs
# Sticks and then the spear, with the recipe book
press e
wait 1
mouse 692 334
click
wait 1
mouse 466 330
click
wait 1
shot hour-7-sticks
mouse 942 266
click
mouse 758 378
click
mouse 366 280
click
wait 1
shot hour-8-spear
mouse 942 266
click
mouse 938 494
click
press escape
hold hotbar.9 0.1
wait 1
shot hour-9-spear-in-hand
press j
wait 1
shot hour-10-chronicle
```

`tools/scenes/flint.txt`:

```text
# Shaping the first flint into a hand axe
world 1 survival
wait 5
/gamerule send_command_feedback false
/gamerule spawn_mobs false
/kill @e[type=!player]
/time set noon
/fill ~-8 ~-1 ~-8 ~8 ~-1 ~8 grass_block
/fill ~-8 ~ ~-8 ~8 ~9 ~8 air
wait 1
/execute at @s align xyz run tp @s ~0.5 ~ ~0.5 180 56
/item replace entity @s hotbar.0 with flint 5
/item replace entity @s hotbar.1 with evolutioncraft:loose_stone
wait 1
hold hotbar.1 0.1
wait 1
shot flint-1-line
down sneak
look 180 48.9
hold use 0.1
up sneak
wait 1
shot flint-2-put-down
# Where a strike would break something off: normal, then light
hold hotbar.2 0.1
look 162.4 51.3
wait 1
shot flint-3-aim
down sneak
look 172.6 40.5
wait 1
shot flint-4-aim-light
# The looks aim at the cells of a hand axe that need the fewest strikes
hold use 0.1
wait 1
shot flint-5-first-strike
up sneak
down sneak
look 187.4 40.5
hold use 0.1
up sneak
look 162.4 51.3
hold use 0.1
look 197.6 51.3
hold use 0.1
down sneak
look 159.3 48.3
hold use 0.1
up sneak
look 180 56.2
wait 1
shot flint-6-finished
hold hotbar.9 0.1
wait 3
shot flint-7-take-line
hold use 0.1
wait 1
shot flint-8-hand-axe
```

`tools/scenes/mastering.txt`:

```text
# The outline of a shape that the tribe has made before, and finishing one by holding the button
world 1 survival
wait 5
/gamerule send_command_feedback false
/gamerule spawn_mobs false
/kill @e[type=!player]
/time set noon
/fill ~-8 ~-1 ~-8 ~8 ~-1 ~8 grass_block
/fill ~-8 ~ ~-8 ~8 ~9 ~8 air
wait 1
/execute at @s align xyz run tp @s ~0.5 ~ ~0.5 180 56
/item replace entity @s hotbar.0 with flint 5
/item replace entity @s hotbar.1 with evolutioncraft:loose_stone
wait 1
press j # so that it stops saying which key opens the Chronicle
wait 1
press escape
# The first hand axe
hold hotbar.1 0.1
down sneak
look 180 48.9
hold use 0.1
up sneak
hold hotbar.2 0.1
down sneak
look 172.6 40.5
hold use 0.1
look 187.4 40.5
hold use 0.1
up sneak
look 162.4 51.3
hold use 0.1
look 197.6 51.3
hold use 0.1
down sneak
look 159.3 48.3
hold use 0.1
up sneak
hold hotbar.9 0.1
look 180 56.2
wait 1
hold use 0.1
/clear @s evolutioncraft:flint_flake
# The second hand axe
hold hotbar.1 0.1
down sneak
look 180 48.9
hold use 0.1
up sneak
hold hotbar.9 0.1
look 180 56.2
wait 1
shot mastering-1-outline-line
hold use 0.1
wait 1
shot mastering-2-outline
hold hotbar.2 0.1
down sneak
look 172.6 40.5
hold use 0.1
look 187.4 40.5
hold use 0.1
up sneak
look 162.4 51.3
hold use 0.1
look 197.6 51.3
hold use 0.1
down sneak
look 159.3 48.3
hold use 0.1
up sneak
hold hotbar.9 0.1
look 180 56.2
wait 1
hold use 0.1
/clear @s evolutioncraft:flint_flake
# The third hand axe
hold hotbar.1 0.1
down sneak
look 180 48.9
hold use 0.1
up sneak
hold hotbar.9 0.1
look 180 56.2
wait 1
hold use 0.1
wait 1
hold hotbar.2 0.1
down sneak
look 172.6 40.5
hold use 0.1
look 187.4 40.5
hold use 0.1
up sneak
look 162.4 51.3
hold use 0.1
look 197.6 51.3
hold use 0.1
down sneak
look 159.3 48.3
hold use 0.1
up sneak
hold hotbar.9 0.1
look 180 56.2
wait 1
shot mastering-3-finished-with-outline
hold use 0.1
/clear @s evolutioncraft:flint_flake
# Now the tribe has mastered it, so holding the button is enough
hold hotbar.1 0.1
down sneak
look 180 48.9
hold use 0.1
up sneak
hold hotbar.9 0.1
look 180 56.2
hold use 0.1
hold hotbar.2 0.1
wait 3
shot mastering-4-hold-line
hold use 1
shot mastering-5-holding
hold use 2.5
wait 1
shot mastering-6-held
```

`tools/scenes/stone-tools.txt`:

```text
# The shapes in the Chronicle, the first tools in the hand, and what the inventory says about them
world 1 survival
wait 5
/gamerule send_command_feedback false
/gamerule spawn_mobs false
/kill @e[type=!player]
/time set noon
/fill ~-8 ~-1 ~-8 ~8 ~-1 ~8 grass_block
/fill ~-8 ~ ~-8 ~8 ~9 ~8 air
wait 1
/execute at @s align xyz run tp @s ~0.5 ~ ~0.5 180 56
/evolutioncraft learn evolutioncraft:sharp_edge
wait 1
press j
wait 1
mouse 372 137 # the hint for Hand Axe
click
wait 1
shot tools-1-chronicle-hand-axe
press escape
/item replace entity @s hotbar.0 with evolutioncraft:flint_flake
/item replace entity @s hotbar.1 with evolutioncraft:hand_axe
/item replace entity @s hotbar.2 with evolutioncraft:flint_spear
/item replace entity @s hotbar.3 with evolutioncraft:scraper
/item replace entity @s hotbar.4 with evolutioncraft:cord 4
/item replace entity @s hotbar.5 with flint 3
/item replace entity @s hotbar.6 with evolutioncraft:loose_stone
/item replace entity @s hotbar.7 with evolutioncraft:spear_point
/item replace entity @s hotbar.8 with evolutioncraft:thatch 16
/item replace entity @s inventory.0 with evolutioncraft:plant_fibre 12
/item replace entity @s inventory.1 with evolutioncraft:basket
/item replace entity @s inventory.2 with evolutioncraft:thatch_slab 4
/item replace entity @s inventory.3 with evolutioncraft:thatch_stairs 4
/item replace entity @s inventory.4 with oak_log 2
/item replace entity @s inventory.5 with stick 5
/setblock ~ ~ ~-2 short_grass
/setblock ~1 ~ ~-2 short_grass
/setblock ~-1 ~ ~-2 fern
hold hotbar.1 0.1
look 180 35
wait 1
shot tools-2-flake-and-grass
hold attack 0.1
wait 1
shot tools-3-grass-cut
hold hotbar.2 0.1
wait 1
shot tools-4-hand-axe
hold hotbar.3 0.1
wait 1
shot tools-5-spear
# From the front, the fibre on the ground would float between the camera and the player
/kill @e[type=item]
press f5
press f5
wait 1
shot tools-6-spear-from-the-front
hold hotbar.2 0.1
wait 1
shot tools-7-hand-axe-from-the-front
press f5
# What the inventory says
press e
wait 1
mouse 676 494 # flint
wait 1
shot tools-8-inventory-flint
mouse 712 494
wait 1
shot tools-9-inventory-loose-stone
mouse 568 494
wait 1
shot tools-10-inventory-spear
mouse 532 494
wait 1
shot tools-11-inventory-hand-axe
press escape
/evolutioncraft learn evolutioncraft:hand_axe
/evolutioncraft learn evolutioncraft:cord
/evolutioncraft learn evolutioncraft:carried_fire
wait 1
press j
wait 1
mouse 528 272 # the hint for Bound Stone
click
wait 1
shot tools-12-chronicle-spear-point
mouse 660 262 # the hint for Hides
click
wait 1
shot tools-13-chronicle-scraper
window 640 480
wait 1
shot tools-14-chronicle-small
```

`tools/scenes/felling.txt`:

```text
# A tree comes down, and what's made of its wood and of grass
world 1 survival
wait 5
/gamerule send_command_feedback false
/gamerule spawn_mobs false
/kill @e[type=!player]
/time set noon
/fill ~-8 ~-1 ~-8 ~8 ~-1 ~8 grass_block
/fill ~-8 ~ ~-8 ~8 ~9 ~8 air
wait 1
/execute at @s align xyz run tp @s ~0.5 ~ ~0.5 180 0
/evolutioncraft learn everything
/item replace entity @s hotbar.0 with evolutioncraft:hand_axe
/fill ~ ~ ~-4 ~ ~5 ~-4 oak_log
/fill ~-2 ~3 ~-6 ~2 ~4 ~-2 oak_leaves[distance=1] keep
/fill ~-1 ~5 ~-5 ~1 ~6 ~-3 oak_leaves[distance=1] keep
press j # once, so that the line about it goes away
wait 1
press escape
wait 2
shot felling-1-tree
hold attack 1.5
shot felling-2-cutting
hold attack 3
look 180 20
wait 1
shot felling-3-down
# A small hut
/fill ~-8 ~ ~-8 ~8 ~9 ~8 air
/kill @e[type=item]
/fill ~-2 ~ ~-5 ~2 ~1 ~-3 evolutioncraft:thatch hollow
/fill ~ ~ ~-3 ~ ~1 ~-3 air
/fill ~-2 ~2 ~-3 ~2 ~2 ~-3 evolutioncraft:thatch_stairs[facing=north]
/fill ~-2 ~2 ~-5 ~2 ~2 ~-5 evolutioncraft:thatch_stairs[facing=south]
/fill ~-2 ~2 ~-4 ~2 ~2 ~-4 evolutioncraft:thatch
/fill ~-2 ~3 ~-4 ~2 ~3 ~-4 evolutioncraft:thatch_slab
/setblock ~-2 ~ ~-1 straw_bed[part=foot,facing=west]
/setblock ~-3 ~ ~-1 straw_bed[part=head,facing=west]
/setblock ~1 ~ ~-2 evolutioncraft:basket
/execute at @s run tp @s ~ ~ ~2 180 10
wait 1
shot felling-4-hut
/setblock ~ ~ ~-2 evolutioncraft:basket
look 180 40
wait 1
shot felling-5-basket
hold use 0.1
wait 1
shot felling-6-basket-open
press escape
wait 1
# The recipe book knows what the tribe can make
/item replace entity @s inventory.0 with evolutioncraft:plant_fibre 12
/item replace entity @s inventory.1 with oak_log 2
/item replace entity @s inventory.2 with stick 5
/item replace entity @s inventory.3 with evolutioncraft:cord 4
/item replace entity @s inventory.4 with evolutioncraft:spear_point
wait 1
press e
wait 1
mouse 692 334 # the recipe book
click
wait 1
shot felling-7-recipe-book
```

- [x] **Step 3: Draw the flint**

`src/main/java/io/github/chabelabela/evolutioncraft/client/FlintCoreRenderer.java`:

```java
package io.github.chabelabela.evolutioncraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.crafting.Cells;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.crafting.FlintCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jspecify.annotations.Nullable;

/** Draws the flint on the ground. What's about to break off lights up, a finished tool glows, and an outline is drawn on top. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class FlintCoreRenderer implements BlockEntityRenderer<FlintCore, FlintCoreRenderer.State> {
    private static final Identifier TEXTURE = EvolutionCraft.id("textures/entity/flint_core.png");
    private static final RenderType STONE = RenderTypes.entityCutout(TEXTURE);
    private static final RenderType LIGHT = RenderTypes.entityTranslucentEmissive(TEXTURE);
    private static final float TEXTURE_SIZE = 32;
    /** In pixels of the texture: how big a cell is, and where the other parts of the picture begin. */
    private static final int CELL = 2;
    private static final int BRIGHT = 16;
    private static final int CRUST = 16;
    private static final int FRESH = 20;
    private static final int WHITE = 24;
    /** In pixels of the world: how wide the line of an outline is, and how far it lies above the stone. */
    private static final double LINE = 0.3;
    private static final double ABOVE = 0.03;
    private static final int OUTLINE = 0xFFE08A3C;
    private static final int PLAIN = 0xFFFFFFFF;
    private static final int GLOW_TICKS = 40;

    @SubscribeEvent
    static void register(RegisterEvent event) {
        BlockEntityRendererProvider<FlintCore, State> provider = context -> new FlintCoreRenderer();
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, EvolutionCraft.id("flint_core"), () -> provider);
    }

    static final class State extends BlockEntityRenderState {
        private Cells cells = Cells.NONE;
        private Cells lit = Cells.NONE;
        private Cells outline = Cells.NONE;
        private int glow;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FlintCore core, State state, float partialTicks, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(core, state, partialTicks, camera, breakProgress);
        state.cells = core.cells();
        state.outline = core.outline() == null ? Cells.NONE : core.outline().cells();
        state.lit = aboutToBreak(core);
        state.glow = 0;
        if (core.finished().isPresent()) {
            double beat = Math.sin((core.getLevel().getGameTime() % GLOW_TICKS + partialTicks) * 2 * Math.PI / GLOW_TICKS);
            state.glow = ARGB.white((float) (0.5 + 0.35 * beat));
        }
    }

    /** What the next click would break off. */
    private static Cells aboutToBreak(FlintCore core) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.hitResult instanceof BlockHitResult hit) || !hit.getBlockPos().equals(core.getBlockPos())) {
            return Cells.NONE;
        }
        Player player = minecraft.player;
        boolean emptyHandGoesFirst = player.getMainHandItem().isEmpty() && core.hasSomethingForAnEmptyHand(player);
        boolean strikes = player.getMainHandItem().is(CraftingContent.LOOSE_STONE)
                || player.getOffhandItem().is(CraftingContent.LOOSE_STONE) && !emptyHandGoesFirst;
        return strikes ? core.aim(player, hit.getLocation(), hit.getDirection()) : Cells.NONE;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(FlintCore.MARGIN / 16, 0, FlintCore.MARGIN / 16);
        poseStack.scale(1 / 16F, 1 / 16F, 1 / 16F); // from here on in pixels
        collector.submitCustomGeometry(poseStack, STONE, (pose, buffer) -> {
            draw(state.cells, state.cells, false, new Quad(pose, buffer, state.lightCoords, PLAIN));
            outline(state.outline, new Quad(pose, buffer, LightCoordsUtil.FULL_BRIGHT, OUTLINE));
        });
        if (state.glow != 0 || state.lit.count() > 0) {
            collector.submitCustomGeometry(poseStack, LIGHT, (pose, buffer) -> {
                draw(state.cells, state.glow == 0 ? Cells.NONE : state.cells, true, new Quad(pose, buffer, LightCoordsUtil.FULL_BRIGHT, state.glow));
                draw(state.cells, state.lit, true, new Quad(pose, buffer, LightCoordsUtil.FULL_BRIGHT, PLAIN));
            });
        }
        poseStack.popPose();
    }

    /** Draws some of the stone's cells: the top of each, and the sides that don't touch another cell. */
    private static void draw(Cells stone, Cells some, boolean bright, Quad quad) {
        for (int y = 0; y < Cells.SIZE; y++) {
            for (int x = 0; x < Cells.SIZE; x++) {
                if (some.has(x, y)) {
                    double left = x * FlintCore.CELL;
                    double top = y * FlintCore.CELL;
                    quad.flat(left, top, left + FlintCore.CELL, top + FlintCore.CELL, FlintCore.HEIGHT, x * CELL + (bright ? BRIGHT : 0), y * CELL, CELL);
                    for (Direction side : Direction.Plane.HORIZONTAL) {
                        if (!stone.has(x + side.getStepX(), y + side.getStepZ())) {
                            int along = (side.getAxis() == Direction.Axis.X ? y : x) * CELL;
                            boolean crust = !Cells.STONE.has(x + side.getStepX(), y + side.getStepZ());
                            quad.side(left, top, side, along + (bright ? BRIGHT : 0), bright ? 0 : crust ? CRUST : FRESH);
                        }
                    }
                }
            }
        }
    }

    /** A line on every side of a cell where the shape ends. */
    private static void outline(Cells shape, Quad quad) {
        double height = FlintCore.HEIGHT + ABOVE;
        for (int y = 0; y < Cells.SIZE; y++) {
            for (int x = 0; x < Cells.SIZE; x++) {
                double left = x * FlintCore.CELL;
                double top = y * FlintCore.CELL;
                double right = left + FlintCore.CELL;
                double bottom = top + FlintCore.CELL;
                if (shape.has(x, y) && !shape.has(x - 1, y)) {
                    quad.flat(left, top, left + LINE, bottom, height, WHITE, WHITE, 1);
                }
                if (shape.has(x, y) && !shape.has(x + 1, y)) {
                    quad.flat(right - LINE, top, right, bottom, height, WHITE, WHITE, 1);
                }
                if (shape.has(x, y) && !shape.has(x, y - 1)) {
                    quad.flat(left, top, right, top + LINE, height, WHITE, WHITE, 1);
                }
                if (shape.has(x, y) && !shape.has(x, y + 1)) {
                    quad.flat(left, bottom - LINE, right, bottom, height, WHITE, WHITE, 1);
                }
            }
        }
    }

    private record Quad(PoseStack.Pose pose, VertexConsumer buffer, int light, int colour) {
        void flat(double left, double top, double right, double bottom, double height, int u, int v, int size) {
            this.corner(left, height, top, u, v, Direction.UP);
            this.corner(left, height, bottom, u, v + size, Direction.UP);
            this.corner(right, height, bottom, u + size, v + size, Direction.UP);
            this.corner(right, height, top, u + size, v, Direction.UP);
        }

        void side(double left, double top, Direction side, int u, int v) {
            double half = FlintCore.CELL / 2;
            // The two ends of this side, seen from outside: first the left one, then the right one
            Direction toTheRight = side.getCounterClockWise();
            double x = left + half + side.getStepX() * half;
            double z = top + half + side.getStepZ() * half;
            double dx = toTheRight.getStepX() * half;
            double dz = toTheRight.getStepZ() * half;
            this.corner(x - dx, FlintCore.HEIGHT, z - dz, u, v, side);
            this.corner(x - dx, 0, z - dz, u, v + CELL, side);
            this.corner(x + dx, 0, z + dz, u + CELL, v + CELL, side);
            this.corner(x + dx, FlintCore.HEIGHT, z + dz, u + CELL, v, side);
        }

        private void corner(double x, double y, double z, int u, int v, Direction normal) {
            this.buffer.addVertex(this.pose, (float) x, (float) y, (float) z).setColor(this.colour).setUv(u / TEXTURE_SIZE, v / TEXTURE_SIZE)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(this.light)
                    .setNormal(this.pose, normal.getStepX(), normal.getStepY(), normal.getStepZ());
        }
    }
}
```

- [x] **Step 4: Draw the shapes in the Chronicle**

`src/main/java/io/github/chabelabela/evolutioncraft/client/ChronicleContent.java`:

```diff
@@ -1,4 +1,6 @@
 package io.github.chabelabela.evolutioncraft.client;
 
+import io.github.chabelabela.evolutioncraft.crafting.Cells;
+import io.github.chabelabela.evolutioncraft.crafting.KnappingShape;
 import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
 import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
@@ -23,5 +25,5 @@
         List<Entry> entries = player.registryAccess().lookupOrThrow(Discovery.REGISTRY).listElements()
                 .map(discovery -> new Entry(discovery.key(), discovery.value(), knowledge.state(discovery.key()),
-                        knowledge.tribe().ideas().getOrDefault(discovery.key(), 0)))
+                        knowledge.tribe().ideas().getOrDefault(discovery.key(), 0), shapes(player, discovery.key())))
                 .filter(entry -> entry.state != DiscoveryState.HIDDEN)
                 .sorted(Comparator.comparingInt(entry -> entry.discovery.place()))
@@ -30,4 +32,11 @@
     }
 
+    private static List<Cells> shapes(Player player, ResourceKey<Discovery> discovery) {
+        return player.registryAccess().lookupOrThrow(KnappingShape.REGISTRY).stream()
+                .filter(shape -> shape.drawnAt().equals(discovery))
+                .map(KnappingShape::cells)
+                .toList();
+    }
+
     /** The line at the bottom: what the tribe still needs to end the age. */
     Component needed() {
@@ -56,6 +65,6 @@
     }
 
-    /** A discovery as it looks to this player. */
-    record Entry(ResourceKey<Discovery> key, Discovery discovery, DiscoveryState state, int thoughts) {
+    /** A discovery as it looks to this player, and the shapes of stone that are drawn next to its words. */
+    record Entry(ResourceKey<Discovery> key, Discovery discovery, DiscoveryState state, int thoughts, List<Cells> shapes) {
         /** Nothing for a hint, because the name comes with the discovery, and nothing for the first and the last page. */
         @Nullable Component title() {
```

`src/main/java/io/github/chabelabela/evolutioncraft/client/ChronicleScreen.java`:

```diff
@@ -3,4 +3,5 @@
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
 import io.github.chabelabela.evolutioncraft.client.ChronicleContent.Entry;
+import io.github.chabelabela.evolutioncraft.crafting.Cells;
 import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
 import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
@@ -116,8 +117,24 @@
                 graphics.fill(x, y, x + 3, y + 12, i < entry.thoughts() ? RED : FAINT_CHARCOAL);
             }
+            y += 20;
+        }
+        int cell = Math.clamp((this.neededY - 6 - y) / Cells.SIZE, 1, 6);
+        for (int i = 0; i < entry.shapes().size(); i++) {
+            drawShape(graphics, entry.shapes().get(i), this.wordsX + i * (Cells.SIZE + 1) * cell, y, cell);
         }
         graphics.textWithWordWrap(this.font, this.content.needed(), this.margin, this.neededY, this.width - 2 * this.margin, CHARCOAL, false);
     }
 
+    /** What has to be left of a stone, and behind it the whole stone. */
+    private static void drawShape(GuiGraphicsExtractor graphics, Cells shape, int left, int top, int cell) {
+        for (int y = 0; y < Cells.SIZE; y++) {
+            for (int x = 0; x < Cells.SIZE; x++) {
+                if (Cells.STONE.has(x, y)) {
+                    graphics.fill(left + x * cell, top + y * cell, left + (x + 1) * cell, top + (y + 1) * cell, shape.has(x, y) ? CHARCOAL : FAINT_CHARCOAL);
+                }
+            }
+        }
+    }
+
     @Override
     public boolean keyPressed(KeyEvent event) {
```

- [x] **Step 5: Say which button does what**

There's only room for one short line. So `ShortLine` decides which one, and `OpenChronicle` only says what its own would be. What matters right now goes first.

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -87,4 +87,10 @@
   "knowledge.evolutioncraft.not_the_first.page": "We thought that we were the first.",
   "message.evolutioncraft.discovered": "%s: new in your Chronicle (%s)",
+  "message.evolutioncraft.how.cut": "%s with a flint flake: cut the grass",
+  "message.evolutioncraft.how.finish": "Hold %s to finish it",
+  "message.evolutioncraft.how.outline": "%s with an empty hand: show the shape",
+  "message.evolutioncraft.how.put_down": "%s + %s on the ground: put the flint down",
+  "message.evolutioncraft.how.strike": "%s with a loose stone: strike the flint",
+  "message.evolutioncraft.how.take": "%s with an empty hand: pick up the finished tool",
   "message.evolutioncraft.open_chronicle": "Press %s to open your Chronicle",
   "message.evolutioncraft.other_world": "This world wasn't made for Evolution Craft. Please open it without the mod.",
@@ -97,4 +103,11 @@
   "screen.evolutioncraft.chronicle.needed.members": "%s more members",
   "screen.evolutioncraft.chronicle.told": "We think about it in the evening, at the fire.",
-  "screen.evolutioncraft.chronicle.yours": "Only I know this. If I die, it is gone. I will tell it at the fire."
+  "screen.evolutioncraft.chronicle.yours": "Only I know this. If I die, it is gone. I will tell it at the fire.",
+  "tooltip.evolutioncraft.flint": "%s + %s on the ground: put it down",
+  "tooltip.evolutioncraft.flint_flake": "%s on grass: cut fibre",
+  "tooltip.evolutioncraft.hand_axe": "%s on a trunk: fell the tree",
+  "tooltip.evolutioncraft.loose_stone": "%s on a flint on the ground: strike it",
+  "tooltip.evolutioncraft.loose_stone.light": "%s + %s: strike it lightly",
+  "tooltip.evolutioncraft.spear.charge": "Hold %s: charge",
+  "tooltip.evolutioncraft.spear.jab": "%s: jab"
 }
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Discovery.java`:

```diff
@@ -30,4 +30,5 @@
 
     public static final ResourceKey<Discovery> SHARP_EDGE = ResourceKey.create(REGISTRY, EvolutionCraft.id("sharp_edge"));
+    public static final ResourceKey<Discovery> CORD = ResourceKey.create(REGISTRY, EvolutionCraft.id("cord"));
     public static final ResourceKey<Discovery> HANDS_ON_THE_WALL = ResourceKey.create(REGISTRY, EvolutionCraft.id("hands_on_the_wall"));
 
```

`src/main/java/io/github/chabelabela/evolutioncraft/client/HowTo.java`:

```java
package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.crafting.FlintCore;
import io.github.chabelabela.evolutioncraft.crafting.ShapesMade;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.knowledge.PlayerKnowledge;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.jspecify.annotations.Nullable;

/** Which button does what. The Chronicle only hints, so this says it plainly: in the tooltips, and above the hotbar the first time it matters. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class HowTo {
    private static final Component USE = Component.keybind("key.use");
    private static final Component ATTACK = Component.keybind("key.attack");
    private static final Component SNEAK = Component.keybind("key.sneak");

    private HowTo() {
    }

    @SubscribeEvent
    static void addToTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.is(Items.FLINT)) {
            add(event, "flint", SNEAK, USE);
        } else if (stack.is(CraftingContent.LOOSE_STONE)) {
            add(event, "loose_stone.light", SNEAK, USE);
            add(event, "loose_stone", USE);
        } else if (stack.is(CraftingContent.FLINT_FLAKE)) {
            add(event, "flint_flake", ATTACK);
        } else if (stack.is(CraftingContent.HAND_AXE)) {
            add(event, "hand_axe", ATTACK);
        } else if (stack.is(ItemTags.SPEARS)) {
            add(event, "spear.charge", USE);
            add(event, "spear.jab", ATTACK);
        }
    }

    /** Right below the item's name. */
    private static void add(ItemTooltipEvent event, String name, Object... buttons) {
        event.getToolTip().add(1, Component.translatable("tooltip.evolutioncraft." + name, buttons).withStyle(ChatFormatting.GRAY));
    }

    /** What matters right now and is new to this player. */
    static @Nullable Component line(Minecraft minecraft, LocalPlayer player) {
        if (!(minecraft.hitResult instanceof BlockHitResult target)) { // it's also one of these when nothing is within reach
            return null;
        }
        PlayerKnowledge<ResourceKey<Discovery>> knowledge = Knowledge.of(player);
        if (player.level().getBlockEntity(target.getBlockPos()) instanceof FlintCore core) {
            return knowledge.canUse(Discovery.SHARP_EDGE) ? aboutTheStone(core, player) : line("strike", USE);
        }
        if (!knowledge.canUse(Discovery.SHARP_EDGE)) {
            return player.getMainHandItem().is(Items.FLINT) || player.getOffhandItem().is(Items.FLINT) ? line("put_down", SNEAK, USE) : null;
        }
        boolean aboutToCut = player.getMainHandItem().is(CraftingContent.FLINT_FLAKE) && player.level().getBlockState(target.getBlockPos()).is(CraftingContent.GIVES_FIBRE);
        return aboutToCut && !knowledge.canUse(Discovery.CORD) ? line("cut", ATTACK) : null;
    }

    private static @Nullable Component aboutTheStone(FlintCore core, LocalPlayer player) {
        int made = ShapesMade.total(player);
        if (core.finished().isPresent()) {
            return made == 1 ? line("take", USE) : null;
        }
        if (core.outline() == null) {
            return made > 0 && made < ShapesMade.MASTERED && core.hasSomethingForAnEmptyHand(player) ? line("outline", USE) : null;
        }
        return core.canBeFinishedBy(player) && ShapesMade.count(player, core.outline().shape()) == ShapesMade.MASTERED ? line("finish", USE) : null;
    }

    private static Component line(String name, Object... buttons) {
        return Component.translatable("message.evolutioncraft.how." + name, buttons);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/client/ShortLine.java`:

```java
package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.mixin.HudAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jspecify.annotations.Nullable;

/** The line above the hotbar that says which button to press, as long as it matters. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class ShortLine {
    private static @Nullable Component last;

    private ShortLine() {
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gui.screen() != null) {
            return;
        }
        Component line = HowTo.line(minecraft, minecraft.player);
        if (line == null) {
            line = OpenChronicle.line();
        }
        HudAccessor hud = (HudAccessor) minecraft.gui.hud;
        boolean replacesOurs = last != null && hud.evolutioncraft$overlayMessage() == last && !last.equals(line);
        // A line begins to fade in its last 20 ticks. Writing ours only then keeps it steady, and gives every other line two seconds
        if (line != null && (hud.evolutioncraft$overlayMessageTime() <= 20 || replacesOurs)) {
            minecraft.gui.hud.setOverlayMessage(line, false);
            last = line;
        }
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/client/OpenChronicle.java`:

```diff
@@ -3,5 +3,4 @@
 import com.mojang.blaze3d.platform.InputConstants;
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
-import io.github.chabelabela.evolutioncraft.mixin.HudAccessor;
 import net.minecraft.client.KeyMapping;
 import net.minecraft.client.Minecraft;
@@ -18,6 +17,7 @@
 import net.neoforged.neoforge.client.event.ScreenEvent;
 import net.neoforged.neoforge.client.settings.KeyConflictContext;
+import org.jspecify.annotations.Nullable;
 
-/** The ways into the Chronicle: a key, a button in the inventory, and a line that names the key until the first time. */
+/** The ways into the Chronicle: a key and a button in the inventory. */
 @EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
 final class OpenChronicle {
@@ -45,8 +45,9 @@
             minecraft.gui.setScreen(new ChronicleScreen());
         }
-        // A line begins to fade in its last 20 ticks. Writing ours only then keeps it steady, and gives every other line two seconds
-        if (minecraft.gui.screen() == null && ((HudAccessor) minecraft.gui.hud).evolutioncraft$overlayMessageTime() <= 20 && Seen.nothing()) {
-            minecraft.gui.hud.setOverlayMessage(Component.translatable("message.evolutioncraft.open_chronicle", KEY.getTranslatedKeyMessage()), false);
-        }
+    }
+
+    /** Until the first time. */
+    static @Nullable Component line() {
+        return Seen.nothing() ? Component.translatable("message.evolutioncraft.open_chronicle", KEY.getTranslatedKeyMessage()) : null;
     }
 
```

`src/main/java/io/github/chabelabela/evolutioncraft/mixin/HudAccessor.java`:

```diff
@@ -2,10 +2,15 @@
 
 import net.minecraft.client.gui.Hud;
+import net.minecraft.network.chat.Component;
+import org.jspecify.annotations.Nullable;
 import org.spongepowered.asm.mixin.Mixin;
 import org.spongepowered.asm.mixin.gen.Accessor;
 
-/** How many ticks the line above the hotbar still stays. */
+/** The line above the hotbar, and how many ticks it still stays. */
 @Mixin(Hud.class)
 public interface HudAccessor {
+    @Accessor("overlayMessageString")
+    @Nullable Component evolutioncraft$overlayMessage();
+
     @Accessor("overlayMessageTime")
     int evolutioncraft$overlayMessageTime();
```

- [x] **Step 6: See that everything still works**

Run: `./gradlew build runGameTestServer`
Expected: `BUILD SUCCESSFUL` and `All 101 required tests passed`

- [x] **Step 7: Play the scenes**

Run: `tools/play.sh tools/scenes/first-hour.txt tools/scenes/flint.txt tools/scenes/mastering.txt tools/scenes/stone-tools.txt tools/scenes/felling.txt`
Expected: 10, 8, 6, 14 and 7 pictures in `build/scene/screenshots`

- [x] **Step 8: Look at every picture**

| Picture | Must show |
|---|---|
| `hour-1-picked-up` | A loose stone and two flints in the hotbar |
| `hour-2-chronicle` | The hint for Hand Axe with its shape, and the half-finished drawing of Sharp Edge |
| `hour-3-hand-axe` | The hand axe is in the hotbar, and the stone is gone |
| `hour-4-cord` | Three fibres in the grid make a cord |
| `hour-5-spear-point` | A finished spear point glows, and the line says "Bound Stone: new in your Chronicle (J)" |
| `hour-6-logs` | The player stands on the stump, and the logs are collected or lie around it |
| `hour-7-sticks`, `hour-8-spear` | The recipe book lays a log and the hand axe into the grid, then a stick, the spear point and the cord |
| `hour-9-spear-in-hand` | The flint spear |
| `hour-10-chronicle` | Finished drawings of Sharp Edge, Hand Axe, Cord and Bound Stone |
| `flint-1-line` | "Left Shift + Right Button on the ground: put the flint down" above the hotbar |
| `flint-2-put-down` | A round dark stone with a light crust lies on the grass. The line says how to strike it |
| `flint-3-aim`, `flint-4-aim-light` | Six cells at the edge are lit, then only three |
| `flint-5-first-strike` | They're gone, the first flake is in the hotbar already, and the line says "Sharp Edge: new in your Chronicle (J)" |
| `flint-6-finished` | The stone has the shape of a hand axe and glows, and the line says "Hand Axe: new in your Chronicle (J)" |
| `flint-7-take-line` | "Right Button with an empty hand: pick up the finished tool" |
| `flint-8-hand-axe` | The stone is gone, and the hand axe is in the hotbar |
| `mastering-1-outline-line` | "Right Button with an empty hand: show the shape" |
| `mastering-2-outline` | The outline of a hand axe on a whole stone, with its tip away from the player |
| `mastering-3-finished-with-outline` | The finished stone fills the outline |
| `mastering-4-hold-line` | "Hold Right Button to finish it" |
| `mastering-5-holding`, `mastering-6-held` | The arm swings and the stone is still whole, then it's a hand axe and glows |
| `tools-1-chronicle-hand-axe` | The hint for Hand Axe, and below it the shape in dark cells. The rest of the stone is lighter |
| `tools-2-flake-and-grass`, `tools-3-grass-cut` | "Left Button with a flint flake: cut the grass", then fibre lies where the grass was |
| `tools-4` to `tools-7` | The hand axe and the spear in the hand, seen through the player's eyes and from the front |
| `tools-8` to `tools-11` | What the inventory says about flint, a loose stone, a flint spear and a hand axe |
| `tools-12-chronicle-spear-point`, `tools-13-chronicle-scraper` | Their shapes next to the hints of Bound Stone and Hides |
| `tools-14-chronicle-small` | The same in a small window. Nothing overlaps |
| `felling-1-tree`, `felling-2-cutting`, `felling-3-down` | A whole tree, cracks in its trunk, then only the stump with the logs at its foot. The leaves stay in the air and go bit by bit, as in plain Minecraft |
| `felling-4-hut` | A hut of straw with a roof, a straw bed and a basket |
| `felling-5-basket`, `felling-6-basket-open` | A woven basket, and its screen with two rows |
| `felling-7-recipe-book` | The recipe book with nine recipes. Those that can't be made right now are red |

Then check the log: `grep -iE "error\]|missing (model|texture)|evolutioncraft.*(not found|failed)" build/scene/game.log` should only find lines about Vulkan and about sound. Those are normal on a machine without a graphics card and speakers.

- [x] **Step 9: Commit**

```bash
git add -A && git commit -m "feat: show the flint on the ground, and say which button does what"
```

## Task 10: Leave it ready for the next session

**Files:**
- Modify: `README.md`, `docs/STATUS.md`, `docs/DEV_NOTES.md`, `docs/GAME_DESIGN.md`

- [x] **Step 1: README**

For the first time there's something to play without commands. Say what, step by step, from the flint on the ground to the felled tree, and which commands still stand in for the fire.

- [x] **Step 2: Developer notes**

Correct what turned out wrong, and add what this step found out:

- How to add a shape (data file, `drawn_at`), a recipe (`show_notification`, `opens`) and an item or a block with a renderer. Which tests find a missing piece.
- `CommonHooks.getCraftingPlayer()` is empty while the grid works out what it makes. It's only set for what stays behind.
- `ClientRegistries.BLOCK_ENTITY_RENDERER` instead of the old event for renderers.
- What happens when a player clicks a block, in order, and why an item that's held down only counts as used on the client.
- What breaking a block calls: `BreakBlockEvent`, `PlayerEvent.BreakSpeed`, `mineBlock`, and which tool the drops see.
- The names that changed: `RegistryFixedCodec`, `EntityTypes`, `BlockEntityTypes`, the key `recipes`.
- In tests in the game: `Players.click`, filling the grid, taking the result, the recipe book, survival mode.
- In scenes: `down` and `up`, no animals, trees made by command.

- [x] **Step 3: Game design**

What this plan decided because the spec leaves it open goes into the table of decisions as "Default".

- [x] **Step 4: Status**

Step 3 is done, next is the plan for step 4 (fire, cold and food). Point the owner to the new rows in the table of decisions.

- [x] **Step 5: Run everything once more, commit and push**

```bash
./gradlew build runGameTestServer
git add -A && git commit -m "docs: record that build step 3 is done"
git push -u origin HEAD
```

Expected: `BUILD SUCCESSFUL`, `All 101 required tests passed`, and a green run on GitHub.
