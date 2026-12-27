# Step 4: Fire, Cold and Food Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Lightning brings a tribe its first fire. A player carries it home as an ember, keeps it alive, cooks on it, tells the tribe what they've found out, and needs it, because nights are cold now.

**Architecture:** What wood does to a fire and what cold does to a body are two small records in plain Java, tested without the game. A fire pit is a block that shows its state and a block entity that lets time pass: one tick, or a whole night that everyone slept through, with the same rule. `PassingTime` is the clock for that, because Minecraft has none that counts slept hours. Where a tribe lives and which fires it has lit is kept on the tribe. Warmth is kept on the player and sent only to them. The server decides everything, also on the fire screen, which only presses buttons.

**Tech Stack:** As in step 3 (Minecraft 26.4.1, NeoForge 26.4.1.5-beta, Java 25, JUnit 6.1.3, Python 3 with Pillow). Nothing new.

**Spec:** `docs/superpowers/specs/2026-12-25-stone-age-design.md`, sections 4 and 5 and step 4 of section 17. From section 2, how you tell the tribe, and the discoveries Carried Fire, Cooked Meat, Kindling, Hides and Second Skin. From section 3, the recipes that need fire or hides. From section 6, only which animals leave a hide. From section 7, only the home. From sections 14, 15 and 16, what's about fire, warmth and the home.

---

## Before you start

- All code here ran in a throwaway copy first, one task after the other, so copy it exactly. If something doesn't fit, look the name up in the game's source (`docs/DEV_NOTES.md` says where it is), not in a guide.
- Run everything from the root of the repository. `java` should be 21 (for Gradle), and Java 25 has to be installed (for the game).
- `./gradlew test` runs the plain tests in a few seconds. `./gradlew runGameTestServer` runs the tests inside the game in under a minute, and with `-Ptests='evolutioncraft:fire_pit/*'` only one class, here `FirePitTest`.
- Where a step says how many tests pass in the game, one of them is Minecraft's own `minecraft:always_pass`.
- A test that only failed to compile hasn't proved anything yet. That's why most tasks have a table "Break it once": change that one thing, see the named test fail, and change it back.
- Blocks marked `diff` show a change to a file that exists already. All others are complete files.
- `tools/art.py` makes all pictures, models and blockstates. It grows in Tasks 4, 6, 8, 10 and 11. Running it again changes nothing that was there before.

## How this plan reads the spec

| The spec says | Built as |
|---|---|
| At sunset, lightning strikes a tree 30 to 50 blocks from one of a tribe's players | From sunset on it looks for a place once a second, for 50 seconds. It's only to see and to hear: Minecraft's real lightning would set the forest on fire |
| If that player can use Sharp Edge and the tribe doesn't know Kindling, has no burning fire and hasn't had a strike for two days | "No burning fire" means that none of the fires its players have lit is burning or glowing. Two days are counted from evening to evening |
| One log becomes a smouldering log | The second log from the ground, where a player can reach it |
| It sends up tall smoke | The smoke starts above the tree, because leaves would hold it back |
| Right-click any burning wood with fibre | The smouldering log, a fire pit, Minecraft's campfires and burning blocks |
| An ember lasts 3 minutes, and dies at once in rain or water | Also when it lies on the ground |
| Sleeping through the night burns the fuel of those hours | And cooks the food, and shortens the life of embers. The same goes for a fire that nobody was near |
| When the fuel runs out it glows for 2 minutes | An ember or the drill lights a pit without wood too. It then only glows |
| It cooks up to four things at once | Only while it burns. What's half cooked goes on when it burns again |
| Wild wolves stay 10 blocks away from a burning fire | They turn round at 14 blocks, because they're fast, and that also holds for one that hunts somebody at the fire |
| You tell the tribe at your burning home fire | Sit down with an empty hand. The fire screen looks like the Chronicle and shows what only you know |
| Keep the home fire burning from sunset to sunrise | Glowing counts too. The fire has to be lit while there's still colour in the sky, because lightning only strikes at sunset, and then someone has to find the tree |
| The home fire pit is destroyed: a new fire pit within 8 blocks takes its place | When a player of that tribe puts one down |
| Rain or snow falling on you, a roof overhead | Both are measured at your head. Leaves keep rain off, but they aren't a roof |
| Night | As long as you could sleep |
| Below 10: no sprinting | Hunger stops sprinting in the same place in Minecraft's code |
| At 0: 1 damage every 8 seconds | The first after 8 seconds at 0 |
| Hides: these animals drop 1 raw hide instead of leather | Built here already and not in step 5, because without hides there are no clothes. Meadows, taigas and snow would stay closed |
| Settings: how strong the cold is | `cold.strength` from 0 to 10, for each world. 0 switches it off |

The spec leaves these open. They're decided here, and Task 14 puts them where the owner sees them:

- When somebody tells the tribe something new, the others get a short line about it above the hotbar, without a sound.
- After a day, the smouldering log is only charred. It stays in its tree and drops nothing. Rain doesn't put it out.
- Wood in a fire pit that somebody breaks is lost. Food falls out.
- Every shower counts from the beginning: 30 seconds without a break put a fire out. Snow doesn't.
- Only fire pits warm you, not campfires, lava or torches.
- A home is made without asking: the first fire that a tribe lights. A line says so. At another fire you can move there, but not where another tribe lives.
- Who joins a tribe comes to the home of that tribe.
- Embers, drills and smoking work for everyone who has the things. Only making a drill needs Kindling.
- The game goes on while you sit at the fire, also when you play alone.
- Looking away stops the drill.
- Tame wolves aren't afraid of fire, and a fire that only glows keeps no wolf away.
- The warmth is a bar where Minecraft shows experience. A small flame or snowflake says which way it's going. Below 30 the bar turns to ice and frost grows from the edges, and at 0 the hearts look frozen.
- Hide clothes protect and wear like leather ones. Young animals leave no hide.
- Raw tropical fish is as risky as the others, and it can't be cooked, as in Minecraft.

**Not in this step:** choosing what to think about and thinking in the evening, people at the fire and the name of the tribe (step 6), wolves that hunt in packs, mammoths and bones (step 5), places that decay outside of the home (step 8). Until step 6, `/evolutioncraft think` stands in for the evenings.

## Files

Java packages start with `io.github.chabelabela.evolutioncraft`, in `src/main/java` for the mod, `src/test/java` for the plain tests and `src/gametest/java` for the tests in the game.

| File | Does |
|---|---|
| `world/DayTime`, `PassingTime` | What time of day it is, and how much time has really passed |
| `world/Trees` | Which logs belong to one tree. Comes out of `crafting/HandAxeItem`, because lightning asks too |
| `tribe/TribeContent`, `Home` | Where a tribe lives |
| `fire/Fire` | How long a fire burns and glows, and what rain does to it, in plain Java |
| `fire/FirePit`, `FirePitBlock` | The fire pit |
| `fire/EmberItem`, `TakeEmber` | The ember, and taking one |
| `fire/SmoulderingLog`, `SmoulderingLogBlock`, `Lightning` | The first fire |
| `fire/TribeFires` | What a tribe has to do with its fires |
| `fire/FireMenu` | What can be done when you sit at a fire |
| `fire/FireDrillItem` | The fire drill |
| `fire/FirePits` | Finds the fires around a place |
| `fire/FireContent` | Everything this package registers |
| `survival/Warmth` | How cold somebody gets, in plain Java |
| `survival/Cold` | What the game tells `Warmth`, and what the cold does to a player |
| `survival/AfraidOfFire`, `HideInsteadOfLeather`, `RawFood` | Wolves, hides, and the risk of raw meat |
| `survival/SurvivalContent` | Everything this package registers |
| `Settings` | How strong the cold is |
| `mixin/PlayerMixin` | Whoever is too cold can't sprint |
| `client/CaveWall`, `PaintedButton`, `FireScreen` | The wall that both screens share, its buttons, and the fire screen |
| `client/FirePitRenderer`, `WarmthBar` | Food on the stones, and the bar, the sign and the frost |
| `src/main/resources/data/evolutioncraft/data_maps/item/fuel.json` | What burns, and for how long |
| `src/test/java/…/fire/`, `survival/` | Plain tests of the fire and of the warmth table in the spec |
| `test/Sky`, `Pits`, `FarAway` | Help for the tests: time and rain, fire pits, and places far from all other tests |
| `test/PassingTimeTest`, `FirePitTest`, `EmberTest`, `HomeTest`, `LightningTest`, `NextLightningTest`, `FireMenuTest`, `FireDrillTest`, `WolvesTest`, `HidesTest`, `ColdTest`, `FoodTest` | Tests in the game |
| `tools/scenes/first-evening.txt`, `cold.txt`, `rain.txt`, `telling.txt`, `hides.txt`, `fire-looks.txt` | Scenes to look at |

---

## Task 1: Thatch keeps the rain off

Nothing new, but a mistake from step 3: it rains through a roof of thatch. Minecraft doesn't look at a block's shape to find out what's a roof. It has a list, and ours aren't on it. The cold would ask the same list.

**Files:**
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/ContentTest.java`
- Create: `src/main/resources/data/minecraft/tags/block/blocks_motion_no_leaves.json`

- [x] **Step 1: Write the test**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/ContentTest.java`:

```diff
@@ -14,4 +14,5 @@
 import net.minecraft.core.registries.BuiltInRegistries;
 import net.minecraft.gametest.framework.GameTestHelper;
+import net.minecraft.tags.BlockTags;
 import net.minecraft.world.item.ItemStack;
 import net.minecraft.world.level.block.Block;
@@ -49,4 +50,15 @@
     }
 
+    /** Otherwise it rains through a roof made of it. */
+    static void minecraftKnowsWhichBlocksAreSolid(GameTestHelper helper) {
+        List<Block> without = ours(BuiltInRegistries.BLOCK.listElements())
+                .map(Holder.Reference::value)
+                .filter(block -> !block.defaultBlockState().getCollisionShape(helper.getLevel(), helper.absolutePos(BlockPos.ZERO)).isEmpty())
+                .filter(block -> !block.defaultBlockState().is(BlockTags.BLOCKS_MOTION_NO_LEAVES))
+                .toList();
+        helper.assertValueEqual(without, List.of(), "solid blocks missing in minecraft:blocks_motion_no_leaves");
+        helper.succeed();
+    }
+
     /** Everything in en_us.json. */
     static JsonObject names() {
```

- [x] **Step 2: See it fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:content/*'`
Expected: `1 required tests failed`, and `solid blocks missing in minecraft:blocks_motion_no_leaves` with the names of basket, dark earth, thatch, thatch slab and thatch stairs

- [x] **Step 3: Put them on the list**

`src/main/resources/data/minecraft/tags/block/blocks_motion_no_leaves.json`:

```json
{
  "values": [
    "evolutioncraft:basket",
    "evolutioncraft:dark_earth",
    "evolutioncraft:thatch",
    "evolutioncraft:thatch_slab",
    "evolutioncraft:thatch_stairs"
  ]
}
```

- [x] **Step 4: See everything pass**

Run: `./gradlew runGameTestServer`
Expected: `All 102 required tests passed`

- [x] **Step 5: Commit**

```bash
git add -A && git commit -m "fix: keep the rain out of thatch huts"
```

## Task 2: Time that passes

Minecraft has two clocks. The game time never jumps, but it doesn't count the hours that everyone sleeps through. The time of day jumps, but commands can also stop it or put it back. Everything that burns needs a third one: game time plus the hours slept through.

The tests need control over the time of day too. So there are now two kinds: those that begin in the morning and may take a while, and those that turn the clock and make rain, but only within a single tick.

**Files:**
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/Sky.java`, `PassingTimeTest.java`
- Create: `src/gametest/resources/data/evolutioncraft/function/morning.mcfunction`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/world/DayTime.java`, `PassingTime.java`

- [x] **Step 1: Write the tests**

Test environments are registered so early that the game has no clock yet. That's why a function sets the time.

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -7,11 +7,14 @@
 import java.util.List;
 import java.util.Locale;
+import java.util.Optional;
 import java.util.function.BiConsumer;
 import java.util.function.Consumer;
 import java.util.stream.Stream;
+import net.minecraft.core.Holder;
 import net.minecraft.core.registries.Registries;
 import net.minecraft.gametest.framework.FunctionGameTestInstance;
 import net.minecraft.gametest.framework.GameTestHelper;
 import net.minecraft.gametest.framework.TestData;
+import net.minecraft.gametest.framework.TestEnvironmentDefinition;
 import net.minecraft.resources.Identifier;
 import net.minecraft.resources.ResourceKey;
@@ -24,9 +27,10 @@
 
 /**
- * Every method in {@link #CLASSES} that takes only a GameTestHelper and isn't private is a test, named after the class and the method.
+ * Every method in these classes that takes only a GameTestHelper and isn't private is a test, named after the class and the method.
  * They only exist in development. Run them with ./gradlew runGameTestServer.
  */
 @EventBusSubscriber(modid = EvolutionCraft.ID)
 final class GameTests {
+    /** These begin in the morning, long before lightning could strike. */
     private static final List<Class<?>> CLASSES = List.of(
             BanishedTest.class,
@@ -51,4 +55,6 @@
             TribesTest.class,
             WorldOriginTest.class);
+    /** Each of these turns the clock and makes rain only within a single tick, so that they don't get in each other's way. */
+    private static final List<Class<?>> AT_ANY_TIME = List.of(PassingTimeTest.class);
 
     private GameTests() {
@@ -57,20 +63,30 @@
     @SubscribeEvent
     static void registerFunctions(RegisterEvent event) {
-        event.register(Registries.TEST_FUNCTION, registry -> forEachTest((name, test) -> registry.register(name, test)));
+        event.register(Registries.TEST_FUNCTION, registry -> Stream.of(CLASSES, AT_ANY_TIME)
+                .forEach(classes -> forEachTest(classes, (name, test) -> registry.register(name, test))));
     }
 
     @SubscribeEvent
     static void registerTests(RegisterGameTestsEvent event) {
-        var environment = event.registerEnvironment(EvolutionCraft.id("plain"));
+        register(event, CLASSES, at(event, "morning"), false);
+        register(event, AT_ANY_TIME, event.registerEnvironment(EvolutionCraft.id("any_time")), true);
+    }
+
+    /** There's a function with this name that sets the clock. */
+    private static Holder<TestEnvironmentDefinition<?>> at(RegisterGameTestsEvent event, String time) {
+        return event.registerEnvironment(EvolutionCraft.id(time), new TestEnvironmentDefinition.Functions(Optional.of(EvolutionCraft.id(time)), Optional.empty()));
+    }
+
+    private static void register(RegisterGameTestsEvent event, List<Class<?>> classes, Holder<TestEnvironmentDefinition<?>> environment, boolean openSky) {
         // Every test gets an empty area of 5 by 5 by 5 blocks. Outside of it the world may stand still.
         // 16 blocks between tests, so that creatures and items from one don't end up in another
         var data = new TestData<>(environment, Level.OVERWORLD, EvolutionCraft.id("empty"),
-                200, 1, true, Rotation.NONE, false, 1, 1, false, 16);
-        forEachTest((name, test) -> event.registerTest(name,
+                200, 1, true, Rotation.NONE, false, 1, 1, openSky, 16);
+        forEachTest(classes, (name, test) -> event.registerTest(name,
                 new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, name), data)));
     }
 
-    private static void forEachTest(BiConsumer<Identifier, Consumer<GameTestHelper>> action) {
-        for (Class<?> type : CLASSES) {
+    private static void forEachTest(List<Class<?>> classes, BiConsumer<Identifier, Consumer<GameTestHelper>> action) {
+        for (Class<?> type : classes) {
             Stream.of(type.getDeclaredMethods())
                     .filter(method -> List.of(method.getParameterTypes()).equals(List.of(GameTestHelper.class)))
```

`src/gametest/resources/data/evolutioncraft/function/morning.mcfunction`:

```text
time set 1000
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/Sky.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.DayTime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Turns the clock and makes rain. Only for tests that do so within a single tick, see {@link GameTests}. */
final class Sky {
    private Sky() {
    }

    /** As if everyone had slept for this long. */
    static void pass(GameTestHelper helper, int ticks) {
        ServerLevel level = helper.getLevel();
        level.getServer().clockManager().addTicks(level.registryAccess().getOrThrow(WorldClocks.OVERWORLD), ticks);
    }

    /** And then this block notices it. */
    static void pass(GameTestHelper helper, int ticks, BlockPos pos) {
        pass(helper, ticks);
        tick(helper, pos, helper.getBlockEntity(pos, BlockEntity.class));
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> void tick(GameTestHelper helper, BlockPos pos, T entity) {
        BlockState state = helper.getBlockState(pos);
        BlockEntityTicker<T> ticker = ((EntityBlock) state.getBlock()).getTicker(helper.getLevel(), state, (BlockEntityType<T>) entity.getType());
        if (ticker != null) {
            ticker.tick(helper.getLevel(), helper.absolutePos(pos), state, entity);
        }
    }

    /** Goes on to the next time that it's this time of day. */
    static void passUntil(GameTestHelper helper, int time) {
        pass(helper, Math.floorMod(time - DayTime.now(helper.getLevel()), DayTime.DAY));
    }

    /** The world of the tests is a desert, where it never rains. */
    static void setBiome(GameTestHelper helper, ResourceKey<Biome> biome) {
        FillBiomeCommand.fill(helper.getLevel(), helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(4, 4, 4)),
                helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(biome));
    }

    static void rain(GameTestHelper helper, boolean raining) {
        helper.getLevel().setRainLevel(raining ? 1 : 0);
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/PassingTimeTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.DayTime;
import io.github.chabelabela.evolutioncraft.world.PassingTime;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;

final class PassingTimeTest {
    static void countsTheHoursThatEveryoneSleepsThrough(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long evening = PassingTime.now(level);
        Sky.pass(helper, 9000);
        helper.assertValueEqual(PassingTime.now(level) - evening, 9000L, "ticks that have passed");
        helper.assertValueEqual(PassingTime.now(level) - evening, 9000L, "ticks that have passed, asked again");
        helper.succeed();
    }

    static void neverGoesBack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long before = PassingTime.now(level);
        Sky.pass(helper, -3000);
        helper.assertValueEqual(PassingTime.now(level) - before, 0L, "ticks after the clock was put back");
        Sky.pass(helper, 100);
        helper.assertValueEqual(PassingTime.now(level) - before, 100L, "ticks after it went on from there");
        helper.succeed();
    }

    static void knowsTheTimeOfDay(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Sky.passUntil(helper, DayTime.SUNSET);
        helper.assertValueEqual(DayTime.now(level), DayTime.SUNSET, "time of day");
        helper.assertValueEqual(DayTime.since(level, DayTime.SUNSET), 0, "time since sunset");
        helper.assertFalse(DayTime.isNight(level), "Sunset isn't night yet");
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        helper.assertTrue(DayTime.isNight(level), "It should be night");
        Sky.passUntil(helper, 0);
        helper.assertFalse(DayTime.isNight(level), "It's morning");
        helper.assertValueEqual(DayTime.since(level, DayTime.SUNSET), DayTime.DAY / 2, "time since sunset");
        helper.succeed();
    }
}
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:passing_time/*'`
Expected: `error: cannot find symbol`, because there's no `DayTime` and no `PassingTime`

- [x] **Step 3: Count the time**

`src/main/java/io/github/chabelabela/evolutioncraft/world/DayTime.java`:

```java
package io.github.chabelabela.evolutioncraft.world;

import net.minecraft.world.level.Level;

/** The time of day, in ticks after Minecraft's morning. */
public final class DayTime {
    public static final int DAY = 24000;
    /** The sun touches the ground. */
    public static final int SUNSET = 12000;
    /** From here on it's dark enough for a bed, and from there on it's light again. */
    public static final int NIGHTFALL = 12542;
    public static final int DAYBREAK = 23460;
    /** The last colour has left the sky. */
    public static final int DARK = 13800;

    private DayTime() {
    }

    public static int now(Level level) {
        return since(level, 0);
    }

    /** How long ago it was this time of day. */
    public static int since(Level level, int time) {
        return (int) Math.floorMod(level.getDefaultClockTime() - time, (long) DAY);
    }

    public static boolean isNight(Level level) {
        return now(level) >= NIGHTFALL && now(level) < DAYBREAK;
    }
}
```

In every tick, Minecraft moves the game time first and the clock a moment later. So a difference of one tick is no jump.

`src/main/java/io/github/chabelabela/evolutioncraft/world/PassingTime.java`:

```java
package io.github.chabelabela.evolutioncraft.world;

import com.mojang.serialization.Codec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * How much time has passed in this world, in ticks. Minecraft's game time doesn't count the hours that everyone sleeps through,
 * and its clock can stand still or go back. This does neither, so it's right for everything that burns, spoils or falls apart.
 */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class PassingTime extends SavedData {
    private static final Codec<PassingTime> CODEC = Codec.LONG.fieldOf("skipped").xmap(PassingTime::new, time -> time.skipped).codec();
    private static final SavedDataType<PassingTime> TYPE = new SavedDataType<>(EvolutionCraft.id("passing_time"), () -> new PassingTime(0), CODEC);

    /** The hours that the clock has jumped over. */
    private long skipped;
    /** How far the clock was ahead of the game time when we last looked. It grows when the clock jumps. */
    private long ahead = Long.MAX_VALUE;

    private PassingTime(long skipped) {
        this.skipped = skipped;
    }

    public static long now(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        PassingTime time = overworld.getServer().getDataStorage().computeIfAbsent(TYPE);
        time.look(overworld.getDefaultClockTime() - overworld.getGameTime());
        return overworld.getGameTime() + time.skipped;
    }

    private void look(long aheadNow) {
        long jump = aheadNow - this.ahead;
        if (jump < 0) {
            this.ahead = aheadNow; // the clock was stopped or put back
        } else if (jump > 1) { // in every tick, the clock is one ahead for a moment
            this.ahead = aheadNow;
            this.skipped += jump;
            this.setDirty();
        }
    }

    /** So that no jump goes unseen. */
    @SubscribeEvent
    static void look(ServerTickEvent.Post event) {
        now(event.getServer().overworld());
    }
}
```

- [x] **Step 4: See them pass**

Run: `./gradlew runGameTestServer`
Expected: `All 105 required tests passed`

- [x] **Step 5: Break it once**

| Change | Must fail |
|---|---|
| In `PassingTime`, take away `this.skipped += jump;` | `passing_time/counts_the_hours_that_everyone_sleeps_through` |
| In `PassingTime`, take away `this.ahead = aheadNow;` where the clock was put back | `passing_time/never_goes_back` |
| In `DayTime`, `now(level) >= NIGHTFALL` to `>` | `passing_time/knows_the_time_of_day` |

- [x] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: count the time that passes, also while everyone sleeps"
```

## Task 3: The rules of a fire

**Files:**
- Create: `src/test/java/io/github/chabelabela/evolutioncraft/fire/FireTest.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/fire/Fire.java`

- [x] **Step 1: Write the tests**

`src/test/java/io/github/chabelabela/evolutioncraft/fire/FireTest.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FireTest {
    private static final int MINUTE = Fire.MINUTE;
    private static final Fire ONE_LOG = Fire.NONE.with(5 * MINUTE).lit();

    @Test
    void woodAloneDoesNotBurn() {
        Fire cold = Fire.NONE.with(MINUTE);
        assertTrue(cold.isOut());
        assertFalse(cold.isBurning());
        assertEquals(cold, cold.after(60 * MINUTE, false));
    }

    @Test
    void aLogBurnsThenGlowsForTwoMinutesAndThenIsCold() {
        assertTrue(ONE_LOG.after(5 * MINUTE - 1, false).isBurning());
        Fire glowing = ONE_LOG.after(5 * MINUTE, false);
        assertFalse(glowing.isBurning());
        assertFalse(glowing.isOut());
        assertFalse(ONE_LOG.after(7 * MINUTE - 1, false).isOut());
        assertTrue(ONE_LOG.after(7 * MINUTE, false).isOut());
    }

    @Test
    void manySmallStepsComeToTheSameAsOneBigOne() {
        for (int ticks : new int[] {3 * MINUTE, 6 * MINUTE, 8 * MINUTE}) {
            Fire fire = ONE_LOG;
            for (int i = 0; i < ticks; i++) {
                fire = fire.after(1, false);
            }
            assertEquals(ONE_LOG.after(ticks, false), fire);
        }
    }

    @Test
    void newWoodBringsAGlowingFireBackButNotAColdOne() {
        Fire back = ONE_LOG.after(6 * MINUTE, false).with(MINUTE);
        assertTrue(back.isBurning());
        assertFalse(back.after(3 * MINUTE - 1, false).isOut()); // afterwards it glows as long as ever
        assertTrue(back.after(3 * MINUTE, false).isOut());
        assertTrue(ONE_LOG.after(7 * MINUTE, false).with(MINUTE).isOut());
    }

    @Test
    void aFireWithoutWoodOnlyGlows() {
        Fire glowing = Fire.NONE.lit();
        assertFalse(glowing.isBurning());
        assertFalse(glowing.after(2 * MINUTE - 1, false).isOut());
        assertTrue(glowing.after(2 * MINUTE, false).isOut());
        assertTrue(glowing.with(MINUTE).isBurning());
    }

    @Test
    void itHoldsWoodForTwentyMinutes() {
        Fire fire = Fire.NONE;
        for (int i = 0; i < 4; i++) {
            assertTrue(fire.hasRoomFor(5 * MINUTE));
            fire = fire.with(5 * MINUTE);
        }
        assertFalse(fire.hasRoomFor(1));
        assertTrue(fire.lit().after(MINUTE, false).hasRoomFor(MINUTE));
    }

    @Test
    void twoLogsLastUntilMorning() {
        assertTrue(ONE_LOG.with(5 * MINUTE).after(9 * MINUTE, false).isBurning());
    }

    @Test
    void thirtySecondsOfRainPutItOutAndLeaveTheWood() {
        Fire wet = ONE_LOG.after(599, true);
        assertTrue(wet.isBurning());
        Fire out = wet.after(1, true);
        assertTrue(out.isOut());
        assertEquals(5 * MINUTE - 600, out.wood());
        assertEquals(out, ONE_LOG.after(10 * MINUTE, true)); // also when somebody sleeps through it
        assertTrue(Fire.NONE.lit().after(600, true).isOut());
    }

    @Test
    void itDriesAsSoonAsTheRainStops() {
        Fire dry = ONE_LOG.after(599, true).after(1, false);
        assertTrue(dry.after(599, true).isBurning());
    }

    @Test
    void foodCooksOnlyWhileItBurns() {
        assertEquals(100, ONE_LOG.burns(100, false));
        assertEquals(5 * MINUTE, ONE_LOG.burns(10 * MINUTE, false));
        assertEquals(600, ONE_LOG.burns(10 * MINUTE, true));
        assertEquals(0, Fire.NONE.lit().burns(100, false));
        assertEquals(0, Fire.NONE.with(MINUTE).burns(100, false));
    }
}
```

- [x] **Step 2: See them fail**

Run: `./gradlew test`
Expected: `error: cannot find symbol`, because there's no `Fire`

- [x] **Step 3: Write the rules**

`src/main/java/io/github/chabelabela/evolutioncraft/fire/Fire.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

/**
 * A fire and the wood in it. All times are in ticks.
 *
 * @param wood how long its wood will burn
 * @param glow how long it will go on glowing after that. A fire without any glow left is out
 * @param rain how long it has been raining on it
 */
public record Fire(int wood, int glow, int rain) {
    public static final int MINUTE = 60 * 20;
    static final int MOST_WOOD = 20 * MINUTE;
    static final int GLOWS = 2 * MINUTE;
    static final int STANDS_RAIN = 30 * 20;
    static final Fire NONE = new Fire(0, 0, 0);

    public boolean isOut() {
        return this.glow == 0;
    }

    public boolean isBurning() {
        return !this.isOut() && this.wood > 0;
    }

    boolean hasRoomFor(int moreWood) {
        return this.wood + moreWood <= MOST_WOOD;
    }

    /** New wood brings a glowing fire back, but not one that's out. */
    Fire with(int moreWood) {
        return new Fire(this.wood + moreWood, this.isOut() ? 0 : GLOWS, this.rain);
    }

    Fire lit() {
        return new Fire(this.wood, GLOWS, 0);
    }

    /** For how much of this time it burns. */
    int burns(long ticks, boolean raining) {
        return this.isBurning() ? (int) Math.min(this.wood, raining ? Math.min(ticks, STANDS_RAIN - this.rain) : ticks) : 0;
    }

    /** What it's like after this time. */
    Fire after(long ticks, boolean raining) {
        if (this.isOut()) {
            return this;
        }
        int burnt = this.burns(ticks, raining);
        if (raining && this.rain + ticks >= STANDS_RAIN) {
            return new Fire(this.wood - burnt, 0, 0);
        }
        int glowLeft = (int) Math.max(0, this.glow - (ticks - burnt));
        return new Fire(this.wood - burnt, glowLeft, raining && glowLeft > 0 ? this.rain + (int) ticks : 0);
    }
}
```

- [x] **Step 4: See them pass**

Run: `./gradlew test`
Expected: `BUILD SUCCESSFUL`, 37 tests

- [x] **Step 5: Break it once**

| Change in `Fire` | Must fail |
|---|---|
| In `with`, `this.isOut() ? 0 : GLOWS` to `GLOWS` | `woodAloneDoesNotBurn` |
| In `with`, `this.isOut() ? 0 : GLOWS` to `this.glow` | `newWoodBringsAGlowingFireBackButNotAColdOne` |
| In `after`, `(ticks - burnt)` to `ticks` | `aLogBurnsThenGlowsForTwoMinutesAndThenIsCold` |
| In `hasRoomFor`, `<=` to `<` | `itHoldsWoodForTwentyMinutes` |
| In `after`, `raining && glowLeft > 0 ? this.rain + (int) ticks : 0` to `this.rain + (raining ? (int) ticks : 0)` | `itDriesAsSoonAsTheRainStops` |
| In `burns`, `raining ? Math.min(ticks, STANDS_RAIN - this.rain) : ticks` to `ticks` | `foodCooksOnlyWhileItBurns` |

- [x] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: add the rules of a fire"
```

## Task 4: The fire pit

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/Pits.java`, `FirePitTest.java`, `EmberTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`, `MadeInTheHandsTest.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/fire/FirePit.java`, `FirePitBlock.java`, `EmberItem.java`, `FireContent.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/client/FirePitRenderer.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/EvolutionCraft.java`
- Create in `src/main/resources/data/evolutioncraft/`: `data_maps/item/fuel.json`, `loot_table/blocks/fire_pit.json`, `recipe/fire_pit.json`, `recipe/cooked_beef.json`, `cooked_chicken.json`, `cooked_cod.json`, `cooked_mutton.json`, `cooked_porkchop.json`, `cooked_rabbit.json`, `cooked_salmon.json`
- Modify in `src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/`: `sharp_edge.json`, `carried_fire.json`
- Modify: `src/main/resources/data/minecraft/tags/block/blocks_motion_no_leaves.json`, `src/main/resources/assets/evolutioncraft/lang/en_us.json`, `tools/art.py`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/Pits.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** What players do at a fire pit. */
final class Pits {
    static final BlockPos PIT = new BlockPos(2, 0, 2);

    private Pits() {
    }

    /** A cold fire pit, and a new player next to it. */
    static ServerPlayer joinAtColdPit(GameTestHelper helper) {
        helper.setBlock(PIT, FireContent.FIRE_PIT.get());
        ServerPlayer player = Players.join(helper);
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, 0.5)));
        return player;
    }

    static void putIn(GameTestHelper helper, ServerPlayer player, Item item) {
        helper.assertValueEqual(click(helper, player, new ItemStack(item)), 0, item + " left in the hand");
    }

    static void light(GameTestHelper helper, ServerPlayer player) {
        helper.assertValueEqual(click(helper, player, FireContent.EMBER.toStack()), 0, "embers left in the hand");
    }

    /** Right-clicks the fire pit with this. Says how many of it are left. */
    static int click(GameTestHelper helper, ServerPlayer player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        Players.click(helper, player, PIT, new Vec3(0.5, 0.3, 0.5), Direction.UP);
        return player.getMainHandItem().getCount();
    }

    static void lookAt(GameTestHelper helper, ServerPlayer player) {
        player.lookAt(EntityAnchorArgument.Anchor.EYES, helper.absoluteVec(new Vec3(2.5, 0.1, 2.5)));
    }

    static void assertPit(GameTestHelper helper, Stage fire, int wood) {
        helper.assertBlockProperty(PIT, FirePitBlock.FIRE, fire);
        helper.assertBlockProperty(PIT, FirePitBlock.WOOD, wood);
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/FirePitTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import static io.github.chabelabela.evolutioncraft.test.Pits.PIT;

import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.fire.Fire;
import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePit;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

final class FirePitTest {
    private static final int SECOND = 20;

    static void aLogBurnsFiveMinutesAndGlowsTwo(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.assertPit(helper, Stage.COLD, 1);
        Pits.light(helper, player);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Sky.pass(helper, 5 * Fire.MINUTE - SECOND, PIT);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Sky.pass(helper, 2 * SECOND, PIT);
        Pits.assertPit(helper, Stage.GLOWING, 0);
        Sky.pass(helper, 2 * Fire.MINUTE - 2 * SECOND, PIT);
        Pits.assertPit(helper, Stage.GLOWING, 0);
        Sky.pass(helper, 2 * SECOND, PIT);
        Pits.assertPit(helper, Stage.COLD, 0);
        Players.leaveAndSucceed(helper, player);
    }

    static void aStickBurnsOneMinute(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.STICK);
        Pits.light(helper, player);
        Sky.pass(helper, Fire.MINUTE - SECOND, PIT);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Sky.pass(helper, 2 * SECOND, PIT);
        Pits.assertPit(helper, Stage.GLOWING, 0);
        Players.leaveAndSucceed(helper, player);
    }

    static void itHoldsTwentyMinutes(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        for (int log = 1; log <= 4; log++) {
            Pits.putIn(helper, player, Items.OAK_LOG);
            Pits.assertPit(helper, Stage.COLD, log);
        }
        Pits.click(helper, player, new ItemStack(Items.STICK));
        helper.assertValueEqual(player.getMainHandItem().getCount(), 1, "sticks left in the hand, because there's no more room");
        helper.assertBlockPresent(Blocks.AIR, PIT.above());
        Players.leaveAndSucceed(helper, player);
    }

    static void newWoodBringsAGlowingFireBack(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.light(helper, player);
        Pits.assertPit(helper, Stage.GLOWING, 0);
        Sky.pass(helper, Fire.MINUTE, PIT);
        Pits.putIn(helper, player, Items.STICK);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Sky.pass(helper, 4 * Fire.MINUTE, PIT);
        Pits.putIn(helper, player, Items.STICK);
        Pits.assertPit(helper, Stage.COLD, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void twoLogsLastUntilMorning(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
        Sky.passUntil(helper, 0);
        Sky.pass(helper, 2, PIT);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void rainPutsItOutInThirtySeconds(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Sky.setBiome(helper, Biomes.PLAINS);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
        Sky.rain(helper, true);
        Sky.pass(helper, 29 * SECOND, PIT);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Sky.pass(helper, 2 * SECOND, PIT);
        Pits.assertPit(helper, Stage.COLD, 1);
        helper.assertValueEqual(Pits.click(helper, player, FireContent.EMBER.toStack()), 1, "embers left, because it doesn't burn in the rain");
        Pits.assertPit(helper, Stage.COLD, 1);
        Sky.rain(helper, false);
        Pits.light(helper, player);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void aRoofKeepsTheRainOut(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Sky.setBiome(helper, Biomes.PLAINS);
        helper.setBlock(PIT.above(3), CraftingContent.THATCH.get());
        Pits.putIn(helper, player, Items.OAK_LOG);
        Sky.rain(helper, true);
        Pits.light(helper, player);
        Sky.pass(helper, Fire.MINUTE, PIT);
        Sky.rain(helper, false);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void cooksFourThingsAtOnce(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
        for (Item raw : new Item[] {Items.BEEF, Items.CHICKEN, Items.COD, Items.PORKCHOP}) {
            Pits.putIn(helper, player, raw);
        }
        helper.assertValueEqual(Pits.click(helper, player, new ItemStack(Items.BEEF)), 1, "pieces left, because there's no more room");
        Sky.pass(helper, 29 * SECOND, PIT);
        helper.assertItemEntityNotPresent(Items.COOKED_BEEF);
        Sky.pass(helper, 2 * SECOND, PIT);
        for (Item cooked : new Item[] {Items.COOKED_BEEF, Items.COOKED_CHICKEN, Items.COOKED_COD, Items.COOKED_PORKCHOP}) {
            helper.assertItemEntityCountIs(cooked, PIT, 1, 1);
        }
        Pits.putIn(helper, player, Items.BEEF); // there's room again, and this one takes as long as the first
        Sky.pass(helper, 29 * SECOND, PIT);
        helper.assertItemEntityCountIs(Items.COOKED_BEEF, PIT, 1, 1);
        Players.leaveAndSucceed(helper, player);
    }

    static void cooksOnlyWhileItBurns(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.STICK);
        Pits.light(helper, player);
        Sky.pass(helper, 50 * SECOND, PIT);
        Pits.putIn(helper, player, Items.BEEF);
        Sky.pass(helper, Fire.MINUTE, PIT);
        Pits.assertPit(helper, Stage.GLOWING, 0);
        helper.assertItemEntityNotPresent(Items.COOKED_BEEF); // it was only over the flames for ten seconds
        Pits.putIn(helper, player, Items.STICK);
        Sky.pass(helper, 19 * SECOND, PIT);
        helper.assertItemEntityNotPresent(Items.COOKED_BEEF);
        Sky.pass(helper, 2 * SECOND, PIT);
        helper.assertItemEntityPresent(Items.COOKED_BEEF);
        Players.leaveAndSucceed(helper, player);
    }

    static void givesBackWhatLiesInIt(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.BEEF);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.gameMode.destroyBlock(helper.absolutePos(PIT));
        helper.assertItemEntityPresent(FireContent.FIRE_PIT_ITEM.get());
        helper.assertItemEntityPresent(Items.BEEF);
        Players.leaveAndSucceed(helper, player);
    }

    static void needsSolidGround(GameTestHelper helper) {
        helper.setBlock(PIT, Blocks.STONE);
        helper.setBlock(PIT.above(), FireContent.FIRE_PIT.get());
        helper.setBlock(PIT, Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, PIT.above());
        helper.succeed();
    }

    static void givesLight(GameTestHelper helper) {
        assertLight(helper, Stage.COLD, 0);
        assertLight(helper, Stage.GLOWING, 5);
        assertLight(helper, Stage.BURNING, 14);
        helper.succeed();
    }

    private static void assertLight(GameTestHelper helper, Stage fire, int light) {
        BlockState state = FireContent.FIRE_PIT.get().defaultBlockState().setValue(FirePitBlock.FIRE, fire);
        helper.assertValueEqual(state.getLightEmission(helper.getLevel(), helper.absolutePos(PIT)), light, "light of a fire pit that's " + fire);
    }

    static void isSavedAndLoaded(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
        Pits.putIn(helper, player, Items.BEEF);
        Sky.pass(helper, 20 * SECOND, PIT);
        FirePit before = helper.getBlockEntity(PIT, FirePit.class);
        CompoundTag saved = before.saveWithFullMetadata(helper.getLevel().registryAccess());
        BlockState state = helper.getBlockState(PIT);
        helper.getLevel().setBlockEntity(BlockEntity.loadStatic(helper.absolutePos(PIT), state, saved, helper.getLevel().registryAccess()));
        FirePit after = helper.getBlockEntity(PIT, FirePit.class);
        helper.assertTrue(after != before, "Nothing was loaded");
        helper.assertValueEqual(after.fire(), before.fire(), "fire");
        Sky.pass(helper, 11 * SECOND, PIT);
        helper.assertItemEntityPresent(Items.COOKED_BEEF);
        Pits.assertPit(helper, Stage.BURNING, 1);
        Players.leaveAndSucceed(helper, player);
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/EmberTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.Vec3;

final class EmberTest {
    private static final int SECOND = 20;

    static void itLivesThreeMinutes(GameTestHelper helper) {
        ServerPlayer player = playerWithEmber(helper);
        Sky.pass(helper, 90 * SECOND);
        player.getInventory().tick();
        helper.assertValueEqual(player.getMainHandItem().getBarWidth(), 7, "width of the bar after half its life, out of 13");
        Sky.pass(helper, 89 * SECOND);
        player.getInventory().tick();
        helper.assertFalse(player.getMainHandItem().isEmpty(), "It should live a little longer");
        Sky.pass(helper, 2 * SECOND);
        player.getInventory().tick();
        helper.assertTrue(player.getMainHandItem().isEmpty(), "It should be out");
        Players.leaveAndSucceed(helper, player);
    }

    static void rainKillsIt(GameTestHelper helper) {
        ServerPlayer player = playerWithEmber(helper);
        Sky.setBiome(helper, Biomes.PLAINS);
        Sky.rain(helper, true);
        player.getInventory().tick();
        Sky.rain(helper, false);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "It should be out");
        Players.leaveAndSucceed(helper, player);
    }

    static void lyingOnTheGroundItGoesOutToo(GameTestHelper helper) {
        ItemEntity ember = helper.spawnItem(FireContent.EMBER.get(), new Vec3(2.5, 0, 2.5));
        ember.tick();
        Sky.pass(helper, 179 * SECOND);
        ember.tick();
        helper.assertTrue(ember.isAlive(), "It should live a little longer");
        Sky.pass(helper, 2 * SECOND);
        ember.tick();
        helper.assertFalse(ember.isAlive(), "It should be out");
        helper.succeed();
    }

    private static ServerPlayer playerWithEmber(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, 0.5)));
        player.setItemInHand(InteractionHand.MAIN_HAND, FireContent.EMBER.toStack());
        player.getInventory().tick();
        return player;
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/MadeInTheHandsTest.java`:

```diff
@@ -6,4 +6,5 @@
 import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.FLINT_SPEAR;
 import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.HAND_AXE;
+import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.LOOSE_STONE;
 import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.PLANT_FIBRE;
 import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.SPEAR_POINT;
@@ -11,4 +12,5 @@
 import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.THATCH_SLAB_ITEM;
 import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.THATCH_STAIRS_ITEM;
+import static io.github.chabelabela.evolutioncraft.fire.FireContent.FIRE_PIT_ITEM;
 import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HIDDEN;
 import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HINTED;
@@ -49,4 +51,5 @@
         assertMakes(helper, player, Items.WOODEN_SPEAR, 1, Items.STICK, FLINT_FLAKE);
         assertMakes(helper, player, FLINT_SPEAR, 1, Items.STICK, SPEAR_POINT, CORD);
+        assertMakes(helper, player, FIRE_PIT_ITEM, 1, LOOSE_STONE, LOOSE_STONE, LOOSE_STONE, LOOSE_STONE);
         Players.leaveAndSucceed(helper, player);
     }
@@ -126,12 +129,12 @@
         assertBook(helper, player);
         Knowledge.discover(player, discovery("sharp_edge"));
-        assertBook(helper, player, "thatch", "thatch_slab", "thatch_stairs", "wooden_spear");
+        assertBook(helper, player, "fire_pit", "thatch", "thatch_slab", "thatch_stairs", "wooden_spear");
         Knowledge.tell(player);
         Knowledge.discover(player, discovery("hand_axe"));
-        assertBook(helper, player, "sticks", "thatch", "thatch_slab", "thatch_stairs", "wooden_spear");
+        assertBook(helper, player, "fire_pit", "sticks", "thatch", "thatch_slab", "thatch_stairs", "wooden_spear");
 
         // Whoever dies before telling has never known how to make sticks
         ServerPlayer after = helper.getLevel().getServer().getPlayerList().respawn(player, false, Entity.RemovalReason.KILLED);
-        assertBook(helper, after, "thatch", "thatch_slab", "thatch_stairs", "wooden_spear");
+        assertBook(helper, after, "fire_pit", "thatch", "thatch_slab", "thatch_stairs", "wooden_spear");
         Players.leaveAndSucceed(helper, after);
     }
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -56,5 +56,8 @@
             WorldOriginTest.class);
     /** Each of these turns the clock and makes rain only within a single tick, so that they don't get in each other's way. */
-    private static final List<Class<?>> AT_ANY_TIME = List.of(PassingTimeTest.class);
+    private static final List<Class<?>> AT_ANY_TIME = List.of(
+            EmberTest.class,
+            FirePitTest.class,
+            PassingTimeTest.class);
 
     private GameTests() {
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:fire_pit/*'`
Expected: `error: cannot find symbol`, because there's no fire pit

- [x] **Step 3: Register the fire pit and the ember**

What burns is a data map, so that a later age or another mod can add its own fuel without code.

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FireContent.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

import com.mojang.serialization.Codec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/** Everything the fire part registers. */
public final class FireContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EvolutionCraft.ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EvolutionCraft.ID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EvolutionCraft.ID);

    public static final DeferredBlock<FirePitBlock> FIRE_PIT = BLOCKS.registerBlock("fire_pit", FirePitBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .sound(BlockSoundSets.STONE)
            .strength(1)
            .lightLevel(FirePitBlock::light)
            .noOcclusion()
            .pushReaction(PushReaction.POPPED));
    public static final DeferredItem<BlockItem> FIRE_PIT_ITEM = ITEMS.registerSimpleBlockItem(FIRE_PIT);
    static final Supplier<BlockEntityType<FirePit>> FIRE_PIT_ENTITY = BLOCK_ENTITIES.register("fire_pit",
            () -> new BlockEntityType<>(FirePit::new, FIRE_PIT.get()));

    static final Supplier<DataComponentType<EmberItem.Life>> EMBER_LIFE = COMPONENTS.registerComponentType("ember_life", builder -> builder
            .persistent(EmberItem.Life.CODEC)
            .networkSynchronized(EmberItem.Life.STREAM_CODEC)
            .ignoreSwapAnimation());
    public static final DeferredItem<EmberItem> EMBER = ITEMS.registerItem("ember", EmberItem::new, () -> new Item.Properties().stacksTo(1));

    private static final Codec<Integer> MINUTES = ExtraCodecs.POSITIVE_INT.fieldOf("minutes").codec();
    /** How long an item burns in a fire pit. */
    static final DataMapType<Item, Integer> FUEL = DataMapType.builder(EvolutionCraft.id("fuel"), Registries.ITEM, MINUTES).synced(MINUTES, false).build();

    private FireContent() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        COMPONENTS.register(modBus);
        modBus.addListener(RegisterDataMapTypesEvent.class, event -> event.register(FUEL));
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/EvolutionCraft.java`:

```diff
@@ -2,4 +2,5 @@
 
 import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
+import io.github.chabelabela.evolutioncraft.fire.FireContent;
 import io.github.chabelabela.evolutioncraft.knowledge.KnowledgeContent;
 import io.github.chabelabela.evolutioncraft.world.WorldContent;
@@ -27,4 +28,5 @@
         KnowledgeContent.register(modBus);
         CraftingContent.register(modBus);
+        FireContent.register(modBus);
         TABS.register(modBus);
     }
```

- [x] **Step 4: Let it burn and cook**

The block shows whether it burns and how much wood is in it, so players' computers know that without being told anything else. The block entity does everything in `passTime`. It never counts ticks but asks how much time has gone by, so sleeping, a fire that nobody was near and an ordinary tick are the same thing to it.

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FirePit.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import io.github.chabelabela.evolutioncraft.world.PassingTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** What happens in a fire pit: how long it burns, and what cooks on its stones. */
public final class FirePit extends BlockEntity {
    /** How much food fits on the stones around the fire. */
    public static final int PLACES = 4;
    /** The food lies this far from the middle, and this high. */
    public static final double FOOD_OUT = 5.5 / 16;
    public static final double FOOD_UP = 4.5 / 16;
    private static final int WOOD_FOR_ONE_LOG = 5 * Fire.MINUTE;
    private static final Codec<Fire> FIRE = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.INT.fieldOf("wood").forGetter(Fire::wood),
                    Codec.INT.fieldOf("glow").forGetter(Fire::glow),
                    Codec.INT.fieldOf("rain").forGetter(Fire::rain))
            .apply(instance, Fire::new));

    private final NonNullList<ItemStack> food = NonNullList.withSize(PLACES, ItemStack.EMPTY);
    private final int[] cooked = new int[PLACES];
    private Fire fire = Fire.NONE;
    /** In passing time: up to when we know what happened here. */
    private long knownUntil;

    public FirePit(BlockPos pos, BlockState state) {
        super(FireContent.FIRE_PIT_ENTITY.get(), pos, state);
    }

    /** Only the server keeps this up to date. The player's own computer has the block. */
    public Fire fire() {
        return this.fire;
    }

    /** Whether there's nothing left of its fire. The block says so, so this works on the player's own computer too. */
    boolean isCold() {
        return this.getBlockState().getValue(FirePitBlock.FIRE) == Stage.COLD;
    }

    /** What lies on its stones. The empty places are in the list too. */
    public NonNullList<ItemStack> food() {
        return this.food;
    }

    /** Whether this is something to put into a fire pit: wood, or food that isn't cooked yet. */
    static boolean takes(Level level, ItemStack stack) {
        return burnsFor(stack) > 0 || isRaw(level, stack);
    }

    private static int burnsFor(ItemStack stack) {
        Integer minutes = stack.typeHolder().getData(FireContent.FUEL);
        return minutes == null ? 0 : minutes * Fire.MINUTE;
    }

    /** Whether a fire would cook this. */
    public static boolean isRaw(Level level, ItemStack stack) {
        return level.recipeAccess().propertySet(RecipePropertySet.CAMPFIRE_INPUT).test(stack);
    }

    /** Puts one of these in. Says whether there was room for it. */
    boolean add(ServerPlayer player, ItemStack stack) {
        ServerLevel level = player.level();
        this.passTime(level);
        OptionalInt place = IntStream.range(0, PLACES).filter(free -> this.food.get(free).isEmpty()).findFirst();
        if (isRaw(level, stack) && place.isPresent()) {
            this.food.set(place.getAsInt(), stack.consumeAndReturn(1, player));
            this.cooked[place.getAsInt()] = 0;
            this.foodChanged();
            return true;
        }
        int wood = burnsFor(stack);
        if (wood == 0 || !this.fire.hasRoomFor(wood)) {
            return false;
        }
        stack.consume(1, player);
        this.burn(this.fire.with(wood));
        this.setChanged();
        Blocks.OAK_LOG.defaultBlockState().getSounds(level, this.worldPosition, player).placeSound()
                .ifPresent(sound -> level.playSound(null, this.worldPosition, sound, SoundSource.BLOCKS, 0.7F, 0.9F + 0.2F * level.getRandom().nextFloat()));
        return true;
    }

    /** Lights it. Says whether that worked: not in the rain. */
    boolean light(ServerPlayer player) {
        ServerLevel level = player.level();
        this.passTime(level);
        if (isTooWet(level, this.worldPosition)) {
            player.sendOverlayMessage(Component.translatable("message.evolutioncraft.too_wet"));
            return false;
        }
        this.burn(this.fire.lit());
        this.setChanged();
        level.playSound(null, this.worldPosition, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.4F, 0.8F + 0.4F * level.getRandom().nextFloat());
        return true;
    }

    static boolean isTooWet(Level level, BlockPos pit) {
        return level.isRainingAt(pit.above()); // the stones themselves count as a roof
    }

    /** Lets the time pass since we last looked: one tick, or the hours that everyone slept through, or as long as nobody was near. */
    void passTime(ServerLevel level) {
        long now = PassingTime.now(level);
        long before = this.knownUntil;
        this.knownUntil = now;
        if (now <= before || this.fire.isOut()) {
            return;
        }
        boolean raining = isTooWet(level, this.worldPosition);
        this.cook(level, this.fire.burns(now - before, raining));
        this.burn(this.fire.after(now - before, raining));
        if (raining && this.fire.isOut()) {
            level.playSound(null, this.worldPosition, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.7F, 1.6F + 0.8F * level.getRandom().nextFloat());
        }
    }

    private void cook(ServerLevel level, int ticks) {
        for (int place = 0; place < PLACES; place++) {
            SingleRecipeInput raw = new SingleRecipeInput(this.food.get(place));
            if (raw.isEmpty() || ticks == 0) {
                continue;
            }
            this.cooked[place] += ticks;
            Optional<RecipeHolder<CampfireCookingRecipe>> recipe = level.recipeAccess().getRecipeFor(RecipeType.CAMPFIRE_COOKING, raw, level);
            if (recipe.isEmpty() || this.cooked[place] >= recipe.get().value().cookingTime()) {
                ItemStack done = recipe.map(found -> found.value().assemble(raw)).orElse(raw.item());
                this.food.set(place, ItemStack.EMPTY);
                this.foodChanged();
                Containers.dropItemStack(level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), done);
            }
        }
    }

    /** This is what its fire is like now. Everyone sees it from the block. */
    private void burn(Fire now) {
        this.fire = now;
        Stage stage = now.isBurning() ? Stage.BURNING : now.isOut() ? Stage.COLD : Stage.GLOWING;
        BlockState before = this.getBlockState();
        BlockState after = before.setValue(FirePitBlock.FIRE, stage).setValue(FirePitBlock.WOOD, Mth.positiveCeilDiv(now.wood(), WOOD_FOR_ONE_LOG));
        if (after != before) {
            this.level.setBlock(this.worldPosition, after, Block.UPDATE_ALL);
        }
    }

    private void foodChanged() {
        this.setChanged();
        this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** On the player's own computer. */
    static void smoke(Level level, BlockPos pos, BlockState state, FirePit pit) {
        RandomSource random = level.getRandom();
        if (random.nextInt(9) == 0) {
            CampfireBlock.makeParticles(level, pos, false, false);
        }
        for (int place = 0; place < PLACES; place++) {
            if (!pit.food.get(place).isEmpty() && random.nextInt(5) == 0) {
                level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5 + foodX(place), pos.getY() + FOOD_UP + 0.05, pos.getZ() + 0.5 + foodZ(place), 0, 0.0005, 0);
            }
        }
    }

    /** Where the food in this place lies, seen from the middle. */
    public static double foodX(int place) {
        return Direction.from2DDataValue(place).getStepX() * FOOD_OUT;
    }

    public static double foodZ(int place) {
        return Direction.from2DDataValue(place).getStepZ() * FOOD_OUT;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        Containers.dropContents(this.level, pos, this.food);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.food);
        output.putIntArray("cooked", this.cooked);
        output.store("fire", FIRE, this.fire);
        output.putLong("known_until", this.knownUntil);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.food.clear();
        ContainerHelper.loadAllItems(input, this.food);
        System.arraycopy(input.getIntArray("cooked").map(cooked -> Arrays.copyOf(cooked, PLACES)).orElseGet(() -> new int[PLACES]), 0, this.cooked, 0, PLACES);
        this.fire = input.read("fire", FIRE).orElse(Fire.NONE);
        this.knownUntil = input.getLongOr("known_until", 0);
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

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FirePitBlock.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** A ring of stones with a fire in it, or without one. {@link FirePit} knows how long it burns. */
public final class FirePitBlock extends BaseEntityBlock {
    public static final EnumProperty<Stage> FIRE = EnumProperty.create("fire", Stage.class);
    /** How much wood you can see in it. */
    public static final IntegerProperty WOOD = IntegerProperty.create("wood", 0, 4);
    private static final VoxelShape SHAPE = Block.column(16, 0, 5);

    public enum Stage implements StringRepresentable {
        COLD(0), GLOWING(5), BURNING(14);

        private final int light;

        Stage(int light) {
            this.light = light;
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public FirePitBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FIRE, Stage.COLD).setValue(WOOD, 0));
    }

    static int light(BlockState state) {
        return state.getValue(FIRE).light;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FIRE, WOOD);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FirePit(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level instanceof ServerLevel serverLevel) {
            return createTickerHelper(type, FireContent.FIRE_PIT_ENTITY.get(), (same, pos, now, pit) -> pit.passTime(serverLevel));
        }
        return state.getValue(FIRE) == Stage.BURNING ? createTickerHelper(type, FireContent.FIRE_PIT_ENTITY.get(), FirePit::smoke) : null;
    }

    /** Puts in wood and food. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FirePit pit) || !FirePit.takes(level, stack)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        // If there's no room left, nothing else happens either: nobody wants to put a log on top of the fire, or to eat the raw meat
        return player instanceof ServerPlayer serverPlayer && pit.add(serverPlayer, stack) ? InteractionResult.SUCCESS_SERVER : InteractionResult.CONSUME;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean isPrecise) {
        if (state.getValue(FIRE) == Stage.BURNING && entity instanceof LivingEntity) {
            entity.hurt(level.damageSources().campfire(), 1);
        }
        super.entityInside(state, level, pos, entity, effects, isPrecise);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(FIRE) != Stage.BURNING) {
            return;
        }
        if (random.nextInt(10) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS,
                    0.5F + random.nextFloat(), 0.6F + 0.7F * random.nextFloat(), false);
        }
        if (random.nextInt(8) == 0) {
            level.addParticle(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, random.nextFloat() / 2, 0, random.nextFloat() / 2);
        }
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return context.getLevel().getFluidState(context.getClickedPos()).isEmpty() ? this.defaultBlockState() : null;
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

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public @Nullable PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
        return state.getValue(FIRE) == Stage.BURNING ? PathType.FIRE : null;
    }

    @Override
    public @Nullable PathType getAdjacentBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob, PathType originalType) {
        return state.getValue(FIRE) == Stage.BURNING ? PathType.FIRE_IN_NEIGHBOR : null;
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/fire/EmberItem.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.chabelabela.evolutioncraft.world.PassingTime;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.jspecify.annotations.Nullable;

/** A little fire in a handful of dry grass. It doesn't live long, and water kills it at once. */
public final class EmberItem extends Item {
    static final int LIVES = 3 * Fire.MINUTE;
    private static final int ORANGE = 0xE8772A;

    /**
     * How long an ember will live.
     *
     * @param until in passing time
     * @param seconds how many are left, for its bar
     */
    record Life(long until, int seconds) {
        static final Codec<Life> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        Codec.LONG.fieldOf("until").forGetter(Life::until),
                        Codec.INT.fieldOf("seconds").forGetter(Life::seconds))
                .apply(instance, Life::new));
        static final StreamCodec<ByteBuf, Life> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_LONG, Life::until, ByteBufCodecs.VAR_INT, Life::seconds, Life::new);
    }

    EmberItem(Properties properties) {
        super(properties);
    }

    /** Lights the fire pit. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof FirePit pit) || !pit.isCold()) {
            return InteractionResult.PASS;
        }
        if (context.getPlayer() instanceof ServerPlayer player && pit.light(player)) {
            context.getItemInHand().consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void inventoryTick(ItemStack ember, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (!stillGlows(ember, level, owner)) {
            ember.setCount(0);
            if (owner instanceof ServerPlayer player) {
                player.sendOverlayMessage(Component.translatable("message.evolutioncraft.ember_out"));
            }
        }
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack ember, ItemEntity entity) {
        if (entity.level() instanceof ServerLevel level && !stillGlows(ember, level, entity)) {
            entity.discard();
            return true;
        }
        return false;
    }

    /** Lets it get older. */
    private static boolean stillGlows(ItemStack ember, ServerLevel level, Entity bearer) {
        long now = PassingTime.now(level);
        Life life = ember.getOrDefault(FireContent.EMBER_LIFE, new Life(now + LIVES, 0));
        if (now >= life.until || bearer.isInWaterOrRain()) {
            level.playSound(null, bearer.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.3F, 1.8F + 0.4F * level.getRandom().nextFloat());
            return false;
        }
        Life older = new Life(life.until, Mth.positiveCeilDiv((int) (life.until - now), 20));
        if (!older.equals(life)) {
            ember.set(FireContent.EMBER_LIFE, older);
        }
        return true;
    }

    @Override
    public boolean isBarVisible(ItemStack ember) {
        return ember.has(FireContent.EMBER_LIFE);
    }

    @Override
    public int getBarWidth(ItemStack ember) {
        return Math.round(ember.get(FireContent.EMBER_LIFE).seconds * 20 * (float) MAX_BAR_WIDTH / LIVES);
    }

    @Override
    public int getBarColor(ItemStack ember) {
        return ORANGE;
    }
}
```

- [x] **Step 5: Draw the food on its stones**

`src/main/java/io/github/chabelabela/evolutioncraft/client/FirePitRenderer.java`:

```java
package io.github.chabelabela.evolutioncraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.fire.FirePit;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jspecify.annotations.Nullable;

/** Draws the food on the stones of a fire pit. Everything else about it is an ordinary model. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class FirePitRenderer implements BlockEntityRenderer<FirePit, FirePitRenderer.State> {
    private static final float SIZE = 0.35F;
    private final ItemModelResolver models;

    private FirePitRenderer(BlockEntityRendererProvider.Context context) {
        this.models = context.itemModelResolver();
    }

    @SubscribeEvent
    static void register(RegisterEvent event) {
        BlockEntityRendererProvider<FirePit, State> provider = FirePitRenderer::new;
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, EvolutionCraft.id("fire_pit"), () -> provider);
    }

    static final class State extends BlockEntityRenderState {
        private List<ItemStackRenderState> food = List.of();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FirePit pit, State state, float partialTicks, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(pit, state, partialTicks, camera, breakProgress);
        state.food = new ArrayList<>();
        for (int place = 0; place < FirePit.PLACES; place++) {
            ItemStackRenderState item = new ItemStackRenderState();
            this.models.updateForTopItem(item, pit.food().get(place), ItemDisplayContext.FIXED, pit.getLevel(), null, place);
            state.food.add(item);
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int place = 0; place < state.food.size(); place++) {
            if (!state.food.get(place).isEmpty()) {
                poseStack.pushPose();
                poseStack.translate(0.5 + FirePit.foodX(place), FirePit.FOOD_UP, 0.5 + FirePit.foodZ(place));
                poseStack.rotateDegrees(Axis.YP, 90 * place + 20);
                poseStack.rotateDegrees(Axis.XP, 90);
                poseStack.scale(SIZE, SIZE, SIZE);
                state.food.get(place).submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                poseStack.popPose();
            }
        }
    }
}
```

- [x] **Step 6: Add the data**

All of Minecraft's recipes are switched off, so the cooked food needs its own files. They're campfire recipes, and their results are Minecraft's items.

`src/main/resources/data/evolutioncraft/data_maps/item/fuel.json`:

```json
{
  "values": {
    "#minecraft:logs_that_burn": {"minutes": 5},
    "minecraft:stick": {"minutes": 1}
  }
}
```

`src/main/resources/data/evolutioncraft/loot_table/blocks/fire_pit.json`:

```json
{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [{"type": "minecraft:item", "name": "evolutioncraft:fire_pit"}],
      "condition": {"type": "minecraft:survives_explosion"}
    }
  ],
  "random_sequence": "evolutioncraft:blocks/fire_pit"
}
```

`src/main/resources/data/evolutioncraft/recipe/fire_pit.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "misc",
  "ingredients": ["evolutioncraft:loose_stone", "evolutioncraft:loose_stone", "evolutioncraft:loose_stone", "evolutioncraft:loose_stone"],
  "result": {"id": "evolutioncraft:fire_pit"},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/cooked_beef.json`:

```json
{
  "type": "minecraft:campfire_cooking",
  "category": "food",
  "ingredient": "minecraft:beef",
  "result": {"id": "minecraft:cooked_beef"},
  "cookingtime": 600,
  "experience": 0,
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/cooked_chicken.json`:

```json
{
  "type": "minecraft:campfire_cooking",
  "category": "food",
  "ingredient": "minecraft:chicken",
  "result": {"id": "minecraft:cooked_chicken"},
  "cookingtime": 600,
  "experience": 0,
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/cooked_cod.json`:

```json
{
  "type": "minecraft:campfire_cooking",
  "category": "food",
  "ingredient": "minecraft:cod",
  "result": {"id": "minecraft:cooked_cod"},
  "cookingtime": 600,
  "experience": 0,
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/cooked_mutton.json`:

```json
{
  "type": "minecraft:campfire_cooking",
  "category": "food",
  "ingredient": "minecraft:mutton",
  "result": {"id": "minecraft:cooked_mutton"},
  "cookingtime": 600,
  "experience": 0,
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/cooked_porkchop.json`:

```json
{
  "type": "minecraft:campfire_cooking",
  "category": "food",
  "ingredient": "minecraft:porkchop",
  "result": {"id": "minecraft:cooked_porkchop"},
  "cookingtime": 600,
  "experience": 0,
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/cooked_rabbit.json`:

```json
{
  "type": "minecraft:campfire_cooking",
  "category": "food",
  "ingredient": "minecraft:rabbit",
  "result": {"id": "minecraft:cooked_rabbit"},
  "cookingtime": 600,
  "experience": 0,
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/cooked_salmon.json`:

```json
{
  "type": "minecraft:campfire_cooking",
  "category": "food",
  "ingredient": "minecraft:salmon",
  "result": {"id": "minecraft:cooked_salmon"},
  "cookingtime": 600,
  "experience": 0,
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/sharp_edge.json`:

```diff
@@ -6,5 +6,6 @@
     "evolutioncraft:thatch",
     "evolutioncraft:thatch_slab",
-    "evolutioncraft:thatch_stairs"
+    "evolutioncraft:thatch_stairs",
+    "evolutioncraft:fire_pit"
   ]
 }
```

`src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/carried_fire.json`:

```diff
@@ -4,4 +4,13 @@
   "needs": [
     "evolutioncraft:sharp_edge"
+  ],
+  "opens": [
+    "evolutioncraft:cooked_beef",
+    "evolutioncraft:cooked_porkchop",
+    "evolutioncraft:cooked_mutton",
+    "evolutioncraft:cooked_chicken",
+    "evolutioncraft:cooked_rabbit",
+    "evolutioncraft:cooked_cod",
+    "evolutioncraft:cooked_salmon"
   ]
 }
```

`src/main/resources/data/minecraft/tags/block/blocks_motion_no_leaves.json`:

```diff
@@ -3,4 +3,5 @@
     "evolutioncraft:basket",
     "evolutioncraft:dark_earth",
+    "evolutioncraft:fire_pit",
     "evolutioncraft:thatch",
     "evolutioncraft:thatch_slab",
```

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -4,4 +4,5 @@
   "block.evolutioncraft.dark_earth": "Dark Earth",
   "block.evolutioncraft.fallen_branch": "Fallen Branch",
+  "block.evolutioncraft.fire_pit": "Fire Pit",
   "block.evolutioncraft.flint_core": "Flint Core",
   "block.evolutioncraft.loose_flint": "Flint",
@@ -12,4 +13,5 @@
   "block.evolutioncraft.thatch_stairs": "Thatch Stairs",
   "item.evolutioncraft.cord": "Cord",
+  "item.evolutioncraft.ember": "Ember",
   "item.evolutioncraft.flint_flake": "Flint Flake",
   "item.evolutioncraft.flint_spear": "Flint Spear",
@@ -87,4 +89,5 @@
   "knowledge.evolutioncraft.not_the_first.page": "We thought that we were the first.",
   "message.evolutioncraft.discovered": "%s: new in your Chronicle (%s)",
+  "message.evolutioncraft.ember_out": "The ember has gone out",
   "message.evolutioncraft.how.cut": "%s with a flint flake: cut the grass",
   "message.evolutioncraft.how.finish": "Hold %s to finish it",
@@ -95,4 +98,5 @@
   "message.evolutioncraft.open_chronicle": "Press %s to open your Chronicle",
   "message.evolutioncraft.other_world": "This world wasn't made for Evolution Craft. Please open it without the mod.",
+  "message.evolutioncraft.too_wet": "The rain keeps it out",
   "screen.evolutioncraft.chronicle": "Chronicle",
   "screen.evolutioncraft.chronicle.needed": "Still needed to end this age: %s",
```

- [x] **Step 7: Make the pictures and models**

A box can now glow in the dark and use one of several pictures.

`tools/art.py`:

```diff
@@ -20,4 +20,7 @@
 REED = ["#64512a", "#7d6733", "#94803f", "#ab954e", "#c3ad63"]
 CHALK = ["#a39c8c", "#b3ac9b", "#c2bbaa", "#cfc9b9"]
+ASH = ["#33302d", "#403c39", "#4f4b47", "#625d58"]
+CHARRED = ["#0f0d0c", "#181513", "#221d1a", "#2f2823"]
+GLOW = ["#5a1a0b", "#9a2f0c", "#d8590f", "#f58a1f", "#ffc24a"]
 
 # The letters in the drawings of stone tools, from the outline to the light on the sharp edge
@@ -74,4 +77,62 @@
 
 
+def bark(name, palette, seed):
+    """Upright streaks, like the side of a trunk."""
+    dice = random.Random(seed)
+    image = Image.new("RGBA", (16, 16))
+    for x in range(16):
+        y = dice.randrange(16)
+        for _ in range(4):  # one streak after the other, until the column is full
+            shade = dice.randrange(len(palette))
+            for _ in range(dice.randint(3, 7)):
+                image.putpixel((x, y % 16), rgba(palette[shade]))
+                y += 1
+    for x in range(16):
+        for y in range(16):
+            if image.getpixel((x, y))[3] == 0:
+                image.putpixel((x, y), rgba(palette[1]))
+    save_texture(f"block/{name}", image)
+
+
+def pulse(name, spots, phases=(0, 1, 2, 1)):
+    """Something that glows, now more and now less. Spots says how hot each pixel is, from 0 to 1. Everything else stays free."""
+    image = Image.new("RGBA", (16, 16 * len(phases)))
+    for frame, phase in enumerate(phases):
+        for (x, y), heat in spots.items():
+            shade = heat * (len(GLOW) - 1) + (0.6 * phase - 0.6 if (x * 7 + y * 3) % 5 < 3 else 0)
+            image.putpixel((x, y + 16 * frame), rgba(GLOW[max(0, min(len(GLOW) - 1, round(shade)))]))
+    save_texture(f"block/{name}", image)
+    path = ASSETS / f"textures/block/{name}.png.mcmeta"
+    path.write_text(json.dumps({"animation": {"interpolate": True, "frametime": 12}}, indent=2) + "\n")
+
+
+def cracks(seed):
+    """Lines that wander down the side of a trunk, for pulse. They meet again at the edge, so that it tiles."""
+    dice = random.Random(seed)
+    spots = {}
+    for start in (2, 7, 12):
+        x = start
+        for y in range(16):
+            spots[x % 16, y] = 0.6 + 0.4 * dice.random()
+            for side in (-1, 1):
+                if dice.random() < 0.35:
+                    spots.setdefault(((x + side) % 16, y), 0.25 * dice.random())
+            home = x - start
+            x += dice.choice([-1, 0, 0, 1]) if y < 12 else -(home > 0) + (home < 0)
+    return spots
+
+
+def coals(seed):
+    """Lumps with a glow between them, for pulse."""
+    dice = random.Random(seed)
+    middles = [(dice.uniform(0, 16), dice.uniform(0, 16)) for _ in range(14)]
+    spots = {}
+    for y in range(16):
+        for x in range(16):
+            near = sorted(min(abs(x - a), 16 - abs(x - a)) ** 2 + min(abs(y - b), 16 - abs(y - b)) ** 2 for a, b in middles)
+            spots[x, y] = max(0.0, 1 - (near[1] - near[0]) / 7)
+    return spots
+
+
 def picture(colours, rows):
     """One letter per pixel, and a dot for nothing."""
@@ -140,15 +201,17 @@
 # Models
 
-def box(start, end, turn=None):
-    """A box from one corner to the other, in pixels. Turn is an angle around the upright line through a point."""
+def box(start, end, turn=None, texture="all", glow=0):
+    """A box from one corner to the other, in pixels. Turn is an angle around the upright line through a point. Glow goes up to 15."""
     (x1, y1, z1), (x2, y2, z2) = start, end
     faces = {
-        "up": {"uv": [x1, z1, x2, z2], "texture": "#all"},
-        "down": {"uv": [x1, 16 - z2, x2, 16 - z1], "texture": "#all"},
-        "north": {"uv": [16 - x2, 16 - y2, 16 - x1, 16 - y1], "texture": "#all"},
-        "south": {"uv": [x1, 16 - y2, x2, 16 - y1], "texture": "#all"},
-        "west": {"uv": [z1, 16 - y2, z2, 16 - y1], "texture": "#all"},
-        "east": {"uv": [16 - z2, 16 - y2, 16 - z1, 16 - y1], "texture": "#all"},
+        "up": {"uv": [x1, z1, x2, z2]},
+        "down": {"uv": [x1, 16 - z2, x2, 16 - z1]},
+        "north": {"uv": [16 - x2, 16 - y2, 16 - x1, 16 - y1]},
+        "south": {"uv": [x1, 16 - y2, x2, 16 - y1]},
+        "west": {"uv": [z1, 16 - y2, z2, 16 - y1]},
+        "east": {"uv": [16 - z2, 16 - y2, 16 - z1, 16 - y1]},
     }
+    for face in faces.values():
+        face["texture"] = f"#{texture}"
     if y1 == 0:
         faces["down"]["cullface"] = "down"
@@ -156,7 +219,15 @@
     if turn:
         element["rotation"] = {"origin": turn[0], "axis": "y", "angle": turn[1]}
+    if glow:
+        element["light_emission"] = glow
     return element
 
 
+def model(name, textures, boxes):
+    """A model made of several textures, the first of which is also its dust. Without a colon in the name, a texture is one of ours."""
+    paths = {key: path if ":" in path else f"evolutioncraft:block/{path}" for key, path in textures.items()}
+    save_json(f"models/block/{name}", {"textures": {"particle": next(iter(paths.values()))} | paths, "elements": boxes})
+
+
 def block(name, boxes=None):
     """A block that lies in one of four directions. Without boxes it's a full cube."""
@@ -299,4 +370,22 @@
 .....o..........
 """)
+drawing("ember", {"o": "#2f2a14", "d": "#5f5426", "m": "#8a7a3a", "l": "#b3a052", "r": "#9a2f0c", "f": "#f58a1f", "y": "#ffd76a", "s": "#9b9690"}, """
+.........s......
+........s.......
+........s.......
+.........s......
+.......s........
+......ryfr......
+.....rfyyfr.....
+...omrfyyyfrmo..
+..olmmrfyfrmmlo.
+.oldmlmrrrmlmdlo
+.odlmmldmldmmldo
+..odllmmlmmlldo.
+...oodmllmmdoo..
+.....oodddoo....
+.......ooo......
+................
+""")
 CORD = {"o": "#3d3118", "d": "#6b5728", "m": "#8f783a", "l": "#b39a55", "h": "#cdb878"}
 drawing("cord", CORD, """
@@ -424,2 +513,51 @@
 save_json("models/block/flint_core", {"textures": {"particle": "evolutioncraft:block/loose_flint"}})
 save_json("blockstates/flint_core", {"variants": {"": {"model": "evolutioncraft:block/flint_core"}}})
+
+bark("charred_log", CHARRED, seed=8)
+pulse("glowing_cracks", cracks(seed=3))
+
+# The fire pit: a ring of stones, the logs one by one, and what the fire looks like
+grain("ash", ASH, seed=10, stretch=0)
+pulse("embers", coals(seed=12))
+model("fire_pit", {"stone": "loose_stone", "ash": "ash"}, [
+    box((3, 0, 3), (13, 0.5, 13), texture="ash"),
+    box((5.25, 0, 0.75), (10.5, 4, 4.5), texture="stone"),
+    box((5.5, 0, 11.5), (10.75, 4, 15.25), texture="stone"),
+    box((0.75, 0, 5.5), (4.5, 4, 10.75), texture="stone"),
+    box((11.5, 0, 5.25), (15.25, 4, 10.5), texture="stone"),
+    box((1.5, 0, 2), (6, 3, 5.5), turn=([3.75, 0, 3.75], 45), texture="stone"),
+    box((10, 0, 2), (14.5, 3.5, 5.5), turn=([12.25, 0, 3.75], -45), texture="stone"),
+    box((1.5, 0, 10.5), (6, 3.5, 14), turn=([3.75, 0, 12.25], -45), texture="stone"),
+    box((10, 0, 10.5), (14.5, 3, 14), turn=([12.25, 0, 12.25], 45), texture="stone"),
+])
+LOGS = [
+    box((3.75, 0.5, 6), (12.25, 3, 8.5), turn=([8, 0, 8], 45), texture="log"),
+    box((3.75, 0.5, 8), (12.25, 3, 10.5), turn=([8, 0, 8], -45), texture="log"),
+    box((3.5, 3, 7), (12.5, 5.5, 9.5), turn=([8, 0, 8], 20), texture="log"),
+    box((6.5, 5.5, 3.5), (9, 8, 12.5), turn=([8, 0, 8], 15), texture="log"),
+]
+parts = [{"apply": {"model": "evolutioncraft:block/fire_pit"}}]
+for number, log in enumerate(LOGS, start=1):
+    enough = "|".join(str(wood) for wood in range(number, len(LOGS) + 1))
+    model(f"fire_pit_log_{number}", {"log": "fallen_branch"}, [log])
+    hot = [json.loads(json.dumps(log).replace("#log", f"#{layer}")) for layer in ("log", "cracks")]
+    hot[1]["light_emission"] = 15
+    model(f"fire_pit_burning_log_{number}", {"log": "charred_log", "cracks": "glowing_cracks"}, hot)
+    parts.append({"when": {"wood": enough, "fire": "cold"}, "apply": {"model": f"evolutioncraft:block/fire_pit_log_{number}"}})
+    parts.append({"when": {"wood": enough, "fire": "glowing|burning"}, "apply": {"model": f"evolutioncraft:block/fire_pit_burning_log_{number}"}})
+model("fire_pit_embers", {"embers": "embers"}, [
+    box((4.5, 0.5, 4.5), (11.5, 1, 11.5), texture="embers", glow=15),
+    box((6, 1, 6.5), (8.5, 2.25, 9), turn=([7.25, 0, 7.75], 30), texture="embers", glow=15),
+    box((8.5, 1, 8), (10.5, 2, 10), turn=([9.5, 0, 9], -20), texture="embers", glow=15),
+    box((8, 1, 5), (9.5, 1.75, 6.5), texture="embers", glow=15),
+])
+parts.append({"when": {"fire": "glowing|burning"}, "apply": {"model": "evolutioncraft:block/fire_pit_embers"}})
+FLAME = {"uv": [0, 0, 16, 16], "texture": "#fire"}
+upright = {"rotation": {"origin": [8, 8, 8], "axis": "y", "angle": 45, "rescale": True}, "shade_direction_override": "up", "light_emission": 15}
+model("fire_pit_flames", {"fire": "minecraft:block/campfire_fire"}, [
+    {"from": [2.5, 1.5, 8], "to": [13.5, 16.5, 8], "faces": {"north": FLAME, "south": FLAME}} | upright,
+    {"from": [8, 1.5, 2.5], "to": [8, 16.5, 13.5], "faces": {"west": FLAME, "east": FLAME}} | upright,
+])
+parts.append({"when": {"fire": "burning"}, "apply": {"model": "evolutioncraft:block/fire_pit_flames"}})
+save_json("blockstates/fire_pit", {"multipart": parts})
+block_item("fire_pit")
```

Run: `python3 tools/art.py`

- [x] **Step 8: See them pass**

Run: `./gradlew build runGameTestServer`
Expected: `BUILD SUCCESSFUL` and `All 121 required tests passed`

- [x] **Step 9: Break it once**

| Change | Must fail |
|---|---|
| In `FirePit.isTooWet`, `level.isRainingAt(pit.above())` to `false` | `fire_pit/rain_puts_it_out_in_thirty_seconds` |
| In `FirePit.isTooWet`, `level.isRainingAt(pit.above())` to `level.isRaining()` | `fire_pit/a_roof_keeps_the_rain_out` |
| In `FirePit.passTime`, cook for `(int) (now - before)` and not for `this.fire.burns(now - before, raining)` | `fire_pit/cooks_only_while_it_burns` |
| In `FirePit.add`, take away `this.cooked[place.getAsInt()] = 0;` | `fire_pit/cooks_four_things_at_once` |
| In `FirePit.preRemoveSideEffects`, take away `Containers.dropContents(…)` | `fire_pit/gives_back_what_lies_in_it` |
| In `FirePit.saveAdditional`, take away the line with `"cooked"` | `fire_pit/is_saved_and_loaded` |
| In `FirePit.saveAdditional`, take away the line with `"known_until"` | `fire_pit/is_saved_and_loaded` |
| In `FirePitBlock`, `GLOWING(5)` to `GLOWING(6)` | `fire_pit/gives_light` |
| In `FirePitBlock.canSurvive`, return `true` | `fire_pit/needs_solid_ground` |
| In `fuel.json`, 2 minutes for a stick | `fire_pit/a_stick_burns_one_minute` |
| In `cooked_cod.json`, `"cookingtime": 700` | `fire_pit/cooks_four_things_at_once` |
| In `EmberItem`, `LIVES = 3 * Fire.MINUTE` to 2 | `ember/it_lives_three_minutes` |
| In `EmberItem.stillGlows`, take away `\|\| bearer.isInWaterOrRain()` | `ember/rain_kills_it` |
| In `EmberItem.onEntityItemUpdate`, take away `entity.discard();` | `ember/lying_on_the_ground_it_goes_out_too` |
| Rename `loot_table/blocks/fire_pit.json` | `content/every_block_drops_something` |
| In `sharp_edge.json`, take away `"evolutioncraft:fire_pit"` | `made_in_the_hands/every_recipe_is_opened_by_one_discovery` |

- [x] **Step 10: Commit**

```bash
git add -A && git commit -m "feat: add the fire pit, embers and cooking"
```

## Task 5: The home

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/HomeTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/tribe/TribeContent.java`, `Home.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/fire/TribeFires.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/tribe/Tribes.java`, `fire/FirePit.java`, `fire/FirePitBlock.java`, `knowledge/Discovery.java`, `EvolutionCraft.java`
- Modify: `src/main/resources/assets/evolutioncraft/lang/en_us.json`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/HomeTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.tribe.Home;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class HomeTest {
    private static final BlockPos NEXT_TO_IT = Pits.PIT.east();
    private static final BlockPos TOO_FAR_AWAY = Pits.PIT.east(9);

    static void theFirstFireIsTheHome(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        helper.assertValueEqual(Home.of(Tribes.of(player)), Optional.empty(), "home before there's a fire");
        Pits.light(helper, player);
        assertHome(helper, player, Pits.PIT);
        helper.assertValueEqual(Home.of(Players.savedAndLoadedTribe(helper, player)), Home.of(Tribes.of(player)), "home after saving and loading");
        helper.setBlock(NEXT_TO_IT, FireContent.FIRE_PIT.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, FireContent.EMBER.toStack());
        Players.click(helper, player, NEXT_TO_IT, new Vec3(0.5, 0.3, 0.5), Direction.UP);
        helper.assertBlockProperty(NEXT_TO_IT, FirePitBlock.FIRE, Stage.GLOWING);
        assertHome(helper, player, Pits.PIT); // the second fire is only a fire
        ServerPlayer other = Players.join(helper);
        Sky.pass(helper, DayTime.DAY, Pits.PIT);
        Pits.light(helper, other);
        helper.assertValueEqual(Home.of(Tribes.of(other)), Optional.empty(), "home of somebody who lights the fire of another tribe");
        Players.leaveAndSucceed(helper, player, other);
    }

    static void aNewFirePitTakesThePlaceOfALostOne(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.light(helper, player);
        build(helper, player, NEXT_TO_IT);
        assertHome(helper, player, Pits.PIT); // the old one is still there
        helper.destroyBlock(NEXT_TO_IT);
        helper.destroyBlock(Pits.PIT);
        assertHome(helper, player, Pits.PIT);
        ServerPlayer other = Players.join(helper);
        build(helper, other, NEXT_TO_IT);
        assertHome(helper, player, Pits.PIT); // somebody else's doesn't count
        helper.destroyBlock(NEXT_TO_IT);
        helper.setBlock(TOO_FAR_AWAY.below(), Blocks.STONE);
        build(helper, player, TOO_FAR_AWAY);
        assertHome(helper, player, Pits.PIT);
        helper.setBlock(TOO_FAR_AWAY, Blocks.AIR); // this is outside of the area that's cleaned up between tests
        helper.setBlock(TOO_FAR_AWAY.below(), Blocks.AIR);
        build(helper, player, NEXT_TO_IT);
        assertHome(helper, player, NEXT_TO_IT);
        Players.leaveAndSucceed(helper, player, other);
    }

    static void aFireThatLivesThroughTheNightTeachesHowItLives(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Players.learn(player, "sharp_edge", "carried_fire");
        ServerPlayer farAway = Players.join(helper);
        Tribes.join(farAway, Tribes.of(player));
        farAway.snapTo(helper.absoluteVec(new Vec3(Home.RADIUS + 5, 0, 2)));
        Sky.passUntil(helper, DayTime.DARK - 100); // the lightning only comes at sunset, so this is early enough
        burnTwoLogs(helper, player);
        Sky.passUntil(helper, DayTime.DAY - 100);
        Sky.pass(helper, 2, Pits.PIT);
        Players.assertState(helper, player, "kindling", DiscoveryState.HINTED);
        Sky.pass(helper, 200, Pits.PIT);
        Players.assertState(helper, player, "kindling", DiscoveryState.YOURS);
        Players.assertState(helper, farAway, "kindling", DiscoveryState.HINTED);
        Players.leaveAndSucceed(helper, player, farAway);
    }

    static void aFireThatWasLitAtNightDoesNot(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Players.learn(player, "sharp_edge", "carried_fire");
        Sky.passUntil(helper, DayTime.DARK + 100);
        burnTwoLogs(helper, player);
        Sky.passUntil(helper, 0);
        Sky.pass(helper, 2, Pits.PIT);
        Players.assertState(helper, player, "kindling", DiscoveryState.HINTED);
        Players.leaveAndSucceed(helper, player);
    }

    private static void burnTwoLogs(GameTestHelper helper, ServerPlayer player) {
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
    }

    private static void build(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
        player.setItemInHand(InteractionHand.MAIN_HAND, FireContent.FIRE_PIT_ITEM.toStack());
        Players.click(helper, player, pos.below(), new Vec3(0.5, 1, 0.5), Direction.UP);
        helper.assertBlockPresent(FireContent.FIRE_PIT.get(), pos);
    }

    private static void assertHome(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
        helper.assertValueEqual(Home.of(Tribes.of(player)), Optional.of(new GlobalPos(helper.getLevel().dimension(), helper.absolutePos(pos))), "home");
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -59,4 +59,5 @@
             EmberTest.class,
             FirePitTest.class,
+            HomeTest.class,
             PassingTimeTest.class);
 
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:home/*'`
Expected: `error: cannot find symbol`, because there's no `Home`

- [x] **Step 3: Remember where a tribe lives**

The home is a place and not a fire pit, so it stays when the fire pit is gone.

`src/main/java/io/github/chabelabela/evolutioncraft/tribe/TribeContent.java`:

```java
package io.github.chabelabela.evolutioncraft.tribe;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.function.Supplier;
import net.minecraft.core.GlobalPos;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Everything the tribe part registers. */
public final class TribeContent {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EvolutionCraft.ID);

    /** On a tribe: where its home is. */
    static final Supplier<AttachmentType<GlobalPos>> HOME = ATTACHMENTS.register("home", () -> AttachmentType.<GlobalPos>builder(() -> {
        throw new IllegalStateException("A tribe without a home has nothing here");
    }).serialize(GlobalPos.CODEC.fieldOf("at")).build());

    private TribeContent() {
    }

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/tribe/Home.java`:

```java
package io.github.chabelabela.evolutioncraft.tribe;

import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Where a tribe lives: the place of its fire. A tribe has none until it lights its first one, and keeps it even if that fire pit is gone. */
public final class Home {
    /** Everything this near counts as lived in. */
    public static final int RADIUS = 48;

    private Home() {
    }

    public static Optional<GlobalPos> of(Tribe tribe) {
        return tribe.getExistingData(TribeContent.HOME);
    }

    public static void move(Tribe tribe, GlobalPos to) {
        tribe.setData(TribeContent.HOME, to);
    }

    /** The tribe that has its home exactly here. */
    public static Optional<Tribe> livingAt(MinecraftServer server, GlobalPos pos) {
        return Tribes.all(server).filter(tribe -> of(tribe).filter(pos::equals).isPresent()).findFirst();
    }

    /** Whether this player is near this place. */
    public static boolean isNear(ServerPlayer player, GlobalPos home) {
        return player.level().dimension() == home.dimension() && player.blockPosition().closerThan(home.pos(), RADIUS + 0.5);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/tribe/Tribes.java`:

```diff
@@ -6,4 +6,5 @@
 import java.util.List;
 import java.util.UUID;
+import java.util.stream.Stream;
 import net.minecraft.server.MinecraftServer;
 import net.minecraft.server.level.ServerPlayer;
@@ -27,4 +28,8 @@
     }
 
+    public static Stream<Tribe> all(MinecraftServer server) {
+        return in(server).all.stream();
+    }
+
     public static Tribe of(ServerPlayer player) {
         return in(player.level().getServer()).of(player.getUUID());
```

`src/main/java/io/github/chabelabela/evolutioncraft/EvolutionCraft.java`:

```diff
@@ -4,4 +4,5 @@
 import io.github.chabelabela.evolutioncraft.fire.FireContent;
 import io.github.chabelabela.evolutioncraft.knowledge.KnowledgeContent;
+import io.github.chabelabela.evolutioncraft.tribe.TribeContent;
 import io.github.chabelabela.evolutioncraft.world.WorldContent;
 import net.minecraft.core.registries.BuiltInRegistries;
@@ -26,4 +27,5 @@
     public EvolutionCraft(IEventBus modBus) {
         WorldContent.register(modBus);
+        TribeContent.register(modBus);
         KnowledgeContent.register(modBus);
         CraftingContent.register(modBus);
```

- [x] **Step 4: Let the fire make it**

`src/main/java/io/github/chabelabela/evolutioncraft/fire/TribeFires.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.tribe.Home;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** What a tribe has to do with its fires: which of them is its home, and what they teach. */
final class TribeFires {
    /** This near to the old one, a new fire pit takes the place of a home that was destroyed. */
    private static final int SAME_PLACE = 8;

    private TribeFires() {
    }

    /** A player has lit this one. Their tribe lives at the first one. */
    static void lit(ServerPlayer player, GlobalPos pos) {
        if (Home.of(Tribes.of(player)).isEmpty()) {
            makeHome(player, pos);
        }
    }

    /** A player has put down a new one. */
    static void built(ServerPlayer player, GlobalPos pos) {
        Home.of(Tribes.of(player))
                .filter(home -> home.dimension() == pos.dimension() && home.pos().closerThan(pos.pos(), SAME_PLACE + 0.5) && !(player.level().getBlockEntity(home.pos()) instanceof FirePit))
                .ifPresent(home -> makeHome(player, pos));
    }

    /** From now on, the player's tribe lives here. Says whether that worked: not where somebody else lives. */
    static boolean makeHome(ServerPlayer player, GlobalPos pos) {
        if (Home.livingAt(player.level().getServer(), pos).isPresent()) {
            return false;
        }
        Home.move(Tribes.of(player), pos);
        player.sendOverlayMessage(Component.translatable("message.evolutioncraft.home"));
        return true;
    }

    /** Whoever lives at this fire has seen how it lives. */
    static void livedThroughTheNight(ServerLevel level, GlobalPos pos) {
        Home.livingAt(level.getServer(), pos).stream()
                .flatMap(tribe -> tribe.playersOnline(level.getServer()))
                .filter(player -> Home.isNear(player, pos))
                .forEach(player -> Knowledge.discover(player, Discovery.KINDLING));
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FirePitBlock.java`:

```diff
@@ -4,4 +4,5 @@
 import net.minecraft.core.BlockPos;
 import net.minecraft.core.Direction;
+import net.minecraft.core.GlobalPos;
 import net.minecraft.core.particles.ParticleTypes;
 import net.minecraft.server.level.ServerLevel;
@@ -127,4 +128,12 @@
     }
 
+    @Override
+    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
+        super.setPlacedBy(level, pos, state, by, stack);
+        if (by instanceof ServerPlayer player) {
+            TribeFires.built(player, new GlobalPos(level.dimension(), pos));
+        }
+    }
+
     @Override
     protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
```

The fire remembers when it was lit. If it's still alive when the sun rises, and was lit before the last colour left the sky, it has lived through the night.

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FirePit.java`:

```diff
@@ -4,4 +4,5 @@
 import com.mojang.serialization.codecs.RecordCodecBuilder;
 import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
+import io.github.chabelabela.evolutioncraft.world.DayTime;
 import io.github.chabelabela.evolutioncraft.world.PassingTime;
 import java.util.Arrays;
@@ -11,4 +12,5 @@
 import net.minecraft.core.BlockPos;
 import net.minecraft.core.Direction;
+import net.minecraft.core.GlobalPos;
 import net.minecraft.core.HolderGetter;
 import net.minecraft.core.NonNullList;
@@ -59,6 +61,7 @@
     private final int[] cooked = new int[PLACES];
     private Fire fire = Fire.NONE;
-    /** In passing time: up to when we know what happened here. */
+    /** In passing time: up to when we know what happened here, and when it was lit. */
     private long knownUntil;
+    private long litAt;
 
     public FirePit(BlockPos pos, BlockState state) {
@@ -128,6 +131,8 @@
         }
         this.burn(this.fire.lit());
+        this.litAt = this.knownUntil;
         this.setChanged();
         level.playSound(null, this.worldPosition, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.4F, 0.8F + 0.4F * level.getRandom().nextFloat());
+        TribeFires.lit(player, new GlobalPos(level.dimension(), this.worldPosition));
         return true;
     }
@@ -151,4 +156,8 @@
             level.playSound(null, this.worldPosition, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.7F, 1.6F + 0.8F * level.getRandom().nextFloat());
         }
+        long sunrise = now - DayTime.now(level);
+        if (before < sunrise && this.litAt <= sunrise - (DayTime.DAY - DayTime.DARK) && !this.fire.isOut()) {
+            TribeFires.livedThroughTheNight(level, new GlobalPos(level.dimension(), this.worldPosition));
+        }
     }
 
@@ -221,4 +230,5 @@
         output.store("fire", FIRE, this.fire);
         output.putLong("known_until", this.knownUntil);
+        output.putLong("lit_at", this.litAt);
     }
 
@@ -231,4 +241,5 @@
         this.fire = input.read("fire", FIRE).orElse(Fire.NONE);
         this.knownUntil = input.getLongOr("known_until", 0);
+        this.litAt = input.getLongOr("lit_at", 0);
     }
 
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Discovery.java`:

```diff
@@ -31,4 +31,5 @@
     public static final ResourceKey<Discovery> SHARP_EDGE = ResourceKey.create(REGISTRY, EvolutionCraft.id("sharp_edge"));
     public static final ResourceKey<Discovery> CORD = ResourceKey.create(REGISTRY, EvolutionCraft.id("cord"));
+    public static final ResourceKey<Discovery> KINDLING = ResourceKey.create(REGISTRY, EvolutionCraft.id("kindling"));
     public static final ResourceKey<Discovery> HANDS_ON_THE_WALL = ResourceKey.create(REGISTRY, EvolutionCraft.id("hands_on_the_wall"));
 
```

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -90,4 +90,5 @@
   "message.evolutioncraft.discovered": "%s: new in your Chronicle (%s)",
   "message.evolutioncraft.ember_out": "The ember has gone out",
+  "message.evolutioncraft.home": "This is your tribe's home now",
   "message.evolutioncraft.how.cut": "%s with a flint flake: cut the grass",
   "message.evolutioncraft.how.finish": "Hold %s to finish it",
```

- [x] **Step 5: See them pass**

Run: `./gradlew build runGameTestServer`
Expected: `BUILD SUCCESSFUL` and `All 125 required tests passed`

- [x] **Step 6: Break it once**

| Change | Must fail |
|---|---|
| In `TribeFires.lit`, `Home.of(Tribes.of(player)).isEmpty()` to `true` | `home/the_first_fire_is_the_home` |
| In `TribeFires.makeHome`, `Home.livingAt(player.level().getServer(), pos).isPresent()` to `false` | `home/the_first_fire_is_the_home` |
| In `TribeContent`, take away `.serialize(…)` | `home/the_first_fire_is_the_home` |
| In `TribeFires`, `SAME_PLACE = 8` to 9 | `home/a_new_fire_pit_takes_the_place_of_a_lost_one` |
| In `TribeFires.built`, take away the condition with `instanceof FirePit` | `home/a_new_fire_pit_takes_the_place_of_a_lost_one` |
| In `TribeFires.livedThroughTheNight`, take away the filter `Home.isNear` | `home/a_fire_that_lives_through_the_night_teaches_how_it_lives` |
| In `FirePit.passTime`, take away `&& this.litAt <= sunrise - (DayTime.DAY - DayTime.DARK)` | `home/a_fire_that_was_lit_at_night_does_not` |

- [x] **Step 7: Commit**

```bash
git add -A && git commit -m "feat: give a tribe its home at the fire"
```

## Task 6: Fire from the sky

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/FarAway.java`, `LightningTest.java`, `NextLightningTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/EmberTest.java`, `FellingTest.java`, `ContentTest.java`, `Wild.java`, `GameTests.java`
- Create: `src/gametest/resources/data/evolutioncraft/function/evening.mcfunction`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/world/Trees.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/fire/SmoulderingLog.java`, `SmoulderingLogBlock.java`, `TakeEmber.java`, `Lightning.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/crafting/HandAxeItem.java`, `fire/FireContent.java`, `fire/TribeFires.java`, `knowledge/Discovery.java`
- Create in `src/main/resources/data/`: `evolutioncraft/tags/block/burning_wood.json`, `evolutioncraft/tags/block/struck_by_lightning.json`, `evolutioncraft/tags/item/tinder.json`, `minecraft/tags/block/logs.json`
- Modify: `src/main/resources/assets/evolutioncraft/lang/en_us.json`, `tools/art.py`

- [x] **Step 1: Write the tests**

These need more room than their own few blocks, and one of them a real forest.

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/Wild.java`:

```diff
@@ -31,5 +31,9 @@
 
     static BlockPos nearest(ServerLevel wild, Predicate<Holder<Biome>> biome) {
-        Pair<BlockPos, Holder<Biome>> found = wild.findClosestBiome3d(biome, new BlockPos(0, 63, 0), 6400, 32, 64);
+        return nearest(wild, new BlockPos(0, 63, 0), biome);
+    }
+
+    static BlockPos nearest(ServerLevel wild, BlockPos to, Predicate<Holder<Biome>> biome) {
+        Pair<BlockPos, Holder<Biome>> found = wild.findClosestBiome3d(biome, to, 6400, 32, 64);
         if (found == null) {
             throw new IllegalStateException("No such biome within 6400 blocks");
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/FarAway.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import java.util.Comparator;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

/** For tests that need more room than their own few blocks. */
final class FarAway {
    private static int places;

    private FarAway() {
    }

    /** To a place in the flat world that's far away from all other tests. */
    static BlockPos goThere(GameTestHelper helper, ServerPlayer player) {
        return go(player, helper.getLevel(), helper.absolutePos(BlockPos.ZERO).east(2000 * ++places));
    }

    /** Puts the player on the ground near this place. The land around them loads and comes to life. Returns the block their feet are in. */
    static BlockPos go(ServerPlayer player, ServerLevel level, BlockPos to) {
        BlockPos ground = Wild.ground(level, to, 4).min(Comparator.comparingDouble(pos -> pos.atY(0).distSqr(to.atY(0)))).orElseThrow();
        player.teleportTo(level, ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5, Set.of(), 0, 0, true);
        level.getChunkSource().move(player); // a real player's client would say that they've moved
        // In the world of the tests, creatures only move where a ticket says so. This one is good for 300 ticks
        level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing(ground), 5);
        return ground;
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/LightningTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.SmoulderingLogBlock;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biomes;

final class LightningTest {
    /** Long enough for the sun to set, and then for two looks at the tribes. */
    private static final int AFTER_SUNSET = 60;
    private static int forests;

    static void strikesATreeNearThoseWhoKnowASharpEdge(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "sharp_edge");
        // When this test runs several times at once, everyone needs a forest of their own
        BlockPos start = FarAway.go(player, wild, Wild.nearest(wild, new BlockPos(3000 * forests++, 63, 0), biome -> biome.is(Biomes.FOREST)));
        afterSunset(helper, player, struck -> {
            helper.assertValueEqual(struck.size(), 1, "smouldering logs");
            BlockPos log = struck.getFirst();
            double distance = Math.sqrt(log.atY(0).distSqr(start.atY(0)));
            helper.assertTrue(distance >= 30 && distance <= 50, "It's " + distance + " blocks away");
            helper.assertTrue(wild.getBlockState(log.above()).is(BlockTags.LOGS), "There should be more of the tree above it");
            helper.assertTrue(wild.getBlockState(log.below(2)).is(BlockTags.DIRT), "It should be easy to reach from the ground");
        });
    }

    static void withoutTreesItStrikesTheGround(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "sharp_edge");
        FarAway.goThere(helper, player);
        afterSunset(helper, player, struck -> {
            helper.assertValueEqual(struck.size(), 1, "smouldering logs");
            Direction.Axis axis = helper.getLevel().getBlockState(struck.getFirst()).getValue(SmoulderingLogBlock.AXIS);
            helper.assertTrue(axis != Direction.Axis.Y, "It should lie on its side");
            helper.assertTrue(helper.getLevel().getBlockState(struck.getFirst().below()).isSolidRender(), "It should lie on the ground");
        });
    }

    static void notForThoseWhoDoNotKnowASharpEdge(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        FarAway.goThere(helper, player);
        afterSunset(helper, player, struck -> helper.assertValueEqual(struck, List.of(), "smouldering logs"));
    }

    static void notForThoseWhoCanMakeFire(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "sharp_edge", "carried_fire", "kindling");
        FarAway.goThere(helper, player);
        afterSunset(helper, player, struck -> helper.assertValueEqual(struck, List.of(), "smouldering logs"));
    }

    static void notForThoseWhoStillHaveAFire(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Players.learn(player, "sharp_edge");
        Pits.light(helper, player);
        FarAway.goThere(helper, player);
        afterSunset(helper, player, struck -> helper.assertValueEqual(struck, List.of(), "smouldering logs"));
    }

    private static void afterSunset(GameTestHelper helper, ServerPlayer player, Consumer<List<BlockPos>> check) {
        ServerLevel level = player.level();
        BlockPos around = player.blockPosition();
        helper.runAfterDelay(AFTER_SUNSET, () -> {
            check.accept(Wild.find(level, around, 4, state -> state.is(FireContent.SMOULDERING_LOG)));
            Players.leaveAndSucceed(helper, player);
        });
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/NextLightningTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

final class NextLightningTest {
    static void comesTwoEveningsLater(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        FarAway.goThere(helper, player);
        // Lightning only looks at the tribes once a second. In that tick, two days go by
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getGameTime() % 20 == 0, "It's not time yet")).thenExecute(() -> {
            Players.learn(player, "sharp_edge");
            Sky.passUntil(helper, DayTime.SUNSET + 100);
            assertStruck(helper, player, 1);
            Sky.pass(helper, DayTime.DAY);
            assertStruck(helper, player, 1);
            Sky.pass(helper, DayTime.DAY);
            assertStruck(helper, player, 2);
            Players.leaveAndSucceed(helper, player);
        });
    }

    private static void assertStruck(GameTestHelper helper, ServerPlayer player, int times) {
        ServerLevel level = helper.getLevel();
        NeoForge.EVENT_BUS.post(new LevelTickEvent.Post(() -> true, level));
        helper.assertValueEqual(Wild.find(level, player.blockPosition(), 4, state -> state.is(FireContent.SMOULDERING_LOG)).size(), times, "smouldering logs");
    }
}
```

`src/gametest/resources/data/evolutioncraft/function/evening.mcfunction`:

```text
time set 11990
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/EmberTest.java`:

```diff
@@ -1,5 +1,12 @@
 package io.github.chabelabela.evolutioncraft.test;
 
+import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
 import io.github.chabelabela.evolutioncraft.fire.FireContent;
+import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
+import io.github.chabelabela.evolutioncraft.fire.SmoulderingLogBlock;
+import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
+import io.github.chabelabela.evolutioncraft.world.DayTime;
+import net.minecraft.core.BlockPos;
+import net.minecraft.core.Direction;
 import net.minecraft.gametest.framework.GameTestHelper;
 import net.minecraft.server.level.ServerPlayer;
@@ -7,9 +14,59 @@
 import net.minecraft.world.entity.item.ItemEntity;
 import net.minecraft.world.level.biome.Biomes;
+import net.minecraft.world.level.block.Blocks;
+import net.minecraft.world.level.block.CampfireBlock;
 import net.minecraft.world.phys.Vec3;
 
 final class EmberTest {
+    private static final BlockPos WOOD = new BlockPos(3, 0, 2);
     private static final int SECOND = 20;
 
+    static void dryGrassTakesItFromBurningWood(GameTestHelper helper) {
+        ServerPlayer player = playerWithFibre(helper);
+        Players.learn(player, "sharp_edge");
+        helper.setBlock(WOOD, FireContent.SMOULDERING_LOG.get());
+        clickWood(helper, player);
+        helper.assertTrue(player.getMainHandItem().is(FireContent.EMBER), "The ember should be in the hand");
+        helper.assertValueEqual(player.getInventory().countItem(CraftingContent.PLANT_FIBRE.get()), 4, "fibres left");
+        Players.assertState(helper, player, "carried_fire", DiscoveryState.YOURS);
+        Players.leaveAndSucceed(helper, player);
+    }
+
+    static void itAlsoComesFromAFirePitOrACampfire(GameTestHelper helper) {
+        ServerPlayer player = playerWithFibre(helper);
+        helper.setBlock(WOOD, Blocks.CAMPFIRE);
+        clickWood(helper, player);
+        helper.assertTrue(player.getMainHandItem().is(FireContent.EMBER), "There should be an ember from the campfire");
+        ServerPlayer other = Pits.joinAtColdPit(helper);
+        Pits.light(helper, other);
+        Pits.assertPit(helper, Stage.GLOWING, 0);
+        other.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.PLANT_FIBRE.toStack());
+        Players.click(helper, other, Pits.PIT, new Vec3(0.5, 0.3, 0.5), Direction.UP);
+        helper.assertTrue(other.getMainHandItem().is(FireContent.EMBER), "There should be an ember from the glowing fire pit");
+        Players.leaveAndSucceed(helper, player, other);
+    }
+
+    static void nothingComesFromColdWood(GameTestHelper helper) {
+        ServerPlayer player = playerWithFibre(helper);
+        helper.setBlock(WOOD, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
+        clickWood(helper, player);
+        helper.setBlock(WOOD, FireContent.FIRE_PIT.get());
+        clickWood(helper, player);
+        helper.setBlock(WOOD, Blocks.OAK_LOG);
+        clickWood(helper, player);
+        helper.assertValueEqual(player.getMainHandItem().getCount(), 5, "fibres left");
+        Players.leaveAndSucceed(helper, player);
+    }
+
+    static void aLogThatLightningHasStruckSmouldersForADay(GameTestHelper helper) {
+        helper.setBlock(WOOD, FireContent.SMOULDERING_LOG.get());
+        Sky.pass(helper, 0, WOOD);
+        Sky.pass(helper, DayTime.DAY - SECOND, WOOD);
+        helper.assertBlockProperty(WOOD, SmoulderingLogBlock.LIT, true);
+        Sky.pass(helper, 2 * SECOND, WOOD);
+        helper.assertBlockProperty(WOOD, SmoulderingLogBlock.LIT, false);
+        helper.succeed();
+    }
+
     static void itLivesThreeMinutes(GameTestHelper helper) {
         ServerPlayer player = playerWithEmber(helper);
@@ -48,4 +105,11 @@
     }
 
+    private static ServerPlayer playerWithFibre(GameTestHelper helper) {
+        ServerPlayer player = Players.join(helper);
+        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, 0.5)));
+        player.setItemInHand(InteractionHand.MAIN_HAND, CraftingContent.PLANT_FIBRE.toStack(5));
+        return player;
+    }
+
     private static ServerPlayer playerWithEmber(GameTestHelper helper) {
         ServerPlayer player = Players.join(helper);
@@ -55,3 +119,7 @@
         return player;
     }
+
+    private static void clickWood(GameTestHelper helper, ServerPlayer player) {
+        Players.click(helper, player, WOOD, new Vec3(0, 0.5, 0.5), Direction.WEST);
+    }
 }
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/FellingTest.java`:

```diff
@@ -2,4 +2,5 @@
 
 import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
+import io.github.chabelabela.evolutioncraft.fire.FireContent;
 import net.minecraft.core.BlockPos;
 import net.minecraft.gametest.framework.GameTestHelper;
@@ -50,4 +51,13 @@
     }
 
+    static void aTreeThatLightningHasStruckIsStillOneTree(GameTestHelper helper) {
+        ServerPlayer player = woodcutter(helper);
+        growTree(helper);
+        helper.setBlock(CUT.above(), FireContent.SMOULDERING_LOG.get());
+        cut(helper, player);
+        assertGone(helper, CUT, CUT.above(), BRANCH);
+        Players.leaveAndSucceed(helper, player);
+    }
+
     static void everyFurtherLogTakesAFifthLonger(GameTestHelper helper) {
         ServerPlayer player = woodcutter(helper);
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/ContentTest.java`:

```diff
@@ -4,4 +4,5 @@
 import com.google.gson.JsonParser;
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
+import io.github.chabelabela.evolutioncraft.fire.FireContent;
 import java.io.IOException;
 import java.io.InputStreamReader;
@@ -44,4 +45,5 @@
         List<Block> without = ours(BuiltInRegistries.BLOCK.listElements())
                 .map(Holder.Reference::value)
+                .filter(block -> block != FireContent.SMOULDERING_LOG.get()) // there's nothing left of it but coal dust
                 .filter(block -> Block.getDrops(block.defaultBlockState(), helper.getLevel(), helper.absolutePos(BlockPos.ZERO), null, null, ItemStack.EMPTY).isEmpty())
                 .toList();
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -60,5 +60,8 @@
             FirePitTest.class,
             HomeTest.class,
+            NextLightningTest.class,
             PassingTimeTest.class);
+    /** These begin just before sunset. */
+    private static final List<Class<?>> IN_THE_EVENING = List.of(LightningTest.class);
 
     private GameTests() {
@@ -67,5 +70,5 @@
     @SubscribeEvent
     static void registerFunctions(RegisterEvent event) {
-        event.register(Registries.TEST_FUNCTION, registry -> Stream.of(CLASSES, AT_ANY_TIME)
+        event.register(Registries.TEST_FUNCTION, registry -> Stream.of(CLASSES, AT_ANY_TIME, IN_THE_EVENING)
                 .forEach(classes -> forEachTest(classes, (name, test) -> registry.register(name, test))));
     }
@@ -75,4 +78,5 @@
         register(event, CLASSES, at(event, "morning"), false);
         register(event, AT_ANY_TIME, event.registerEnvironment(EvolutionCraft.id("any_time")), true);
+        register(event, IN_THE_EVENING, at(event, "evening"), true);
     }
 
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:lightning/*'`
Expected: `error: cannot find symbol`, because there's no smouldering log

- [x] **Step 3: Know what a tree is in one place**

The lightning has to find a real tree and not a house, and the hand axe already knows the difference. A log that has been struck still belongs to its tree.

`src/main/java/io/github/chabelabela/evolutioncraft/world/Trees.java`:

```java
package io.github.chabelabela.evolutioncraft.world;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Which logs belong to one tree. */
public final class Trees {
    /** Lightning did this to a log. It still belongs to its tree. */
    private static final TagKey<Block> STRUCK = TagKey.create(Registries.BLOCK, EvolutionCraft.id("struck_by_lightning"));
    private static final int MOST_LOGS = 128;

    private Trees() {
    }

    /** The logs that stand on this one. None if no natural leaves grow on them, because then somebody has built with them. */
    public static Set<BlockPos> logsAbove(BlockGetter level, BlockPos trunk) {
        Set<BlockPos> logs = new LinkedHashSet<>();
        if (!level.getBlockState(trunk).is(BlockTags.LOGS)) {
            return logs;
        }
        boolean grows = false;
        Deque<BlockPos> next = new ArrayDeque<>(List.of(trunk));
        while (!next.isEmpty()) {
            BlockPos from = next.remove();
            BlockState log = level.getBlockState(from);
            for (BlockPos pos : BlockPos.betweenClosed(from.offset(-1, -1, -1), from.offset(1, 1, 1))) {
                BlockState state = level.getBlockState(pos);
                if (isSameTree(log, state) && pos.getY() > trunk.getY() && logs.size() < MOST_LOGS && logs.add(pos.immutable())) {
                    next.add(pos.immutable());
                }
                grows |= state.getBlock() instanceof LeavesBlock && !state.getValue(LeavesBlock.PERSISTENT);
            }
        }
        return grows ? logs : Set.of();
    }

    private static boolean isSameTree(BlockState log, BlockState other) {
        return other.is(log.getBlock()) || other.is(BlockTags.LOGS) && (log.is(STRUCK) || other.is(STRUCK));
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/crafting/HandAxeItem.java`:

```diff
@@ -2,8 +2,5 @@
 
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
-import java.util.ArrayDeque;
-import java.util.Deque;
-import java.util.LinkedHashSet;
-import java.util.List;
+import io.github.chabelabela.evolutioncraft.world.Trees;
 import java.util.Set;
 import net.minecraft.core.BlockPos;
@@ -12,13 +9,10 @@
 import net.minecraft.server.level.ServerLevel;
 import net.minecraft.sounds.SoundSource;
-import net.minecraft.tags.BlockTags;
 import net.minecraft.world.entity.EquipmentSlot;
 import net.minecraft.world.entity.LivingEntity;
 import net.minecraft.world.entity.player.Player;
 import net.minecraft.world.item.ItemStack;
-import net.minecraft.world.level.BlockGetter;
 import net.minecraft.world.level.Level;
 import net.minecraft.world.level.block.Block;
-import net.minecraft.world.level.block.LeavesBlock;
 import net.minecraft.world.level.block.state.BlockState;
 import net.neoforged.bus.api.SubscribeEvent;
@@ -29,5 +23,4 @@
 @EventBusSubscriber(modid = EvolutionCraft.ID)
 final class HandAxeItem extends StoneTool {
-    private static final int MOST_LOGS = 128;
     /** How much longer it takes for every further log, compared to a single one. */
     private static final float LONGER_PER_LOG = 0.2F;
@@ -37,31 +30,9 @@
     }
 
-    /** The logs that come down when this one is cut. None if no natural leaves grow on them, because then somebody has built with them. */
-    static Set<BlockPos> logsAbove(BlockGetter level, BlockPos trunk) {
-        BlockState log = level.getBlockState(trunk);
-        Set<BlockPos> logs = new LinkedHashSet<>();
-        if (!log.is(BlockTags.LOGS)) {
-            return logs;
-        }
-        boolean grows = false;
-        Deque<BlockPos> next = new ArrayDeque<>(List.of(trunk));
-        while (!next.isEmpty()) {
-            BlockPos from = next.remove();
-            for (BlockPos pos : BlockPos.betweenClosed(from.offset(-1, -1, -1), from.offset(1, 1, 1))) {
-                BlockState state = level.getBlockState(pos);
-                if (state.is(log.getBlock()) && pos.getY() > trunk.getY() && logs.size() < MOST_LOGS && logs.add(pos.immutable())) {
-                    next.add(pos.immutable());
-                }
-                grows |= state.getBlock() instanceof LeavesBlock && !state.getValue(LeavesBlock.PERSISTENT);
-            }
-        }
-        return grows ? logs : Set.of();
-    }
-
     @SubscribeEvent
     static void takeLongerForWholeTrees(PlayerEvent.BreakSpeed event) {
         Player player = event.getEntity();
         if (player.getMainHandItem().getItem() instanceof HandAxeItem) {
-            event.getPosition().ifPresent(pos -> event.setNewSpeed(event.getNewSpeed() / (1 + LONGER_PER_LOG * logsAbove(player.level(), pos).size())));
+            event.getPosition().ifPresent(pos -> event.setNewSpeed(event.getNewSpeed() / (1 + LONGER_PER_LOG * Trees.logsAbove(player.level(), pos).size())));
         }
     }
@@ -71,5 +42,5 @@
     public boolean mineBlock(ItemStack axe, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
         if (level instanceof ServerLevel serverLevel) {
-            Set<BlockPos> logs = logsAbove(level, pos);
+            Set<BlockPos> logs = Trees.logsAbove(level, pos);
             ItemStack tool = axe.copy();
             logs.forEach(log -> bringDown(serverLevel, log, pos, miner, tool));
```

- [x] **Step 4: Add the smouldering log**

`src/main/java/io/github/chabelabela/evolutioncraft/fire/SmoulderingLogBlock.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.Nullable;

/** What lightning leaves of a log. After a day it's only charred. */
public final class SmoulderingLogBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public SmoulderingLogBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.Y).setValue(LIT, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, LIT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SmoulderingLog(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!state.getValue(LIT)) {
            return null;
        }
        return createTickerHelper(type, FireContent.SMOULDERING_LOG_ENTITY.get(), level instanceof ServerLevel serverLevel
                ? (same, pos, now, log) -> log.passTime(serverLevel)
                : SmoulderingLog::smoke);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        if (random.nextInt(16) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS,
                    0.5F + random.nextFloat(), 0.4F + 0.5F * random.nextFloat(), false);
        }
        Direction side = Direction.getRandom(random);
        if (!level.getBlockState(pos.relative(side)).isSolidRender()) {
            level.addParticle(random.nextInt(4) == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.SMOKE,
                    pos.getX() + 0.5 + place(side.getStepX(), random), pos.getY() + 0.5 + place(side.getStepY(), random), pos.getZ() + 0.5 + place(side.getStepZ(), random),
                    0, 0.01, 0);
        }
    }

    /** Just outside of the side it comes from, and anywhere on it. */
    private static double place(int step, RandomSource random) {
        return step == 0 ? random.nextDouble() - 0.5 : 0.55 * step;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return RotatedPillarBlock.rotatePillar(state, rotation);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/fire/SmoulderingLog.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

import io.github.chabelabela.evolutioncraft.world.DayTime;
import io.github.chabelabela.evolutioncraft.world.PassingTime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Knows how long a log that lightning has struck goes on smouldering, and shows it from far away. */
public final class SmoulderingLog extends BlockEntity {
    static final int BURNS = DayTime.DAY;

    /** In passing time. Until the first tick we don't know. */
    private long burnsUntil;

    public SmoulderingLog(BlockPos pos, BlockState state) {
        super(FireContent.SMOULDERING_LOG_ENTITY.get(), pos, state);
    }

    void passTime(ServerLevel level) {
        long now = PassingTime.now(level);
        if (this.burnsUntil == 0) {
            this.burnsUntil = now + BURNS;
            this.setChanged();
        } else if (now >= this.burnsUntil) {
            level.setBlockAndUpdate(this.worldPosition, this.getBlockState().setValue(SmoulderingLogBlock.LIT, false));
        }
    }

    /** On the player's own computer. The smoke starts above the tree, because leaves would hold it back. */
    static void smoke(Level level, BlockPos pos, BlockState state, SmoulderingLog log) {
        RandomSource random = level.getRandom();
        if (random.nextInt(2) == 0) {
            level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true,
                    pos.getX() + random.nextDouble(), level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) + random.nextDouble(), pos.getZ() + random.nextDouble(),
                    0, 0.07, 0);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("burns_until", this.burnsUntil);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.burnsUntil = input.getLongOr("burns_until", 0);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FireContent.java`:

```diff
@@ -3,5 +3,8 @@
 import com.mojang.serialization.Codec;
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
+import java.util.List;
+import java.util.Set;
 import java.util.function.Supplier;
+import net.minecraft.core.GlobalPos;
 import net.minecraft.core.component.DataComponentType;
 import net.minecraft.core.registries.Registries;
@@ -15,7 +18,9 @@
 import net.minecraft.world.level.material.PushReaction;
 import net.neoforged.bus.api.IEventBus;
+import net.neoforged.neoforge.attachment.AttachmentType;
 import net.neoforged.neoforge.registries.DeferredBlock;
 import net.neoforged.neoforge.registries.DeferredItem;
 import net.neoforged.neoforge.registries.DeferredRegister;
+import net.neoforged.neoforge.registries.NeoForgeRegistries;
 import net.neoforged.neoforge.registries.datamaps.DataMapType;
 import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
@@ -27,4 +32,5 @@
     private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EvolutionCraft.ID);
     private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EvolutionCraft.ID);
+    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EvolutionCraft.ID);
 
     public static final DeferredBlock<FirePitBlock> FIRE_PIT = BLOCKS.registerBlock("fire_pit", FirePitBlock::new, () -> BlockBehaviour.Properties.of()
@@ -39,4 +45,13 @@
             () -> new BlockEntityType<>(FirePit::new, FIRE_PIT.get()));
 
+    public static final DeferredBlock<SmoulderingLogBlock> SMOULDERING_LOG = BLOCKS.registerBlock("smouldering_log", SmoulderingLogBlock::new, () -> BlockBehaviour.Properties.of()
+            .mapColor(MapColor.COLOR_BLACK)
+            .sound(BlockSoundSets.WOOD)
+            .strength(2)
+            .lightLevel(state -> state.getValue(SmoulderingLogBlock.LIT) ? 8 : 0)
+            .noLootTable());
+    static final Supplier<BlockEntityType<SmoulderingLog>> SMOULDERING_LOG_ENTITY = BLOCK_ENTITIES.register("smouldering_log",
+            () -> new BlockEntityType<>(SmoulderingLog::new, SMOULDERING_LOG.get()));
+
     static final Supplier<DataComponentType<EmberItem.Life>> EMBER_LIFE = COMPONENTS.registerComponentType("ember_life", builder -> builder
             .persistent(EmberItem.Life.CODEC)
@@ -45,4 +60,14 @@
     public static final DeferredItem<EmberItem> EMBER = ITEMS.registerItem("ember", EmberItem::new, () -> new Item.Properties().stacksTo(1));
 
+    private static final Codec<Set<GlobalPos>> PLACES = GlobalPos.CODEC.listOf().xmap(Set::copyOf, List::copyOf);
+    /** On a tribe: the fire pits that its players have lit. Some of them may be out by now. */
+    static final Supplier<AttachmentType<Set<GlobalPos>>> FIRES = ATTACHMENTS.register("fires",
+            () -> AttachmentType.<Set<GlobalPos>>builder(() -> Set.of()).serialize(PLACES.fieldOf("at")).build());
+    /** On a tribe: when lightning struck for it, in passing time. */
+    static final Supplier<AttachmentType<Long>> LAST_STRIKE = ATTACHMENTS.register("last_strike",
+            () -> AttachmentType.<Long>builder(() -> {
+                throw new IllegalStateException("Lightning hasn't struck for this tribe yet");
+            }).serialize(Codec.LONG.fieldOf("at")).build());
+
     private static final Codec<Integer> MINUTES = ExtraCodecs.POSITIVE_INT.fieldOf("minutes").codec();
     /** How long an item burns in a fire pit. */
@@ -57,4 +82,5 @@
         BLOCK_ENTITIES.register(modBus);
         COMPONENTS.register(modBus);
+        ATTACHMENTS.register(modBus);
         modBus.addListener(RegisterDataMapTypesEvent.class, event -> event.register(FUEL));
     }
```

`src/main/resources/data/minecraft/tags/block/logs.json`:

```json
{
  "values": ["evolutioncraft:smouldering_log"]
}
```

`src/main/resources/data/evolutioncraft/tags/block/struck_by_lightning.json`:

```json
{
  "values": ["evolutioncraft:smouldering_log"]
}
```

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -9,4 +9,5 @@
   "block.evolutioncraft.loose_stone": "Loose Stone",
   "block.evolutioncraft.red_ochre": "Red Ochre",
+  "block.evolutioncraft.smouldering_log": "Smouldering Log",
   "block.evolutioncraft.thatch": "Thatch",
   "block.evolutioncraft.thatch_slab": "Thatch Slab",
```

`tools/art.py`:

```diff
@@ -95,4 +95,16 @@
 
 
+def rings(name, palette, seed):
+    """The end of a trunk."""
+    dice = random.Random(seed)
+    image = Image.new("RGBA", (16, 16))
+    for y in range(16):
+        for x in range(16):
+            ring = min(x, y, 15 - x, 15 - y)
+            shade = 0 if ring == 0 else 1 + (ring // 2 + (dice.random() < 0.25)) % 3
+            image.putpixel((x, y), rgba(palette[shade]))
+    save_texture(f"block/{name}", image)
+
+
 def pulse(name, spots, phases=(0, 1, 2, 1)):
     """Something that glows, now more and now less. Spots says how hot each pixel is, from 0 to 1. Everything else stays free."""
@@ -515,5 +527,18 @@
 
 bark("charred_log", CHARRED, seed=8)
+rings("charred_log_top", CHARRED, seed=9)
 pulse("glowing_cracks", cracks(seed=3))
+cube = {"from": [0, 0, 0], "to": [16, 16, 16]}
+sides = ("north", "south", "west", "east")
+charred = cube | {"faces": {side: {"texture": "#side", "cullface": side} for side in sides} | {end: {"texture": "#end", "cullface": end} for end in ("up", "down")}}
+glowing = cube | {"faces": {side: {"texture": "#cracks", "cullface": side} for side in sides}, "light_emission": 15}
+trunk = {"side": "charred_log", "end": "charred_log_top"}
+model("charred_log", trunk, [charred])
+model("smouldering_log", trunk | {"cracks": "glowing_cracks"}, [charred, glowing])
+save_json("blockstates/smouldering_log", {"variants": {
+    f"axis={axis},lit={lit}": {"model": f"evolutioncraft:block/{name}"} | angles
+    for lit, name in (("true", "smouldering_log"), ("false", "charred_log"))
+    for axis, angles in (("x", {"x": 90, "y": 90}), ("y", {}), ("z", {"x": 90}))
+}})
 
 # The fire pit: a ring of stones, the logs one by one, and what the fire looks like
```

Run: `python3 tools/art.py`

- [x] **Step 5: Take embers**

`src/main/java/io/github/chabelabela/evolutioncraft/fire/TakeEmber.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

/** A handful of dry grass takes a little fire from burning wood. Some of that wood is Minecraft's own, so this is an event. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class TakeEmber {
    private static final TagKey<Item> TINDER = TagKey.create(Registries.ITEM, EvolutionCraft.id("tinder"));
    private static final TagKey<Block> BURNING_WOOD = TagKey.create(Registries.BLOCK, EvolutionCraft.id("burning_wood"));

    private TakeEmber() {
    }

    /** Whether there's a fire on this block to take an ember from. */
    public static boolean isPossible(BlockState state) {
        return state.is(BURNING_WOOD) && state.getValueOrElse(BlockStateProperties.LIT, true)
                && state.getValueOrElse(FirePitBlock.FIRE, FirePitBlock.Stage.BURNING) != FirePitBlock.Stage.COLD;
    }

    @SubscribeEvent
    static void take(UseItemOnBlockEvent event) {
        Player player = event.getPlayer();
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK || !event.getItemStack().is(TINDER)
                || player == null || !isPossible(event.getLevel().getBlockState(event.getPos()))) {
            return;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            ItemStack tinder = event.getItemStack();
            tinder.consume(1, player);
            // The ember goes into the hand, because there's no time to look for it
            player.setItemInHand(event.getHand(), FireContent.EMBER.toStack());
            player.getInventory().placeItemBackInInventory(tinder, Prediction.SERVER_ONLY);
            event.getLevel().playSound(null, event.getPos(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.2F, 1.4F);
            Knowledge.discover(serverPlayer, Discovery.CARRIED_FIRE);
        }
        event.cancelWithResult(InteractionResult.SUCCESS);
    }
}
```

`src/main/resources/data/evolutioncraft/tags/block/burning_wood.json`:

```json
{
  "values": ["evolutioncraft:smouldering_log", "evolutioncraft:fire_pit", "#minecraft:campfires", "minecraft:fire"]
}
```

`src/main/resources/data/evolutioncraft/tags/item/tinder.json`:

```json
{
  "values": ["evolutioncraft:plant_fibre"]
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Discovery.java`:

```diff
@@ -31,4 +31,5 @@
     public static final ResourceKey<Discovery> SHARP_EDGE = ResourceKey.create(REGISTRY, EvolutionCraft.id("sharp_edge"));
     public static final ResourceKey<Discovery> CORD = ResourceKey.create(REGISTRY, EvolutionCraft.id("cord"));
+    public static final ResourceKey<Discovery> CARRIED_FIRE = ResourceKey.create(REGISTRY, EvolutionCraft.id("carried_fire"));
     public static final ResourceKey<Discovery> KINDLING = ResourceKey.create(REGISTRY, EvolutionCraft.id("kindling"));
     public static final ResourceKey<Discovery> HANDS_ON_THE_WALL = ResourceKey.create(REGISTRY, EvolutionCraft.id("hands_on_the_wall"));
```

- [x] **Step 6: Let lightning strike**

`src/main/java/io/github/chabelabela/evolutioncraft/fire/TribeFires.java`:

```diff
@@ -4,11 +4,15 @@
 import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
 import io.github.chabelabela.evolutioncraft.tribe.Home;
+import io.github.chabelabela.evolutioncraft.tribe.Tribe;
 import io.github.chabelabela.evolutioncraft.tribe.Tribes;
+import java.util.HashSet;
+import java.util.Set;
 import net.minecraft.core.GlobalPos;
 import net.minecraft.network.chat.Component;
+import net.minecraft.server.MinecraftServer;
 import net.minecraft.server.level.ServerLevel;
 import net.minecraft.server.level.ServerPlayer;
 
-/** What a tribe has to do with its fires: which of them is its home, and what they teach. */
+/** What a tribe has to do with its fires: which of them is its home, whether one is left, and what they teach. */
 final class TribeFires {
     /** This near to the old one, a new fire pit takes the place of a home that was destroyed. */
@@ -20,5 +24,9 @@
     /** A player has lit this one. Their tribe lives at the first one. */
     static void lit(ServerPlayer player, GlobalPos pos) {
-        if (Home.of(Tribes.of(player)).isEmpty()) {
+        Tribe tribe = Tribes.of(player);
+        Set<GlobalPos> fires = new HashSet<>(tribe.getData(FireContent.FIRES));
+        fires.add(pos);
+        tribe.setData(FireContent.FIRES, fires);
+        if (Home.of(tribe).isEmpty()) {
             makeHome(player, pos);
         }
@@ -42,4 +50,20 @@
     }
 
+    /** Whether one of the fires that the tribe has lit is still alive. */
+    static boolean isAnyAlive(MinecraftServer server, Tribe tribe) {
+        Set<GlobalPos> fires = new HashSet<>(tribe.getData(FireContent.FIRES));
+        fires.removeIf(pos -> !isAlive(server.getLevel(pos.dimension()), pos));
+        tribe.setData(FireContent.FIRES, fires);
+        return !fires.isEmpty();
+    }
+
+    private static boolean isAlive(ServerLevel level, GlobalPos pos) {
+        if (level == null || !(level.getBlockEntity(pos.pos()) instanceof FirePit pit)) {
+            return false;
+        }
+        pit.passTime(level); // nobody may have been near it for days
+        return !pit.fire().isOut();
+    }
+
     /** Whoever lives at this fire has seen how it lives. */
     static void livedThroughTheNight(ServerLevel level, GlobalPos pos) {
```

`src/main/java/io/github/chabelabela/evolutioncraft/fire/Lightning.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.tribe.Tribe;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import io.github.chabelabela.evolutioncraft.world.DarkLineFeature;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import io.github.chabelabela.evolutioncraft.world.PassingTime;
import io.github.chabelabela.evolutioncraft.world.Trees;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** The first fire comes from the sky: in the evening, lightning strikes a tree not far from a tribe that needs it. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class Lightning {
    static final int NEAREST = 30;
    static final int FARTHEST = 50;
    /** For this long after sunset we look for a good place, once a second. */
    private static final int EVENING = 1000;
    /** Two days, counted from evening to evening, however late in the evening it was. */
    private static final int REST = 2 * DayTime.DAY - EVENING;

    private Lightning() {
    }

    @SubscribeEvent
    static void lookAtTheTribes(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level && level.canHaveWeather()
                && level.getGameTime() % 20 == 0 && DayTime.since(level, DayTime.SUNSET) < EVENING) {
            Tribes.all(level.getServer()).filter(tribe -> needsFire(level, tribe)).toList().forEach(tribe -> strikeNear(level, tribe));
        }
    }

    private static boolean needsFire(ServerLevel level, Tribe tribe) {
        Optional<Long> last = tribe.getExistingData(FireContent.LAST_STRIKE);
        return (last.isEmpty() || PassingTime.now(level) - last.get() >= REST)
                && !Knowledge.of(tribe).known().contains(Discovery.KINDLING)
                && !TribeFires.isAnyAlive(level.getServer(), tribe);
    }

    private static void strikeNear(ServerLevel level, Tribe tribe) {
        List<ServerPlayer> ready = tribe.playersOnline(level.getServer())
                .filter(player -> player.level() == level && player.isAlive() && !player.isSpectator() && Knowledge.of(player).canUse(Discovery.SHARP_EDGE))
                .toList();
        Util.getRandomSafe(ready, level.getRandom()).ifPresent(player -> {
            if (strikeNear(level, player.blockPosition())) {
                tribe.setData(FireContent.LAST_STRIKE, PassingTime.now(level));
            }
        });
    }

    /** Strikes a tree not far from here, or the ground if there is no tree. Says whether there was a place for it. */
    static boolean strikeNear(ServerLevel level, BlockPos pos) {
        List<BlockPos> trunks = new ArrayList<>();
        List<BlockPos> ground = new ArrayList<>();
        for (BlockPos column : BlockPos.betweenClosed(pos.offset(-FARTHEST, 0, -FARTHEST), pos.offset(FARTHEST, 0, FARTHEST))) {
            double distance = Math.sqrt(column.distSqr(pos));
            if (distance < NEAREST || distance > FARTHEST || !level.isLoaded(column)) {
                continue;
            }
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column).below();
            if (level.getBlockState(top).is(BlockTags.LOGS)) {
                trunks.add(top);
            } else if (level.getBlockState(top).is(DarkLineFeature.NATURAL_GROUND) && level.getBlockState(top.above()).canBeReplaced()) {
                ground.add(top.above());
            }
        }
        Util.shuffle(trunks, level.getRandom());
        for (BlockPos top : trunks) {
            Optional<BlockPos> foot = foot(level, top);
            if (foot.isPresent()) {
                BlockState log = level.getBlockState(foot.get());
                level.setBlockAndUpdate(foot.get(), FireContent.SMOULDERING_LOG.get().defaultBlockState()
                        .setValue(SmoulderingLogBlock.AXIS, log.getValueOrElse(SmoulderingLogBlock.AXIS, Direction.Axis.Y)));
                strike(level, top.above());
                return true;
            }
        }
        Optional<BlockPos> place = Util.getRandomSafe(ground, level.getRandom());
        place.ifPresent(free -> {
            level.setBlockAndUpdate(free, FireContent.SMOULDERING_LOG.get().defaultBlockState()
                    .setValue(SmoulderingLogBlock.AXIS, Direction.Plane.HORIZONTAL.getRandomAxis(level.getRandom())));
            strike(level, free);
        });
        return place.isPresent();
    }

    /** The log of this trunk that's easiest to reach from the ground. None if it's only a branch, or part of a house. */
    private static Optional<BlockPos> foot(ServerLevel level, BlockPos top) {
        BlockPos lowest = top;
        while (level.getBlockState(lowest.below()).is(BlockTags.LOGS)) {
            lowest = lowest.below();
        }
        if (!level.getBlockState(lowest.below()).is(DarkLineFeature.NATURAL_GROUND) || Trees.logsAbove(level, lowest).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(lowest.equals(top) ? lowest : lowest.above());
    }

    /** Only to see and to hear. A real one would set the forest on fire. */
    private static void strike(ServerLevel level, BlockPos pos) {
        LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
        bolt.snapTo(Vec3.atBottomCenterOf(pos));
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
    }
}
```

- [x] **Step 7: See them pass**

Run: `./gradlew build runGameTestServer`
Expected: `BUILD SUCCESSFUL` and `All 136 required tests passed`

- [x] **Step 8: Break it once**

| Change | Must fail |
|---|---|
| In `Lightning.needsFire`, take away `&& !Knowledge.of(tribe).known().contains(Discovery.KINDLING)` | `lightning/not_for_those_who_can_make_fire` |
| In `Lightning.needsFire`, take away `&& !TribeFires.isAnyAlive(level.getServer(), tribe)` | `lightning/not_for_those_who_still_have_a_fire` |
| In `Lightning.strikeNear`, take away `&& Knowledge.of(player).canUse(Discovery.SHARP_EDGE)` | `lightning/not_for_those_who_do_not_know_a_sharp_edge` |
| In `Lightning.strikeNear`, take away `tribe.setData(FireContent.LAST_STRIKE, …)` | `lightning/without_trees_it_strikes_the_ground` |
| In `Lightning`, `REST = 2 * DayTime.DAY - EVENING` to `DayTime.DAY - EVENING` | `next_lightning/comes_two_evenings_later` |
| In `Lightning.foot`, `lowest.equals(top) ? lowest : lowest.above()` to `top` | `lightning/strikes_a_tree_near_those_who_know_a_sharp_edge` |
| In `SmoulderingLog`, `BURNS = DayTime.DAY` to `DayTime.DAY / 2` | `ember/a_log_that_lightning_has_struck_smoulders_for_a_day` |
| In `TakeEmber.isPossible`, take away `&& state.getValueOrElse(BlockStateProperties.LIT, true)` | `ember/nothing_comes_from_cold_wood` |
| In `TakeEmber.take`, take away `tinder.consume(1, player);` | `ember/dry_grass_takes_it_from_burning_wood` |
| In `burning_wood.json`, take away `"#minecraft:campfires"` | `ember/it_also_comes_from_a_fire_pit_or_a_campfire` |
| In `Trees.isSameTree`, only `other.is(log.getBlock())` | `felling/a_tree_that_lightning_has_struck_is_still_one_tree` |

- [x] **Step 9: Commit**

```bash
git add -A && git commit -m "feat: bring the first fire from the sky"
```

## Task 7: Telling at the fire

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/FireMenuTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`, `GameTests.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/fire/FireMenu.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/client/CaveWall.java`, `PaintedButton.java`, `FireScreen.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/client/ChronicleScreen.java`, `fire/FireContent.java`, `fire/FirePitBlock.java`, `knowledge/Knowledge.java`
- Modify: `src/main/resources/assets/evolutioncraft/lang/en_us.json`, `tools/chronicle_art.py`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`:

```diff
@@ -9,4 +9,5 @@
 import io.github.chabelabela.evolutioncraft.tribe.Tribes;
 import io.netty.channel.embedded.EmbeddedChannel;
+import java.util.List;
 import java.util.UUID;
 import net.minecraft.core.BlockPos;
@@ -14,5 +15,8 @@
 import net.minecraft.gametest.framework.GameTestHelper;
 import net.minecraft.network.Connection;
+import net.minecraft.network.chat.Component;
+import net.minecraft.network.chat.contents.TranslatableContents;
 import net.minecraft.network.protocol.PacketFlow;
+import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
 import net.minecraft.resources.ResourceKey;
 import net.minecraft.server.MinecraftServer;
@@ -58,4 +62,12 @@
     }
 
+    /** Every line that has been shown above this player's hotbar, by its name in the language file. */
+    static List<String> linesAboveTheHotbar(ServerPlayer player) {
+        return ((EmbeddedChannel) player.connection.getConnection().channel()).outboundMessages().stream()
+                .filter(packet -> packet instanceof ClientboundSystemChatPacket(Component _, boolean overlay) && overlay)
+                .map(packet -> ((TranslatableContents) ((ClientboundSystemChatPacket) packet).content().getContents()).getKey())
+                .toList();
+    }
+
     /** The player's tribe, as it comes back when the world is closed and opened again. */
     static Tribe savedAndLoadedTribe(GameTestHelper helper, ServerPlayer player) {
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/FireMenuTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import static io.github.chabelabela.evolutioncraft.test.Pits.PIT;

import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FireMenu;
import io.github.chabelabela.evolutioncraft.fire.FireMenu.Whose;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.tribe.Home;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

final class FireMenuTest {
    static void whatYouTellAtHomeTheWholeTribeKnows(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        ServerPlayer friend = Players.join(helper);
        Tribes.join(friend, Tribes.of(player));
        ServerPlayer stranger = Players.join(helper);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
        Knowledge.discover(player, Players.discovery("sharp_edge"));
        sitDown(helper, player, PIT, Whose.OURS);
        press(player, FireMenu.TELL);
        Players.assertState(helper, friend, "sharp_edge", DiscoveryState.KNOWN);
        helper.assertValueEqual(Players.linesAboveTheHotbar(friend), List.of("message.evolutioncraft.told"), "what the friend sees");
        Knowledge.discover(player, Players.discovery("hand_axe"));
        Knowledge.discover(player, Players.discovery("cord"));
        press(player, FireMenu.TELL);
        press(player, FireMenu.TELL); // there's nothing left to tell
        helper.assertValueEqual(Players.linesAboveTheHotbar(friend), List.of("message.evolutioncraft.told", "message.evolutioncraft.told.several"), "what the friend sees");
        helper.assertValueEqual(Players.linesAboveTheHotbar(stranger), List.of(), "what somebody from another tribe sees");
        helper.assertFalse(Players.linesAboveTheHotbar(player).contains("message.evolutioncraft.told"), "Nobody has to be told what they said themselves");
        Players.leaveAndSucceed(helper, player, friend, stranger);
    }

    static void nobodyTellsStoriesAtAFireThatOnlyGlows(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.light(helper, player);
        Knowledge.discover(player, Players.discovery("sharp_edge"));
        sitDown(helper, player, PIT, Whose.OURS);
        press(player, FireMenu.TELL);
        Players.assertState(helper, player, "sharp_edge", DiscoveryState.YOURS);
        Players.leaveAndSucceed(helper, player);
    }

    static void anotherFireCanBecomeTheHome(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.light(helper, player);
        BlockPos next = PIT.east(2);
        helper.setBlock(next, FireContent.FIRE_PIT.get());
        Knowledge.discover(player, Players.discovery("sharp_edge"));
        sitDown(helper, player, next, Whose.NOBODYS);
        press(player, FireMenu.TELL);
        Players.assertState(helper, player, "sharp_edge", DiscoveryState.YOURS);
        press(player, FireMenu.MAKE_HOME);
        helper.assertValueEqual(Home.of(Tribes.of(player)), Optional.of(new GlobalPos(helper.getLevel().dimension(), helper.absolutePos(next))), "home");
        sitDown(helper, player, next, Whose.OURS);
        Players.leaveAndSucceed(helper, player);
    }

    static void theHomeOfOthersStaysTheirs(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.putIn(helper, player, Items.OAK_LOG);
        Pits.light(helper, player);
        ServerPlayer stranger = Players.join(helper);
        stranger.snapTo(player.position());
        Knowledge.discover(stranger, Players.discovery("sharp_edge"));
        sitDown(helper, stranger, PIT, Whose.SOMEBODYS);
        press(stranger, FireMenu.TELL);
        press(stranger, FireMenu.MAKE_HOME);
        Players.assertState(helper, stranger, "sharp_edge", DiscoveryState.YOURS);
        helper.assertValueEqual(Home.of(Tribes.of(stranger)), Optional.empty(), "home of the stranger");
        sitDown(helper, player, PIT, Whose.OURS);
        Players.leaveAndSucceed(helper, player, stranger);
    }

    static void onlyAnEmptyHandSitsDown(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Pits.click(helper, player, CraftingContent.HAND_AXE.toStack());
        helper.assertFalse(player.containerMenu instanceof FireMenu, "Somebody with an axe in the hand wants to do something else");
        sitDown(helper, player, PIT, Whose.NOBODYS);
        helper.destroyBlock(PIT);
        helper.assertFalse(player.containerMenu.stillValid(player), "The fire pit is gone");
        Players.leaveAndSucceed(helper, player);
    }

    private static void sitDown(GameTestHelper helper, ServerPlayer player, BlockPos pit, Whose whose) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        Players.click(helper, player, pit, new Vec3(0.5, 0.3, 0.5), Direction.UP);
        if (!(player.containerMenu instanceof FireMenu menu)) {
            throw helper.assertionException("No menu has opened");
        }
        helper.assertValueEqual(menu.whose(), whose, "whose fire it is");
    }

    private static void press(ServerPlayer player, int button) {
        player.connection.handleContainerButtonClick(new ServerboundContainerButtonClickPacket(player.containerMenu.containerId, button));
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -41,4 +41,5 @@
             DimensionsTest.class,
             FellingTest.class,
+            FireMenuTest.class,
             FlintCoreTest.class,
             GroundTest.class,
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:fire_menu/*'`
Expected: `error: cannot find symbol`, because there's no `FireMenu`

- [x] **Step 3: Tell the others**

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Knowledge.java`:

```diff
@@ -58,9 +58,22 @@
     }
 
+    /** What only this player knows, in the order in which it happened to them. */
+    public static List<ResourceKey<Discovery>> untold(Player player) {
+        PlayerKnowledge<ResourceKey<Discovery>> knowledge = of(player);
+        return knowledge.untold().stream().filter(discovery -> knowledge.state(discovery) == DiscoveryState.YOURS).toList();
+    }
+
     /** The player tells the tribe everything it hasn't heard yet. Returns what that was. */
     public static List<ResourceKey<Discovery>> tell(ServerPlayer player) {
-        List<ResourceKey<Discovery>> told = List.copyOf(player.getData(KnowledgeContent.UNTOLD));
+        List<ResourceKey<Discovery>> told = untold(player);
         change(player, of(player).tell());
         player.removeData(KnowledgeContent.UNTOLD);
+        if (!told.isEmpty()) {
+            Component chronicle = Component.keybind("key.evolutioncraft.chronicle");
+            Component news = told.size() == 1
+                    ? Component.translatable("message.evolutioncraft.told", player.getDisplayName(), Discovery.text(told.getFirst(), "title"), chronicle)
+                    : Component.translatable("message.evolutioncraft.told.several", player.getDisplayName(), told.size(), chronicle);
+            Tribes.of(player).playersOnline(player.level().getServer()).filter(other -> other != player).forEach(other -> other.sendOverlayMessage(news));
+        }
         return told;
     }
```

- [x] **Step 4: Sit down at the fire**

Minecraft's menus already do what's needed here: the server knows who sits where, sends two numbers to the screen, and closes it when the player walks away or the fire pit is gone. This one just has no slots.

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FireMenu.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.tribe.Home;
import io.github.chabelabela.evolutioncraft.tribe.Tribe;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/** A player sits down at a fire pit. The screen shows what this says, and whatever they do there is decided here, on the server. */
public final class FireMenu extends AbstractContainerMenu {
    /** The buttons. */
    public static final int TELL = 0;
    public static final int MAKE_HOME = 1;

    /** Whose home it is. */
    public enum Whose {
        OURS, NOBODYS, SOMEBODYS
    }

    private static final int WHOSE = 0;
    private static final int BURNING = 1;

    private final ContainerLevelAccess place;
    private final ContainerData data;

    /** On the player's own computer. The server fills in the data. */
    FireMenu(int id, Inventory inventory) {
        this(id, ContainerLevelAccess.NULL, new SimpleContainerData(2));
    }

    private FireMenu(int id, ContainerLevelAccess place, ContainerData data) {
        super(FireContent.FIRE_MENU.get(), id);
        this.place = place;
        this.data = data;
        this.addDataSlots(data);
    }

    static void open(ServerPlayer player, BlockPos pos) {
        player.openMenu(new SimpleMenuProvider((id, inventory, same) ->
                new FireMenu(id, ContainerLevelAccess.create(player.level(), pos), new WhatTheServerSees(player, pos)),
                Component.translatable("screen.evolutioncraft.fire")));
    }

    private record WhatTheServerSees(ServerPlayer player, BlockPos pos) implements ContainerData {
        @Override
        public int get(int index) {
            if (index == BURNING) {
                return this.player.level().getBlockState(this.pos).getValueOrElse(FirePitBlock.FIRE, Stage.COLD) == Stage.BURNING ? 1 : 0;
            }
            Optional<Tribe> living = Home.livingAt(this.player.level().getServer(), new GlobalPos(this.player.level().dimension(), this.pos));
            return living.map(tribe -> tribe == Tribes.of(this.player) ? Whose.OURS : Whose.SOMEBODYS).orElse(Whose.NOBODYS).ordinal();
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 2;
        }
    }

    public Whose whose() {
        return Whose.values()[this.data.get(WHOSE)];
    }

    /** Nobody tells stories at a fire that's only glowing. */
    public boolean isBurning() {
        return this.data.get(BURNING) == 1;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        return switch (button) {
            case TELL -> this.whose() == Whose.OURS && this.isBurning() && !Knowledge.tell(serverPlayer).isEmpty();
            case MAKE_HOME -> this.place.evaluate((level, pos) -> TribeFires.makeHome(serverPlayer, new GlobalPos(level.dimension(), pos)), false);
            default -> false;
        };
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.place, player, FireContent.FIRE_PIT.get());
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FireContent.java`:

```diff
@@ -10,4 +10,6 @@
 import net.minecraft.core.registries.Registries;
 import net.minecraft.util.ExtraCodecs;
+import net.minecraft.world.flag.FeatureFlags;
+import net.minecraft.world.inventory.MenuType;
 import net.minecraft.world.item.BlockItem;
 import net.minecraft.world.item.Item;
@@ -31,4 +33,5 @@
     private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
     private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EvolutionCraft.ID);
+    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, EvolutionCraft.ID);
     private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EvolutionCraft.ID);
     private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EvolutionCraft.ID);
@@ -54,4 +57,6 @@
             () -> new BlockEntityType<>(SmoulderingLog::new, SMOULDERING_LOG.get()));
 
+    public static final Supplier<MenuType<FireMenu>> FIRE_MENU = MENUS.register("fire", () -> new MenuType<>(FireMenu::new, FeatureFlags.DEFAULT_FLAGS));
+
     static final Supplier<DataComponentType<EmberItem.Life>> EMBER_LIFE = COMPONENTS.registerComponentType("ember_life", builder -> builder
             .persistent(EmberItem.Life.CODEC)
@@ -81,4 +86,5 @@
         ITEMS.register(modBus);
         BLOCK_ENTITIES.register(modBus);
+        MENUS.register(modBus);
         COMPONENTS.register(modBus);
         ATTACHMENTS.register(modBus);
```

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FirePitBlock.java`:

```diff
@@ -101,4 +101,16 @@
     }
 
+    /** Sits down at it. */
+    @Override
+    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
+        if (!player.getMainHandItem().isEmpty()) {
+            return InteractionResult.PASS;
+        }
+        if (player instanceof ServerPlayer serverPlayer) {
+            FireMenu.open(serverPlayer, pos);
+        }
+        return InteractionResult.SUCCESS;
+    }
+
     @Override
     protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean isPrecise) {
```

- [x] **Step 5: Share the cave wall**

The Chronicle and the fire screen are painted on the same wall.

`src/main/java/io/github/chabelabela/evolutioncraft/client/CaveWall.java`:

```java
package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/** The cave wall that our screens are painted on, and the drawings. */
final class CaveWall {
    private static final Identifier WALL = texture(EvolutionCraft.id("wall"));
    private static final Identifier SHADOW = texture(EvolutionCraft.id("shadow"));
    static final int DRAWING = 32;
    static final int CHARCOAL = 0xFF2B1C16;
    static final int FAINT_CHARCOAL = 0x502B1C16;
    static final int RED = 0xFF8A2C14;

    private CaveWall() {
    }

    static Identifier texture(Identifier name) {
        return name.withPath(path -> "textures/gui/chronicle/" + path + ".png");
    }

    /** How far everything stays away from the edges. */
    static int margin(int width) {
        return Math.max(12, width / 24);
    }

    static void extract(GuiGraphicsExtractor graphics) {
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        graphics.blit(GuiPipeline.TEXTURED, WALL, 0, 0, 0, 0, width, height, 512, 512);
        graphics.blit(GuiPipeline.TEXTURED, SHADOW, 0, 0, 0, 0, width, height, 64, 64, 64, 64);
        Minecraft.getInstance().gui.hud.extractDeferredSubtitles();
    }

    /** A picture shows the same drawing four times, side by side: as a smudge, half finished, finished, and with colour. */
    static void extractDrawing(GuiGraphicsExtractor graphics, ResourceKey<Discovery> discovery, DiscoveryState state) {
        int stage = switch (state) {
            case HIDDEN, HINTED -> 0;
            case YOURS -> 1;
            case TOLD -> 2;
            case KNOWN -> 3;
        };
        graphics.blit(GuiPipeline.TEXTURED, texture(discovery.identifier()), 0, 0, stage * DRAWING, 0, DRAWING, DRAWING, 4 * DRAWING, DRAWING);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/client/ChronicleScreen.java`:

```diff
@@ -18,12 +18,6 @@
 /** A painted cave wall. On the left are the drawings, on the right the words for the chosen one, and at the bottom what's needed to end the age. */
 final class ChronicleScreen extends Screen {
-    private static final Identifier WALL = texture(EvolutionCraft.id("wall"));
-    private static final Identifier SHADOW = texture(EvolutionCraft.id("shadow"));
-    private static final Identifier CHOSEN = texture(EvolutionCraft.id("chosen"));
-    private static final Identifier NEW = texture(EvolutionCraft.id("new"));
-    private static final int DRAWING = 32;
-    private static final int CHARCOAL = 0xFF2B1C16;
-    private static final int FAINT_CHARCOAL = 0x502B1C16;
-    private static final int RED = 0xFF8A2C14;
+    private static final Identifier CHOSEN = CaveWall.texture(EvolutionCraft.id("chosen"));
+    private static final Identifier NEW = CaveWall.texture(EvolutionCraft.id("new"));
 
     /** Stays when the screen closes, so that it opens again in the same place. */
@@ -44,8 +38,4 @@
     }
 
-    private static Identifier texture(Identifier name) {
-        return name.withPath(path -> "textures/gui/chronicle/" + path + ".png");
-    }
-
     private Entry chosen() {
         return this.content.entries().stream()
@@ -61,5 +51,5 @@
     @Override
     protected void init() {
-        this.margin = Math.max(12, this.width / 24);
+        this.margin = CaveWall.margin(this.width);
         this.neededY = this.height - this.margin - this.font.lineHeight * this.font.split(this.content.needed(), this.width - 2 * this.margin).size();
         int wallWidth = (this.width - 3 * this.margin) * 3 / 5;
@@ -71,6 +61,6 @@
         // It's never smaller than its own size, which just fits on a screen of 320 by 180.
         float pixel = 1F / this.minecraft.getWindow().getGuiScale();
-        float scale = Math.max(1, (int) (0.9F * Math.min(cellWidth, cellHeight) / DRAWING / pixel) * pixel);
-        float size = DRAWING * scale;
+        float scale = Math.max(1, (int) (0.9F * Math.min(cellWidth, cellHeight) / CaveWall.DRAWING / pixel) * pixel);
+        float size = CaveWall.DRAWING * scale;
         for (Entry entry : this.content.entries()) {
             int place = entry.discovery().place();
@@ -95,7 +85,5 @@
     @Override
     public void extractBackground(GuiGraphicsExtractor graphics) {
-        graphics.blit(GuiPipeline.TEXTURED, WALL, 0, 0, 0, 0, this.width, this.height, 512, 512);
-        graphics.blit(GuiPipeline.TEXTURED, SHADOW, 0, 0, 0, 0, this.width, this.height, 64, 64, 64, 64);
-        this.minecraft.gui.hud.extractDeferredSubtitles();
+        CaveWall.extract(graphics);
     }
 
@@ -107,13 +95,13 @@
         int y = this.margin + 8;
         if (entry.title() != null) {
-            y = graphics.textWithWordWrap(this.font, entry.title(), this.wordsX, y, wordsWidth, RED, false) + 5;
+            y = graphics.textWithWordWrap(this.font, entry.title(), this.wordsX, y, wordsWidth, CaveWall.RED, false) + 5;
         }
         for (Component words : entry.words()) {
-            y = graphics.textWithWordWrap(this.font, words, this.wordsX, y, wordsWidth, CHARCOAL, false) + 8;
+            y = graphics.textWithWordWrap(this.font, words, this.wordsX, y, wordsWidth, CaveWall.CHARCOAL, false) + 8;
         }
         if (entry.state() == DiscoveryState.TOLD) { // a stroke for every thought, in groups of five
             for (int i = 0; i < entry.discovery().thoughts(); i++) {
                 int x = this.wordsX + i * 8 + i / 5 * 6;
-                graphics.fill(x, y, x + 3, y + 12, i < entry.thoughts() ? RED : FAINT_CHARCOAL);
+                graphics.fill(x, y, x + 3, y + 12, i < entry.thoughts() ? CaveWall.RED : CaveWall.FAINT_CHARCOAL);
             }
             y += 20;
@@ -123,5 +111,5 @@
             drawShape(graphics, entry.shapes().get(i), this.wordsX + i * (Cells.SIZE + 1) * cell, y, cell);
         }
-        graphics.textWithWordWrap(this.font, this.content.needed(), this.margin, this.neededY, this.width - 2 * this.margin, CHARCOAL, false);
+        graphics.textWithWordWrap(this.font, this.content.needed(), this.margin, this.neededY, this.width - 2 * this.margin, CaveWall.CHARCOAL, false);
     }
 
@@ -131,5 +119,5 @@
             for (int x = 0; x < Cells.SIZE; x++) {
                 if (Cells.STONE.has(x, y)) {
-                    graphics.fill(left + x * cell, top + y * cell, left + (x + 1) * cell, top + (y + 1) * cell, shape.has(x, y) ? CHARCOAL : FAINT_CHARCOAL);
+                    graphics.fill(left + x * cell, top + y * cell, left + (x + 1) * cell, top + (y + 1) * cell, shape.has(x, y) ? CaveWall.CHARCOAL : CaveWall.FAINT_CHARCOAL);
                 }
             }
@@ -146,5 +134,4 @@
     }
 
-    /** Its picture shows the same drawing four times, side by side: as a smudge, half finished, finished, and with colour. */
     private static final class Drawing extends Button {
         private final Entry entry;
@@ -152,5 +139,5 @@
 
         private Drawing(Entry entry, int x, int y, float scale) {
-            super(x, y, Math.round(DRAWING * scale), Math.round(DRAWING * scale), entry.spoken(), button -> choose(entry), DEFAULT_NARRATION);
+            super(x, y, Math.round(CaveWall.DRAWING * scale), Math.round(CaveWall.DRAWING * scale), entry.spoken(), button -> choose(entry), DEFAULT_NARRATION);
             this.entry = entry;
             this.scale = scale;
@@ -159,20 +146,14 @@
         @Override
         protected void extractContents(GuiGraphicsExtractor graphics) {
-            int stage = switch (this.entry.state()) {
-                case HIDDEN, HINTED -> 0;
-                case YOURS -> 1;
-                case TOLD -> 2;
-                case KNOWN -> 3;
-            };
             graphics.pose().pushMatrix();
             graphics.pose().translate(this.getX(), this.getY());
             graphics.pose().scale(this.scale);
-            graphics.blit(GuiPipeline.TEXTURED, texture(this.entry.key().identifier()), 0, 0, stage * DRAWING, 0, DRAWING, DRAWING, 4 * DRAWING, DRAWING);
+            CaveWall.extractDrawing(graphics, this.entry.key(), this.entry.state());
             boolean isChosen = this.entry.key().equals(chosen);
             if (isChosen || this.isHighlighted()) {
-                graphics.blit(GuiPipeline.TEXTURED, CHOSEN, 0, DRAWING, 0, 0, DRAWING, 6, DRAWING, 6, isChosen ? 0xFFFFFFFF : 0x70FFFFFF);
+                graphics.blit(GuiPipeline.TEXTURED, CHOSEN, 0, CaveWall.DRAWING, 0, 0, CaveWall.DRAWING, 6, CaveWall.DRAWING, 6, isChosen ? 0xFFFFFFFF : 0x70FFFFFF);
             }
             if (Seen.isNew(this.entry.key(), this.entry.state())) {
-                graphics.blit(GuiPipeline.TEXTURED, NEW, DRAWING - 3, 0, 0, 0, 6, 6, 6, 6);
+                graphics.blit(GuiPipeline.TEXTURED, NEW, CaveWall.DRAWING - 3, 0, 0, 0, 6, 6, 6, 6);
             }
             graphics.pose().popMatrix();
```

`tools/chronicle_art.py`:

```diff
@@ -4,4 +4,5 @@
 Usage: python3 tools/chronicle_art.py      (writes into src/main/resources, and the results are committed)
 """
+import json
 import math
 import random
@@ -343,4 +344,9 @@
     new = mask([circle(3, 3, 0.9, 1.8)])
     save("chronicle/new", colour(RED, rough(new, dice, 0.85)).crop((0, 0, 6, 6)))
+    # The line around a button. It's white, so that the button can choose the colour, and only its middle part is repeated
+    frame = mask([curve("3,2.5 8,1.6 14,2.2 20,1.8 26,2.4 29,2.2 30.2,6 29.6,10 30,14 29.4,17.6 24,18.4 17,17.8 10,18.3 4,17.9 2,17 2.5,12 1.8,8 3,2.5", 1.4)])
+    save("sprites/chronicle/frame", colour("#ffffff", rough(frame, dice, 0.55)).crop((0, 0, 32, 20)))
+    (GUI / "sprites/chronicle/frame.png.mcmeta").write_text(
+        json.dumps({"gui": {"scaling": {"type": "nine_slice", "width": 32, "height": 20, "border": 8}}}, indent=2) + "\n")
 
 
```

Run: `python3 tools/chronicle_art.py`

- [x] **Step 6: Add the fire screen**

`src/main/java/io/github/chabelabela/evolutioncraft/client/PaintedButton.java`:

```java
package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** A button for the cave wall: words with a line of charcoal around them, or of red earth when the mouse is on it. */
final class PaintedButton extends Button {
    private static final Identifier FRAME = EvolutionCraft.id("chronicle/frame");
    private static final int HEIGHT = 20;
    private final Font font;

    /** As wide as its words need it. */
    PaintedButton(Font font, int middle, int y, Component words, Runnable action) {
        super(middle - width(font, words) / 2, y, width(font, words), HEIGHT, words, button -> action.run(), DEFAULT_NARRATION);
        this.font = font;
    }

    private static int width(Font font, Component words) {
        return font.width(words) + 24;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        int colour = this.isHighlighted() ? CaveWall.RED : CaveWall.CHARCOAL;
        graphics.blitSprite(GuiPipeline.TEXTURED, FRAME, this.getX(), this.getY(), this.width, this.height, colour);
        graphics.text(this.font, this.getMessage(), this.getX() + 12, this.getY() + 6, colour, false);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/client/FireScreen.java`:

```java
package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.fire.FireMenu;
import io.github.chabelabela.evolutioncraft.fire.FireMenu.Whose;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.SequencedSet;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

/** What you do at a fire: tell your tribe what you have found out, or make this fire your home. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class FireScreen extends Screen implements MenuAccess<FireMenu> {
    /** How much room a discovery gets, and how much of it the big drawing needs. */
    private static final int WIDTH = 148;
    private static final int HEIGHT = 40;
    private static final int MOST_COLUMNS = 3;
    private static final int LINE = 9;
    private static final int BUTTON = 20;
    private static final int PALE_CHARCOAL = 0xA02B1C16;

    private final FireMenu menu;
    /** They stay until the screen closes, so that you see what becomes of them when you tell. */
    private final SequencedSet<ResourceKey<Discovery>> discoveries = new LinkedHashSet<>();
    private Whose whose;
    private PaintedButton button;
    /** Everything stands in the middle of the wall: a title, the discoveries, and a button or a few words. */
    private int top;
    private int rows;
    private int columns;
    private int rowHeight;

    private FireScreen(FireMenu menu, Inventory inventory, Component title) {
        super(title);
        this.menu = menu;
        this.whose = menu.whose();
    }

    @SubscribeEvent
    static void register(RegisterEvent event) {
        MenuScreens.ScreenConstructor<FireMenu, FireScreen> constructor = FireScreen::new;
        event.register(ClientRegistries.MENU_SCREEN, EvolutionCraft.id("fire"), () -> constructor);
    }

    @Override
    public FireMenu getMenu() {
        return this.menu;
    }

    @Override
    protected void init() {
        boolean ours = this.whose == Whose.OURS;
        int margin = CaveWall.margin(this.width);
        int room = this.height - 2 * margin - 2 * LINE - 2 * LINE - BUTTON;
        this.columns = Math.clamp(this.discoveries.size(), 1, Math.min(MOST_COLUMNS, (this.width - 2 * margin) / WIDTH));
        this.rows = ours ? Mth.positiveCeilDiv(this.discoveries.size(), this.columns) : 0; // nobody tells anything at another fire
        this.rowHeight = Math.min(HEIGHT, room / Math.max(1, this.rows));
        this.top = margin + (room - this.rows * this.rowHeight) / 2;
        this.button = new PaintedButton(this.font, this.width / 2, this.belowTheDiscoveries(), line(ours ? "tell" : "make_home"), () -> this.press(ours ? FireMenu.TELL : FireMenu.MAKE_HOME));
        this.addRenderableWidget(this.button);
        this.showButton();
    }

    private int belowTheDiscoveries() {
        return this.top + 2 * LINE + this.rows * this.rowHeight + LINE;
    }

    private void press(int what) {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, what);
    }

    @Override
    public void tick() {
        if (this.whose != this.menu.whose() | this.discoveries.addAll(Knowledge.untold(this.minecraft.player))) {
            this.whose = this.menu.whose();
            this.rebuildWidgets();
        }
        this.showButton();
    }

    private void showButton() {
        this.button.setVisible(switch (this.whose) {
            case OURS -> this.menu.isBurning() && !Knowledge.untold(this.minecraft.player).isEmpty();
            case NOBODYS -> true;
            case SOMEBODYS -> false;
        });
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        CaveWall.extract(graphics);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        this.extractLine(graphics, line(this.whose.name().toLowerCase(Locale.ROOT)), this.top, CaveWall.RED);
        if (this.whose != Whose.OURS) {
            return;
        }
        if (this.discoveries.isEmpty()) {
            this.extractLine(graphics, line("nothing"), this.belowTheDiscoveries(), CaveWall.CHARCOAL);
        } else if (!this.menu.isBurning()) {
            this.extractLine(graphics, line("too_low"), this.belowTheDiscoveries(), CaveWall.CHARCOAL);
        }
        int left = (this.width - this.columns * WIDTH) / 2;
        int i = 0;
        for (ResourceKey<Discovery> discovery : this.discoveries) {
            this.extractDiscovery(graphics, discovery, left + i % this.columns * WIDTH, this.top + 2 * LINE + i / this.columns * this.rowHeight);
            i++;
        }
    }

    private void extractLine(GuiGraphicsExtractor graphics, Component words, int y, int colour) {
        graphics.text(this.font, words, (this.width - this.font.width(words)) / 2, y, colour, false);
    }

    /** Its drawing, and next to it what it's called and who knows it. Half as big and without the second line if there are too many. */
    private void extractDiscovery(GuiGraphicsExtractor graphics, ResourceKey<Discovery> discovery, int x, int y) {
        boolean big = this.rowHeight >= CaveWall.DRAWING;
        DiscoveryState state = Knowledge.of(this.minecraft.player).state(discovery);
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(big ? 1 : 0.5F);
        CaveWall.extractDrawing(graphics, discovery, state);
        graphics.pose().popMatrix();
        int wordsX = x + (big ? CaveWall.DRAWING + 5 : CaveWall.DRAWING / 2 + 4);
        graphics.text(this.font, Discovery.text(discovery, "title"), wordsX, y + (big ? 6 : 4), CaveWall.CHARCOAL, false);
        if (big) {
            graphics.text(this.font, line("state." + state.name().toLowerCase(Locale.ROOT)), wordsX, y + 17, state == DiscoveryState.YOURS ? PALE_CHARCOAL : CaveWall.RED, false);
        }
    }

    private static Component line(String name) {
        return Component.translatable("screen.evolutioncraft.fire." + name);
    }

    @Override
    public void onClose() {
        this.minecraft.player.closeContainer();
        super.onClose();
    }

    /** The fire burns down meanwhile, and night falls. */
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
```

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -100,4 +100,6 @@
   "message.evolutioncraft.open_chronicle": "Press %s to open your Chronicle",
   "message.evolutioncraft.other_world": "This world wasn't made for Evolution Craft. Please open it without the mod.",
+  "message.evolutioncraft.told": "%s told you about %s (%s)",
+  "message.evolutioncraft.told.several": "%s told you about %s discoveries (%s)",
   "message.evolutioncraft.too_wet": "The rain keeps it out",
   "screen.evolutioncraft.chronicle": "Chronicle",
@@ -110,4 +112,15 @@
   "screen.evolutioncraft.chronicle.told": "We think about it in the evening, at the fire.",
   "screen.evolutioncraft.chronicle.yours": "Only I know this. If I die, it is gone. I will tell it at the fire.",
+  "screen.evolutioncraft.fire": "Fire",
+  "screen.evolutioncraft.fire.make_home": "Make this our home",
+  "screen.evolutioncraft.fire.nobodys": "Nobody lives at this fire",
+  "screen.evolutioncraft.fire.nothing": "There is nothing new to tell.",
+  "screen.evolutioncraft.fire.ours": "Our home",
+  "screen.evolutioncraft.fire.somebodys": "Other people live at this fire",
+  "screen.evolutioncraft.fire.state.known": "We all know it",
+  "screen.evolutioncraft.fire.state.told": "We think about it",
+  "screen.evolutioncraft.fire.state.yours": "Only I know it",
+  "screen.evolutioncraft.fire.tell": "Tell the tribe",
+  "screen.evolutioncraft.fire.too_low": "The fire is too low. It needs wood.",
   "tooltip.evolutioncraft.flint": "%s + %s on the ground: put it down",
   "tooltip.evolutioncraft.flint_flake": "%s on grass: cut fibre",
```

- [x] **Step 7: See them pass**

Run: `./gradlew build runGameTestServer`
Expected: `BUILD SUCCESSFUL` and `All 141 required tests passed`

- [x] **Step 8: Break it once**

| Change | Must fail |
|---|---|
| In `Knowledge.tell`, take away `.filter(other -> other != player)` | `fire_menu/what_you_tell_at_home_the_whole_tribe_knows` |
| In `FireMenu.clickMenuButton`, take away `this.whose() == Whose.OURS &&` | `fire_menu/the_home_of_others_stays_theirs` |
| In `FireMenu.clickMenuButton`, take away `&& this.isBurning()` | `fire_menu/nobody_tells_stories_at_a_fire_that_only_glows` |
| In `FireMenu.WhatTheServerSees`, `Whose.OURS : Whose.SOMEBODYS` to `Whose.OURS : Whose.OURS` | `fire_menu/the_home_of_others_stays_theirs` |
| In `FireMenu.stillValid`, return `true` | `fire_menu/only_an_empty_hand_sits_down` |
| In `FirePitBlock.useWithoutItem`, `!player.getMainHandItem().isEmpty()` to `false` | `fire_menu/only_an_empty_hand_sits_down` |

- [x] **Step 9: Commit**

```bash
git add -A && git commit -m "feat: tell the tribe at the fire"
```

## Task 8: The fire drill

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/FireDrillTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/MadeInTheHandsTest.java`, `GameTests.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/fire/FireDrillItem.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/fire/FireContent.java`
- Create: `src/main/resources/data/evolutioncraft/recipe/fire_drill.json`
- Modify: `src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/kindling.json`
- Modify: `src/main/resources/assets/evolutioncraft/lang/en_us.json`, `tools/art.py`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/FireDrillTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import java.util.List;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biomes;

final class FireDrillTest {
    private static final int FIVE_SECONDS = 100;

    static void lightsAColdPitWithinFiveSeconds(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        ItemStack drill = begin(helper, player);
        hold(player, FIVE_SECONDS - 1);
        Pits.assertPit(helper, Stage.COLD, 0);
        hold(player, 1);
        Pits.assertPit(helper, Stage.GLOWING, 0);
        helper.assertValueEqual(drill.getDamageValue(), 1, "wear");
        Pits.click(helper, player, drill);
        helper.assertFalse(player.isUsingItem(), "It's already lit");
        Players.leaveAndSucceed(helper, player);
    }

    static void whoeverLooksAwayStartsAgain(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        begin(helper, player);
        hold(player, FIVE_SECONDS - 10);
        player.absSnapRotationTo(0, -90);
        hold(player, 1);
        Pits.lookAt(helper, player);
        hold(player, 9);
        Pits.assertPit(helper, Stage.COLD, 0);
        begin(helper, player);
        hold(player, FIVE_SECONDS - 1);
        Pits.assertPit(helper, Stage.COLD, 0);
        Players.leaveAndSucceed(helper, player);
    }

    static void worksTenTimes(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        ItemStack drill = begin(helper, player);
        for (int i = 0; i < 10; i++) {
            helper.assertFalse(drill.isEmpty(), "It broke after " + i);
            helper.setBlock(Pits.PIT, FireContent.FIRE_PIT.get());
            Pits.click(helper, player, drill);
            hold(player, FIVE_SECONDS);
            Pits.assertPit(helper, Stage.GLOWING, 0);
        }
        helper.assertTrue(drill.isEmpty(), "It should have broken");
        Players.leaveAndSucceed(helper, player);
    }

    static void notInTheRain(GameTestHelper helper) {
        ServerPlayer player = Pits.joinAtColdPit(helper);
        Sky.setBiome(helper, Biomes.PLAINS);
        Sky.rain(helper, true);
        begin(helper, player);
        helper.assertFalse(player.isUsingItem(), "It's useless in the rain");
        helper.assertValueEqual(Players.linesAboveTheHotbar(player), List.of("message.evolutioncraft.too_wet"), "what the player sees");
        Sky.rain(helper, false);
        begin(helper, player);
        hold(player, FIVE_SECONDS - 1);
        Sky.rain(helper, true); // it begins to rain at the last moment
        hold(player, 1);
        Sky.rain(helper, false);
        Pits.assertPit(helper, Stage.COLD, 0);
        Players.leaveAndSucceed(helper, player);
    }

    private static ItemStack begin(GameTestHelper helper, ServerPlayer player) {
        ItemStack drill = FireContent.FIRE_DRILL.toStack();
        Pits.lookAt(helper, player);
        Pits.click(helper, player, drill);
        return drill;
    }

    private static void hold(ServerPlayer player, int ticks) {
        for (int i = 0; i < ticks; i++) {
            player.doTick();
        }
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/MadeInTheHandsTest.java`:

```diff
@@ -12,4 +12,5 @@
 import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.THATCH_SLAB_ITEM;
 import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.THATCH_STAIRS_ITEM;
+import static io.github.chabelabela.evolutioncraft.fire.FireContent.FIRE_DRILL;
 import static io.github.chabelabela.evolutioncraft.fire.FireContent.FIRE_PIT_ITEM;
 import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HIDDEN;
@@ -41,5 +42,5 @@
     static void everythingInTheSpecCanBeMade(GameTestHelper helper) {
         ServerPlayer player = Players.join(helper);
-        Players.learn(player, "bound_stone");
+        Players.learn(player, "bound_stone", "kindling");
         assertMakes(helper, player, CORD, 1, PLANT_FIBRE, PLANT_FIBRE, PLANT_FIBRE);
         assertMakes(helper, player, BASKET_ITEM, 1, CORD, CORD, CORD, CORD);
@@ -52,4 +53,5 @@
         assertMakes(helper, player, FLINT_SPEAR, 1, Items.STICK, SPEAR_POINT, CORD);
         assertMakes(helper, player, FIRE_PIT_ITEM, 1, LOOSE_STONE, LOOSE_STONE, LOOSE_STONE, LOOSE_STONE);
+        assertMakes(helper, player, FIRE_DRILL, 1, Items.STICK, Items.STICK, CORD);
         Players.leaveAndSucceed(helper, player);
     }
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -59,4 +59,5 @@
     private static final List<Class<?>> AT_ANY_TIME = List.of(
             EmberTest.class,
+            FireDrillTest.class,
             FirePitTest.class,
             HomeTest.class,
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:fire_drill/*'`
Expected: `error: cannot find symbol`, because there's no `FIRE_DRILL`

- [x] **Step 3: Add the drill**

It works like Minecraft's brush: hold the button, and look at the same thing until it's done.

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FireDrillItem.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** Turned fast enough and long enough, wood on wood begins to glow. Hold the button on a cold fire pit. */
public final class FireDrillItem extends Item {
    static final int TICKS = 100;
    private static final int TURN = 8;

    FireDrillItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || coldPit(context.getLevel(), context.getClickedPos()) == null) {
            return InteractionResult.PASS;
        }
        if (FirePit.isTooWet(context.getLevel(), context.getClickedPos())) {
            player.sendOverlayMessage(Component.translatable("message.evolutioncraft.too_wet"));
            return InteractionResult.FAIL;
        }
        player.startUsingItem(context.getHand());
        return InteractionResult.CONSUME;
    }

    private static @Nullable FirePit coldPit(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof FirePit pit && pit.isCold() ? pit : null;
    }

    private static @Nullable FirePit coldPitInFrontOf(LivingEntity user) {
        return user instanceof Player player
                && ProjectileUtil.getHitResultOnViewVector(player, EntitySelector.CAN_BE_PICKED, player.blockInteractionRange()) instanceof BlockHitResult hit
                ? coldPit(player.level(), hit.getBlockPos()) : null;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BRUSH;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return TICKS;
    }

    /** Whoever looks away has to start again. */
    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        FirePit pit = coldPitInFrontOf(user);
        if (pit == null) {
            user.releaseUsingItem();
            return;
        }
        int ticks = TICKS - ticksRemaining;
        BlockPos pos = pit.getBlockPos();
        if (ticks % TURN == 0) {
            level.playSound(user, pos, SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 0.6F, 0.7F + 0.6F * ticks / TICKS);
        }
        if (level.isClientSide() && level.getRandom().nextInt(TICKS) < ticks) {
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5, 0, 0.02, 0);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        FirePit pit = coldPitInFrontOf(user);
        if (pit != null && user instanceof ServerPlayer player && pit.light(player)) {
            stack.hurtAndBreak(1, player, player.getUsedItemHand().asEquipmentSlot());
        }
        return stack;
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FireContent.java`:

```diff
@@ -65,4 +65,6 @@
     public static final DeferredItem<EmberItem> EMBER = ITEMS.registerItem("ember", EmberItem::new, () -> new Item.Properties().stacksTo(1));
 
+    public static final DeferredItem<FireDrillItem> FIRE_DRILL = ITEMS.registerItem("fire_drill", FireDrillItem::new, () -> new Item.Properties().durability(10));
+
     private static final Codec<Set<GlobalPos>> PLACES = GlobalPos.CODEC.listOf().xmap(Set::copyOf, List::copyOf);
     /** On a tribe: the fire pits that its players have lit. Some of them may be out by now. */
```

`src/main/resources/data/evolutioncraft/recipe/fire_drill.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "equipment",
  "ingredients": ["minecraft:stick", "minecraft:stick", "evolutioncraft:cord"],
  "result": {"id": "evolutioncraft:fire_drill"},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/kindling.json`:

```diff
@@ -5,4 +5,7 @@
   "needs": [
     "evolutioncraft:carried_fire"
+  ],
+  "opens": [
+    "evolutioncraft:fire_drill"
   ]
 }
```

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -15,4 +15,5 @@
   "item.evolutioncraft.cord": "Cord",
   "item.evolutioncraft.ember": "Ember",
+  "item.evolutioncraft.fire_drill": "Fire Drill",
   "item.evolutioncraft.flint_flake": "Flint Flake",
   "item.evolutioncraft.flint_spear": "Flint Spear",
```

`tools/art.py`:

```diff
@@ -400,4 +400,22 @@
 ................
 """)
+drawing("fire_drill", {"o": "#2e2010", "d": "#5a4220", "m": "#7d5f33", "l": "#a2814b", "h": "#c2a468", "k": "#6b5728", "c": "#cdb878", "b": "#1d1510", "r": "#d9591a", "y": "#ffb648"}, """
+.......oo.......
+......ohlo......
+......olmo......
+......olmo......
+.kk...olmo......
+kcck.okcckok....
+k..ckkcccckck...
+....cckccckkck.k
+.....okcccko.kck
+......kcck....k.
+......olmo......
+......olmo......
+..ooooryyroooo..
+.ohllhlbbhllhldo
+.odmmdmmdmmdmmdo
+..ooooooooooooo.
+""")
 CORD = {"o": "#3d3118", "d": "#6b5728", "m": "#8f783a", "l": "#b39a55", "h": "#cdb878"}
 drawing("cord", CORD, """
```

Run: `python3 tools/art.py`

- [x] **Step 4: See them pass**

Run: `./gradlew build runGameTestServer`
Expected: `BUILD SUCCESSFUL` and `All 145 required tests passed`

- [x] **Step 5: Break it once**

| Change | Must fail |
|---|---|
| In `FireDrillItem`, `TICKS = 100` to 90 | `fire_drill/lights_a_cold_pit_within_five_seconds` |
| In `FireDrillItem.onUseTick`, take away `user.releaseUsingItem();` | `fire_drill/whoever_looks_away_starts_again` |
| In `FireDrillItem.finishUsingItem`, take away `stack.hurtAndBreak(…)` | `fire_drill/works_ten_times` |
| In `FireContent`, `durability(10)` to 12 | `fire_drill/works_ten_times` |
| In `FireDrillItem.useOn`, `FirePit.isTooWet(…)` to `false` | `fire_drill/not_in_the_rain` |
| In `kindling.json`, take away `"opens"` | `made_in_the_hands/every_recipe_is_opened_by_one_discovery` |

- [x] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: light a fire with a fire drill"
```

## Task 9: Wolves

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/WolvesTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`, `GameTests.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/fire/FirePits.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/survival/AfraidOfFire.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/fire/FireContent.java`

- [x] **Step 1: Write the tests**

Nothing can hurt a player whose computer hasn't said yet that it has loaded the world. These players have no computer, so the test says it for them.

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/Players.java`:

```diff
@@ -19,4 +19,5 @@
 import net.minecraft.network.protocol.PacketFlow;
 import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
+import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
 import net.minecraft.resources.ResourceKey;
 import net.minecraft.server.MinecraftServer;
@@ -43,4 +44,5 @@
         new EmbeddedChannel(connection);
         helper.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
+        player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket()); // nothing can hurt them before that
         player.setGameMode(GameType.SURVIVAL); // the world of the tests is a creative one
         return player;
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/WolvesTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

final class WolvesTest {
    private static final int LONG_ENOUGH = 150;
    private @Nullable Wolf wild;
    private @Nullable Wolf tame;
    private double nearest = Double.MAX_VALUE;
    private double farthest;

    static void wildOnesStayAwayFromABurningFire(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos pit = sitAtAFire(helper, player, Stage.BURNING);
        WolvesTest wolves = new WolvesTest();
        whenLoaded(helper, pit)
                .thenExecute(() -> {
                    wolves.wild = wolf(helper, pit.north(18));
                    wolves.wild.setTarget(player);
                })
                .thenExecuteFor(LONG_ENOUGH, () -> wolves.nearest = Math.min(wolves.nearest, distance(wolves.wild, pit)))
                .thenExecute(() -> {
                    helper.assertTrue(wolves.nearest >= 10, "It came as close as " + wolves.nearest);
                    helper.assertTrue(wolves.nearest < 15, "It never tried to get closer than " + wolves.nearest);
                    Players.leaveAndSucceed(helper, player);
                });
    }

    static void aGlowingFireDoesNotKeepThemAway(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos pit = sitAtAFire(helper, player, Stage.GLOWING);
        whenLoaded(helper, pit)
                .thenExecute(() -> wolf(helper, pit.north(12)).setTarget(player))
                .thenWaitUntil(() -> helper.assertTrue(player.getHealth() < player.getMaxHealth(), "It didn't bite"))
                .thenExecute(() -> Players.leaveAndSucceed(helper, player));
    }

    static void onlyTameOnesLieAtTheFire(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos pit = sitAtAFire(helper, player, Stage.BURNING);
        WolvesTest wolves = new WolvesTest();
        whenLoaded(helper, pit)
                .thenExecute(() -> {
                    wolves.wild = wolf(helper, pit.north(3));
                    wolves.tame = wolf(helper, pit.south(3));
                    wolves.tame.tame(player);
                })
                .thenExecuteFor(LONG_ENOUGH, () -> wolves.farthest = Math.max(wolves.farthest, distance(wolves.tame, pit)))
                .thenExecute(() -> {
                    helper.assertTrue(distance(wolves.wild, pit) >= 10, "The wild one is " + distance(wolves.wild, pit) + " blocks away");
                    // It strolls up to 10 blocks from its owner. One that's afraid runs until it's more than 14 blocks away
                    helper.assertTrue(wolves.farthest < 13, "The tame one ran as far as " + wolves.farthest);
                    Players.leaveAndSucceed(helper, player);
                });
    }

    /** Far away from everything else. A fire that stands in the world like this never burns down. */
    private static BlockPos sitAtAFire(GameTestHelper helper, ServerPlayer player, Stage stage) {
        BlockPos pit = FarAway.goThere(helper, player).north();
        helper.getLevel().setBlockAndUpdate(pit, FireContent.FIRE_PIT.get().defaultBlockState().setValue(FirePitBlock.FIRE, stage));
        return pit;
    }

    private static GameTestSequence whenLoaded(GameTestHelper helper, BlockPos pit) {
        return helper.startSequence().thenWaitUntil(() -> helper.assertTrue(helper.getLevel().isPositionEntityTicking(pit.north(24)), "The land isn't loaded yet"));
    }

    private static Wolf wolf(GameTestHelper helper, BlockPos pos) {
        return EntityTypes.WOLF.spawn(helper.getLevel(), pos, EntitySpawnReason.COMMAND);
    }

    private static double distance(Wolf wolf, BlockPos pit) {
        return wolf.position().distanceTo(Vec3.atBottomCenterOf(pit));
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -55,4 +55,5 @@
             ToolsTest.class,
             TribesTest.class,
+            WolvesTest.class,
             WorldOriginTest.class);
     /** Each of these turns the clock and makes rain only within a single tick, so that they don't get in each other's way. */
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:wolves/*'`
Expected: `2 required tests failed`. `a_glowing_fire_does_not_keep_them_away` passes already, because Minecraft's wolves know no fear.

- [x] **Step 3: Find fires quickly**

Minecraft keeps a list of beds and workplaces for its villagers, so that they don't have to search every block. Burning fire pits go on that list too.

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FireContent.java`:

```diff
@@ -3,11 +3,14 @@
 import com.mojang.serialization.Codec;
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
+import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
 import java.util.List;
 import java.util.Set;
 import java.util.function.Supplier;
+import java.util.stream.Collectors;
 import net.minecraft.core.GlobalPos;
 import net.minecraft.core.component.DataComponentType;
 import net.minecraft.core.registries.Registries;
 import net.minecraft.util.ExtraCodecs;
+import net.minecraft.world.entity.ai.village.poi.PoiType;
 import net.minecraft.world.flag.FeatureFlags;
 import net.minecraft.world.inventory.MenuType;
@@ -22,4 +25,5 @@
 import net.neoforged.neoforge.attachment.AttachmentType;
 import net.neoforged.neoforge.registries.DeferredBlock;
+import net.neoforged.neoforge.registries.DeferredHolder;
 import net.neoforged.neoforge.registries.DeferredItem;
 import net.neoforged.neoforge.registries.DeferredRegister;
@@ -33,4 +37,5 @@
     private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
     private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EvolutionCraft.ID);
+    private static final DeferredRegister<PoiType> PLACES_TO_FIND = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, EvolutionCraft.ID);
     private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, EvolutionCraft.ID);
     private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EvolutionCraft.ID);
@@ -47,4 +52,5 @@
     static final Supplier<BlockEntityType<FirePit>> FIRE_PIT_ENTITY = BLOCK_ENTITIES.register("fire_pit",
             () -> new BlockEntityType<>(FirePit::new, FIRE_PIT.get()));
+    static final DeferredHolder<PoiType, PoiType> BURNING = PLACES_TO_FIND.register("burning_fire_pit", () -> firePitsThatAre(Stage.BURNING));
 
     public static final DeferredBlock<SmoulderingLogBlock> SMOULDERING_LOG = BLOCKS.registerBlock("smouldering_log", SmoulderingLogBlock::new, () -> BlockBehaviour.Properties.of()
@@ -84,8 +90,15 @@
     }
 
+    private static PoiType firePitsThatAre(Stage stage) {
+        return new PoiType(FIRE_PIT.get().getStateDefinition().getPossibleStates().stream()
+                .filter(state -> state.getValue(FirePitBlock.FIRE) == stage)
+                .collect(Collectors.toUnmodifiableSet()), 0, 1);
+    }
+
     public static void register(IEventBus modBus) {
         BLOCKS.register(modBus);
         ITEMS.register(modBus);
         BLOCK_ENTITIES.register(modBus);
+        PLACES_TO_FIND.register(modBus);
         MENUS.register(modBus);
         COMPONENTS.register(modBus);
```

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FirePits.java`:

```java
package io.github.chabelabela.evolutioncraft.fire;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;

/** Finds the fires around a place. Minecraft notes where they are, as it does with beds, so nobody has to search every block. */
public final class FirePits {
    private FirePits() {
    }

    public static Optional<BlockPos> nearestBurning(ServerLevel level, BlockPos pos, int radius) {
        return level.getPoiManager().findClosest(FireContent.BURNING::is, pos, radius, PoiManager.Occupancy.ANY);
    }
}
```

- [x] **Step 4: Make wild wolves afraid**

`src/main/java/io/github/chabelabela/evolutioncraft/survival/AfraidOfFire.java`:

```java
package io.github.chabelabela.evolutioncraft.survival;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.fire.FirePits;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.jspecify.annotations.Nullable;

/** Wild wolves stay 10 blocks away from a burning fire, even when they're after somebody who sits at it. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class AfraidOfFire extends Goal {
    /** They run nearly 3 blocks between two looks, so they have to turn round before it's 10. */
    private static final int NOTICES_FROM = 14;
    private static final int TICKS_BETWEEN_LOOKS = 10;
    /** Before biting and strolling, but after floating, panicking and sitting. */
    private static final int PRIORITY = 3;
    private final Wolf wolf;
    private int wait;
    private @Nullable Path away;

    private AfraidOfFire(Wolf wolf) {
        this.wolf = wolf;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @SubscribeEvent
    static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Wolf wolf && !event.getLevel().isClientSide()) {
            wolf.goalSelector.addGoal(PRIORITY, new AfraidOfFire(wolf));
        }
    }

    @Override
    public boolean canUse() {
        if (this.wolf.isTame() || --this.wait > 0) {
            return false;
        }
        Vec3 fire = FirePits.nearestBurning(getServerLevel(this.wolf), this.wolf.blockPosition(), NOTICES_FROM).map(Vec3::atBottomCenterOf).orElse(null);
        if (fire == null) {
            this.wait = reducedTickDelay(TICKS_BETWEEN_LOOKS);
            return false;
        }
        Vec3 to = LandRandomPos.getPosAway(this.wolf, 16, 7, fire);
        if (to == null || to.distanceToSqr(fire) <= this.wolf.distanceToSqr(fire)) {
            return false;
        }
        this.away = this.wolf.getNavigation().createPath(to.x, to.y, to.z, 0);
        return this.away != null;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.wolf.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.wolf.getNavigation().moveTo(this.away, 1.3);
    }
}
```

- [x] **Step 5: See them pass**

Run: `./gradlew build runGameTestServer`
Expected: `BUILD SUCCESSFUL` and `All 148 required tests passed`

- [x] **Step 6: Break it once**

| Change | Must fail |
|---|---|
| In `AfraidOfFire`, `NOTICES_FROM = 14` to 8 | `wolves/wild_ones_stay_away_from_a_burning_fire` |
| In `AfraidOfFire.canUse`, take away `this.wolf.isTame() \|\|` | `wolves/only_tame_ones_lie_at_the_fire` |
| In `FireContent`, `firePitsThatAre(Stage.BURNING)` to `Stage.GLOWING` | `wolves/a_glowing_fire_does_not_keep_them_away` |

- [x] **Step 7: Commit**

```bash
git add -A && git commit -m "feat: keep wild wolves away from a burning fire"
```

## Task 10: Hides and clothes

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/HidesTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/MadeInTheHandsTest.java`, `GameTests.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/survival/HideInsteadOfLeather.java`, `SurvivalContent.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/EvolutionCraft.java`
- Create in `src/main/resources/data/evolutioncraft/`: `loot_modifiers/hide_instead_of_leather.json`, `tags/entity_type/has_a_hide.json`, `tags/item/repairs_hide_clothes.json`, `advancement/knowledge/hides.json`, `recipe/scraped_hide.json`, `smoked_hide.json`, `hide_hood.json`, `hide_cloak.json`, `hide_leggings.json`, `foot_wraps.json`
- Modify in `src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/`: `hides.json`, `second_skin.json`
- Modify: `src/main/resources/assets/evolutioncraft/lang/en_us.json`, `tools/art.py`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/HidesTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.survival.SurvivalContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class HidesTest {
    private static final BlockPos PLACE = new BlockPos(2, 0, 2);

    static void animalsLeaveOneHideAndNoLeather(GameTestHelper helper) {
        HolderSet<EntityType<?>> animals = BuiltInRegistries.ENTITY_TYPE.getOrThrow(TagKey.create(Registries.ENTITY_TYPE, EvolutionCraft.id("has_a_hide")));
        helper.assertValueEqual(animals.size(), 14, "animals with a hide");
        for (Holder<EntityType<?>> animal : animals) {
            for (int i = 0; i < 5; i++) { // Minecraft's cows drop leather only sometimes
                List<ItemStack> drops = dropsOf(helper, (LivingEntity) helper.spawn(animal.value(), PLACE));
                helper.assertValueEqual(count(drops, SurvivalContent.RAW_HIDE.get()), 1, "hides of " + animal.getRegisteredName());
                helper.assertValueEqual(count(drops, Items.LEATHER), 0, "leather of " + animal.getRegisteredName());
            }
        }
        helper.succeed();
    }

    static void theRestOfWhatTheyLeaveStays(GameTestHelper helper) {
        List<ItemStack> drops = dropsOf(helper, helper.spawn(EntityTypes.COW, PLACE));
        helper.assertTrue(count(drops, Items.BEEF) >= 1, "A cow should still leave meat, not only " + drops);
        helper.assertValueEqual(count(dropsOf(helper, helper.spawn(EntityTypes.CHICKEN, PLACE)), SurvivalContent.RAW_HIDE.get()), 0, "hides of a chicken");
        helper.succeed();
    }

    static void calvesAndShornSheepLeaveNone(GameTestHelper helper) {
        Cow calf = helper.spawn(EntityTypes.COW, PLACE);
        calf.setBaby(true);
        helper.assertValueEqual(dropsOf(helper, calf).size(), 0, "things a calf leaves");
        Sheep sheep = helper.spawn(EntityTypes.SHEEP, PLACE);
        sheep.shear(helper.getLevel(), SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
        List<ItemStack> wool = pickUpEverything(helper);
        helper.assertTrue(!wool.isEmpty(), "Shearing should give wool");
        helper.assertValueEqual(count(wool, SurvivalContent.RAW_HIDE.get()), 0, "hides of a shorn sheep");
        helper.succeed();
    }

    static void pickingOneUpIsADiscovery(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "sharp_edge", "carried_fire");
        player.getInventory().add(SurvivalContent.RAW_HIDE.toStack());
        player.inventoryMenu.broadcastChanges();
        Players.assertState(helper, player, "hides", DiscoveryState.YOURS);
        Players.leaveAndSucceed(helper, player);
    }

    private static List<ItemStack> dropsOf(GameTestHelper helper, LivingEntity animal) {
        if (animal instanceof Mob mob) {
            mob.setNoAi(true);
        }
        animal.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1000);
        helper.assertTrue(animal.isDeadOrDying(), animal + " should be dead");
        animal.discard();
        return pickUpEverything(helper);
    }

    private static List<ItemStack> pickUpEverything(GameTestHelper helper) {
        List<ItemEntity> items = helper.getEntities(EntityTypes.ITEM, PLACE, 4);
        items.forEach(Entity::discard);
        return items.stream().map(ItemEntity::getItem).toList();
    }

    private static int count(List<ItemStack> stacks, Item item) {
        return stacks.stream().filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/MadeInTheHandsTest.java`:

```diff
@@ -8,4 +8,5 @@
 import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.LOOSE_STONE;
 import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.PLANT_FIBRE;
+import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.SCRAPER;
 import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.SPEAR_POINT;
 import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.THATCH_ITEM;
@@ -18,4 +19,11 @@
 import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.TOLD;
 import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.YOURS;
+import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.FOOT_WRAPS;
+import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.HIDE_CLOAK;
+import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.HIDE_HOOD;
+import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.HIDE_LEGGINGS;
+import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.RAW_HIDE;
+import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.SCRAPED_HIDE;
+import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.SMOKED_HIDE;
 import static io.github.chabelabela.evolutioncraft.test.Players.assertState;
 import static io.github.chabelabela.evolutioncraft.test.Players.discovery;
@@ -42,5 +50,5 @@
     static void everythingInTheSpecCanBeMade(GameTestHelper helper) {
         ServerPlayer player = Players.join(helper);
-        Players.learn(player, "bound_stone", "kindling");
+        Players.learn(player, "bound_stone", "kindling", "hides", "second_skin");
         assertMakes(helper, player, CORD, 1, PLANT_FIBRE, PLANT_FIBRE, PLANT_FIBRE);
         assertMakes(helper, player, BASKET_ITEM, 1, CORD, CORD, CORD, CORD);
@@ -54,4 +62,9 @@
         assertMakes(helper, player, FIRE_PIT_ITEM, 1, LOOSE_STONE, LOOSE_STONE, LOOSE_STONE, LOOSE_STONE);
         assertMakes(helper, player, FIRE_DRILL, 1, Items.STICK, Items.STICK, CORD);
+        assertMakes(helper, player, SCRAPED_HIDE, 1, RAW_HIDE, SCRAPER);
+        assertMakes(helper, player, HIDE_HOOD, 1, SMOKED_HIDE, CORD);
+        assertMakes(helper, player, HIDE_CLOAK, 1, SMOKED_HIDE, SMOKED_HIDE, SMOKED_HIDE, CORD);
+        assertMakes(helper, player, HIDE_LEGGINGS, 1, SMOKED_HIDE, SMOKED_HIDE, CORD);
+        assertMakes(helper, player, FOOT_WRAPS, 1, SMOKED_HIDE, CORD, CORD);
         Players.leaveAndSucceed(helper, player);
     }
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -44,4 +44,5 @@
             FlintCoreTest.class,
             GroundTest.class,
+            HidesTest.class,
             KnowledgeTest.class,
             LocatorBarTest.class,
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:hides/*'`
Expected: `error: cannot find symbol`, because there's no `SurvivalContent`

- [x] **Step 3: Add hides and clothes**

`src/main/java/io/github/chabelabela/evolutioncraft/survival/SurvivalContent.java`:

```java
package io.github.chabelabela.evolutioncraft.survival;

import com.mojang.serialization.MapCodec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Everything the survival part registers. */
public final class SurvivalContent {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, EvolutionCraft.ID);

    public static final DeferredItem<Item> RAW_HIDE = ITEMS.registerSimpleItem("raw_hide");
    public static final DeferredItem<Item> SCRAPED_HIDE = ITEMS.registerSimpleItem("scraped_hide");
    public static final DeferredItem<Item> SMOKED_HIDE = ITEMS.registerSimpleItem("smoked_hide");

    /** They protect as well as Minecraft's leather, and wear out as fast. */
    private static final ArmorMaterial HIDE = new ArmorMaterial(5,
            Map.of(ArmorType.HELMET, 1, ArmorType.CHESTPLATE, 3, ArmorType.LEGGINGS, 2, ArmorType.BOOTS, 1),
            15, SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0, tag("repairs_hide_clothes"),
            ResourceKey.create(EquipmentAssets.ROOT_ID, EvolutionCraft.id("hide")));
    public static final DeferredItem<Item> HIDE_HOOD = clothes("hide_hood", ArmorType.HELMET);
    public static final DeferredItem<Item> HIDE_CLOAK = clothes("hide_cloak", ArmorType.CHESTPLATE);
    public static final DeferredItem<Item> HIDE_LEGGINGS = clothes("hide_leggings", ArmorType.LEGGINGS);
    public static final DeferredItem<Item> FOOT_WRAPS = clothes("foot_wraps", ArmorType.BOOTS);

    static {
        LOOT_MODIFIERS.register("hide_instead_of_leather", () -> HideInsteadOfLeather.CODEC);
    }

    private SurvivalContent() {
    }

    private static DeferredItem<Item> clothes(String name, ArmorType type) {
        return ITEMS.registerSimpleItem(name, () -> new Item.Properties().humanoidArmor(HIDE, type));
    }

    private static TagKey<Item> tag(String name) {
        return TagKey.create(Registries.ITEM, EvolutionCraft.id(name));
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        LOOT_MODIFIERS.register(modBus);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/EvolutionCraft.java`:

```diff
@@ -4,4 +4,5 @@
 import io.github.chabelabela.evolutioncraft.fire.FireContent;
 import io.github.chabelabela.evolutioncraft.knowledge.KnowledgeContent;
+import io.github.chabelabela.evolutioncraft.survival.SurvivalContent;
 import io.github.chabelabela.evolutioncraft.tribe.TribeContent;
 import io.github.chabelabela.evolutioncraft.world.WorldContent;
@@ -31,4 +32,5 @@
         CraftingContent.register(modBus);
         FireContent.register(modBus);
+        SurvivalContent.register(modBus);
         TABS.register(modBus);
     }
```

`src/main/resources/data/evolutioncraft/tags/item/repairs_hide_clothes.json`:

```json
{
  "values": [
    "evolutioncraft:smoked_hide"
  ]
}
```

- [x] **Step 4: Let animals leave them**

`src/main/java/io/github/chabelabela/evolutioncraft/survival/HideInsteadOfLeather.java`:

```java
package io.github.chabelabela.evolutioncraft.survival;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/** Nobody can tan leather yet, so animals leave one raw hide. Which ones, the file in loot_modifiers says. */
final class HideInsteadOfLeather extends LootModifier {
    static final MapCodec<HideInsteadOfLeather> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, HideInsteadOfLeather::new));

    private HideInsteadOfLeather(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        Entity animal = context.getOptional(LootContextParams.THIS_ENTITY);
        // Sheep have more loot tables, for their wool
        if (animal != null && animal.getType().getDefaultLootTable().filter(table -> table.identifier().equals(context.getQueriedLootTableId())).isPresent()) {
            loot.removeIf(stack -> stack.is(Items.LEATHER));
            loot.add(SurvivalContent.RAW_HIDE.toStack());
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
```

`src/main/resources/data/evolutioncraft/loot_modifiers/hide_instead_of_leather.json`:

```json
{
  "type": "evolutioncraft:hide_instead_of_leather",
  "condition": {
    "type": "minecraft:entity_properties",
    "entity": "this",
    "predicate": {
      "minecraft:entity_type": "#evolutioncraft:has_a_hide"
    }
  }
}
```

`src/main/resources/data/evolutioncraft/tags/entity_type/has_a_hide.json`:

```json
{
  "values": [
    "minecraft:camel",
    "minecraft:cow",
    "minecraft:donkey",
    "minecraft:fox",
    "minecraft:goat",
    "minecraft:horse",
    "minecraft:llama",
    "minecraft:mooshroom",
    "minecraft:mule",
    "minecraft:pig",
    "minecraft:polar_bear",
    "minecraft:sheep",
    "minecraft:trader_llama",
    "minecraft:wolf"
  ]
}
```

`src/main/resources/data/evolutioncraft/advancement/knowledge/hides.json`:

```json
{
  "criteria": {
    "raw_hide": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": "evolutioncraft:raw_hide"
          }
        ]
      }
    }
  }
}
```

- [x] **Step 5: Add the recipes**

`src/main/resources/data/evolutioncraft/recipe/scraped_hide.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "misc",
  "ingredients": ["evolutioncraft:raw_hide", "evolutioncraft:scraper"],
  "result": {"id": "evolutioncraft:scraped_hide"},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/smoked_hide.json`:

```json
{
  "type": "minecraft:campfire_cooking",
  "category": "misc",
  "ingredient": "evolutioncraft:scraped_hide",
  "result": {"id": "evolutioncraft:smoked_hide"},
  "cookingtime": 1200,
  "experience": 0,
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/hide_hood.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "equipment",
  "ingredients": ["evolutioncraft:smoked_hide", "evolutioncraft:cord"],
  "result": {"id": "evolutioncraft:hide_hood"},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/hide_cloak.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "equipment",
  "ingredients": ["evolutioncraft:smoked_hide", "evolutioncraft:smoked_hide", "evolutioncraft:smoked_hide", "evolutioncraft:cord"],
  "result": {"id": "evolutioncraft:hide_cloak"},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/hide_leggings.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "equipment",
  "ingredients": ["evolutioncraft:smoked_hide", "evolutioncraft:smoked_hide", "evolutioncraft:cord"],
  "result": {"id": "evolutioncraft:hide_leggings"},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/recipe/foot_wraps.json`:

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "equipment",
  "ingredients": ["evolutioncraft:smoked_hide", "evolutioncraft:cord", "evolutioncraft:cord"],
  "result": {"id": "evolutioncraft:foot_wraps"},
  "show_notification": false
}
```

`src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/hides.json`:

```diff
@@ -6,4 +6,8 @@
     "evolutioncraft:sharp_edge",
     "evolutioncraft:carried_fire"
+  ],
+  "opens": [
+    "evolutioncraft:scraped_hide",
+    "evolutioncraft:smoked_hide"
   ]
 }
```

`src/main/resources/data/evolutioncraft/evolutioncraft/knowledge/second_skin.json`:

```diff
@@ -6,4 +6,10 @@
     "evolutioncraft:cord",
     "evolutioncraft:hides"
+  ],
+  "opens": [
+    "evolutioncraft:hide_hood",
+    "evolutioncraft:hide_cloak",
+    "evolutioncraft:hide_leggings",
+    "evolutioncraft:foot_wraps"
   ]
 }
```

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -18,9 +18,16 @@
   "item.evolutioncraft.flint_flake": "Flint Flake",
   "item.evolutioncraft.flint_spear": "Flint Spear",
+  "item.evolutioncraft.foot_wraps": "Foot Wraps",
   "item.evolutioncraft.hand_axe": "Hand Axe",
+  "item.evolutioncraft.hide_cloak": "Hide Cloak",
+  "item.evolutioncraft.hide_hood": "Hide Hood",
+  "item.evolutioncraft.hide_leggings": "Hide Leggings",
   "item.evolutioncraft.loose_stone": "Loose Stone",
   "item.evolutioncraft.plant_fibre": "Plant Fibre",
+  "item.evolutioncraft.raw_hide": "Raw Hide",
   "item.evolutioncraft.red_ochre": "Red Ochre",
+  "item.evolutioncraft.scraped_hide": "Scraped Hide",
   "item.evolutioncraft.scraper": "Scraper",
+  "item.evolutioncraft.smoked_hide": "Smoked Hide",
   "item.evolutioncraft.spear_point": "Spear Point",
   "commands.evolutioncraft.discover": "%s discovered %s",
```

- [x] **Step 6: Make the pictures**

`tools/art.py`:

```diff
@@ -23,4 +23,6 @@
 CHARRED = ["#0f0d0c", "#181513", "#221d1a", "#2f2823"]
 GLOW = ["#5a1a0b", "#9a2f0c", "#d8590f", "#f58a1f", "#ffc24a"]
+HIDE = ["#4f331c", "#654326", "#7b5230", "#8f6440"]
+FUR = ["#8d7757", "#ab9470", "#c9b48f", "#e0cfae"]
 
 # The letters in the drawings of stone tools, from the outline to the light on the sharp edge
@@ -605,2 +607,131 @@
 save_json("blockstates/fire_pit", {"multipart": parts})
 block_item("fire_pit")
+
+
+# Hides, and the clothes that are made of them
+PELT = """
+................
+.oo..........oo.
+.omoo.oooo.oomo.
+.odmmoommoommdo.
+..odmmlllllmdo..
+...omlhhhhlmo...
+...omlhhhhlmo...
+...omlhhhhlmo...
+...omlhhhllmo...
+...omlhhhllmo...
+..odmlllllmmdo..
+.odmmdmllmdmmdo.
+.omdoodmmdoodmo.
+.oo...omdo...oo.
+......oddo......
+.......oo.......
+"""
+drawing("raw_hide", {"o": "#2a1a12", "d": "#5a3d28", "m": "#7d5a3c", "l": "#b5675a", "h": "#cf8a7c"}, PELT)
+drawing("scraped_hide", {"o": "#6b553c", "d": "#a98f6c", "m": "#cbb48e", "l": "#dfcdab", "h": "#efe3c8"}, PELT)
+drawing("smoked_hide", {"o": "#24150b", "d": "#4f331c", "m": "#654326", "l": "#7b5230", "h": "#8f6440"}, PELT)
+CLOTHES = {"o": "#24150b", "d": "#4f331c", "m": "#654326", "l": "#7b5230", "h": "#8f6440",
+           "g": "#8d7757", "f": "#c9b48f", "w": "#e0cfae", "k": "#8f783a", "c": "#d6c38a", "b": "#170d07"}
+drawing("hide_hood", CLOTHES, """
+................
+.....oooooo.....
+...oolhhhhloo...
+..omlhhllhhlmo..
+..olhhllllhhlo..
+.omllfwfwfwllmo.
+.omlfgbbbbgfllo.
+.omfgbbbbbbgfmo.
+.olwbbbbbbbbwlo.
+.omfbbbbbbbbfmo.
+.omwgbbbbbbgwdo.
+..omfgbbbbgfdo..
+..odmfwggwfddo..
+...oodmccmdoo...
+.....ookcoo.....
+.......oo.......
+""")
+drawing("hide_cloak", CLOTHES, """
+................
+....ooggggoo....
+..oogfwffwfgoo..
+.omlgfwccwfgdmo.
+.olhlmkcckmldlo.
+omhllmmkcmmlmdmo
+olhlmmlkmmlmmdlo
+omllomlmmlmdoddo
+.omdomlmmlmdodo.
+..oo.olmmldo.o..
+....omlmmlmdo...
+....olmmlmmdo...
+...omlmmlmmddo..
+...ogfwfgfwfgo..
+....oggfggfgo...
+.....ooooooo....
+""")
+drawing("hide_leggings", CLOTHES, """
+................
+...oooooooooo...
+..okcckcckcckko.
+..omlhlkcllmmdo.
+..olhllckllmmdo.
+..olhllmmllmddo.
+..olhlmddmllmdo.
+..olhlmo.olmmdo.
+..olhmo..olmmdo.
+..olhmo..olmmdo.
+..omlmo..omlmdo.
+..olhmo..olmmdo.
+..olhmo..olmmdo.
+..ogfgo..ogfggo.
+..owfwo..owfwgo.
+..oooo....oooo..
+""")
+drawing("foot_wraps", CLOTHES, """
+................
+................
+..oooo....oooo..
+.ogfwgo..ogfwgo.
+.owgfwo..owgfwo.
+.okcmko..okcmko.
+.omkcmo..omkcmo.
+.okmcko..okmcko.
+.omckmo..omckmo.
+.okcmko..okcmko.
+.olmkcooolmkcoo.
+olhlmkcolhlmkcmo
+olhllmkolhllmkdo
+omlmmmdomlmmmddo
+.oooooo.ooooooo.
+................
+""")
+
+
+def worn(layer, parts, cords):
+    """What the clothes look like on somebody, on the sheet that Minecraft cuts up for that. A part is a rectangle and its colours."""
+    dice = random.Random(layer)
+    sheet = Image.new("RGBA", (64, 32))
+    for left, top, width, height, palette in parts:
+        for x in range(left, left + width):
+            tone = dice.randrange(1, 4)
+            for y in range(top, top + height):
+                if dice.random() < 0.45:  # fur hangs down, so a hair is longer than it's wide
+                    tone = dice.randrange(1, 4)
+                at_the_edge = x in (left, left + width - 1) or y == top + height - 1
+                sheet.putpixel((x, y), rgba(palette[max(0, tone - 1) if at_the_edge else tone]))
+    for x, y in cords:
+        sheet.putpixel((x, y), rgba(CORD["h"] if (x + y) % 2 else CORD["m"]))
+    save_texture(f"entity/equipment/{layer}/hide", sheet)
+
+
+worn("humanoid", [
+    (0, 8, 8, 8, HIDE), (16, 8, 8, 8, HIDE), (24, 8, 8, 8, HIDE), (8, 0, 8, 8, HIDE),  # the hood
+    (8, 8, 8, 2, FUR), (8, 10, 1, 6, FUR), (15, 10, 1, 6, FUR), (9, 15, 6, 1, FUR),  # and its rim
+    (16, 20, 24, 12, HIDE), (20, 16, 8, 4, HIDE), (16, 20, 24, 2, FUR), (16, 30, 24, 2, FUR),  # the cloak
+    (40, 20, 16, 9, HIDE), (44, 16, 4, 4, HIDE), (40, 28, 16, 2, FUR),  # its sleeves
+    (0, 25, 16, 7, HIDE), (0, 24, 16, 2, FUR), (8, 16, 4, 4, HIDE),  # the foot wraps
+], [(23, 22), (24, 22), (23, 23), (24, 24), (23, 25)]
+     + [(x, 27 + (x + 1) % 3) for x in range(16)] + [(x, 29 - (x + 1) % 3) for x in range(16)])
+worn("humanoid_leggings", [
+    (16, 27, 24, 5, HIDE), (0, 20, 16, 10, HIDE), (4, 16, 4, 4, HIDE), (0, 29, 16, 1, FUR),
+], [(x, 27) for x in range(16, 40)] + [(23, 28), (24, 28), (24, 29)])
+save_json("equipment/hide", {"layers": {layer: [{"texture": "evolutioncraft:hide"}] for layer in ("humanoid", "humanoid_leggings")}})
```

Run: `python3 tools/art.py`

- [x] **Step 7: See them pass**

Run: `./gradlew build runGameTestServer`
Expected: `BUILD SUCCESSFUL` and `All 152 required tests passed`

- [x] **Step 8: Break it once**

| Change | Must fail |
|---|---|
| In `HideInsteadOfLeather.doApply`, take away `loot.removeIf(…)` | `hides/animals_leave_one_hide_and_no_leather` |
| In `HideInsteadOfLeather.doApply`, take away the filter that asks for the queried table | `hides/calves_and_shorn_sheep_leave_none` |
| In `has_a_hide.json`, take away `"minecraft:fox"` | `hides/animals_leave_one_hide_and_no_leather` |
| In `advancement/knowledge/hides.json`, `evolutioncraft:raw_hide` to `evolutioncraft:scraped_hide` | `hides/picking_one_up_is_a_discovery` |
| In `hide_hood.json`, `evolutioncraft:smoked_hide` to `evolutioncraft:scraped_hide` | `made_in_the_hands/everything_in_the_spec_can_be_made` |

- [x] **Step 9: Commit**

```bash
git add -A && git commit -m "feat: make clothes out of hides"
```

## Task 11: The cold

**Files:**
- Create: `src/test/java/io/github/chabelabela/evolutioncraft/survival/WarmthTest.java`
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/ColdTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/Settings.java`, `survival/Warmth.java`, `survival/Cold.java`, `mixin/PlayerMixin.java`, `client/WarmthBar.java`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/survival/SurvivalContent.java`, `fire/FirePits.java`, `fire/FireContent.java`, `knowledge/Discovery.java`, `EvolutionCraft.java`
- Create: `src/main/resources/data/evolutioncraft/tags/item/warm_clothes.json`
- Modify: `src/main/resources/evolutioncraft.mixins.json`, `src/main/resources/assets/evolutioncraft/lang/en_us.json`, `tools/art.py`

- [x] **Step 1: Write the plain tests**

The first one is the table in section 5 of the spec, word for word.

`src/test/java/io/github/chabelabela/evolutioncraft/survival/WarmthTest.java`:

```java
package io.github.chabelabela.evolutioncraft.survival;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.chabelabela.evolutioncraft.survival.Warmth.Around;
import io.github.chabelabela.evolutioncraft.survival.Warmth.Fireside;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WarmthTest {
    private static final int NIGHT = 500;
    private static final int HEALTH = 20;

    /** The table in section 5 of the spec. "Freezing" is somebody who's unhurt but nearly out of warmth. */
    @ParameterizedTest(name = "{0}")
    @CsvSource(quoteCharacter = '"', textBlock = """
            Plains,       0.8,  dies, freezing, warm,    warm,    warm
            Forest,       0.7,  dies, 3 health, warm,    warm,    warm
            Meadow,       0.5,  dies, dies,     warm,    warm,    warm
            Taiga,        0.25, dies, dies,     warm,    30 left, warm
            Snowy plains, 0.0,  dies, dies,     30 left, dies,    warm
            Snowy taiga,  -0.5, dies, dies,     dies,    dies,    warm
            """)
    void aNight(String name, float land, String nothing, String roof, String fire, String clothes, String clothesAndFire) {
        assertEquals(nothing, night(land, false, 0, Fireside.NONE), "nothing");
        assertEquals(roof, night(land, true, 0, Fireside.NONE), "roof");
        assertEquals(fire, night(land, false, 0, Fireside.BURNING), "fire");
        assertEquals(clothes, night(land, false, 4, Fireside.NONE), "full hide clothes");
        assertEquals(clothesAndFire, night(land, false, 4, Fireside.BURNING), "clothes and fire");
    }

    private static String night(float land, boolean roof, int clothes, Fireside fire) {
        Around around = new Around(land, true, false, false, roof, clothes, fire);
        Warmth warmth = Warmth.FULL;
        int health = HEALTH;
        for (int second = 0; second < NIGHT; second++) {
            warmth = warmth.afterASecond(around, 1);
            health -= warmth.hurts() ? 1 : 0;
        }
        if (health <= 0) {
            return "dies";
        }
        if (health < HEALTH) {
            return health + " health";
        }
        return warmth.left() == Warmth.MOST ? "warm" : warmth.left() < 1 ? "freezing" : Math.round(warmth.left()) + " left";
    }

    @Test
    void inTheSunOfThePlainsNobodyGetsCold() {
        assertEquals(Warmth.FULL, Warmth.FULL.afterASecond(day(false, false), 1));
    }

    @Test
    void waterStaysInTheClothesForHalfAMinute() {
        Warmth warmth = Warmth.FULL.afterASecond(day(false, true), 1);
        assertEquals(4, warmth.cold());
        for (int second = 1; second < 30; second++) {
            warmth = warmth.afterASecond(day(false, false), 1);
            assertEquals(4, warmth.cold(), "after " + second + " seconds");
        }
        assertFalse(warmth.afterASecond(day(false, false), 1).isFalling());
    }

    @Test
    void rainAndAGlowingFire() {
        assertEquals(2, Warmth.FULL.afterASecond(day(true, false), 1).cold());
        Around fire = new Around(0.8F, true, true, false, false, 0, Fireside.GLOWING);
        assertEquals(2, Warmth.FULL.afterASecond(fire, 1).cold());
    }

    @Test
    void warmthComesBackOnePointASecond() {
        assertEquals(51, new Warmth(50, 3, 0, 0).afterASecond(day(false, false), 1).left());
        assertEquals(100, new Warmth(99.5F, 3, 0, 0).afterASecond(day(false, false), 1).left());
    }

    @Test
    void itHurtsEveryEightSecondsWhenNothingIsLeft() {
        Warmth warmth = new Warmth(0.1F, 0, 0, 0);
        for (int second = 0; second <= 24; second++) {
            warmth = warmth.afterASecond(new Around(0.8F, true, false, false, false, 0, Fireside.NONE), 1);
            assertEquals(second == 8 || second == 16 || second == 24, warmth.hurts(), "after " + second + " seconds");
        }
        assertFalse(warmth.afterASecond(day(false, false), 1).hurts());
    }

    @Test
    void theLessIsLeftTheHarderItGets() {
        assertEquals(0, warmth(30).speed());
        assertEquals(0, warmth(30).frost());
        assertFalse(warmth(30).isFreezing());
        assertEquals(-0.1, warmth(29).speed());
        assertTrue(warmth(29).isFreezing());
        assertTrue(warmth(10).canRun());
        assertEquals(-0.2, warmth(9).speed());
        assertFalse(warmth(9).canRun());
        assertEquals(1, warmth(0).frost());
    }

    @Test
    void theColdCanBeStrongerOrOff() {
        Around night = new Around(0.8F, true, false, false, false, 0, Fireside.NONE);
        assertEquals(99.4F, Warmth.FULL.afterASecond(night, 2).left(), 0.001F);
        assertEquals(Warmth.FULL, Warmth.FULL.afterASecond(night, 0));
        assertEquals(51, new Warmth(50, 0, 0, 0).afterASecond(new Around(0.8F, true, false, false, false, 4, Fireside.NONE), 2).left());
    }

    private static Warmth warmth(float left) {
        return new Warmth(left, 0, 0, 0);
    }

    private static Around day(boolean rain, boolean inWater) {
        return new Around(0.8F, false, rain, inWater, false, 0, Fireside.NONE);
    }
}
```

- [x] **Step 2: See them fail**

Run: `./gradlew test`
Expected: `error: cannot find symbol`, because there's no `Warmth`

- [x] **Step 3: Write the rules**

`src/main/java/io/github/chabelabela/evolutioncraft/survival/Warmth.java`:

```java
package io.github.chabelabela.evolutioncraft.survival;

/**
 * How warm somebody is. Every second, everything that makes them cold is added up in points.
 * It's plain Java, so that the table in the spec can be tested without the game.
 *
 * @param left what's left of their warmth, from 0 to 100
 * @param cold the points of the last second. Above 0 they get colder, otherwise warmer
 * @param wetFor how many more seconds their things stay wet
 * @param frozenFor how many seconds nothing has been left
 */
public record Warmth(float left, float cold, int wetFor, int frozenFor) {
    public static final int MOST = 100;
    public static final Warmth FULL = new Warmth(MOST, 0, 0, 0);
    private static final int FREEZING = 30;
    private static final int STIFF = 10;
    private static final int SECONDS_UNTIL_DRY = 30;
    private static final int SECONDS_UNTIL_IT_HURTS = 8;

    enum Fireside {
        NONE(0), GLOWING(-3), BURNING(-8);

        private final int cold;

        Fireside(int cold) {
            this.cold = cold;
        }
    }

    /**
     * What's around somebody.
     *
     * @param land the temperature of the biome
     * @param rain whether rain or snow falls on them
     * @param clothes how many pieces of warm clothing they wear
     */
    record Around(float land, boolean night, boolean rain, boolean inWater, boolean roof, int clothes, Fireside fire) {
        private float cold(boolean wet) {
            return Math.clamp((0.8F - this.land) * 8, 0, 8)
                    + (this.night ? 3 : 0)
                    + (this.rain ? 2 : 0)
                    + (wet ? 4 : 0)
                    - (this.roof ? 1 : 0)
                    - 1.5F * this.clothes
                    + this.fire.cold;
        }
    }

    /** With a strength of 2, the cold takes twice as much, and with 0 nobody ever gets cold. */
    Warmth afterASecond(Around around, float strength) {
        int wetFor = around.inWater ? SECONDS_UNTIL_DRY : Math.max(0, this.wetFor - 1);
        float cold = around.cold(wetFor > 0);
        cold *= cold > 0 ? strength : 1;
        float left = cold > 0 ? Math.max(0, this.left - cold / 10) : Math.min(MOST, this.left + 1);
        return new Warmth(left, cold, wetFor, left == 0 && this.left == 0 ? this.frozenFor + 1 : 0);
    }

    public boolean isFalling() {
        return this.cold > 0;
    }

    /** Frost, and stiff legs. */
    public boolean isFreezing() {
        return this.left < FREEZING;
    }

    /** From 0 to 1, how far the frost has grown. */
    public float frost() {
        return Math.max(0, 1 - this.left / FREEZING);
    }

    public boolean canRun() {
        return this.left >= STIFF;
    }

    double speed() {
        return !this.canRun() ? -0.2 : this.isFreezing() ? -0.1 : 0;
    }

    boolean hurts() {
        return this.frozenFor > 0 && this.frozenFor % SECONDS_UNTIL_IT_HURTS == 0;
    }
}
```

- [x] **Step 4: See them pass**

Run: `./gradlew test`
Expected: `BUILD SUCCESSFUL`, 50 tests

- [x] **Step 5: Write the tests in the game**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/ColdTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.Settings;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.survival.Cold;
import io.github.chabelabela.evolutioncraft.survival.SurvivalContent;
import io.github.chabelabela.evolutioncraft.survival.Warmth;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class ColdTest {
    private static final BlockPos ABOVE_THE_HEAD = new BlockPos(2, 3, 2);

    static void everythingAroundYouCounts(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        assertCold(helper, player, 0, "a day on the plains");
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        assertCold(helper, player, 3, "night");
        Sky.setBiome(helper, Biomes.SNOWY_PLAINS);
        assertCold(helper, player, 9.4F, "snowy land");
        Sky.rain(helper, true);
        assertCold(helper, player, 11.4F, "falling snow");
        Sky.setBiome(helper, Biomes.PLAINS);
        assertCold(helper, player, 5, "rain");
        helper.setBlock(ABOVE_THE_HEAD, Blocks.OAK_LEAVES);
        assertCold(helper, player, 3, "leaves keep the rain off, but not the cold");
        helper.setBlock(ABOVE_THE_HEAD, CraftingContent.THATCH.get());
        assertCold(helper, player, 2, "a roof");
        Sky.rain(helper, false);
        Players.leaveAndSucceed(helper, player);
    }

    static void waterMakesYouCold(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        player.tickCount = 1; // so that only this test lets seconds pass
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.WATER);
        player.doTick();
        assertCold(helper, player, 4, "in the water");
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.WATER);
        assertCold(helper, player, 4, "under water, which isn't a roof");
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.AIR);
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.AIR);
        player.doTick();
        assertCold(helper, player, 4, "still wet");
        pass(player, 30);
        assertCold(helper, player, 0, "dry again");
        Players.leaveAndSucceed(helper, player);
    }

    static void aFireWarmsFromFiveBlocksAway(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        helper.setBlock(new BlockPos(2, 0, 2), FireContent.FIRE_PIT.get().defaultBlockState().setValue(FirePitBlock.FIRE, Stage.BURNING));
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, -2.5)));
        assertCold(helper, player, -8, "burning, 5 blocks away");
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, -3.5)));
        assertCold(helper, player, 0, "burning, 6 blocks away");
        helper.setBlock(new BlockPos(2, 0, 2), FireContent.FIRE_PIT.get().defaultBlockState().setValue(FirePitBlock.FIRE, Stage.GLOWING));
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, 0.5)));
        assertCold(helper, player, -3, "glowing");
        Players.leaveAndSucceed(helper, player);
    }

    static void everyPieceOfHideClothingHelps(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        player.setItemSlot(EquipmentSlot.HEAD, SurvivalContent.HIDE_HOOD.toStack());
        assertCold(helper, player, -1.5F, "hood");
        player.setItemSlot(EquipmentSlot.CHEST, SurvivalContent.HIDE_CLOAK.toStack());
        assertCold(helper, player, -3, "and cloak");
        player.setItemSlot(EquipmentSlot.LEGS, SurvivalContent.HIDE_LEGGINGS.toStack());
        assertCold(helper, player, -4.5F, "and leggings");
        player.setItemSlot(EquipmentSlot.FEET, SurvivalContent.FOOT_WRAPS.toStack());
        assertCold(helper, player, -6, "and foot wraps");
        player.setItemSlot(EquipmentSlot.MAINHAND, SurvivalContent.HIDE_HOOD.toStack());
        assertCold(helper, player, -6, "but only what you wear");
        Players.leaveAndSucceed(helper, player);
    }

    /** At night in the snow you lose 0.94 warmth a second. */
    static void theLessWarmthTheWorseItGets(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        Players.learn(player, "sharp_edge", "carried_fire", "cord", "hides");
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        Sky.setBiome(helper, Biomes.SNOWY_PLAINS);
        double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        pass(player, 74);
        assertSpeed(helper, player, speed);
        Players.assertState(helper, player, "second_skin", DiscoveryState.HINTED);
        pass(player, 1);
        assertSpeed(helper, player, 0.9 * speed);
        Players.assertState(helper, player, "second_skin", DiscoveryState.YOURS);
        pass(player, 20);
        helper.assertTrue(canSprint(player), "With " + Cold.warmth(player).left() + " warmth you can still run");
        pass(player, 1);
        assertSpeed(helper, player, 0.8 * speed);
        helper.assertFalse(canSprint(player), "With " + Cold.warmth(player).left() + " warmth you can't run");
        pass(player, 18);
        helper.assertValueEqual(player.getHealth(), 20F, "health with " + Cold.warmth(player).left() + " warmth");
        pass(player, 1);
        helper.assertValueEqual(player.getHealth(), 19F, "health 8 seconds later");
        pass(player, 7);
        helper.assertValueEqual(player.getHealth(), 19F, "health after 7 more seconds");
        player.damageCooldownTime = 0;
        pass(player, 1);
        helper.assertValueEqual(player.getHealth(), 18F, "health after 8 more seconds");
        Players.leaveAndSucceed(helper, player);
    }

    static void whoeverDiesStartsAgainWithAllTheirWarmth(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        pass(player, 10);
        helper.assertTrue(Cold.warmth(player).left() < Warmth.MOST, "Nights are cold");
        ServerPlayer after = helper.getLevel().getServer().getPlayerList().respawn(player, false, Entity.RemovalReason.KILLED);
        helper.assertValueEqual(Cold.warmth(after), Warmth.FULL, "warmth");
        Players.leaveAndSucceed(helper, after);
    }

    static void inCreativeModeNobodyIsCold(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        pass(player, 10);
        player.setGameMode(GameType.CREATIVE);
        pass(player, 1);
        helper.assertValueEqual(Cold.warmth(player), Warmth.FULL, "warmth");
        Players.leaveAndSucceed(helper, player);
    }

    static void theColdCanBeSwitchedOff(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        Sky.passUntil(helper, DayTime.NIGHTFALL);
        Settings.COLD_STRENGTH.set(0.0);
        try {
            pass(player, 10);
            helper.assertValueEqual(Cold.warmth(player), Warmth.FULL, "warmth");
        } finally {
            Settings.COLD_STRENGTH.set(1.0);
        }
        Players.leaveAndSucceed(helper, player);
    }

    static void whoeverGetsColderCannotFallAsleep(GameTestHelper helper) {
        ServerPlayer player = joinOnThePlains(helper);
        Sky.passUntil(helper, DayTime.NIGHTFALL + 600);
        helper.getLevel().updateSkyBrightness();
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, 0.5)), 0, 0);
        player.setItemInHand(player.getUsedItemHand(), new ItemStack(Items.STRAW_BED));
        Players.click(helper, player, new BlockPos(2, -1, 1), new Vec3(0.5, 1, 0.5), Direction.UP);
        BlockPos bed = new BlockPos(2, 0, 1);
        helper.assertBlockPresent(Blocks.STRAW_BED, bed);
        pass(player, 1);
        Players.click(helper, player, bed, new Vec3(0.5, 0.5, 0.5), Direction.UP);
        helper.assertFalse(player.isSleeping(), "It's too cold to sleep");
        helper.assertTrue(Players.linesAboveTheHotbar(player).contains("message.evolutioncraft.too_cold_to_sleep"), "The player should see why");
        helper.setBlock(new BlockPos(0, 0, 1), FireContent.FIRE_PIT.get().defaultBlockState().setValue(FirePitBlock.FIRE, Stage.BURNING));
        pass(player, 1);
        Players.click(helper, player, bed, new Vec3(0.5, 0.5, 0.5), Direction.UP);
        helper.assertTrue(player.isSleeping(), "At a fire, everybody can sleep");
        Players.leaveAndSucceed(helper, player);
    }

    private static ServerPlayer joinOnThePlains(GameTestHelper helper) {
        Sky.setBiome(helper, Biomes.PLAINS);
        Sky.passUntil(helper, DayTime.DAYBREAK + 1000);
        ServerPlayer player = Players.join(helper);
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, 2.5)));
        return player;
    }

    private static void pass(ServerPlayer player, int seconds) {
        for (int i = 0; i < seconds; i++) {
            Cold.passSecond(player);
        }
    }

    private static void assertCold(GameTestHelper helper, ServerPlayer player, float points, String what) {
        pass(player, 1);
        float cold = Cold.warmth(player).cold();
        helper.assertTrue(Math.abs(cold - points) < 0.01, what + ": expected " + points + " but it was " + cold);
    }

    private static void assertSpeed(GameTestHelper helper, ServerPlayer player, double expected) {
        double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        helper.assertTrue(Math.abs(speed - expected) < 0.0001, "With " + Cold.warmth(player).left() + " warmth the speed should be " + expected + " but is " + speed);
    }

    /** Only the player's own computer asks this, so it isn't public. */
    private static boolean canSprint(ServerPlayer player) {
        try {
            var method = Player.class.getDeclaredMethod("hasEnoughFoodToDoExhaustiveManoeuvres");
            method.setAccessible(true);
            return (boolean) method.invoke(player);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -60,4 +60,5 @@
     /** Each of these turns the clock and makes rain only within a single tick, so that they don't get in each other's way. */
     private static final List<Class<?>> AT_ANY_TIME = List.of(
+            ColdTest.class,
             EmberTest.class,
             FireDrillTest.class,
```

- [x] **Step 6: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:cold/*'`
Expected: `error: cannot find symbol`, because there's no `Cold` and there are no `Settings`

- [x] **Step 7: Let players get cold**

`src/main/java/io/github/chabelabela/evolutioncraft/Settings.java`:

```java
package io.github.chabelabela.evolutioncraft;

import net.neoforged.neoforge.common.ModConfigSpec;

/** What can be set for each world, in the file syncedconfig/evolutioncraft-synced.toml in the world's folder. */
public final class Settings {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.DoubleValue COLD_STRENGTH = BUILDER
            .comment("How fast the cold takes your warmth. 2 is twice as fast, and with 0 nobody ever gets cold.")
            .defineInRange("cold.strength", 1.0, 0, 10);
    static final ModConfigSpec SPEC = BUILDER.build();

    private Settings() {
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/EvolutionCraft.java`:

```diff
@@ -13,5 +13,7 @@
 import net.minecraft.world.item.CreativeModeTab;
 import net.neoforged.bus.api.IEventBus;
+import net.neoforged.fml.ModContainer;
 import net.neoforged.fml.common.Mod;
+import net.neoforged.fml.config.ModConfig;
 import net.neoforged.neoforge.registries.DeferredRegister;
 
@@ -26,5 +28,5 @@
     }
 
-    public EvolutionCraft(IEventBus modBus) {
+    public EvolutionCraft(IEventBus modBus, ModContainer container) {
         WorldContent.register(modBus);
         TribeContent.register(modBus);
@@ -34,4 +36,5 @@
         SurvivalContent.register(modBus);
         TABS.register(modBus);
+        container.registerConfig(ModConfig.Type.SYNCED, Settings.SPEC);
     }
 
```

`src/main/java/io/github/chabelabela/evolutioncraft/survival/SurvivalContent.java`:

```diff
@@ -1,8 +1,12 @@
 package io.github.chabelabela.evolutioncraft.survival;
 
+import com.mojang.serialization.Codec;
 import com.mojang.serialization.MapCodec;
+import com.mojang.serialization.codecs.RecordCodecBuilder;
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
 import java.util.Map;
+import java.util.function.Supplier;
 import net.minecraft.core.registries.Registries;
+import net.minecraft.network.codec.ByteBufCodecs;
 import net.minecraft.resources.ResourceKey;
 import net.minecraft.sounds.SoundEvents;
@@ -13,4 +17,5 @@
 import net.minecraft.world.item.equipment.EquipmentAssets;
 import net.neoforged.bus.api.IEventBus;
+import net.neoforged.neoforge.attachment.AttachmentType;
 import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
 import net.neoforged.neoforge.registries.DeferredItem;
@@ -21,6 +26,18 @@
 public final class SurvivalContent {
     private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
+    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EvolutionCraft.ID);
     private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, EvolutionCraft.ID);
 
+    private static final Codec<Warmth> WARMTH_CODEC = RecordCodecBuilder.create(instance -> instance.group(
+            Codec.FLOAT.fieldOf("left").forGetter(Warmth::left),
+            Codec.FLOAT.fieldOf("cold").forGetter(Warmth::cold),
+            Codec.INT.fieldOf("wet_for").forGetter(Warmth::wetFor),
+            Codec.INT.fieldOf("frozen_for").forGetter(Warmth::frozenFor)).apply(instance, Warmth::new));
+    /** On a player, and only they get to know it. Whoever dies starts again with all of it. */
+    static final Supplier<AttachmentType<Warmth>> WARMTH = ATTACHMENTS.register("warmth", () -> AttachmentType.builder(() -> Warmth.FULL)
+            .serialize(WARMTH_CODEC.fieldOf("warmth"))
+            .sync((holder, to) -> holder == to, ByteBufCodecs.fromCodecWithRegistriesTrusted(WARMTH_CODEC))
+            .build());
+
     public static final DeferredItem<Item> RAW_HIDE = ITEMS.registerSimpleItem("raw_hide");
     public static final DeferredItem<Item> SCRAPED_HIDE = ITEMS.registerSimpleItem("scraped_hide");
@@ -36,4 +53,5 @@
     public static final DeferredItem<Item> HIDE_LEGGINGS = clothes("hide_leggings", ArmorType.LEGGINGS);
     public static final DeferredItem<Item> FOOT_WRAPS = clothes("foot_wraps", ArmorType.BOOTS);
+    static final TagKey<Item> WARM_CLOTHES = tag("warm_clothes");
 
     static {
@@ -54,4 +72,5 @@
     public static void register(IEventBus modBus) {
         ITEMS.register(modBus);
+        ATTACHMENTS.register(modBus);
         LOOT_MODIFIERS.register(modBus);
     }
```

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FireContent.java`:

```diff
@@ -53,4 +53,5 @@
             () -> new BlockEntityType<>(FirePit::new, FIRE_PIT.get()));
     static final DeferredHolder<PoiType, PoiType> BURNING = PLACES_TO_FIND.register("burning_fire_pit", () -> firePitsThatAre(Stage.BURNING));
+    static final DeferredHolder<PoiType, PoiType> GLOWING = PLACES_TO_FIND.register("glowing_fire_pit", () -> firePitsThatAre(Stage.GLOWING));
 
     public static final DeferredBlock<SmoulderingLogBlock> SMOULDERING_LOG = BLOCKS.registerBlock("smouldering_log", SmoulderingLogBlock::new, () -> BlockBehaviour.Properties.of()
```

`src/main/java/io/github/chabelabela/evolutioncraft/fire/FirePits.java`:

```diff
@@ -1,4 +1,5 @@
 package io.github.chabelabela.evolutioncraft.fire;
 
+import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
 import java.util.Optional;
 import net.minecraft.core.BlockPos;
@@ -14,3 +15,12 @@
         return level.getPoiManager().findClosest(FireContent.BURNING::is, pos, radius, PoiManager.Occupancy.ANY);
     }
+
+    /** The best fire within this distance, or COLD if there's none. */
+    public static Stage best(ServerLevel level, BlockPos pos, int radius) {
+        if (nearestBurning(level, pos, radius).isPresent()) {
+            return Stage.BURNING;
+        }
+        return level.getPoiManager().getInRange(FireContent.GLOWING::is, pos, radius, PoiManager.Occupancy.ANY).findAny().isPresent()
+                ? Stage.GLOWING : Stage.COLD;
+    }
 }
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Discovery.java`:

```diff
@@ -33,4 +33,5 @@
     public static final ResourceKey<Discovery> CARRIED_FIRE = ResourceKey.create(REGISTRY, EvolutionCraft.id("carried_fire"));
     public static final ResourceKey<Discovery> KINDLING = ResourceKey.create(REGISTRY, EvolutionCraft.id("kindling"));
+    public static final ResourceKey<Discovery> SECOND_SKIN = ResourceKey.create(REGISTRY, EvolutionCraft.id("second_skin"));
     public static final ResourceKey<Discovery> HANDS_ON_THE_WALL = ResourceKey.create(REGISTRY, EvolutionCraft.id("hands_on_the_wall"));
 
```

`src/main/java/io/github/chabelabela/evolutioncraft/survival/Cold.java`:

```java
package io.github.chabelabela.evolutioncraft.survival;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.Settings;
import io.github.chabelabela.evolutioncraft.fire.FirePits;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.survival.Warmth.Around;
import io.github.chabelabela.evolutioncraft.survival.Warmth.Fireside;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** What the cold does to players. How much of it there is, {@link Warmth} says. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class Cold {
    private static final int SECOND = 20;
    private static final int FIRE_REACHES = 5;
    private static final Identifier SLOWER = EvolutionCraft.id("cold");

    private Cold() {
    }

    public static Warmth warmth(Player player) {
        return player.getExistingData(SurvivalContent.WARMTH).orElse(Warmth.FULL);
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % SECOND == 0 && player.isAlive()) {
            passSecond(player);
        }
    }

    /** Happens once a second. Tests also call it, to make time go by faster. */
    public static void passSecond(ServerPlayer player) {
        boolean feelsNothing = player.getAbilities().invulnerable; // like everybody in creative mode
        Warmth warmth = feelsNothing ? Warmth.FULL : warmth(player).afterASecond(around(player), Settings.COLD_STRENGTH.get().floatValue());
        if (!warmth.equals(warmth(player))) {
            player.setData(SurvivalContent.WARMTH, warmth);
        }
        slowDown(player, warmth.speed());
        if (warmth.isFreezing()) {
            Knowledge.discover(player, Discovery.SECOND_SKIN);
        }
        if (warmth.hurts()) {
            player.hurtServer(player.level(), player.damageSources().freeze(), 1);
        }
    }

    private static Around around(ServerPlayer player) {
        ServerLevel level = player.level();
        BlockPos head = BlockPos.containing(player.getEyePosition());
        return new Around(
                level.getBiome(player.blockPosition()).value().getBaseTemperature(),
                DayTime.isNight(level),
                level.precipitationAt(head) != Biome.Precipitation.NONE,
                player.isInWater(),
                hasRoof(player, head),
                (int) Stream.of(EquipmentSlot.values()).filter(slot -> player.getItemBySlot(slot).is(SurvivalContent.WARM_CLOTHES) && slot.isArmor()).count(),
                switch (FirePits.best(level, player.blockPosition(), FIRE_REACHES)) {
                    case COLD -> Fireside.NONE;
                    case GLOWING -> Fireside.GLOWING;
                    case BURNING -> Fireside.BURNING;
                });
    }

    /** Leaves let the wind through. And Minecraft would count water as a roof, but nobody keeps warm under it. */
    private static boolean hasRoof(ServerPlayer player, BlockPos head) {
        return !player.isInWater() && player.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, head.getX(), head.getZ()) > head.getY();
    }

    private static void slowDown(ServerPlayer player, double amount) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (amount == 0) {
            speed.removeModifier(SLOWER);
        } else {
            speed.addOrUpdateTransientModifier(new AttributeModifier(SLOWER, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    @SubscribeEvent
    static void onSleep(CanPlayerSleepEvent event) {
        if (event.getProblem() == null && warmth(event.getEntity()).isFalling()) {
            event.setProblem(new Player.BedSleepingProblem(Component.translatable("message.evolutioncraft.too_cold_to_sleep")));
        }
    }
}
```

`src/main/resources/data/evolutioncraft/tags/item/warm_clothes.json`:

```json
{
  "values": [
    "evolutioncraft:hide_hood",
    "evolutioncraft:hide_cloak",
    "evolutioncraft:hide_leggings",
    "evolutioncraft:foot_wraps"
  ]
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/mixin/PlayerMixin.java`:

```java
package io.github.chabelabela.evolutioncraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.chabelabela.evolutioncraft.survival.Cold;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** This is what's asked before somebody sprints. Whoever is too hungry can't, and neither can whoever is too cold. */
@Mixin(Player.class)
abstract class PlayerMixin {
    @ModifyReturnValue(method = "hasEnoughFoodToDoExhaustiveManoeuvres", at = @At("RETURN"))
    private boolean evolutioncraft$tooColdToRun(boolean canRun) {
        return canRun && Cold.warmth((Player) (Object) this).canRun();
    }
}
```

`src/main/resources/evolutioncraft.mixins.json`:

```diff
@@ -9,4 +9,5 @@
     "InventoryMixin",
     "OverworldBiomeBuilderMixin",
+    "PlayerMixin",
     "WorldDimensionsMixin"
   ],
```

- [x] **Step 8: Show it**

`src/main/java/io/github/chabelabela/evolutioncraft/client/WarmthBar.java`:

```java
package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.survival.Cold;
import io.github.chabelabela.evolutioncraft.survival.Warmth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.PlayerHeartTypeEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;

/** How warm you are: a bar where Minecraft shows experience, a small sign when that's changing, and frost at the edges when it gets dangerous. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class WarmthBar {
    private static final Identifier BACKGROUND = EvolutionCraft.id("hud/warmth_background");
    private static final Identifier WARM = EvolutionCraft.id("hud/warmth");
    private static final Identifier FREEZING = EvolutionCraft.id("hud/warmth_freezing");
    private static final Identifier GETTING_WARMER = EvolutionCraft.id("hud/getting_warmer");
    private static final Identifier GETTING_COLDER = EvolutionCraft.id("hud/getting_colder");
    private static final Identifier FROST = Identifier.withDefaultNamespace("textures/misc/powder_snow_outline.png");
    private static final int WIDTH = 182;
    private static final int HEIGHT = 5;
    private static final int SIGN = 9;

    private WarmthBar() {
    }

    @SubscribeEvent
    static void register(RegisterHudLayersEvent event) {
        event.registerAbove(VanillaHudLayers.CAMERA_OVERLAYS, EvolutionCraft.id("frost"), WarmthBar::extractFrost);
        // Under the points of the bar that shows where others are, if a server has switched that on
        event.registerAbove(VanillaHudLayers.CONTEXTUAL_INFO_BAR_BACKGROUND, EvolutionCraft.id("warmth"), WarmthBar::extractBar);
    }

    private static void extractFrost(GuiGraphicsExtractor graphics) {
        float frost = Cold.warmth(Minecraft.getInstance().player).frost();
        if (frost > 0) {
            int width = graphics.guiWidth();
            int height = graphics.guiHeight();
            graphics.blit(GuiPipeline.TEXTURED, FROST, 0, 0, 0, 0, width, height, width, height, ARGB.white(frost));
        }
    }

    private static void extractBar(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.gameMode.canHurtPlayer() || isJumpingOnAHorse(minecraft.player)) {
            return;
        }
        Warmth warmth = Cold.warmth(minecraft.player);
        int x = (graphics.guiWidth() - WIDTH) / 2;
        int y = graphics.guiHeight() - 29;
        graphics.blitSprite(GuiPipeline.TEXTURED, BACKGROUND, x, y, WIDTH, HEIGHT);
        int filled = Mth.ceil(warmth.left() / Warmth.MOST * WIDTH);
        if (filled > 0) {
            graphics.blitSprite(GuiPipeline.TEXTURED, warmth.isFreezing() ? FREEZING : WARM, WIDTH, HEIGHT, 0, 0, x, y, filled, HEIGHT);
        }
        if (warmth.isFalling() || warmth.left() < Warmth.MOST) { // between the hearts and the food
            graphics.blitSprite(GuiPipeline.TEXTURED, warmth.isFalling() ? GETTING_COLDER : GETTING_WARMER, (graphics.guiWidth() - SIGN) / 2, y - SIGN - 1, SIGN, SIGN);
        }
    }

    /** How high it will jump is shown in the same place. */
    private static boolean isJumpingOnAHorse(LocalPlayer player) {
        return player.jumpableVehicle() != null && (player.getJumpRidingScale() > 0 || player.jumpableVehicle().getJumpCooldown() > 0);
    }

    @SubscribeEvent
    static void onHearts(PlayerHeartTypeEvent event) {
        if (event.getOriginalType() == Hud.HeartType.NORMAL && Cold.warmth(event.getEntity()).left() == 0) {
            event.setType(Hud.HeartType.FROZEN);
        }
    }
}
```

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -110,4 +110,5 @@
   "message.evolutioncraft.told": "%s told you about %s (%s)",
   "message.evolutioncraft.told.several": "%s told you about %s discoveries (%s)",
+  "message.evolutioncraft.too_cold_to_sleep": "You are too cold to fall asleep",
   "message.evolutioncraft.too_wet": "The rain keeps it out",
   "screen.evolutioncraft.chronicle": "Chronicle",
```

`tools/art.py`:

```diff
@@ -160,4 +160,24 @@
 
 
+def bar(name, edge, dark, middle, light, seed=None):
+    """As long as Minecraft's experience bar and with the same 18 parts. With a seed, it's filled and every part looks a little different."""
+    dice = random.Random(seed)
+    image = Image.new("RGBA", (182, 5))
+    for x in range(182):
+        within = (x - 1) % 10
+        for y in range(5):
+            if x in (0, 181) or y in (0, 4) or within == 9:
+                shade = edge
+            elif seed is None:
+                shade = dark if within in (0, 8) or y != 2 else middle
+            else:
+                bright = 2 - abs(within - 4) / 2.5 - (0 if y == 2 else 0.7) + dice.uniform(-0.45, 0.45)
+                shade = light if bright > 1.4 else middle if bright > 0.35 else dark
+            image.putpixel((x, y), rgba(shade))
+    for corner in ((0, 0), (0, 4), (181, 0), (181, 4)):
+        image.putpixel(corner, (0, 0, 0, 0))
+    save_texture(f"gui/sprites/hud/{name}", image)
+
+
 def drawing(name, colours, rows):
     """An item with a drawn picture."""
@@ -608,4 +628,31 @@
 block_item("fire_pit")
 
+# How warm you are
+bar("warmth_background", "#170f0b", "#3a2a22", "#2b1e18", None)
+bar("warmth", "#3b1206", "#a93b12", "#e0701c", "#ffc24d", seed=11)
+bar("warmth_freezing", "#12232f", "#4f7f9c", "#8fc0d8", "#e4f6ff", seed=12)
+save_texture("gui/sprites/hud/getting_warmer", picture({"o": "#3b1206", "r": "#b93c12", "f": "#f0801f", "y": "#ffd35e"}, """
+....o....
+...oro...
+...orro..
+..orffro.
+.orffyfro
+.orfyyfro
+.orfyyfro
+..orffro.
+...oooo..
+"""))
+save_texture("gui/sprites/hud/getting_colder", picture({"o": "#17303f", "b": "#8cc4e0", "w": "#eefaff"}, """
+...obo...
+.o.owo.o.
+obo.w.obo
+.oowwwoo.
+bwwwbwwwb
+.oowwwoo.
+obo.w.obo
+.o.owo.o.
+...obo...
+"""))
+
 
 # Hides, and the clothes that are made of them
```

Run: `python3 tools/art.py`

- [x] **Step 9: See them pass**

Run: `./gradlew build runGameTestServer`
Expected: `BUILD SUCCESSFUL` and `All 161 required tests passed`

- [x] **Step 10: Break it once**

| Change | Must fail |
|---|---|
| In `Warmth.Around`, `(0.8F - this.land) * 8` to `* 6` | `aNight` |
| In `Warmth.Around`, `1.5F * this.clothes` to `1.0F` | `aNight` |
| In `Warmth`, `SECONDS_UNTIL_DRY = 30` to 20 | `waterStaysInTheClothesForHalfAMinute` |
| In `Warmth`, `SECONDS_UNTIL_IT_HURTS = 8` to 7 | `itHurtsEveryEightSecondsWhenNothingIsLeft` |
| In `Warmth.afterASecond`, take away `cold *= cold > 0 ? strength : 1;` | `theColdCanBeStrongerOrOff` |
| In `Cold.around`, `DayTime.isNight(level)` to `false` | `cold/everything_around_you_counts` |
| In `Cold.hasRoof`, take away `!player.isInWater() &&` | `cold/water_makes_you_cold` |
| In `Cold`, `FIRE_REACHES = 5` to 6 | `cold/a_fire_warms_from_five_blocks_away` |
| In `Cold.around`, take away `&& slot.isArmor()` | `cold/every_piece_of_hide_clothing_helps` |
| In `Cold.passSecond`, take away `Knowledge.discover(…)` | `cold/the_less_warmth_the_worse_it_gets` |
| In `evolutioncraft.mixins.json`, take away `"PlayerMixin"` | `cold/the_less_warmth_the_worse_it_gets` |
| In `Cold.passSecond`, `player.getAbilities().invulnerable` to `false` | `cold/in_creative_mode_nobody_is_cold` |
| In `Cold.passSecond`, `Settings.COLD_STRENGTH.get().floatValue()` to `1` | `cold/the_cold_can_be_switched_off` |
| In `Cold.onSleep`, `warmth(event.getEntity()).isFalling()` to `false` | `cold/whoever_gets_colder_cannot_fall_asleep` |

- [x] **Step 11: Commit**

```bash
git add -A && git commit -m "feat: make the cold dangerous, and fires and clothes warm"
```

## Task 12: Raw food and berries

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/FoodTest.java`
- Modify: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/GroundTest.java`, `GameTests.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/survival/RawFood.java`
- Create in `src/main/resources/data/evolutioncraft/`: `worldgen/placed_feature/berries.json`, `neoforge/biome_modifier/berries.json`, `tags/worldgen/biome/has_berries.json`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/FoodTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

final class FoodTest {
    private static final int BITES = 200;

    static void rawMeatAndFishAreAGamble(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        for (Item raw : List.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT, Items.COD, Items.SALMON, Items.TROPICAL_FISH)) {
            int hungry = hungryAfter(helper, player, raw);
            helper.assertTrue(hungry > BITES / 4 && hungry < BITES * 3 / 4, hungry + " of " + BITES + " made hungry: " + raw);
        }
        Players.leaveAndSucceed(helper, player);
    }

    static void cookedFoodIsSafe(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        for (Item cooked : List.of(Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_MUTTON, Items.COOKED_CHICKEN, Items.COOKED_RABBIT, Items.COOKED_COD, Items.COOKED_SALMON)) {
            helper.assertValueEqual(hungryAfter(helper, player, cooked), 0, "times it made hungry: " + cooked);
        }
        Players.leaveAndSucceed(helper, player);
    }

    private static int hungryAfter(GameTestHelper helper, ServerPlayer player, Item food) {
        int hungry = 0;
        for (int i = 0; i < BITES; i++) {
            new ItemStack(food).finishUsingItem(helper.getLevel(), player);
            if (player.hasEffect(MobEffects.HUNGER)) {
                helper.assertValueEqual(player.getEffect(MobEffects.HUNGER).getDuration(), 600, "ticks of hunger");
                hungry++;
            }
            player.removeAllEffects();
        }
        return hungry;
    }

    static void berriesGrowInPlainsAndForestsToo(GameTestHelper helper) {
        for (ResourceKey<Biome> biome : List.of(Biomes.PLAINS, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST)) {
            helper.assertTrue(hasBerries(helper, biome), "No berries in " + biome.identifier());
        }
        helper.assertFalse(hasBerries(helper, Biomes.DESERT), "Berries don't grow in the desert");
        helper.succeed();
    }

    private static boolean hasBerries(GameTestHelper helper, ResourceKey<Biome> biome) {
        Holder<Biome> holder = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(biome);
        return holder.value().getGenerationSettings().features().stream().flatMap(step -> step.stream())
                .anyMatch(feature -> feature.is(EvolutionCraft.id("berries")));
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -43,4 +43,5 @@
             FireMenuTest.class,
             FlintCoreTest.class,
+            FoodTest.class,
             GroundTest.class,
             HidesTest.class,
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:food/*'`
Expected: `2 required tests failed`. `cooked_food_is_safe` passes already, because it always was.

- [x] **Step 3: Make raw food a gamble**

`src/main/java/io/github/chabelabela/evolutioncraft/survival/RawFood.java`:

```java
package io.github.chabelabela.evolutioncraft.survival;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/** Raw meat and fish are a gamble. Half of the time they make you hungry for 30 seconds. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class RawFood {
    private static final List<Item> ITEMS = List.of(
            Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT, Items.COD, Items.SALMON, Items.TROPICAL_FISH);

    private RawFood() {
    }

    @SubscribeEvent
    static void modifyComponents(ModifyDefaultComponentsEvent event) {
        Consumable gamble = Consumables.defaultFood()
                .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 600), 0.5F))
                .build();
        for (Item item : ITEMS) {
            event.modify(item, (components, context, same) -> components.set(DataComponents.CONSUMABLE, gamble));
        }
    }
}
```

- [x] **Step 4: Let berries grow in more places**

As often as Minecraft's rare berries in taigas.

`src/main/resources/data/evolutioncraft/worldgen/placed_feature/berries.json`:

```json
{
  "feature": "minecraft:berry_bush",
  "placement": [
    {
      "type": "minecraft:rarity_filter",
      "chance": 32
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:heightmap",
      "heightmap": "WORLD_SURFACE_WG"
    },
    {
      "type": "minecraft:biome"
    },
    {
      "type": "minecraft:count",
      "count": 96
    },
    {
      "type": "minecraft:offset",
      "x": {
        "type": "minecraft:trapezoid",
        "max": 7,
        "min": -7,
        "plateau": 0
      },
      "y": {
        "type": "minecraft:trapezoid",
        "max": 3,
        "min": -3,
        "plateau": 0
      },
      "z": {
        "type": "minecraft:trapezoid",
        "max": 7,
        "min": -7,
        "plateau": 0
      }
    },
    {
      "type": "minecraft:block_predicate_filter",
      "predicate": {
        "type": "minecraft:all_of",
        "predicates": [
          {
            "type": "minecraft:matching_block_tag",
            "tag": "minecraft:air"
          },
          {
            "type": "minecraft:matching_blocks",
            "blocks": "minecraft:grass_block",
            "offset": [
              0,
              -1,
              0
            ]
          }
        ]
      }
    }
  ]
}
```

`src/main/resources/data/evolutioncraft/neoforge/biome_modifier/berries.json`:

```json
{
  "type": "neoforge:add_features",
  "biomes": "#evolutioncraft:has_berries",
  "features": "evolutioncraft:berries",
  "step": "vegetal_decoration"
}
```

`src/main/resources/data/evolutioncraft/tags/worldgen/biome/has_berries.json`:

```json
{
  "values": [
    "minecraft:birch_forest",
    "minecraft:dappled_forest",
    "minecraft:dark_forest",
    "minecraft:flower_forest",
    "minecraft:forest",
    "minecraft:old_growth_birch_forest",
    "minecraft:plains",
    "minecraft:sunflower_plains"
  ]
}
```

When something new grows in a biome, everything else there moves to other places, because Minecraft rolls its dice in order. So the test that looks for red ochre by a river has to look a little further.

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GroundTest.java`:

```diff
@@ -39,9 +39,9 @@
     }
 
-    /** About 14 in 9 chunks of badlands, and 6 in 25 chunks around a river. */
+    /** About 10 in 9 chunks of badlands, and 4 in 81 chunks around a river. Often there are many in one place and none in the next. */
     static void redOchreLiesInBadlandsAndByRivers(GameTestHelper helper) {
         ServerLevel wild = Wild.level(helper);
         List<BlockPos> inBadlands = find(wild, Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(BiomeTags.IS_BADLANDS)), 1).toList(), WorldContent.RED_OCHRE);
-        List<BlockPos> byRiver = find(wild, Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(BiomeTags.IS_RIVER)), 2).toList(), WorldContent.RED_OCHRE);
+        List<BlockPos> byRiver = find(wild, Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(BiomeTags.IS_RIVER)), 4).toList(), WorldContent.RED_OCHRE);
         assertAtLeast(helper, 4, inBadlands, "red ochre in badlands");
         assertAtLeast(helper, 1, byRiver, "red ochre by a river");
```

- [x] **Step 5: See them pass**

Run: `./gradlew build runGameTestServer`
Expected: `BUILD SUCCESSFUL` and `All 164 required tests passed`

- [x] **Step 6: Break it once**

| Change | Must fail |
|---|---|
| In `RawFood`, `0.5F` to `1.0F` | `food/raw_meat_and_fish_are_a_gamble` |
| In `RawFood`, 600 ticks to 300 | `food/raw_meat_and_fish_are_a_gamble` |
| In `has_berries.json`, take away `"minecraft:plains"` | `food/berries_grow_in_plains_and_forests_too` |

- [x] **Step 7: Commit**

```bash
git add -A && git commit -m "feat: make raw food a gamble, and let berries grow in more places"
```

## Task 13: What the player sees

Tests in the game can't see the screen, so this part is checked with pictures.

**Files:**
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/client/HowTo.java`, `knowledge/Discovery.java`
- Modify: `src/main/resources/assets/evolutioncraft/lang/en_us.json`
- Create: `tools/scenes/first-evening.txt`, `cold.txt`, `rain.txt`, `telling.txt`, `hides.txt`, `fire-looks.txt`
- Modify: `tools/scenes/first-hour.txt`

- [x] **Step 1: Say which button does what**

Every hint goes away once it isn't needed any more: how to take an ember when you know Carried Fire, how to light and feed a fire when one has lived through a night, how to cook when you know Cooked Meat, and how to use the drill when it has been used once. The hint to sit down comes whenever there's something to tell.

`src/main/java/io/github/chabelabela/evolutioncraft/client/HowTo.java`:

```diff
@@ -5,4 +5,8 @@
 import io.github.chabelabela.evolutioncraft.crafting.FlintCore;
 import io.github.chabelabela.evolutioncraft.crafting.ShapesMade;
+import io.github.chabelabela.evolutioncraft.fire.FireContent;
+import io.github.chabelabela.evolutioncraft.fire.FirePit;
+import io.github.chabelabela.evolutioncraft.fire.FirePitBlock;
+import io.github.chabelabela.evolutioncraft.fire.TakeEmber;
 import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
 import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
@@ -11,4 +15,5 @@
 import net.minecraft.client.Minecraft;
 import net.minecraft.client.player.LocalPlayer;
+import net.minecraft.core.component.DataComponents;
 import net.minecraft.network.chat.Component;
 import net.minecraft.resources.ResourceKey;
@@ -16,4 +21,5 @@
 import net.minecraft.world.item.ItemStack;
 import net.minecraft.world.item.Items;
+import net.minecraft.world.level.block.state.BlockState;
 import net.minecraft.world.phys.BlockHitResult;
 import net.neoforged.api.distmarker.Dist;
@@ -48,4 +54,11 @@
             add(event, "spear.charge", USE);
             add(event, "spear.jab", ATTACK);
+        } else if (stack.is(FireContent.FIRE_PIT_ITEM)) {
+            add(event, "fire_pit.sit_down", USE);
+            add(event, "fire_pit", USE);
+        } else if (stack.is(FireContent.EMBER)) {
+            add(event, "ember", USE);
+        } else if (stack.is(FireContent.FIRE_DRILL)) {
+            add(event, "fire_drill", USE);
         }
     }
@@ -68,6 +81,31 @@
             return player.getMainHandItem().is(Items.FLINT) || player.getOffhandItem().is(Items.FLINT) ? line("put_down", SNEAK, USE) : null;
         }
-        boolean aboutToCut = player.getMainHandItem().is(CraftingContent.FLINT_FLAKE) && player.level().getBlockState(target.getBlockPos()).is(CraftingContent.GIVES_FIBRE);
-        return aboutToCut && !knowledge.canUse(Discovery.CORD) ? line("cut", ATTACK) : null;
+        BlockState state = player.level().getBlockState(target.getBlockPos());
+        if (state.is(CraftingContent.GIVES_FIBRE)) {
+            return player.getMainHandItem().is(CraftingContent.FLINT_FLAKE) && !knowledge.canUse(Discovery.CORD) ? line("cut", ATTACK) : null;
+        }
+        if (TakeEmber.isPossible(state) && knowledge.canHappen(Discovery.CARRIED_FIRE)) {
+            return line("ember", USE);
+        }
+        return state.is(FireContent.FIRE_PIT) ? aboutTheFire(state.getValue(FirePitBlock.FIRE), player, knowledge) : null;
+    }
+
+    private static @Nullable Component aboutTheFire(FirePitBlock.Stage fire, LocalPlayer player, PlayerKnowledge<ResourceKey<Discovery>> knowledge) {
+        boolean keptOneAlive = !knowledge.canHappen(Discovery.KINDLING);
+        return switch (fire) {
+            case COLD -> {
+                if (player.isHolding(stack -> stack.is(FireContent.FIRE_DRILL) && !stack.isDamaged())) {
+                    yield line("drill", USE);
+                }
+                yield player.isHolding(FireContent.EMBER.get()) && !keptOneAlive ? line("light", USE) : null;
+            }
+            case GLOWING -> keptOneAlive ? null : line("wood", USE);
+            case BURNING -> {
+                if (player.isHolding(stack -> stack.has(DataComponents.FOOD) && FirePit.isRaw(player.level(), stack)) && knowledge.canHappen(Discovery.COOKED_MEAT)) {
+                    yield line("cook", USE);
+                }
+                yield Knowledge.untold(player).isEmpty() ? null : line("tell", USE);
+            }
+        };
     }
 
```

`src/main/java/io/github/chabelabela/evolutioncraft/knowledge/Discovery.java`:

```diff
@@ -32,4 +32,5 @@
     public static final ResourceKey<Discovery> CORD = ResourceKey.create(REGISTRY, EvolutionCraft.id("cord"));
     public static final ResourceKey<Discovery> CARRIED_FIRE = ResourceKey.create(REGISTRY, EvolutionCraft.id("carried_fire"));
+    public static final ResourceKey<Discovery> COOKED_MEAT = ResourceKey.create(REGISTRY, EvolutionCraft.id("cooked_meat"));
     public static final ResourceKey<Discovery> KINDLING = ResourceKey.create(REGISTRY, EvolutionCraft.id("kindling"));
     public static final ResourceKey<Discovery> SECOND_SKIN = ResourceKey.create(REGISTRY, EvolutionCraft.id("second_skin"));
```

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -100,10 +100,16 @@
   "message.evolutioncraft.ember_out": "The ember has gone out",
   "message.evolutioncraft.home": "This is your tribe's home now",
+  "message.evolutioncraft.how.cook": "%s with raw meat: cook it on the stones",
   "message.evolutioncraft.how.cut": "%s with a flint flake: cut the grass",
+  "message.evolutioncraft.how.drill": "Hold %s to light the fire",
+  "message.evolutioncraft.how.ember": "%s with plant fibre: take an ember",
   "message.evolutioncraft.how.finish": "Hold %s to finish it",
+  "message.evolutioncraft.how.light": "%s with the ember: light the fire",
   "message.evolutioncraft.how.outline": "%s with an empty hand: show the shape",
   "message.evolutioncraft.how.put_down": "%s + %s on the ground: put the flint down",
   "message.evolutioncraft.how.strike": "%s with a loose stone: strike the flint",
   "message.evolutioncraft.how.take": "%s with an empty hand: pick up the finished tool",
+  "message.evolutioncraft.how.tell": "%s with an empty hand: sit down and tell your tribe",
+  "message.evolutioncraft.how.wood": "%s with sticks or logs: feed the fire",
   "message.evolutioncraft.open_chronicle": "Press %s to open your Chronicle",
   "message.evolutioncraft.other_world": "This world wasn't made for Evolution Craft. Please open it without the mod.",
@@ -132,4 +138,8 @@
   "screen.evolutioncraft.fire.tell": "Tell the tribe",
   "screen.evolutioncraft.fire.too_low": "The fire is too low. It needs wood.",
+  "tooltip.evolutioncraft.ember": "%s on a fire pit: light it",
+  "tooltip.evolutioncraft.fire_drill": "Hold %s on a cold fire pit: light it",
+  "tooltip.evolutioncraft.fire_pit": "%s with wood or raw food: put it in",
+  "tooltip.evolutioncraft.fire_pit.sit_down": "%s with an empty hand: sit down",
   "tooltip.evolutioncraft.flint": "%s + %s on the ground: put it down",
   "tooltip.evolutioncraft.flint_flake": "%s on grass: cut fibre",
```

- [x] **Step 2: Write six scenes**

The first plays the whole first evening. The others look closer at one thing each. `/tick sprint` lets time pass quickly.

`tools/scenes/first-evening.txt`:

```text
# The first evening, from the lightning to the next morning. The other scenes show how to get what's given by command here
world 1 survival
wait 5
/gamerule send_command_feedback false
/gamerule spawn_mobs false
/kill @e[type=!player]
/time set 11000
/execute positioned 171 0 159 positioned over motion_blocking_no_leaves align xyz run tp @s ~0.5 ~ ~0.5 180 10
wait 1
/fill ~-8 ~-1 ~-8 ~8 ~-1 ~8 grass_block
/fill ~-8 ~ ~-8 ~8 ~9 ~8 air
/kill @e[type=item]
/evolutioncraft discover evolutioncraft:sharp_edge
press j
wait 1
press escape
# Lightning strikes somewhere between 30 and 50 blocks away. Its smoke is easier to see from above the trees
/execute at @s run fill ~-1 ~25 ~-1 ~1 ~25 ~1 stone
/execute at @s run tp @s ~ ~26 ~
wait 3
/time set 11990
wait 6
look 0 20
wait 1
shot evening-1-south
look 90 20
wait 1
shot evening-2-west
look 180 20
wait 1
shot evening-3-north
look 270 20
wait 1
shot evening-4-east
/execute at @s run fill ~-1 ~-1 ~-1 ~1 ~-1 ~1 air
/execute positioned 171 0 159 positioned over motion_blocking_no_leaves align xyz run tp @s ~0.5 ~ ~0.5 180 10
wait 1
# As if it had struck here
/fill ~ ~ ~-4 ~ ~5 ~-4 oak_log
/setblock ~ ~1 ~-4 evolutioncraft:smouldering_log
/fill ~-2 ~3 ~-6 ~2 ~4 ~-2 oak_leaves[distance=1] keep
/fill ~-1 ~5 ~-5 ~1 ~6 ~-3 oak_leaves[distance=1] keep
/item replace entity @s hotbar.0 with evolutioncraft:loose_stone 4
/item replace entity @s hotbar.1 with evolutioncraft:plant_fibre
/item replace entity @s hotbar.2 with oak_log 3
/item replace entity @s hotbar.3 with beef 2
/item replace entity @s hotbar.4 with straw_bed
# Four stones make a fire pit
press e
wait 1
mouse 496 494
click
mouse 676 246
click right
mouse 712 246
click right
mouse 676 282
click right
mouse 712 282
click right
wait 1
shot evening-5-four-stones
mouse 788 266
click
mouse 496 494
click
press escape
hold hotbar.1 0.1
look 225 30
wait 1
hold use 0.1
wait 1
shot evening-6-fire-pit
hold hotbar.2 0.1
look 180 2
wait 1
shot evening-7-burning-tree
hold use 0.1
wait 1
shot evening-8-ember
look 225 28
wait 2
shot evening-9-light-it
hold use 0.1
wait 3
shot evening-10-glows
hold hotbar.3 0.1
hold use 0.1
wait 1
hold use 0.1
wait 1
hold hotbar.4 0.1
wait 3
shot evening-11-raw-meat
hold use 0.1
wait 1
hold use 0.1
wait 1
shot evening-12-cooks
/effect give @s hunger 5 60 true
/tick sprint 620t
wait 2
shot evening-13-cooked
/tp @e[type=item,distance=..8] @s
wait 1
hold hotbar.1 0.1
shot evening-14-meat
hold use 2
wait 3
shot evening-15-eaten
hold hotbar.9 0.1
wait 3
shot evening-16-sit-down
hold use 0.1
wait 1
shot evening-17-tell
mouse 640 410
wait 1
click
wait 1
shot evening-18-told
press escape
hold hotbar.5 0.1
look 135 30
wait 1
hold use 0.1
wait 1
/time set 12800
wait 1
hold use 0.1
wait 3
shot evening-19-asleep
wait 6
shot evening-20-morning
/execute positioned 171 0 159 positioned over motion_blocking_no_leaves align xyz run tp @s ~0.5 ~ ~0.5 225 28
wait 3
shot evening-21-fire-in-the-morning
press j
wait 1
shot evening-22-chronicle
```

`tools/scenes/cold.txt`:

```text
# The cold: the bar, the frost, too cold to sleep, what a fire does, and what clothes look like
world 1 survival
wait 5
/gamerule send_command_feedback false
/gamerule spawn_mobs false
/kill @e[type=!player]
/time set 13500
/execute positioned 171 0 159 positioned over motion_blocking_no_leaves align xyz run tp @s ~0.5 ~ ~0.5 180 10
wait 1
/fill ~-8 ~-1 ~-8 ~8 ~-1 ~8 grass_block
/fill ~-8 ~ ~-8 ~8 ~9 ~8 air
/kill @e[type=item]
press j
wait 1
press escape
wait 5
shot cold-1-evening
# 80 seconds in colder land, and then 35 more
/fillbiome ~-8 ~-2 ~-8 ~8 ~9 ~8 snowy_plains
/tick sprint 1600t
wait 2
shot cold-2-frost
/tick sprint 700t
wait 2
shot cold-3-frozen
/setblock ~ ~ ~-2 straw_bed[facing=north,part=foot]
/setblock ~ ~ ~-3 straw_bed[facing=north,part=head]
look 180 40
wait 1
hold use 0.1
wait 1
shot cold-4-no-sleep
# A fire warms even here, but only with clothes
/setblock ~2 ~ ~-2 evolutioncraft:fire_pit[fire=burning,wood=3]
/item replace entity @s armor.head with evolutioncraft:hide_hood
/item replace entity @s armor.chest with evolutioncraft:hide_cloak
/item replace entity @s armor.legs with evolutioncraft:hide_leggings
/item replace entity @s armor.feet with evolutioncraft:foot_wraps
/tick sprint 800t
wait 2
look 205 30
wait 1
shot cold-5-fire
/item replace entity @s hotbar.0 with evolutioncraft:raw_hide 2
/item replace entity @s hotbar.1 with evolutioncraft:scraped_hide 2
/item replace entity @s hotbar.2 with evolutioncraft:smoked_hide 2
/item replace entity @s hotbar.3 with evolutioncraft:fire_drill
/time set 1000
press e
wait 1
shot cold-6-clothes
press escape
press f5
look 180 0
wait 1
shot cold-7-behind
press f5
wait 1
shot cold-8-front
```

`tools/scenes/rain.txt`:

```text
# Rain: it puts out a fire under the open sky, and a roof of thatch keeps it off
world 1 survival
wait 5
/gamerule send_command_feedback false
/gamerule spawn_mobs false
/kill @e[type=!player]
/time set 6000
/execute positioned 171 0 159 positioned over motion_blocking_no_leaves align xyz run tp @s ~0.5 ~ ~0.5 180 15
wait 1
/fill ~-8 ~-1 ~-8 ~8 ~-1 ~8 grass_block
/fill ~-8 ~ ~-8 ~8 ~9 ~8 air
/kill @e[type=item]
/fill ~-4 ~ ~-5 ~-4 ~2 ~-5 oak_log
/fill ~-1 ~ ~-5 ~-1 ~2 ~-5 oak_log
/fill ~-4 ~ ~-2 ~-4 ~2 ~-2 oak_log
/fill ~-4 ~3 ~-5 ~-1 ~3 ~-2 evolutioncraft:thatch
/setblock ~-2 ~ ~-3 evolutioncraft:fire_pit
/setblock ~2 ~ ~-3 evolutioncraft:fire_pit
/item replace entity @s hotbar.0 with oak_log 16
press j
wait 1
press escape
# Light both of them
look 146.3 22
wait 1
hold hotbar.1 0.1
hold use 0.1
wait 1
/item replace entity @s hotbar.1 with evolutioncraft:ember
hold hotbar.2 0.1
hold use 0.1
wait 1
look 213.7 22
wait 1
hold hotbar.1 0.1
hold use 0.1
wait 1
/item replace entity @s hotbar.1 with evolutioncraft:ember
hold hotbar.2 0.1
hold use 0.1
hold hotbar.9 0.1
look 180 15
wait 1
/weather rain
wait 6
shot rain-1-both-burn
/tick sprint 600t
wait 2
shot rain-2-one-is-out
/item replace entity @s hotbar.1 with evolutioncraft:ember
hold hotbar.2 0.1
wait 1
shot rain-3-ember
/item replace entity @s hotbar.1 with evolutioncraft:fire_drill
look 213.7 22
wait 1
hold use 1
shot rain-4-drill
/tp @s ~-3 ~ ~-3.5 -50 0
hold hotbar.9 0.1
wait 1
shot rain-5-under-the-roof
look 0 -50
wait 1
shot rain-6-roof
```

`tools/scenes/telling.txt`:

```text
# What you do at a fire: tell your tribe, or make it your home
world 1 survival
wait 5
/gamerule send_command_feedback false
/gamerule spawn_mobs false
/kill @e[type=!player]
/time set 12200
/execute positioned 171 0 159 positioned over motion_blocking_no_leaves align xyz run tp @s ~0.5 ~ ~0.5 180 40
wait 1
/fill ~-8 ~-1 ~-8 ~8 ~-1 ~8 grass_block
/fill ~-8 ~ ~-8 ~8 ~9 ~8 air
/kill @e[type=item]
/setblock ~ ~ ~-2 evolutioncraft:fire_pit
/evolutioncraft discover evolutioncraft:sharp_edge
/evolutioncraft discover evolutioncraft:hand_axe
/evolutioncraft discover evolutioncraft:cord
/evolutioncraft discover evolutioncraft:carried_fire
/evolutioncraft discover evolutioncraft:bound_stone
/item replace entity @s hotbar.0 with evolutioncraft:ember
/item replace entity @s hotbar.1 with oak_log 16
/item replace entity @s hotbar.2 with beef 4
press j
wait 1
press escape
look 180 36
wait 1
hold hotbar.1 0.1
hold use 0.1
wait 1
shot telling-1-home
hold hotbar.9 0.1
hold use 0.1
wait 1
shot telling-2-too-low
press escape
wait 1
hold hotbar.2 0.1
hold use 0.1
wait 1
hold hotbar.3 0.1
hold use 0.1
wait 1
hold use 0.1
wait 1
hold use 0.1
wait 1
shot telling-3-cooking
hold hotbar.9 0.1
hold use 0.1
wait 1
mouse 640 455
wait 1
shot telling-4-before
click
wait 1
shot telling-5-after
press escape
wait 1
hold use 0.1
wait 1
shot telling-6-nothing-new
press escape
/setblock ~2 ~ ~-2 evolutioncraft:fire_pit
look 225 28
wait 1
hold use 0.1
wait 1
shot telling-7-another
mouse 640 380
wait 1
click
wait 1
shot telling-8-moved
# The smallest window
window 640 360
wait 1
press escape
/evolutioncraft discover evolutioncraft:cooked_meat
/evolutioncraft discover evolutioncraft:kindling
/evolutioncraft discover evolutioncraft:hides
/evolutioncraft discover evolutioncraft:red_bone
/evolutioncraft discover evolutioncraft:straight_stone
wait 1
hold use 0.1
wait 1
shot telling-9-small
```

`tools/scenes/hides.txt`:

```text
# From the animal to the hood
world 1 survival
wait 5
/gamerule send_command_feedback false
/gamerule spawn_mobs false
/kill @e[type=!player]
/time set 1000
/execute positioned 171 0 159 positioned over motion_blocking_no_leaves align xyz run tp @s ~0.5 ~ ~0.5 180 20
wait 1
/fill ~-8 ~-1 ~-8 ~8 ~-1 ~8 grass_block
/fill ~-8 ~ ~-8 ~8 ~9 ~8 air
/kill @e[type=item]
/evolutioncraft discover evolutioncraft:sharp_edge
/evolutioncraft discover evolutioncraft:cord
/evolutioncraft discover evolutioncraft:carried_fire
/setblock ~2 ~ ~-2 evolutioncraft:fire_pit
/item replace entity @s hotbar.0 with oak_log
/item replace entity @s hotbar.1 with evolutioncraft:ember
/item replace entity @s hotbar.2 with evolutioncraft:flint_spear
/summon cow ~ ~ ~-2 {NoAI:1b,Health:6f}
press j
wait 1
press escape
look 225 28
wait 1
hold hotbar.1 0.1
hold use 0.1
wait 1
hold hotbar.2 0.1
hold use 0.1
wait 1
# Hunt it
hold hotbar.3 0.1
look 180 20
wait 2
hold attack 0.1
wait 3
shot hides-1-hunted
/tp @e[type=item,distance=..8] @s
wait 1
shot hides-2-hide
/evolutioncraft tell
/evolutioncraft think evolutioncraft:hides 6
/evolutioncraft learn evolutioncraft:second_skin
# Scrape it
/clear @s
/item replace entity @s hotbar.0 with evolutioncraft:raw_hide
/item replace entity @s hotbar.1 with evolutioncraft:scraper
/item replace entity @s hotbar.2 with evolutioncraft:cord
wait 1
press e
wait 1
mouse 496 494
click
mouse 676 246
click
mouse 532 494
click
mouse 712 246
click
mouse 1000 600
wait 1
shot hides-3-scraped
mouse 788 266
click
mouse 496 494
click
press escape
# Smoke it
hold hotbar.1 0.1
look 225 28
wait 1
hold use 0.1
wait 1
shot hides-4-in-the-smoke
/tick sprint 1210t
wait 2
/tp @e[type=item,distance=..8] @s
wait 1
# Tie it, and put it on
press e
wait 1
mouse 496 494
click
mouse 676 246
click
mouse 568 494
click
mouse 712 246
click
wait 1
shot hides-5-hood
mouse 788 266
click
mouse 496 226
click
mouse 900 600
wait 1
shot hides-6-on-the-head
```

`tools/scenes/fire-looks.txt`:

```text
# What the fire pit looks like, and the log that lightning has struck
world 1 survival
wait 5
/gamerule send_command_feedback false
/gamerule spawn_mobs false
/kill @e[type=!player]
/time set noon
/execute positioned 171 0 159 positioned over motion_blocking_no_leaves align xyz run tp @s ~0.5 ~ ~0.5 180 40
wait 1
/fill ~-8 ~-1 ~-8 ~8 ~-1 ~8 grass_block
/fill ~-8 ~ ~-8 ~8 ~9 ~8 air
/setblock ~-2 ~ ~-3 evolutioncraft:fire_pit
/setblock ~ ~ ~-3 evolutioncraft:fire_pit
/setblock ~2 ~ ~-3 evolutioncraft:fire_pit
/item replace entity @s hotbar.0 with evolutioncraft:ember
/item replace entity @s hotbar.1 with oak_log 16
/item replace entity @s hotbar.2 with beef 4
/item replace entity @s hotbar.3 with evolutioncraft:plant_fibre 4
press j
wait 1
press escape
wait 1
# The right one burns, the middle one is only wood, the left one stays empty
look 213.7 22
hold hotbar.2 0.1
hold use 0.1
wait 1
hold use 0.1
hold hotbar.1 0.1
hold use 0.1
wait 1
look 180 25
hold hotbar.2 0.1
hold use 0.1
wait 1
hold use 0.1
wait 1
hold use 0.1
wait 1
hold use 0.1
wait 1
look 180 20
wait 1
shot fire-looks-1-row
look 213.7 22
hold hotbar.3 0.1
hold use 0.1
wait 1
hold use 0.1
wait 1
hold use 0.1
wait 1
shot fire-looks-2-cooking
hold hotbar.4 0.1
hold use 0.1
wait 1
shot fire-looks-3-ember
/time set 15000
wait 2
shot fire-looks-4-night
/time set noon
# A tree with the log that lightning struck
/fill ~-8 ~ ~-8 ~8 ~9 ~8 air
/fill ~ ~ ~-4 ~ ~5 ~-4 oak_log
/setblock ~ ~1 ~-4 evolutioncraft:smouldering_log
/fill ~-2 ~3 ~-6 ~2 ~4 ~-2 oak_leaves[distance=1] keep
/fill ~-1 ~5 ~-5 ~1 ~6 ~-3 oak_leaves[distance=1] keep
/setblock ~3 ~ ~-3 evolutioncraft:smouldering_log[axis=x]
/setblock ~-3 ~ ~-3 evolutioncraft:smouldering_log[lit=false]
look 180 10
wait 3
shot fire-looks-5-log
/execute at @s run fill ~ ~ ~26 ~ ~14 ~26 stone
/execute at @s run tp @s ~ ~15 ~26 180 0
wait 3
shot fire-looks-6-smoke
/time set 15000
wait 2
shot fire-looks-7-smoke-at-night
```

`tools/scenes/first-hour.txt`:

```diff
@@ -128,5 +128,5 @@
 hold use 0.1
 wait 1
-# The two commands that stand in for the fire
+# The two commands that stand in for the evenings at the fire
 /evolutioncraft tell
 /evolutioncraft think evolutioncraft:bound_stone 6
```

- [x] **Step 3: See that everything still works**

Run: `./gradlew build runGameTestServer`
Expected: `BUILD SUCCESSFUL` and `All 164 required tests passed`

- [x] **Step 4: Play the scenes**

Run: `tools/play.sh tools/scenes/first-evening.txt tools/scenes/cold.txt tools/scenes/rain.txt tools/scenes/telling.txt tools/scenes/hides.txt tools/scenes/fire-looks.txt`
Expected: 22, 8, 6, 9, 6 and 7 pictures in `build/scene/screenshots`

- [x] **Step 5: Look at every picture**

| Picture | Must show |
|---|---|
| `evening-1-south` to `evening-4-east` | Sunset, seen from above the trees. In one of the four, smoke rises from the forest |
| `evening-5-four-stones` | Four loose stones in the grid make a fire pit |
| `evening-6-fire-pit` | A ring of stones with ash in it |
| `evening-7-burning-tree` | Glowing cracks in the trunk, and "Right Button with plant fibre: take an ember" |
| `evening-8-ember` | The ember in the hand, and "Carried Fire: new in your Chronicle (J)" |
| `evening-9-light-it` | "Right Button with the ember: light the fire" |
| `evening-10-glows` | The pit glows, and "Right Button with sticks or logs: feed the fire" |
| `evening-11-raw-meat` | It burns, and "Right Button with raw meat: cook it on the stones" |
| `evening-12-cooks` | Meat lies on the stones |
| `evening-13-cooked`, `evening-14-meat`, `evening-15-eaten` | Cooked meat lies beside the fire, then it's in the hotbar, then it's eaten |
| `evening-16-sit-down` | "Right Button with an empty hand: sit down and tell your tribe" |
| `evening-17-tell`, `evening-18-told` | "Our home" with Sharp Edge, Carried Fire and Cooked Meat. First "Only I know it" and a button, then "We all know it" |
| `evening-19-asleep`, `evening-20-morning` | In the straw bed, then morning |
| `evening-21-fire-in-the-morning` | The fire still glows |
| `evening-22-chronicle` | Kindling has its drawing |
| `cold-1-evening` | A full orange bar above the hotbar, and a small snowflake over it |
| `cold-2-frost`, `cold-3-frozen` | An icy bar and frost at the edges, then an empty bar and frozen hearts |
| `cold-4-no-sleep` | "You are too cold to fall asleep" |
| `cold-5-fire` | At the fire and in clothes, the bar fills again, with a small flame over it |
| `cold-6-clothes` | The clothes in the inventory, and hides and a fire drill in the hotbar |
| `cold-7-behind`, `cold-8-front` | The clothes on the player, from both sides |
| `rain-1-both-burn`, `rain-2-one-is-out` | Two fires, one under a roof of thatch. Half a minute later only that one burns |
| `rain-3-ember` | "The ember has gone out" |
| `rain-4-drill` | "The rain keeps it out" |
| `rain-5-under-the-roof`, `rain-6-roof` | No drop falls through the thatch |
| `telling-1-home` | "This is your tribe's home now" |
| `telling-2-too-low` | "The fire is too low. It needs wood.", and no button |
| `telling-3-cooking` | Meat on the stones of the burning fire |
| `telling-4-before`, `telling-5-after` | Five discoveries with "Only I know it", then "We all know it", and for Bound Stone "We think about it" |
| `telling-6-nothing-new` | "There is nothing new to tell." |
| `telling-7-another`, `telling-8-moved` | "Nobody lives at this fire" and a button "Make this our home", then "Our home" |
| `telling-9-small` | The smallest window with five discoveries. Nothing overlaps |
| `hides-1-hunted`, `hides-2-hide` | A raw hide and beef where the cow was, then "Hides: new in your Chronicle (J)" |
| `hides-3-scraped` | A raw hide and a scraper make a scraped hide |
| `hides-4-in-the-smoke` | The hide lies at the fire |
| `hides-5-hood`, `hides-6-on-the-head` | A smoked hide and a cord make a hood, and the player wears it |
| `fire-looks-1-row` | From left to right: empty, only wood, burning |
| `fire-looks-2-cooking`, `fire-looks-3-ember` | Meat on the stones, then an ember in the hand |
| `fire-looks-4-night` | The fire lights up its surroundings |
| `fire-looks-5-log` | A struck tree, a smouldering log on the ground, and a charred one |
| `fire-looks-6-smoke`, `fire-looks-7-smoke-at-night` | A column of smoke over the tree, by day and by night |

Then check the log: `grep -iE "error\]|missing (model|texture)|evolutioncraft.*(not found|failed)" build/scene/game.log` should only find lines about Vulkan and about sound. Those are normal on a machine without a graphics card and speakers.

- [x] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: say how a fire works, and play the first evening as a scene"
```

## Task 14: Leave it ready for the next session

**Files:**
- Modify: `README.md`, `docs/STATUS.md`, `docs/DEV_NOTES.md`, `docs/GAME_DESIGN.md`

- [x] **Step 1: Play it with two players on a server**

Copy the finished `.jar` onto a normal dedicated server and let two players do it together: tell something at the fire (the other one gets the line), sit at the fire of the other tribe, get cold and warm again, leave and come back, also after a restart.

- [x] **Step 2: README**

After "The first hour" comes "The first evening": the tree with the smoke, the ember, the fire pit, cooking, telling at the fire, and surviving the night. The command `tell` isn't needed any more, `think` still stands in for the evenings.

- [x] **Step 3: Developer notes**

Correct what turned out wrong, and add what this step found out:

- What the packages `fire`, `survival` and `tribe` do, and which rules are plain Java.
- How to add fuel, something to cook, warm clothes and an animal with a hide.
- `PassingTime`: why neither of Minecraft's clocks is right for what burns or spoils.
- Every solid block has to be on Minecraft's list `blocks_motion_no_leaves`, or it rains through it.
- A new feature in a biome moves all others there.
- Points of interest, menus without slots, HUD layers, settings per world, and stopping somebody from falling asleep.
- In tests in the game: the three lists, turning the clock and making rain, places far away, creatures that need a ticket to move, players that can be hurt.
- In scenes: `/tick sprint`.

- [x] **Step 4: Game design**

What this plan decided because the spec leaves it open goes into the table of decisions as "Default".

- [x] **Step 5: Status**

Step 4 is done, next is the plan for step 5 (animals). Point the owner to the new rows in the table of decisions, and to the mistake with the thatch.

- [x] **Step 6: Run everything once more, commit and push**

```bash
./gradlew build runGameTestServer
git add -A && git commit -m "docs: record that build step 4 is done"
git push -u origin HEAD
```

Expected: `BUILD SUCCESSFUL`, `All 165 required tests passed`, and a green run on GitHub.

Step 1 found two mistakes, corrected in `fix: tell the whole tribe where its home is`: only the player who lit the first fire saw the line about the home (test number 165), and `Settings` named the wrong folder for its file. It's `config`, not the world's folder.
