# Step 1: Project and World Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A mod that builds, checks itself on GitHub, and gives every new world the rules in section 1 of the Stone Age spec.

**Architecture:** Most rules are data files that Minecraft and NeoForge already understand: world types, tags, biome modifiers and a filter. Code is only there where data can't do it: event handlers in the `world` package, three small mixins, and one feature type for the dark line. The tests run inside the game (GameTest). They have their own source set, so none of them ends up in the finished mod.

**Tech Stack:** Minecraft 26.4.1, NeoForge 26.4.1.5-beta, ModDevGradle 2.0.151, Gradle 9.9.4, Java 25, GitHub Actions. Python 3 with Pillow for textures and models, Bash and Xvfb for pictures of the game.

**Spec:** `docs/superpowers/specs/2026-12-25-stone-age-design.md`, section 1, the last row of section 15 (worlds made without the mod) and step 1 of section 17.

---

## Before you start

- All code here ran in a throwaway project first, so copy it exactly. If something doesn't fit, look the name up in the game's source (`docs/DEV_NOTES.md` says where it is), not in a guide.
- Run everything from the root of the repository. `java` should be 21 (for Gradle), and Java 25 has to be installed (for the game).
- `./gradlew runGameTestServer` runs all tests and takes about 20 seconds. `./gradlew runGameTestServer -Ptests='evolutioncraft:banished/*'` runs one class, here `BanishedTest`. A failed test prints a line with its name and `failed at`, followed by the reason.
- A test that only failed to compile hasn't proved anything yet. Once it passes, take its rule away for a moment (for example the `@SubscribeEvent`), see the test fail, and put the rule back.
- Where a step says how many tests pass, one of them is Minecraft's own `minecraft:always_pass`.
- Blocks marked `diff` show a change to a file that exists already. All others are complete new files.

## How this plan reads the spec

| The spec says | Built as |
|---|---|
| New worlds only have the overworld | Applies to every world type a player can choose, not only the normal one. Minecraft calls worlds without a Nether and an End "experimental" and warns about them twice. That check is switched off for these two dimensions and still works for everything else |
| No vanilla structures | Also dungeons and desert wells, which Minecraft counts as part of the land |
| No monsters | Also the stone that hides silverfish. Without them it only looks like stone and breaks by hand |
| A check stops any that would appear another way | One place: `EntityType.create`, which every new creature passes through. Commands, spawn eggs, buckets and loading a saved creature are let through |
| Experience doesn't drop | No orbs at all, whatever they come from. The bar and the level number are gone. Their place stays empty until the warmth display comes in step 4 |
| No enchanting | Nothing to build: without recipes and structures nobody gets an enchanting table |
| The world spawn moves to the nearest starting land | To the nearest clearing in it. The game rule `respawn_radius` becomes 0 in new worlds, because Minecraft otherwise moves players up to 10 blocks away and often onto a treetop |
| Lying on the ground | Per chunk about 3 stones and 1 or 2 flint, in forests 1 to 3 branches (always under leaves), and small patches of ochre |

**Not in this step, because the spec doesn't cover it and the owner has to decide:** fantasy landscape such as the deep dark and giant mushrooms, Minecraft's tutorial that says to punch a tree, and the bar that points to other players. Task 14 puts them into `docs/STATUS.md`. _The owner decided the same day to change all three. That was built right after this plan and is in section 1 of the spec._

## Files

Java packages start with `io.github.chabelabela.evolutioncraft`, in `src/main/java` for the mod and `src/gametest/java` for the tests.

| File | Does |
|---|---|
| `build.gradle`, `settings.gradle`, `gradle.properties` | The build. Versions are in `gradle.properties` |
| `.github/workflows/checks.yml` | Builds and tests every push |
| `EvolutionCraft` | Start of the mod, and its page in the creative menu |
| `world/Banished` | Which creatures don't belong here, and keeping them out |
| `world/NoExperience` | No experience orbs |
| `world/NeedsTool` | What bare hands can't break |
| `world/StartingLand` | Where a new world starts |
| `world/LyingBlock` | A small thing on the ground that you pick up |
| `world/DarkLineFeature` | The dark line |
| `world/WorldContent` | Registers the blocks, items and features of this package |
| `world/WorldOrigin` | Remembers that a world was made with the mod, and warns if it wasn't |
| `mixin/…` | Three small changes to Minecraft's own classes, listed in `evolutioncraft.mixins.json` |
| `src/main/resources/data/evolutioncraft/` | Our tags, biome modifiers, world generation and loot |
| `src/main/resources/data/minecraft/` | Vanilla files that we replace |
| `src/main/resources/assets/evolutioncraft/` | Names, models and textures. `tools/art.py` makes the last two |
| `test/GameTests` | Finds and registers the tests |
| `test/…Test` | One class for each part |
| `test/Wild` | A second dimension with normal land, only for tests |
| `test/client/ScenePlayer`, `tools/play.sh`, `tools/scenes/` | Play the real game without a person and take pictures |

---

## Task 1: A project that builds

**Files:**
- Create: `settings.gradle`, `gradle.properties`, `build.gradle`, `.gitignore`, `.gitattributes`
- Create: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties` (made by Gradle)
- Create: `src/main/resources/META-INF/neoforge.mods.toml`, `src/main/java/io/github/chabelabela/evolutioncraft/EvolutionCraft.java`

- [x] **Step 1: Write the build files**

`settings.gradle`:

```groovy
pluginManagement { repositories { gradlePluginPortal(); maven { url = 'https://maven.neoforged.net/releases' } } }
rootProject.name = 'evolutioncraft'
```

`gradle.properties`:

```properties
org.gradle.jvmargs=-Xmx3G
org.gradle.parallel=true
org.gradle.caching=true

mod_version=0.1.0-dev
minecraft_version=26.4.1
neoforge_version=26.4.1.5-beta
```

`build.gradle`:

```groovy
plugins {
    id 'java-library'
    id 'net.neoforged.moddev' version '2.0.151'
}

group = 'io.github.chabelabela'
version = mod_version
base.archivesName = 'evolutioncraft'

java.toolchain.languageVersion = JavaLanguageVersion.of(25)

sourceSets {
    gametest {
        compileClasspath += main.output
        runtimeClasspath += main.output
    }
}

neoForge {
    version = neoforge_version
    addModdingDependenciesTo(sourceSets.gametest)

    mods {
        evolutioncraft {
            sourceSet sourceSets.main
            sourceSet sourceSets.gametest
        }
    }

    runs {
        client {
            client()
        }
        gameTestServer {
            type = 'gameTestServer'
            systemProperty 'neoforge.enabledGameTestNamespaces', 'evolutioncraft'
            if (project.hasProperty('tests')) { // -Ptests='evolutioncraft:banished/*' runs only these, and -Prepeat=20 each 20 times
                programArguments.addAll '--tests', project.property('tests'), '--repeatCount', project.findProperty('repeat') ?: '1'
            }
        }
    }
}

processResources {
    def values = [mod_version: mod_version, neoforge_version: neoforge_version, minecraft_version: minecraft_version]
    inputs.properties values
    filesMatching('META-INF/neoforge.mods.toml') { expand values }
}

tasks.withType(JavaCompile).configureEach {
    options.encoding = 'UTF-8'
}
```

`.gitignore`:

```text
# Gradle and the running game
.gradle/
build/
run/

# Editors
.idea/
*.iml
.vscode/
.classpath
.project
.settings/
bin/
out/

# Python and the system
__pycache__/
.DS_Store
```

`.gitattributes`:

```text
* text=auto
gradlew text eol=lf
*.sh text eol=lf
*.bat text eol=crlf
*.jar binary
*.png binary
```

- [x] **Step 2: Make the Gradle wrapper**

```bash
sha=b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b
gradle wrapper --gradle-version 9.9.4 --gradle-distribution-sha256-sum $sha
./gradlew wrapper --gradle-version 9.9.4 --gradle-distribution-sha256-sum $sha
sha256sum gradle/wrapper/gradle-wrapper.jar
```

The second call replaces the small jar from the installed Gradle with the one from 9.9.4. Expected checksum, as published by Gradle: `621008afc4f5d59357fcf06ffa644dd5aade5e091bdc363742710445f73cdaf8`.

- [x] **Step 3: Write the mod**

`src/main/resources/META-INF/neoforge.mods.toml`:

```toml
modLoader = "javafml"
loaderVersion = "[1,)"
license = "All rights reserved"

[[mods]]
modId = "evolutioncraft"
version = "${mod_version}"
displayName = "Evolution Craft"
description = "A tribe grows from the first sharp stone to the stars, in a world where an earlier humanity did it all before."

[[dependencies.evolutioncraft]]
modId = "neoforge"
type = "required"
versionRange = "[${neoforge_version},)"
ordering = "NONE"
side = "BOTH"

[[dependencies.evolutioncraft]]
modId = "minecraft"
type = "required"
versionRange = "[${minecraft_version}]"
ordering = "NONE"
side = "BOTH"
```

`src/main/java/io/github/chabelabela/evolutioncraft/EvolutionCraft.java`:

```java
package io.github.chabelabela.evolutioncraft;

import net.minecraft.resources.Identifier;
import net.neoforged.fml.common.Mod;

@Mod(EvolutionCraft.ID)
public final class EvolutionCraft {
    public static final String ID = "evolutioncraft";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }
}
```

- [x] **Step 4: Build it**

Run: `./gradlew build && unzip -l build/libs/*.jar`
Expected: `BUILD SUCCESSFUL` (the first time takes about 3 minutes, because it prepares the game), and `evolutioncraft-0.1.0-dev.jar` with `META-INF/neoforge.mods.toml` and `EvolutionCraft.class`.

- [x] **Step 5: Unpack the game's source, for looking things up and for the next tasks**

```bash
unzip -qo build/moddev/artifacts/minecraft-patched-26.4.1.5-beta-sources.jar -d build/mcsrc
unzip -qo ~/.gradle/caches/modules-2/files-2.1/net.neoforged/neoforge/26.4.1.5-beta/*/neoforge-26.4.1.5-beta-sources.jar -d build/neosrc
```

Expected: `build/mcsrc/net/minecraft` and `build/mcsrc/data/minecraft` exist.

- [x] **Step 6: Commit**

```bash
git add -A && git update-index --chmod=+x gradlew
git commit -m "feat: add a Gradle project that builds an empty mod"
```

## Task 2: Only the overworld, and the first tests

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`, `…/test/DimensionsTest.java`
- Create: `src/gametest/resources/data/evolutioncraft/structure/empty.nbt`
- Create: six files in `src/main/resources/data/minecraft/worldgen/world_preset/`
- Create: `src/main/resources/evolutioncraft.mixins.json`, `src/main/java/io/github/chabelabela/evolutioncraft/mixin/WorldDimensionsMixin.java`
- Modify: `src/main/resources/META-INF/neoforge.mods.toml`

- [x] **Step 1: Write the class that finds and registers the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Every static method in {@link #CLASSES} that takes a GameTestHelper is a test, named after the class and the method.
 * They only exist in development. Run them with ./gradlew runGameTestServer.
 */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class GameTests {
    private static final List<Class<?>> CLASSES = List.of(DimensionsTest.class);

    private GameTests() {
    }

    @SubscribeEvent
    static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry -> forEachTest((name, test) -> registry.register(name, test)));
    }

    @SubscribeEvent
    static void registerTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(EvolutionCraft.id("plain"));
        // Every test gets an empty area of 5 by 5 by 5 blocks. Outside of it the world may stand still.
        // 16 blocks between tests, so that creatures and items from one don't end up in another
        var data = new TestData<>(environment, Level.OVERWORLD, EvolutionCraft.id("empty"),
                200, 1, true, Rotation.NONE, false, 1, 1, false, 16);
        forEachTest((name, test) -> event.registerTest(name,
                new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, name), data)));
    }

    private static void forEachTest(BiConsumer<Identifier, Consumer<GameTestHelper>> action) {
        for (Class<?> type : CLASSES) {
            Stream.of(type.getDeclaredMethods())
                    .filter(method -> List.of(method.getParameterTypes()).equals(List.of(GameTestHelper.class)) && !method.isSynthetic())
                    .forEach(method -> action.accept(name(method), helper -> run(method, helper)));
        }
    }

    private static Identifier name(Method method) {
        String type = method.getDeclaringClass().getSimpleName().replaceFirst("Test$", "");
        return EvolutionCraft.id(snakeCase(type) + "/" + snakeCase(method.getName()));
    }

    private static String snakeCase(String name) {
        return name.replaceAll("(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])", "_").toLowerCase(Locale.ROOT);
    }

    private static void run(Method test, GameTestHelper helper) {
        try {
            test.setAccessible(true);
            test.invoke(null, helper);
        } catch (InvocationTargetException e) {
            throw sneaky(e.getCause());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private static <E extends Throwable> RuntimeException sneaky(Throwable e) throws E {
        throw (E) e;
    }
}
```

Minecraft only keeps the area of a test awake, and its own empty area is a single block. This makes a bigger one:

```bash
python3 - <<'PY'
import gzip
from pathlib import Path

vanilla = gzip.decompress(Path("build/mcsrc/data/minecraft/structure/empty.nbt").read_bytes())
size = b"\x04size\x03\x00\x00\x00\x03"  # a list with the name "size" and three numbers
one, five = (n.to_bytes(4, "big") * 3 for n in (1, 5))
assert vanilla.count(size + one) == 1
area = Path("src/gametest/resources/data/evolutioncraft/structure/empty.nbt")
area.parent.mkdir(parents=True, exist_ok=True)
area.write_bytes(gzip.compress(vanilla.replace(size + one, size + five), mtime=0))
PY
```

- [x] **Step 2: Write the first tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/DimensionsTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import com.mojang.serialization.Lifecycle;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

final class DimensionsTest {
    static void everyWorldTypeHasOnlyTheOverworld(GameTestHelper helper) {
        forEachWorldType(helper, (name, dimensions) ->
                helper.assertValueEqual(dimensions.dimensions().keySet(), Set.of(LevelStem.OVERWORLD), "dimensions of " + name));
        helper.succeed();
    }

    /** Minecraft warns about experimental worlds when they're made and when they're opened. */
    static void noWorldTypeCountsAsExperimental(GameTestHelper helper) {
        var none = new MappedRegistry<>(Registries.LEVEL_STEM, Lifecycle.stable()).freeze();
        forEachWorldType(helper, (name, dimensions) ->
                helper.assertValueEqual(dimensions.bake(none).lifecycle(), Lifecycle.stable(), "lifecycle of " + name));
        helper.succeed();
    }

    private static void forEachWorldType(GameTestHelper helper, BiConsumer<String, WorldDimensions> check) {
        helper.getLevel().registryAccess().lookupOrThrow(Registries.WORLD_PRESET).listElements()
                .filter(preset -> !preset.is(WorldPresets.FLAT_ALL_DIMENSIONS)) // the test server's own world
                .forEach(preset -> check.accept(preset.getRegisteredName(), preset.value().createWorldDimensions()));
    }
}
```

- [x] **Step 3: See the first one fail**

Run: `./gradlew runGameTestServer`
Expected: `1 required tests failed`, namely `evolutioncraft:dimensions/every_world_type_has_only_the_overworld`. The other one still passes, because vanilla's worlds aren't experimental.

- [x] **Step 4: Replace the world types**

These are vanilla's files with everything but the overworld taken out:

```bash
python3 - <<'PY'
import json
from pathlib import Path

vanilla = Path("build/mcsrc/data/minecraft/worldgen/world_preset")
ours = Path("src/main/resources/data/minecraft/worldgen/world_preset")
ours.mkdir(parents=True, exist_ok=True)
for name in ["normal", "flat", "large_biomes", "amplified", "single_biome_surface", "debug_all_block_states"]:
    preset = json.loads((vanilla / f"{name}.json").read_text())
    preset["dimensions"] = {"minecraft:overworld": preset["dimensions"]["minecraft:overworld"]}
    (ours / f"{name}.json").write_text(json.dumps(preset, indent=2) + "\n")
PY
```

`normal.json` then looks like this:

`src/main/resources/data/minecraft/worldgen/world_preset/normal.json`:

```json
{
  "dimensions": {
    "minecraft:overworld": {
      "type": "minecraft:overworld",
      "generator": {
        "type": "minecraft:noise",
        "biome_source": {
          "type": "minecraft:multi_noise",
          "preset": "minecraft:overworld"
        },
        "settings": "minecraft:overworld"
      }
    }
  }
}
```

- [x] **Step 5: See the other one fail instead**

Run: `./gradlew runGameTestServer`
Expected: `1 required tests failed`, namely `evolutioncraft:dimensions/no_world_type_counts_as_experimental`.

- [x] **Step 6: Tell Minecraft that this is on purpose**

`src/main/java/io/github/chabelabela/evolutioncraft/mixin/WorldDimensionsMixin.java`:

```java
package io.github.chabelabela.evolutioncraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.level.levelgen.WorldDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Without a Nether and an End, Minecraft calls a world experimental and warns the player about it. Here every world is like that. */
@Mixin(WorldDimensions.class)
abstract class WorldDimensionsMixin {
    @ModifyExpressionValue(method = "bake", at = @At(value = "INVOKE", target = "Ljava/util/Set;containsAll(Ljava/util/Collection;)Z"))
    private boolean evolutioncraft$overworldIsEnough(boolean hasAllThree) {
        return true;
    }
}
```

`src/main/resources/evolutioncraft.mixins.json`:

```json
{
  "required": true,
  "package": "io.github.chabelabela.evolutioncraft.mixin",
  "compatibilityLevel": "JAVA_25",
  "mixins": [
    "WorldDimensionsMixin"
  ],
  "injectors": {
    "defaultRequire": 1
  }
}
```

`src/main/resources/META-INF/neoforge.mods.toml`:

```diff
@@ -8,4 +8,7 @@
 displayName = "Evolution Craft"
 description = "A tribe grows from the first sharp stone to the stars, in a world where an earlier humanity did it all before."
+
+[[mixins]]
+config = "evolutioncraft.mixins.json"
 
 [[dependencies.evolutioncraft]]
```

- [x] **Step 7: See both pass**

Run: `./gradlew runGameTestServer`
Expected: `All 3 required tests passed`

- [x] **Step 8: Commit**

```bash
git add -A && git commit -m "feat: give new worlds only the overworld"
```

## Task 3: Automatic checks on GitHub

**Files:**
- Create: `.github/workflows/checks.yml`

- [x] **Step 1: Write the workflow**

It runs for every push that changes more than documents, and keeps the built mod for download.

`.github/workflows/checks.yml`:

```yaml
name: Checks

on:
  push:
    paths-ignore: ['**.md']
  workflow_dispatch:

permissions:
  contents: read

concurrency:
  group: checks-${{ github.ref }}
  cancel-in-progress: true

jobs:
  checks:
    runs-on: ubuntu-latest
    timeout-minutes: 20
    steps:
      - uses: actions/checkout@v6
      - uses: actions/setup-java@v5
        with:
          distribution: temurin
          java-version: 25
          cache: gradle
          cache-dependency-path: |
            *.gradle
            gradle.properties
            gradle/wrapper/gradle-wrapper.properties
      - name: Build the mod
        run: ./gradlew build
      - name: Run the tests in the game
        run: ./gradlew runGameTestServer
      - name: Keep the mod, so it can be downloaded and played
        uses: actions/upload-artifact@v7
        with:
          name: evolutioncraft
          path: build/libs/*.jar
      - name: Keep the logs of a failed run
        if: failure()
        uses: actions/upload-artifact@v7
        with:
          name: logs
          path: |
            run/logs
            run/crash-reports
```

- [x] **Step 2: Commit, push and look at the result**

```bash
git add -A && git commit -m "ci: build and test every push"
git push -u origin HEAD
gh api "repos/chabelabela/evolution-craft/actions/runs?per_page=1" --jq '.workflow_runs[0] | {status, conclusion, html_url}'
```

Expected after some minutes: `"status":"completed"` and `"conclusion":"success"`. If it fails, this lists the steps: `gh api repos/chabelabela/evolution-craft/actions/runs/<id>/jobs --jq '.jobs[].steps[] | {name, conclusion}'`

## Task 4: No structures, dungeons, recipes or advancements

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/RemovedFromLandTest.java`, `…/test/RecipesTest.java`
- Create: 52 files in `src/main/resources/data/minecraft/tags/worldgen/biome/has_structure/`
- Create: `src/main/resources/data/evolutioncraft/neoforge/biome_modifier/no_dungeons.json`, `src/main/resources/pack.mcmeta`
- Modify: `…/test/GameTests.java`, `src/main/resources/META-INF/neoforge.mods.toml`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/RemovedFromLandTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;

/** What Minecraft normally puts into the land and we don't want. */
final class RemovedFromLandTest {
    static void noVanillaStructures(GameTestHelper helper) {
        List<String> left = helper.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE).listElements()
                .filter(structure -> structure.value().biomes().size() > 0)
                .map(Holder::getRegisteredName)
                .toList();
        helper.assertValueEqual(left, List.of(), "structures that still appear");
        helper.succeed();
    }

    static void noDungeonsWellsOrInfestedStone(GameTestHelper helper) {
        Set<String> unwanted = Set.of("minecraft:monster_room", "minecraft:monster_room_deep", "minecraft:desert_well", "minecraft:ore_infested");
        Set<String> left = new TreeSet<>();
        helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).listElements()
                .flatMap(biome -> biome.value().getGenerationSettings().features().stream())
                .flatMap(step -> step.stream().map(Holder::getRegisteredName))
                .filter(unwanted::contains)
                .forEach(left::add);
        helper.assertValueEqual(left, Set.of(), "features that still appear");
        helper.succeed();
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/RecipesTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import java.util.List;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

final class RecipesTest {
    static void noVanillaRecipesOrAdvancements(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        for (String folder : List.of("recipe", "advancement")) {
            List<Identifier> files = List.copyOf(server.getResourceManager()
                    .listResources(folder, file -> file.getNamespace().equals("minecraft")).keySet());
            helper.assertValueEqual(files, List.of(), "vanilla files in " + folder);
        }
        helper.succeed();
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -28,5 +28,8 @@
 @EventBusSubscriber(modid = EvolutionCraft.ID)
 final class GameTests {
-    private static final List<Class<?>> CLASSES = List.of(DimensionsTest.class);
+    private static final List<Class<?>> CLASSES = List.of(
+            DimensionsTest.class,
+            RecipesTest.class,
+            RemovedFromLandTest.class);
 
     private GameTests() {
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer`
Expected: `3 required tests failed`: both in `removed_from_land` and `evolutioncraft:recipes/no_vanilla_recipes_or_advancements`.

- [x] **Step 3: Empty the 52 lists that say where structures appear**

```bash
from=build/mcsrc/data/minecraft/tags/worldgen/biome/has_structure
to=src/main/resources/data/minecraft/tags/worldgen/biome/has_structure
mkdir -p $to
for file in $from/*.json; do echo '{"replace": true, "values": []}' >$to/$(basename $file); done
ls $to | wc -l
```

Expected: `52`

- [x] **Step 4: Remove dungeons, desert wells and silverfish stone**

`src/main/resources/data/evolutioncraft/neoforge/biome_modifier/no_dungeons.json`:

```json
{
  "type": "neoforge:remove_features",
  "biomes": {"type": "neoforge:any"},
  "features": ["minecraft:monster_room", "minecraft:monster_room_deep", "minecraft:desert_well", "minecraft:ore_infested"]
}
```

- [x] **Step 5: Filter out vanilla's recipes and advancements**

`src/main/resources/pack.mcmeta`:

```json
{
  "pack": {
    "description": "Evolution Craft",
    "min_format": 104,
    "max_format": [129, 0]
  },
  "filter": {
    "block": [
      {"namespace": "^minecraft$", "path": "^recipe/.*"},
      {"namespace": "^minecraft$", "path": "^advancement/.*"}
    ]
  }
}
```

- [x] **Step 6: See what's left**

Run: `./gradlew runGameTestServer`
Expected: `1 required tests failed`: the recipes. NeoForge brings its own copies of some vanilla files, and the filter only covers packs that load before ours.

- [x] **Step 7: Load after NeoForge**

`src/main/resources/META-INF/neoforge.mods.toml`:

```diff
@@ -16,5 +16,5 @@
 type = "required"
 versionRange = "[${neoforge_version},)"
-ordering = "NONE"
+ordering = "AFTER" # so that the filter in pack.mcmeta also covers NeoForge's own copies of vanilla files
 side = "BOTH"
 
```

- [x] **Step 8: See all pass**

Run: `./gradlew runGameTestServer`
Expected: `All 6 required tests passed`

- [x] **Step 9: Commit**

```bash
git add -A && git commit -m "feat: remove vanilla structures, dungeons, recipes and advancements"
```

## Task 5: No monsters, villagers or fantasy creatures

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/BanishedTest.java`
- Create: `src/main/resources/data/evolutioncraft/tags/entity_type/banished.json`, `…/neoforge/biome_modifier/banish.json`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/world/Banished.java`, `…/mixin/EntityTypeMixin.java`
- Modify: `…/test/GameTests.java`, `src/main/resources/evolutioncraft.mixins.json`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/BanishedTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.Banished;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTraderSpawner;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ModifyCustomSpawnersEvent;

final class BanishedTest {
    /** The ocelot is a real animal, although Minecraft spawns it like a monster. */
    static void everyMonsterIsBanishedButNotTheOcelot(GameTestHelper helper) {
        List<EntityType<?>> missing = BuiltInRegistries.ENTITY_TYPE.stream()
                .filter(type -> type.getCategory() == MobCategory.MONSTER && !Banished.isBanished(type))
                .toList();
        helper.assertValueEqual(missing, List.of(), "monsters that aren't banished");
        helper.assertTrue(!Banished.isBanished(EntityTypes.OCELOT), "The ocelot is banished");
        helper.succeed();
    }

    static void biomesDontSpawnThem(GameTestHelper helper) {
        Map<String, Set<String>> found = new TreeMap<>();
        helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).listElements().forEach(biome -> {
            MobSpawnSettings spawns = biome.value().getAttributes().applyModifier(EnvironmentAttributes.NATURAL_MOB_SPAWNS, MobSpawnSettings.EMPTY);
            for (MobCategory category : MobCategory.values()) {
                spawns.getMobsToSpawn(category).unwrap().forEach(entry -> {
                    EntityType<?> type = entry.value().type();
                    if (Banished.isBanished(type)) {
                        found.computeIfAbsent(biome.key().identifier().getPath(), key -> new TreeSet<>()).add(type.toShortString());
                    }
                });
            }
        });
        helper.assertValueEqual(found, Map.of(), "banished creatures in biomes");
        helper.succeed();
    }

    static void theSpawnersThatDontNeedBiomesAreOff(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<CustomSpawner> spawners = new ArrayList<>(List.of(new PhantomSpawner(), new PatrolSpawner(), new CatSpawner(),
                new VillageSiege(), new WanderingTraderSpawner(level.getServer().getDataStorage())));
        NeoForge.EVENT_BUS.post(new ModifyCustomSpawnersEvent(level, spawners));
        helper.assertValueEqual(spawners, List.of(), "spawners that still run");
        helper.succeed();
    }

    static void onlyTheWaysSomeoneAsksForWork(GameTestHelper helper) {
        for (EntitySpawnReason reason : EntitySpawnReason.values()) {
            boolean allowed = switch (reason) {
                case COMMAND, SPAWN_ITEM_USE, DISPENSER, BUCKET, STRUCTURE, LOAD, DIMENSION_TRAVEL -> true;
                default -> false;
            };
            helper.assertValueEqual(EntityTypes.VILLAGER.create(helper.getLevel(), reason) != null, allowed, "villager by " + reason);
            helper.assertTrue(EntityTypes.COW.create(helper.getLevel(), reason) != null, "no cow by " + reason);
        }
        helper.succeed();
    }

    static void lightningLeavesAPigAPig(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        Pig pig = helper.spawn(EntityTypes.PIG, pos, EntitySpawnReason.COMMAND);
        helper.spawn(EntityTypes.LIGHTNING_BOLT, pos, EntitySpawnReason.TRIGGERED);
        helper.succeedWhen(() -> {
            helper.assertTrue(pig.isAlive(), "The pig turned into something else");
            helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "The lightning hasn't struck the pig");
        });
    }

    static void aSnowGolemCantBeBuilt(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 1, 1), Blocks.SNOW_BLOCK);
        helper.setBlock(new BlockPos(1, 2, 1), Blocks.SNOW_BLOCK);
        helper.setBlock(new BlockPos(1, 3, 1), Blocks.CARVED_PUMPKIN);
        helper.runAfterDelay(5, () -> {
            helper.assertEntitiesPresent(EntityTypes.SNOW_GOLEM, new BlockPos(1, 1, 1), 0, 3);
            helper.assertBlockPresent(Blocks.CARVED_PUMPKIN, new BlockPos(1, 3, 1));
            helper.succeed();
        });
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -29,4 +29,5 @@
 final class GameTests {
     private static final List<Class<?>> CLASSES = List.of(
+            BanishedTest.class,
             DimensionsTest.class,
             RecipesTest.class,
```

- [x] **Step 2: See that they don't compile yet**

Run: `./gradlew runGameTestServer`
Expected: `error: cannot find symbol` for `Banished`

- [x] **Step 3: Write the list, and the class that uses it**

`src/main/resources/data/evolutioncraft/tags/entity_type/banished.json`:

```json
{
  "values": [
    "minecraft:blaze", "minecraft:bogged", "minecraft:breeze", "minecraft:camel_husk", "minecraft:cave_spider",
    "minecraft:creaking", "minecraft:creeper", "minecraft:drowned", "minecraft:elder_guardian", "minecraft:enderman",
    "minecraft:endermite", "minecraft:ender_dragon", "minecraft:evoker", "minecraft:frostbite", "minecraft:ghast",
    "minecraft:giant", "minecraft:guardian", "minecraft:hoglin", "minecraft:husk", "minecraft:illusioner",
    "minecraft:magma_cube", "minecraft:parched", "minecraft:phantom", "minecraft:piglin", "minecraft:piglin_brute",
    "minecraft:pillager", "minecraft:ravager", "minecraft:shulker", "minecraft:silverfish", "minecraft:skeleton",
    "minecraft:slime", "minecraft:spider", "minecraft:stray", "minecraft:sulfur_cube", "minecraft:vex",
    "minecraft:vindicator", "minecraft:warden", "minecraft:witch", "minecraft:wither", "minecraft:wither_skeleton",
    "minecraft:zoglin", "minecraft:zombie", "minecraft:zombie_horse", "minecraft:zombie_nautilus", "minecraft:zombie_villager",
    "minecraft:zombified_piglin",

    "minecraft:allay", "minecraft:happy_ghast", "minecraft:mooshroom", "minecraft:glow_squid", "minecraft:sniffer",
    "minecraft:strider", "minecraft:skeleton_horse", "minecraft:trader_llama", "minecraft:wandering_trader", "minecraft:villager",
    "minecraft:iron_golem", "minecraft:snow_golem", "minecraft:copper_golem"
  ]
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/world/Banished.java`:

```java
package io.github.chabelabela.evolutioncraft.world;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTraderSpawner;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ModifyCustomSpawnersEvent;

/**
 * Creatures that don't belong in a realistic world. Biomes don't spawn them (biome modifier "banish"), the spawners
 * that work without biomes are gone, and {@link #keepsOut} catches every other way one could appear.
 */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class Banished {
    private static final TagKey<EntityType<?>> TAG = TagKey.create(Registries.ENTITY_TYPE, EvolutionCraft.id("banished"));

    /** Someone asked for the creature, or it exists already and is only loaded or moved. */
    private static final Set<EntitySpawnReason> ALLOWED = EnumSet.of(
            EntitySpawnReason.COMMAND,
            EntitySpawnReason.SPAWN_ITEM_USE,
            EntitySpawnReason.DISPENSER,
            EntitySpawnReason.BUCKET,
            EntitySpawnReason.STRUCTURE,
            EntitySpawnReason.LOAD,
            EntitySpawnReason.DIMENSION_TRAVEL);

    private Banished() {
    }

    /** Asked by EntityTypeMixin whenever the game is about to create any entity. */
    public static boolean keepsOut(EntityType<?> type, EntitySpawnRequest request) {
        return !request.ignoreChecks() && !ALLOWED.contains(request.reason()) && isBanished(type);
    }

    public static boolean isBanished(EntityType<?> type) {
        return BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type).is(TAG);
    }

    @SubscribeEvent
    static void removeSpawners(ModifyCustomSpawnersEvent event) {
        event.getCustomSpawners().removeIf(spawner -> spawner instanceof PhantomSpawner
                || spawner instanceof PatrolSpawner
                || spawner instanceof CatSpawner
                || spawner instanceof VillageSiege
                || spawner instanceof WanderingTraderSpawner);
    }
}
```

- [x] **Step 4: See what still gets in**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:banished/*'`
Expected: `4 required tests failed`: biomes, the ways in, the pig and the snow golem. The list and the spawners are done.

- [x] **Step 5: Take them out of the biomes, and stop every other way**

`src/main/resources/data/evolutioncraft/neoforge/biome_modifier/banish.json`:

```json
{
  "type": "neoforge:remove_spawns",
  "biomes": {"type": "neoforge:any"},
  "entity_types": "#evolutioncraft:banished"
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/mixin/EntityTypeMixin.java`:

```java
package io.github.chabelabela.evolutioncraft.mixin;

import io.github.chabelabela.evolutioncraft.world.Banished;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Every new entity comes from this one method. It may return null (vanilla does that for monsters on peaceful),
 * so everything that calls it already copes with getting nothing.
 */
@Mixin(EntityType.class)
abstract class EntityTypeMixin {
    @Inject(
            method = "create(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/EntitySpawnRequest;)Lnet/minecraft/world/entity/Entity;",
            at = @At("HEAD"),
            cancellable = true)
    private void evolutioncraft$keepBanishedOut(Level level, EntitySpawnRequest request, CallbackInfoReturnable<Entity> result) {
        if (Banished.keepsOut((EntityType<?>) (Object) this, request)) {
            result.setReturnValue(null);
        }
    }
}
```

`src/main/resources/evolutioncraft.mixins.json`:

```diff
@@ -4,4 +4,5 @@
   "compatibilityLevel": "JAVA_25",
   "mixins": [
+    "EntityTypeMixin",
     "WorldDimensionsMixin"
   ],
```

- [x] **Step 6: See all pass**

Run: `./gradlew runGameTestServer`
Expected: `All 12 required tests passed`

- [x] **Step 7: Commit**

```bash
git add -A && git commit -m "feat: keep monsters, villagers and fantasy creatures out"
```

## Task 6: No experience

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/NoExperienceTest.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/world/NoExperience.java`, `…/mixin/MultiPlayerGameModeMixin.java`
- Modify: `…/test/GameTests.java`, `src/main/resources/evolutioncraft.mixins.json`

- [x] **Step 1: Write the test**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/NoExperienceTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.Vec3;

final class NoExperienceTest {
    static void orbsNeverAppear(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        ExperienceOrb.award(helper.getLevel(), Vec3.atCenterOf(helper.absolutePos(pos)), 100);
        helper.runAfterDelay(2, () -> {
            helper.assertEntitiesPresent(EntityTypes.EXPERIENCE_ORB, pos, 0, 3);
            helper.succeed();
        });
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -31,4 +31,5 @@
             BanishedTest.class,
             DimensionsTest.class,
+            NoExperienceTest.class,
             RecipesTest.class,
             RemovedFromLandTest.class);
```

- [x] **Step 2: See it fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:no_experience/*'`
Expected: `1 required tests failed`

- [x] **Step 3: Stop the orbs**

`src/main/java/io/github/chabelabela/evolutioncraft/world/NoExperience.java`:

```java
package io.github.chabelabela.evolutioncraft.world;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.world.entity.ExperienceOrb;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** Mobs, blocks, breeding, fishing and bottles all give experience as orbs, so without orbs there's none. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class NoExperience {
    private NoExperience() {
    }

    @SubscribeEvent
    static void keepOrbsOut(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ExperienceOrb) {
            event.setCanceled(true);
        }
    }
}
```

- [x] **Step 4: See it pass**

Run: `./gradlew runGameTestServer`
Expected: `All 13 required tests passed`

- [x] **Step 5: Hide the bar and the level number**

Tests in the game can't see the screen. Task 13 checks this with a picture.

`src/main/java/io/github/chabelabela/evolutioncraft/mixin/MultiPlayerGameModeMixin.java`:

```java
package io.github.chabelabela.evolutioncraft.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Only the HUD asks this, to decide whether to draw the experience bar and the level. The other bars stay as they are. */
@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin {
    @Inject(method = "hasExperience", at = @At("HEAD"), cancellable = true)
    private void evolutioncraft$hideExperience(CallbackInfoReturnable<Boolean> result) {
        result.setReturnValue(false);
    }
}
```

`src/main/resources/evolutioncraft.mixins.json`:

```diff
@@ -7,4 +7,7 @@
     "WorldDimensionsMixin"
   ],
+  "client": [
+    "MultiPlayerGameModeMixin"
+  ],
   "injectors": {
     "defaultRequire": 1
```

- [x] **Step 6: See that it still builds, then commit**

```bash
./gradlew build && git add -A && git commit -m "feat: remove experience"
```

Expected: `BUILD SUCCESSFUL`

## Task 7: What bare hands can't break

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/NeedsToolTest.java`
- Create: `src/main/resources/data/evolutioncraft/tags/block/needs_tool.json`, `src/main/java/io/github/chabelabela/evolutioncraft/world/NeedsTool.java`
- Modify: `…/test/GameTests.java`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/NeedsToolTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.NeedsTool;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

final class NeedsToolTest {
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    static void treesStoneAndOreDontBreakByHand(GameTestHelper helper) {
        for (Block block : List.of(Blocks.OAK_LOG, Blocks.STONE, Blocks.SANDSTONE, Blocks.COAL_ORE, Blocks.DEEPSLATE_IRON_ORE)) {
            helper.assertValueEqual(progress(helper, block, Items.AIR), 0.0F, block + " by hand");
            helper.assertValueEqual(progress(helper, block, Items.STICK), 0.0F, block + " with a stick");
        }
        helper.succeed();
    }

    static void theRightToolBreaksThem(GameTestHelper helper) {
        helper.assertTrue(progress(helper, Blocks.OAK_LOG, Items.STONE_AXE) > 0, "An axe doesn't break a log");
        helper.assertTrue(progress(helper, Blocks.STONE, Items.STONE_PICKAXE) > 0, "A pickaxe doesn't break stone");
        helper.assertValueEqual(progress(helper, Blocks.STONE, Items.STONE_AXE), 0.0F, "stone with an axe");
        helper.succeed();
    }

    static void earthPlantsAndIceBreakByHand(GameTestHelper helper) {
        for (Block block : List.of(Blocks.DIRT, Blocks.SAND, Blocks.GRAVEL, Blocks.CLAY, Blocks.OAK_LEAVES, Blocks.SHORT_GRASS, Blocks.ICE)) {
            helper.assertTrue(progress(helper, block, Items.AIR) > 0, block + " doesn't break by hand");
        }
        helper.succeed();
    }

    /** The speed is divided by the hardness, so speed 0 on a block without hardness would give NaN and never break it. */
    static void everyBlockGivesARealNumber(GameTestHelper helper) {
        List<Block> broken = BuiltInRegistries.BLOCK.stream()
                .filter(block -> block.defaultBlockState().is(NeedsTool.TAG) && Float.isNaN(progress(helper, block, Items.AIR)))
                .toList();
        helper.assertValueEqual(broken, List.of(), "blocks without a number");
        helper.succeed();
    }

    private static float progress(GameTestHelper helper, Block block, Item tool) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setSelectedItem(new ItemStack(tool));
        BlockState state = block.defaultBlockState();
        return state.getDestroyProgress(player, helper.getLevel(), helper.absolutePos(POS));
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -31,4 +31,5 @@
             BanishedTest.class,
             DimensionsTest.class,
+            NeedsToolTest.class,
             NoExperienceTest.class,
             RecipesTest.class,
```

- [x] **Step 2: See that they don't compile yet**

Run: `./gradlew runGameTestServer`
Expected: `error: cannot find symbol` for `NeedsTool`

- [x] **Step 3: Write the rule**

Vanilla's pickaxe list covers stone and ore. Ice is on it too, but a hand can break ice.

`src/main/resources/data/evolutioncraft/tags/block/needs_tool.json`:

```json
{
  "values": ["#minecraft:logs", "#minecraft:mineable/pickaxe"],
  "remove": ["#minecraft:ice", "minecraft:ice_crystal", "minecraft:icicle"]
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/world/NeedsTool.java`:

```java
package io.github.chabelabela.evolutioncraft.world;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Trees, stone and ore don't break by hand, or with a tool that isn't made for them. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class NeedsTool {
    public static final TagKey<Block> TAG = TagKey.create(Registries.BLOCK, EvolutionCraft.id("needs_tool"));

    private NeedsTool() {
    }

    @SubscribeEvent
    static void stopBareHands(PlayerEvent.BreakSpeed event) {
        BlockState state = event.getState();
        Player player = event.getEntity();
        // Blocks without hardness, like dead coral, break at a touch. Speed 0 would make them unbreakable (0 / 0)
        if (state.is(TAG) && state.getDestroySpeed(player.level(), event.getPosition().orElse(BlockPos.ZERO)) > 0.0F) {
            // A tool that isn't made for the block works at speed 1, like a hand
            if (player.getMainHandItem().getDestroySpeed(state) <= 1.0F) {
                event.setNewSpeed(0.0F);
            }
        }
    }
}
```

- [x] **Step 4: See all pass**

Run: `./gradlew runGameTestServer`
Expected: `All 17 required tests passed`

- [x] **Step 5: Commit**

```bash
git add -A && git commit -m "feat: stop bare hands from breaking trees, stone and ore"
```

## Task 8: Where a new world starts

**Files:**
- Create: `src/gametest/resources/data/minecraft/worldgen/world_preset/flat_all_dimensions.json`
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/Wild.java`, `…/test/StartingLandTest.java`
- Create: `src/main/resources/data/evolutioncraft/tags/worldgen/biome/starting_land.json`, `src/main/java/io/github/chabelabela/evolutioncraft/world/StartingLand.java`
- Modify: `…/test/GameTests.java`

- [x] **Step 1: Give the test server some real land**

The test server's own world is a flat desert. This file replaces its world type and adds the dimension `evolutioncraft:wild` with normal land. It's part of the tests, so players never get it.

`src/gametest/resources/data/minecraft/worldgen/world_preset/flat_all_dimensions.json`:

```json
{
  "dimensions": {
    "minecraft:overworld": {
      "type": "minecraft:overworld",
      "generator": {
        "type": "minecraft:flat",
        "settings": {
          "biome": "minecraft:desert",
          "features": false,
          "lakes": false,
          "layers": [{"block": "minecraft:bedrock", "height": 1}, {"block": "minecraft:sandstone", "height": 67}]
        }
      }
    },
    "evolutioncraft:wild": {
      "type": "minecraft:overworld",
      "generator": {
        "type": "minecraft:noise",
        "biome_source": {"type": "minecraft:multi_noise", "preset": "minecraft:overworld"},
        "settings": "minecraft:overworld"
      }
    }
  }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/Wild.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import com.mojang.datafixers.util.Pair;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

/** A second dimension that only exists in tests, with the same land as a normal world (always the same seed). */
final class Wild {
    private static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, EvolutionCraft.id("wild"));

    private Wild() {
    }

    static ServerLevel level(GameTestHelper helper) {
        return helper.getLevel().getServer().getLevel(KEY);
    }

    static BlockPos nearest(ServerLevel wild, Predicate<Holder<Biome>> biome) {
        Pair<BlockPos, Holder<Biome>> found = wild.findClosestBiome3d(biome, new BlockPos(0, 63, 0), 6400, 32, 64);
        if (found == null) {
            throw new IllegalStateException("No such biome within 6400 blocks");
        }
        return found.getFirst();
    }

    /** The first free block above the ground of every column in the chunks around a place. */
    static Stream<BlockPos> ground(ServerLevel wild, BlockPos center, int chunkRadius) {
        return ChunkPos.rangeClosed(ChunkPos.containing(center), chunkRadius).flatMap(chunk -> {
            wild.getChunk(chunk.x(), chunk.z());
            return BlockPos.betweenClosedStream(chunk.getMinBlockX(), 0, chunk.getMinBlockZ(), chunk.getMaxBlockX(), 0, chunk.getMaxBlockZ())
                    .map(column -> wild.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column).immutable());
        });
    }
}
```

- [x] **Step 2: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/StartingLandTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.StartingLand;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ServerLevelData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

final class StartingLandTest {
    static void aNewWorldStartsInLivableLand(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        ServerLevelData data = wild.getServer().getWorldData().overworldData();
        var event = NeoForge.EVENT_BUS.post(new LevelEvent.CreateSpawnPosition(wild, data));
        helper.assertTrue(event.isCanceled(), "Minecraft still chooses the spawn itself");

        assertClearing(helper, wild, data.getRespawnData().pos());
        helper.assertValueEqual(wild.getGameRules().get(GameRules.RESPAWN_RADIUS), 0, "spread of the players around the spawn");
        helper.succeed();
    }

    /** Most ground in a forest is under trees, so here it really has to search. */
    static void inAForestItFindsAClearing(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        BlockPos forest = Wild.nearest(wild, biome -> biome.is(Biomes.BIRCH_FOREST));
        for (int spot = 0; spot < 9; spot++) {
            BlockPos center = forest.offset((spot % 3 - 1) * 24, 0, (spot / 3 - 1) * 24);
            assertClearing(helper, wild, StartingLand.findClearing(wild, center).orElseThrow());
        }
        helper.succeed();
    }

    static void withoutStartingLandMinecraftChooses(GameTestHelper helper) {
        helper.assertValueEqual(StartingLand.find(helper.getLevel()), Optional.empty(), "start in a world that is all desert");
        helper.succeed();
    }

    private static void assertClearing(GameTestHelper helper, ServerLevel wild, BlockPos start) {
        helper.assertTrue(wild.getBiome(start).is(StartingLand.TAG), "The start is in " + wild.getBiome(start).getRegisteredName());
        for (BlockPos column : BlockPos.betweenClosed(start.offset(-2, 0, -2), start.offset(2, 0, 2))) {
            wild.getChunk(column);
            BlockPos top = wild.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
            helper.assertTrue(Math.abs(top.getY() - start.getY()) <= 1, "Something high at " + top.toShortString());
            helper.assertTrue(wild.getBlockState(top.below()).is(BlockTags.SUBSTRATE_OVERWORLD), "No earth at " + top.toShortString());
        }
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -34,5 +34,6 @@
             NoExperienceTest.class,
             RecipesTest.class,
-            RemovedFromLandTest.class);
+            RemovedFromLandTest.class,
+            StartingLandTest.class);
 
     private GameTests() {
```

- [x] **Step 3: See that they don't compile yet**

Run: `./gradlew runGameTestServer`
Expected: `error: cannot find symbol` for `StartingLand`

- [x] **Step 4: Write the list of lands and the search**

`src/main/resources/data/evolutioncraft/tags/worldgen/biome/starting_land.json`:

```json
{
  "values": [
    "minecraft:plains",
    "minecraft:sunflower_plains",
    "minecraft:forest",
    "minecraft:flower_forest",
    "minecraft:birch_forest",
    "minecraft:meadow",
    "minecraft:savanna"
  ]
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/world/StartingLand.java`:

```java
package io.github.chabelabela.evolutioncraft.world;

import com.mojang.datafixers.util.Pair;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;

/** New worlds start on open ground in the nearest land where someone without anything can live. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class StartingLand {
    public static final TagKey<Biome> TAG = TagKey.create(Registries.BIOME, EvolutionCraft.id("starting_land"));

    /** How far to look for the land, and then for open ground in it. The first is what /locate uses. */
    private static final int LAND_RADIUS = 6400;
    private static final int GROUND_RADIUS = 64;

    private StartingLand() {
    }

    @SubscribeEvent
    static void moveWorldSpawn(LevelEvent.CreateSpawnPosition event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        find(level).ifPresent(ground -> {
            event.getSettings().setSpawn(LevelData.RespawnData.of(level.dimension(), ground, 0.0F, 0.0F));
            // By default Minecraft spreads players over 10 blocks around the spawn, and also puts them on treetops
            GameRules rules = level.getGameRules();
            if (rules.get(GameRules.RESPAWN_RADIUS).equals(GameRules.RESPAWN_RADIUS.defaultValue())) {
                rules.set(GameRules.RESPAWN_RADIUS, 0, level.getServer());
            }
            event.setCanceled(true);
        });
    }

    /** Empty if there's no such land, for example in a world with only one biome. The game then chooses by itself. */
    public static Optional<BlockPos> find(ServerLevel level) {
        ServerChunkCache chunks = level.getChunkSource();
        BlockPos origin = chunks.getGenerator().getOrigin(chunks.randomState()).getMiddleBlockPosition(level.getSeaLevel());
        Pair<BlockPos, Holder<Biome>> land = level.findClosestBiome3d(biome -> biome.is(TAG), origin, LAND_RADIUS, 32, 64);
        return land == null ? Optional.empty() : findClearing(level, land.getFirst());
    }

    /** The nearest clearing. If there's none, the nearest open ground has to do. */
    public static Optional<BlockPos> findClearing(ServerLevel level, BlockPos center) {
        BlockPos firstOpenGround = null;
        for (BlockPos column : BlockPos.spiralAround(center, GROUND_RADIUS, Direction.EAST, Direction.SOUTH)) {
            BlockPos top = top(level, column);
            if (isOpenGround(level, top)) {
                if (isClearing(level, top)) {
                    return Optional.of(top);
                }
                if (firstOpenGround == null) {
                    firstOpenGround = top;
                }
            }
        }
        return Optional.ofNullable(firstOpenGround);
    }

    /** Open ground two blocks around as well, so that nobody wakes up with their face in the leaves. */
    private static boolean isClearing(ServerLevel level, BlockPos center) {
        for (BlockPos column : BlockPos.betweenClosed(center.offset(-2, 0, -2), center.offset(2, 0, 2))) {
            BlockPos top = top(level, column);
            if (Math.abs(top.getY() - center.getY()) > 1 || !isOpenGround(level, top)) {
                return false;
            }
        }
        return true;
    }

    private static BlockPos top(ServerLevel level, BlockPos column) {
        level.getChunk(column); // makes the land if it isn't there yet. Asking for the height alone doesn't
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
    }

    /** Leaves, water and trunks count for the height, so earth directly below means that nothing is above. */
    private static boolean isOpenGround(ServerLevel level, BlockPos top) {
        return level.getBlockState(top.below()).is(BlockTags.SUBSTRATE_OVERWORLD) && level.getBiome(top).is(TAG);
    }
}
```

- [x] **Step 5: See all pass**

Run: `./gradlew runGameTestServer`
Expected: `All 20 required tests passed`

- [x] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: start new worlds in a clearing in livable land"
```

## Task 9: Things that lie on the ground

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/LyingBlockTest.java`, `…/test/ContentTest.java`
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/world/LyingBlock.java`, `…/world/WorldContent.java`
- Create: `tools/art.py`, and with it the blockstates, models, item models and textures
- Create: `src/main/resources/assets/evolutioncraft/lang/en_us.json`
- Create: four files in `src/main/resources/data/evolutioncraft/loot_table/blocks/`
- Modify: `src/main/java/io/github/chabelabela/evolutioncraft/EvolutionCraft.java`, `…/test/GameTests.java`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/LyingBlockTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.LyingBlock;
import io.github.chabelabela.evolutioncraft.world.WorldContent;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class LyingBlockTest {
    private static final BlockPos GROUND = new BlockPos(1, 1, 1);
    private static final BlockPos POS = GROUND.above();
    private static final Map<Supplier<LyingBlock>, Supplier<Item>> ITEMS = Map.of(
            WorldContent.LOOSE_STONE, WorldContent.LOOSE_STONE_ITEM,
            WorldContent.LOOSE_FLINT, () -> Items.FLINT,
            WorldContent.FALLEN_BRANCH, () -> Items.STICK,
            WorldContent.RED_OCHRE, WorldContent.RED_OCHRE_ITEM);

    static void aRightClickPicksThemUp(GameTestHelper helper) {
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        ITEMS.forEach((block, item) -> {
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            helper.setBlock(POS, block.get());
            helper.useBlock(POS, player);
            helper.assertBlockPresent(Blocks.AIR, POS);
            int count = player.getInventory().countItem(item.get());
            boolean right = count == 1 || count == 2 && block == WorldContent.FALLEN_BRANCH;
            helper.assertTrue(right, block.get() + " gave " + count + " of " + item.get());
        });
        helper.succeed();
    }

    static void withFullPocketsTheyDropAtYourFeet(GameTestHelper helper) {
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        helper.setBlock(POS, WorldContent.LOOSE_STONE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            player.getInventory().setItem(slot, new ItemStack(Items.DIRT, 64));
        }
        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(POS)));
        helper.useBlock(POS, player);
        helper.assertBlockPresent(Blocks.AIR, POS); // the same click mustn't put down the dirt in the player's hand
        helper.succeedWhen(() -> helper.assertItemEntityPresent(WorldContent.LOOSE_STONE_ITEM.get(), POS, 3));
    }

    static void theyFallWhenTheGroundGoes(GameTestHelper helper) {
        helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
        helper.setBlock(POS, WorldContent.LOOSE_FLINT.get());
        helper.setBlock(GROUND, Blocks.AIR);
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.AIR, POS);
            helper.assertItemEntityPresent(Items.FLINT, POS, 3);
        });
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/ContentTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Things that are easy to forget when adding a block or an item. */
final class ContentTest {
    static void everythingHasAName(GameTestHelper helper) throws IOException {
        JsonObject names;
        try (var file = ContentTest.class.getResourceAsStream("/assets/evolutioncraft/lang/en_us.json")) {
            names = JsonParser.parseReader(new InputStreamReader(file, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        List<String> missing = Stream.concat(
                        ours(BuiltInRegistries.BLOCK.listElements()).map(block -> block.value().getDescriptionId()),
                        ours(BuiltInRegistries.ITEM.listElements()).map(item -> item.value().getDescriptionId()))
                .filter(key -> !names.has(key))
                .toList();
        helper.assertValueEqual(missing, List.of(), "names missing in en_us.json");
        helper.succeed();
    }

    static void everythingHasAModel(GameTestHelper helper) {
        List<String> missing = Stream.concat(
                        ours(BuiltInRegistries.BLOCK.listElements()).map(block -> "blockstates/" + block.key().identifier().getPath()),
                        ours(BuiltInRegistries.ITEM.listElements()).map(item -> "items/" + item.key().identifier().getPath()))
                .filter(file -> ContentTest.class.getResource("/assets/evolutioncraft/" + file + ".json") == null)
                .toList();
        helper.assertValueEqual(missing, List.of(), "missing model files");
        helper.succeed();
    }

    static void everyBlockDropsSomething(GameTestHelper helper) {
        List<Block> without = ours(BuiltInRegistries.BLOCK.listElements())
                .map(Holder.Reference::value)
                .filter(block -> Block.getDrops(block.defaultBlockState(), helper.getLevel(), helper.absolutePos(BlockPos.ZERO), null, null, ItemStack.EMPTY).isEmpty())
                .toList();
        helper.assertValueEqual(without, List.of(), "blocks that drop nothing");
        helper.succeed();
    }

    private static <T> Stream<Holder.Reference<T>> ours(Stream<Holder.Reference<T>> all) {
        return all.filter(entry -> entry.key().identifier().getNamespace().equals(EvolutionCraft.ID));
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -30,5 +30,7 @@
     private static final List<Class<?>> CLASSES = List.of(
             BanishedTest.class,
+            ContentTest.class,
             DimensionsTest.class,
+            LyingBlockTest.class,
             NeedsToolTest.class,
             NoExperienceTest.class,
```

- [x] **Step 2: See that they don't compile yet**

Run: `./gradlew runGameTestServer`
Expected: `error: cannot find symbol` for `WorldContent`

- [x] **Step 3: Write the block and register the four things**

`src/main/java/io/github/chabelabela/evolutioncraft/world/LyingBlock.java`:

```java
package io.github.chabelabela.evolutioncraft.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Something small that lies on the ground. A right-click picks it up: whatever its loot table gives goes into the inventory. */
public class LyingBlock extends Block {
    private final VoxelShape shape;

    public LyingBlock(Properties properties, VoxelShape shape) {
        super(properties);
        this.shape = shape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shape.move(state.getOffset(pos));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel) {
            for (ItemStack stack : getDrops(state, serverLevel, pos, null, player, ItemStack.EMPTY)) {
                player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
            }
            serverLevel.removeBlock(pos, false);
            serverLevel.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.0F + serverLevel.getRandom().nextFloat());
            serverLevel.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state));
        }
        return InteractionResult.SUCCESS;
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

`src/main/java/io/github/chabelabela/evolutioncraft/world/WorldContent.java`:

```java
package io.github.chabelabela.evolutioncraft.world;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Everything the world part registers. */
public final class WorldContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EvolutionCraft.ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);

    // Not block items: later, right-clicking with them does other things than putting them back down
    public static final DeferredItem<Item> LOOSE_STONE_ITEM = ITEMS.registerSimpleItem("loose_stone");
    public static final DeferredItem<Item> RED_OCHRE_ITEM = ITEMS.registerSimpleItem("red_ochre");

    public static final DeferredBlock<LyingBlock> LOOSE_STONE = lying("loose_stone", MapColor.STONE, BlockSoundSets.STONE, Block.column(7, 0, 3));
    public static final DeferredBlock<LyingBlock> LOOSE_FLINT = lying("loose_flint", MapColor.COLOR_GRAY, BlockSoundSets.STONE, Block.column(6, 0, 2));
    public static final DeferredBlock<LyingBlock> FALLEN_BRANCH = lying("fallen_branch", MapColor.WOOD, BlockSoundSets.WOOD, Block.column(12, 0, 2));
    public static final DeferredBlock<LyingBlock> RED_OCHRE = lying("red_ochre", MapColor.COLOR_RED, BlockSoundSets.GRAVEL, Block.column(7, 0, 3));

    private WorldContent() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }

    private static DeferredBlock<LyingBlock> lying(String name, MapColor color, ResourceKey<BlockSoundSet> sounds, VoxelShape shape) {
        return BLOCKS.registerBlock(name, properties -> new LyingBlock(properties, shape), () -> BlockBehaviour.Properties.of()
                .mapColor(color)
                .sound(sounds)
                .noCollision()
                .instabreak()
                .offsetType(OffsetType.XZ)
                .pushReaction(PushReaction.POPPED));
    }
}
```

The creative page needs its registry, so the main class grows:

`src/main/java/io/github/chabelabela/evolutioncraft/EvolutionCraft.java`:

```diff
@@ -1,6 +1,13 @@
 package io.github.chabelabela.evolutioncraft;
 
+import io.github.chabelabela.evolutioncraft.world.WorldContent;
+import net.minecraft.core.registries.BuiltInRegistries;
+import net.minecraft.core.registries.Registries;
+import net.minecraft.network.chat.Component;
 import net.minecraft.resources.Identifier;
+import net.minecraft.world.item.CreativeModeTab;
+import net.neoforged.bus.api.IEventBus;
 import net.neoforged.fml.common.Mod;
+import net.neoforged.neoforge.registries.DeferredRegister;
 
 @Mod(EvolutionCraft.ID)
@@ -8,6 +15,28 @@
     public static final String ID = "evolutioncraft";
 
+    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
+
+    static {
+        TABS.register("everything", EvolutionCraft::tabWithEverything);
+    }
+
+    public EvolutionCraft(IEventBus modBus) {
+        WorldContent.register(modBus);
+        TABS.register(modBus);
+    }
+
     public static Identifier id(String path) {
         return Identifier.fromNamespaceAndPath(ID, path);
     }
+
+    /** The mod's page in the creative menu. It finds all our items by itself, so new ones don't have to be added here. */
+    private static CreativeModeTab tabWithEverything() {
+        return CreativeModeTab.builder()
+                .title(Component.translatable("itemGroup.evolutioncraft"))
+                .icon(WorldContent.LOOSE_STONE_ITEM::toStack)
+                .displayItems((parameters, output) -> BuiltInRegistries.ITEM.stream()
+                        .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(ID))
+                        .forEach(output::accept))
+                .build();
+    }
 }
```

- [x] **Step 4: See what's missing**

Run: `./gradlew runGameTestServer`
Expected: `6 required tests failed`: picking up, dropping and falling give nothing without loot, and names, models and drops are missing.

- [x] **Step 5: Say what they give**

`src/main/resources/data/evolutioncraft/loot_table/blocks/loose_stone.json`:

```json
{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [{"type": "minecraft:item", "name": "evolutioncraft:loose_stone"}],
      "condition": {"type": "minecraft:survives_explosion"}
    }
  ],
  "random_sequence": "evolutioncraft:blocks/loose_stone"
}
```

`src/main/resources/data/evolutioncraft/loot_table/blocks/loose_flint.json`:

```json
{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [{"type": "minecraft:item", "name": "minecraft:flint"}],
      "condition": {"type": "minecraft:survives_explosion"}
    }
  ],
  "random_sequence": "evolutioncraft:blocks/loose_flint"
}
```

`src/main/resources/data/evolutioncraft/loot_table/blocks/fallen_branch.json`:

```json
{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [
        {
          "type": "minecraft:item",
          "name": "minecraft:stick",
          "modifier": [{"type": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 2}}]
        }
      ],
      "condition": {"type": "minecraft:survives_explosion"}
    }
  ],
  "random_sequence": "evolutioncraft:blocks/fallen_branch"
}
```

`src/main/resources/data/evolutioncraft/loot_table/blocks/red_ochre.json`:

```json
{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [{"type": "minecraft:item", "name": "evolutioncraft:red_ochre"}],
      "condition": {"type": "minecraft:survives_explosion"}
    }
  ],
  "random_sequence": "evolutioncraft:blocks/red_ochre"
}
```

- [x] **Step 6: Name them**

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```json
{
  "itemGroup.evolutioncraft": "Evolution Craft",
  "block.evolutioncraft.fallen_branch": "Fallen Branch",
  "block.evolutioncraft.loose_flint": "Flint",
  "block.evolutioncraft.loose_stone": "Loose Stone",
  "block.evolutioncraft.red_ochre": "Red Ochre",
  "item.evolutioncraft.loose_stone": "Loose Stone",
  "item.evolutioncraft.red_ochre": "Red Ochre"
}
```

- [x] **Step 7: Draw them**

`tools/art.py`:

```python
#!/usr/bin/env python3
"""Makes the mod's textures and models. Textures are 16 by 16 pixels, in Minecraft's own colours. Needs Pillow.

Usage: python3 tools/art.py      (writes into src/main/resources, and the results are committed)
"""
import json
import random
from pathlib import Path

from PIL import Image

ASSETS = Path(__file__).resolve().parent.parent / "src/main/resources/assets/evolutioncraft"

STONE = ["#686868", "#747474", "#7f7f7f", "#8f8f8f"]
FLINT = ["#222020", "#2e2d2d", "#3d3c3c", "#565656"]
BARK = ["#4c3d26", "#5f4a2b", "#745a36", "#917142"]
OCHRE = ["#7f3e2c", "#8e4631", "#a8502f", "#bf6721"]


# Textures

def rgba(colour):
    return tuple(int(colour[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def grain(name, palette, seed, stretch=1):
    """A block surface that tiles: random patches of colour. Stretch makes them longer sideways, 0 gives fine grains."""
    dice = random.Random(seed)
    raw = [[dice.random() for _ in range(16)] for _ in range(16)]
    near = [(dx, dy) for dx in range(-stretch, stretch + 1) for dy in (0, 1)]
    smooth = [[sum(raw[(y + dy) % 16][(x + dx) % 16] for dx, dy in near) for x in range(16)] for y in range(16)]
    ranked = sorted(value for row in smooth for value in row)
    image = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            share = ranked.index(smooth[y][x]) / 256
            image.putpixel((x, y), rgba(palette[int(share * len(palette))]))
    save_texture(f"block/{name}", image)


def drawing(name, colours, rows):
    """An item: one letter per pixel, and a dot for nothing."""
    image = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows.split()):
        for x, letter in enumerate(row):
            if letter != ".":
                image.putpixel((x, y), rgba(colours[letter]))
    save_texture(f"item/{name}", image)
    save_json(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": f"evolutioncraft:item/{name}"}})
    save_json(f"items/{name}", {"model": {"type": "minecraft:model", "model": f"evolutioncraft:item/{name}"}})


# Models

def box(start, end, turn=None):
    """A box from one corner to the other, in pixels. Turn is an angle around the upright line through a point."""
    (x1, y1, z1), (x2, y2, z2) = start, end
    faces = {
        "up": {"uv": [x1, z1, x2, z2], "texture": "#all"},
        "down": {"uv": [x1, 16 - z2, x2, 16 - z1], "texture": "#all"},
        "north": {"uv": [16 - x2, 16 - y2, 16 - x1, 16 - y1], "texture": "#all"},
        "south": {"uv": [x1, 16 - y2, x2, 16 - y1], "texture": "#all"},
        "west": {"uv": [z1, 16 - y2, z2, 16 - y1], "texture": "#all"},
        "east": {"uv": [16 - z2, 16 - y2, 16 - z1, 16 - y1], "texture": "#all"},
    }
    if y1 == 0:
        faces["down"]["cullface"] = "down"
    element = {"from": list(start), "to": list(end), "faces": faces}
    if turn:
        element["rotation"] = {"origin": turn[0], "axis": "y", "angle": turn[1]}
    return element


def block(name, boxes=None):
    """A block that lies in one of four directions. Without boxes it's a full cube."""
    texture = f"evolutioncraft:block/{name}"
    if boxes:
        model = {"textures": {"all": texture, "particle": texture}, "elements": boxes}
    else:
        model = {"parent": "minecraft:block/cube_all", "textures": {"all": texture}}
    save_json(f"models/block/{name}", model)
    save_json(f"blockstates/{name}", {"variants": {"": [{"model": texture}] + [{"model": texture, "y": y} for y in (90, 180, 270)]}})


# Files

def save_texture(name, image):
    path = ASSETS / f"textures/{name}.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, optimize=True)


def save_json(name, content):
    path = ASSETS / f"{name}.json"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(content, indent=2) + "\n")


grain("loose_stone", STONE, seed=1)
block("loose_stone", [
    box((5, 0, 5), (11, 2, 11)),
    box((6, 2, 6), (10, 3, 10)),
    box((4, 0, 6), (5, 1, 10)),
    box((11, 0, 6), (12, 1, 9)),
    box((6, 0, 11), (10, 1, 12)),
])
grain("loose_flint", FLINT, seed=2)
block("loose_flint", [
    box((6, 0, 5), (9, 1, 11)),
    box((6.5, 1, 6), (8.5, 1.75, 9.5)),
    box((9, 0, 6), (10.5, 0.75, 9)),
    box((4.5, 0, 9), (6, 0.5, 10.5)),
])
grain("fallen_branch", BARK, seed=3, stretch=2)
block("fallen_branch", [
    box((2, 0, 7), (14, 1.5, 8.5)),
    box((6, 0, 8), (7, 1, 12.5), turn=([6.5, 0, 8], -22.5)),
    box((9.5, 0, 4), (10.5, 1, 7.5), turn=([10, 0, 7.5], -22.5)),
    box((12, 1, 7.25), (15, 2, 8.25)),
])
grain("red_ochre", OCHRE, seed=4)
block("red_ochre", [
    box((5, 0, 5), (9, 2, 9)),
    box((6, 2, 6), (8, 3, 8)),
    box((9, 0, 7), (11.5, 1.5, 10)),
    box((4, 0, 10), (6, 1, 12)),
    box((10, 0, 4), (11, 1, 5)),
])

drawing("loose_stone", {"o": "#3d3d3d", "d": "#616161", "m": "#7f7f7f", "l": "#a6a6a6", "h": "#c0c0c0"}, """
................
................
................
......oooo......
....oollmmoo....
...olhhlmmmmo...
..olhhllmmmmdo..
..olhllmmmmmddo.
.olllmmmmmdmddo.
.ommmmmdmmmdddo.
.omdmmmmmmddddo.
..ommmmmddddoo..
...ooddddddo....
.....oooooo.....
................
................
""")
drawing("red_ochre", {"o": "#492319", "d": "#7f3e2c", "m": "#a8502f", "l": "#bf6721", "h": "#d97b30"}, """
................
................
................
.....oooo.......
....ohllmoo.....
...ohllmmmmo....
..ohllmmmmmdo...
..ollmmmdmmdo...
..olmmmmmmddoo..
..omdmmmmdddolo.
...ommmdddooomdo
...oodddddoomddo
..olmoooooo.oooo
..ommdo.........
...ooo..........
................
""")
```

Run: `python3 tools/art.py && find src/main/resources/assets -type f | wc -l`
Expected: `19`

- [x] **Step 8: See all pass**

Run: `./gradlew runGameTestServer`
Expected: `All 26 required tests passed`

- [x] **Step 9: Commit**

```bash
git add -A && git commit -m "feat: add loose stones, flint, fallen branches and red ochre"
```

## Task 10: Scatter them over the land

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/GroundTest.java`
- Create in `src/main/resources/data/evolutioncraft/`: `tags/block/natural_ground.json`, `tags/worldgen/biome/has_red_ochre.json`, four files in `worldgen/feature/`, five in `worldgen/placed_feature/`, three in `neoforge/biome_modifier/`
- Modify: `…/test/GameTests.java`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GroundTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.world.WorldContent;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;

/** What lies on the ground of a new world. */
final class GroundTest {
    private static final TagKey<Biome> HAS_RED_OCHRE = TagKey.create(Registries.BIOME, EvolutionCraft.id("has_red_ochre"));

    /** In 9 chunks there are about 24 stones, 13 flint and 30 branches. */
    static void aForestHasStonesFlintAndBranches(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        List<BlockPos> ground = Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(Biomes.BIRCH_FOREST)), 1).toList();
        assertAtLeast(helper, 9, find(wild, ground, WorldContent.LOOSE_STONE), "loose stones");
        assertAtLeast(helper, 4, find(wild, ground, WorldContent.LOOSE_FLINT), "flint");
        List<BlockPos> branches = find(wild, ground, WorldContent.FALLEN_BRANCH);
        assertAtLeast(helper, 9, branches, "branches");
        for (BlockPos branch : branches) {
            boolean underLeaves = IntStream.rangeClosed(1, 16).anyMatch(up -> wild.getBlockState(branch.above(up)).is(BlockTags.LEAVES));
            helper.assertTrue(underLeaves, "A branch without a tree at " + branch.toShortString());
        }
        helper.succeed();
    }

    /** About 14 in 9 chunks of badlands, and 6 in 25 chunks around a river. */
    static void redOchreLiesInBadlandsAndByRivers(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        List<BlockPos> inBadlands = find(wild, Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(BiomeTags.IS_BADLANDS)), 1).toList(), WorldContent.RED_OCHRE);
        List<BlockPos> byRiver = find(wild, Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(BiomeTags.IS_RIVER)), 2).toList(), WorldContent.RED_OCHRE);
        assertAtLeast(helper, 4, inBadlands, "red ochre in badlands");
        assertAtLeast(helper, 1, byRiver, "red ochre by a river");
        for (BlockPos ochre : byRiver) {
            boolean belongs = BlockPos.betweenClosedStream(ochre.offset(-8, 0, -8), ochre.offset(8, 0, 8))
                    .anyMatch(pos -> wild.getBiome(pos).is(BiomeTags.IS_RIVER) || wild.getBiome(pos).is(HAS_RED_OCHRE));
            helper.assertTrue(belongs, "Red ochre far from any river at " + ochre.toShortString());
        }
        helper.succeed();
    }

    private static List<BlockPos> find(ServerLevel wild, List<BlockPos> ground, Supplier<? extends Block> block) {
        return ground.stream().filter(pos -> wild.getBlockState(pos).is(block.get())).toList();
    }

    private static void assertAtLeast(GameTestHelper helper, int least, List<BlockPos> found, String what) {
        helper.assertTrue(found.size() >= least, "Only " + found.size() + " " + what);
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -32,4 +32,5 @@
             ContentTest.class,
             DimensionsTest.class,
+            GroundTest.class,
             LyingBlockTest.class,
             NeedsToolTest.class,
```

- [x] **Step 2: See them fail**

Run: `./gradlew runGameTestServer -Ptests='evolutioncraft:ground/*'`
Expected: `2 required tests failed`, with `Only 0 loose stones` and `Only 0 red ochre in badlands`

- [x] **Step 3: Say where they may lie**

`src/main/resources/data/evolutioncraft/tags/block/natural_ground.json`:

```json
{
  "values": ["#minecraft:sculk_replaceable"]
}
```

`src/main/resources/data/evolutioncraft/tags/worldgen/biome/has_red_ochre.json`:

```json
{
  "values": ["minecraft:stony_shore", "#minecraft:is_savanna", "#minecraft:is_badlands"]
}
```

- [x] **Step 4: Write the features, one for each thing**

`src/main/resources/data/evolutioncraft/worldgen/feature/loose_stone.json`:

```json
{
  "type": "minecraft:simple_block",
  "to_place": {"id": "evolutioncraft:loose_stone"}
}
```

`src/main/resources/data/evolutioncraft/worldgen/feature/loose_flint.json`:

```json
{
  "type": "minecraft:simple_block",
  "to_place": {"id": "evolutioncraft:loose_flint"}
}
```

`src/main/resources/data/evolutioncraft/worldgen/feature/fallen_branch.json`:

```json
{
  "type": "minecraft:simple_block",
  "to_place": {"id": "evolutioncraft:fallen_branch"}
}
```

`src/main/resources/data/evolutioncraft/worldgen/feature/red_ochre.json`:

```json
{
  "type": "minecraft:simple_block",
  "to_place": {"id": "evolutioncraft:red_ochre"}
}
```

- [x] **Step 5: Say how many, and where in the chunk**

`count` is the number of tries in each chunk. Some find no free ground.

`src/main/resources/data/evolutioncraft/worldgen/placed_feature/loose_stone.json`:

```json
{
  "feature": "evolutioncraft:loose_stone",
  "placement": [
    {"type": "minecraft:count", "count": 4},
    {"type": "minecraft:in_square"},
    {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
    {"type": "minecraft:biome"},
    {
      "type": "minecraft:block_predicate_filter",
      "predicate": {
        "type": "minecraft:all_of",
        "predicates": [
          {"type": "minecraft:matching_block_tag", "tag": "minecraft:air"},
          {"type": "minecraft:matching_block_tag", "tag": "evolutioncraft:natural_ground", "offset": [0, -1, 0]}
        ]
      }
    }
  ]
}
```

`src/main/resources/data/evolutioncraft/worldgen/placed_feature/loose_flint.json`:

```json
{
  "feature": "evolutioncraft:loose_flint",
  "placement": [
    {"type": "minecraft:count", "count": 2},
    {"type": "minecraft:in_square"},
    {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
    {"type": "minecraft:biome"},
    {
      "type": "minecraft:block_predicate_filter",
      "predicate": {
        "type": "minecraft:all_of",
        "predicates": [
          {"type": "minecraft:matching_block_tag", "tag": "minecraft:air"},
          {"type": "minecraft:matching_block_tag", "tag": "evolutioncraft:natural_ground", "offset": [0, -1, 0]}
        ]
      }
    }
  ]
}
```

A branch looks up for leaves and only stays if it finds some:

`src/main/resources/data/evolutioncraft/worldgen/placed_feature/fallen_branch.json`:

```json
{
  "feature": "evolutioncraft:fallen_branch",
  "placement": [
    {"type": "minecraft:count", "count": 16},
    {"type": "minecraft:in_square"},
    {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
    {"type": "minecraft:biome"},
    {
      "type": "minecraft:block_predicate_filter",
      "predicate": {
        "type": "minecraft:all_of",
        "predicates": [
          {"type": "minecraft:matching_block_tag", "tag": "minecraft:air"},
          {"type": "minecraft:matching_block_tag", "tag": "evolutioncraft:natural_ground", "offset": [0, -1, 0]}
        ]
      }
    },
    {
      "type": "minecraft:environment_scan",
      "direction_of_search": "up",
      "max_steps": 16,
      "target_condition": {"type": "minecraft:matching_block_tag", "tag": "minecraft:leaves"},
      "allowed_search_condition": {"type": "minecraft:matching_block_tag", "tag": "minecraft:air"}
    },
    {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"}
  ]
}
```

Ochre comes in patches. Rivers get more tries, because most of a river is water:

`src/main/resources/data/evolutioncraft/worldgen/placed_feature/red_ochre.json`:

```json
{
  "feature": "evolutioncraft:red_ochre",
  "placement": [
    {"type": "minecraft:rarity_filter", "chance": 4},
    {"type": "minecraft:in_square"},
    {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
    {"type": "minecraft:biome"},
    {"type": "minecraft:count", "count": 6},
    {
      "type": "minecraft:offset",
      "x": {"type": "minecraft:trapezoid", "min": -4, "max": 4, "plateau": 0},
      "y": 0,
      "z": {"type": "minecraft:trapezoid", "min": -4, "max": 4, "plateau": 0}
    },
    {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
    {
      "type": "minecraft:block_predicate_filter",
      "predicate": {
        "type": "minecraft:all_of",
        "predicates": [
          {"type": "minecraft:matching_block_tag", "tag": "minecraft:air"},
          {"type": "minecraft:matching_block_tag", "tag": "evolutioncraft:natural_ground", "offset": [0, -1, 0]}
        ]
      }
    }
  ]
}
```

`src/main/resources/data/evolutioncraft/worldgen/placed_feature/red_ochre_by_rivers.json`:

```json
{
  "feature": "evolutioncraft:red_ochre",
  "placement": [
    {"type": "minecraft:rarity_filter", "chance": 2},
    {"type": "minecraft:in_square"},
    {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
    {"type": "minecraft:biome"},
    {"type": "minecraft:count", "count": 10},
    {
      "type": "minecraft:offset",
      "x": {"type": "minecraft:trapezoid", "min": -8, "max": 8, "plateau": 0},
      "y": 0,
      "z": {"type": "minecraft:trapezoid", "min": -8, "max": 8, "plateau": 0}
    },
    {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
    {
      "type": "minecraft:block_predicate_filter",
      "predicate": {
        "type": "minecraft:all_of",
        "predicates": [
          {"type": "minecraft:matching_block_tag", "tag": "minecraft:air"},
          {"type": "minecraft:matching_block_tag", "tag": "evolutioncraft:natural_ground", "offset": [0, -1, 0]}
        ]
      }
    }
  ]
}
```

- [x] **Step 6: Add them to the biomes**

`src/main/resources/data/evolutioncraft/neoforge/biome_modifier/on_the_ground.json`:

```json
{
  "type": "neoforge:add_features",
  "biomes": "#minecraft:is_overworld",
  "features": ["evolutioncraft:loose_stone", "evolutioncraft:loose_flint", "evolutioncraft:fallen_branch"],
  "step": "vegetal_decoration"
}
```

`src/main/resources/data/evolutioncraft/neoforge/biome_modifier/red_ochre.json`:

```json
{
  "type": "neoforge:add_features",
  "biomes": "#evolutioncraft:has_red_ochre",
  "features": "evolutioncraft:red_ochre",
  "step": "vegetal_decoration"
}
```

`src/main/resources/data/evolutioncraft/neoforge/biome_modifier/red_ochre_by_rivers.json`:

```json
{
  "type": "neoforge:add_features",
  "biomes": "#minecraft:is_river",
  "features": "evolutioncraft:red_ochre_by_rivers",
  "step": "vegetal_decoration"
}
```

- [x] **Step 7: See all pass**

Run: `./gradlew runGameTestServer`
Expected: `All 28 required tests passed`

- [x] **Step 8: Commit**

```bash
git add -A && git commit -m "feat: scatter stones, flint, branches and ochre over the land"
```

## Task 11: The dark line

**Files:**
- Create: `src/main/java/io/github/chabelabela/evolutioncraft/world/DarkLineFeature.java`
- Create in `src/main/resources/data/evolutioncraft/`: `loot_table/blocks/dark_earth.json`, `worldgen/feature/dark_line.json`, `worldgen/placed_feature/dark_line.json`, `neoforge/biome_modifier/dark_line.json`
- Create: `src/main/resources/data/minecraft/tags/block/mineable/shovel.json`
- Modify: `…/test/GroundTest.java`, `…/world/WorldContent.java`, `src/main/resources/assets/evolutioncraft/lang/en_us.json`, `tools/art.py`

- [x] **Step 1: Write the tests**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GroundTest.java`:

```diff
@@ -2,4 +2,5 @@
 
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
+import io.github.chabelabela.evolutioncraft.world.DarkLineFeature;
 import io.github.chabelabela.evolutioncraft.world.WorldContent;
 import java.util.List;
@@ -16,6 +17,8 @@
 import net.minecraft.world.level.biome.Biomes;
 import net.minecraft.world.level.block.Block;
+import net.minecraft.world.level.block.Blocks;
+import net.minecraft.world.level.levelgen.Heightmap;
 
-/** What lies on the ground of a new world. */
+/** What lies on the ground of a new world, and the dark line below it. */
 final class GroundTest {
     private static final TagKey<Biome> HAS_RED_OCHRE = TagKey.create(Registries.BIOME, EvolutionCraft.id("has_red_ochre"));
@@ -51,4 +54,40 @@
     }
 
+    /** Only caves interrupt it. */
+    static void theDarkLineIsUnderAllLand(GameTestHelper helper) {
+        ServerLevel wild = Wild.level(helper);
+        List<BlockPos> land = Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(Biomes.PLAINS)), 1)
+                .filter(pos -> wild.getBlockState(pos.below()).is(DarkLineFeature.NATURAL_GROUND))
+                .toList();
+        int withLine = 0;
+        for (BlockPos pos : land) {
+            BlockPos surface = pos.below();
+            List<Integer> depths = IntStream.rangeClosed(1, 40).filter(down -> isDarkEarth(wild, surface.below(down))).boxed().toList();
+            helper.assertTrue(depths.stream().allMatch(depth -> depth >= 7 && depth <= 9), "Dark earth " + depths + " below " + surface.toShortString());
+            helper.assertTrue(depths.size() <= 1, "More than one block of dark earth below " + surface.toShortString());
+            withLine += depths.size();
+        }
+        helper.assertTrue(withLine >= land.size() * 0.9, "Dark earth under only " + withLine + " of " + land.size() + " columns");
+        helper.succeed();
+    }
+
+    static void thereIsNoDarkLineUnderWater(GameTestHelper helper) {
+        ServerLevel wild = Wild.level(helper);
+        List<BlockPos> water = Wild.ground(wild, Wild.nearest(wild, biome -> biome.is(Biomes.OCEAN)), 0)
+                .filter(pos -> wild.getBlockState(pos.below()).is(Blocks.WATER))
+                .toList();
+        helper.assertTrue(!water.isEmpty(), "No water in an ocean");
+        for (BlockPos pos : water) {
+            BlockPos floor = wild.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, pos).below();
+            boolean darkEarth = IntStream.rangeClosed(1, 40).anyMatch(down -> isDarkEarth(wild, floor.below(down)));
+            helper.assertTrue(!darkEarth, "Dark earth under the sea at " + floor.toShortString());
+        }
+        helper.succeed();
+    }
+
+    private static boolean isDarkEarth(ServerLevel wild, BlockPos pos) {
+        return wild.getBlockState(pos).is(WorldContent.DARK_EARTH.get());
+    }
+
     private static List<BlockPos> find(ServerLevel wild, List<BlockPos> ground, Supplier<? extends Block> block) {
         return ground.stream().filter(pos -> wild.getBlockState(pos).is(block.get())).toList();
```

- [x] **Step 2: See that they don't compile yet**

Run: `./gradlew runGameTestServer`
Expected: `error: cannot find symbol` for `DarkLineFeature`

- [x] **Step 3: Write the feature and register it with its block**

`src/main/java/io/github/chabelabela/evolutioncraft/world/DarkLineFeature.java`:

```java
package io.github.chabelabela.evolutioncraft.world;

import com.mojang.serialization.MapCodec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/** One block of dark earth under all land, 8 blocks (give or take 1) below the surface. Runs once per chunk. */
public record DarkLineFeature() implements Feature {
    public static final MapCodec<DarkLineFeature> CODEC = MapCodec.unit(DarkLineFeature::new);
    public static final TagKey<Block> NATURAL_GROUND = TagKey.create(Registries.BLOCK, EvolutionCraft.id("natural_ground"));

    private static final Noise UNEVENNESS = new SimplexNoise(RandomSource.create(0));

    @Override
    public MapCodec<DarkLineFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos chunkCorner) {
        for (BlockPos column : BlockPos.betweenClosed(chunkCorner, chunkCorner.offset(15, 0, 15))) {
            int x = column.getX();
            int z = column.getZ();
            int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
            boolean underWater = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1 > ground;
            BlockPos pos = new BlockPos(x, ground - depth(x, z), z);
            if (!underWater && level.getBlockState(pos).is(NATURAL_GROUND)) {
                level.setBlock(pos, WorldContent.DARK_EARTH.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        return true;
    }

    /** 7, 8 or 9, changing slowly, so that the line looks like a layer and not like scattered blocks. */
    private static int depth(int x, int z) {
        return 8 + Math.clamp(Math.round(UNEVENNESS.get(x / 24.0, z / 24.0)), -1, 1);
    }
}
```

`src/main/java/io/github/chabelabela/evolutioncraft/world/WorldContent.java`:

```diff
@@ -1,6 +1,9 @@
 package io.github.chabelabela.evolutioncraft.world;
 
+import com.mojang.serialization.MapCodec;
 import io.github.chabelabela.evolutioncraft.EvolutionCraft;
+import net.minecraft.core.registries.Registries;
 import net.minecraft.resources.ResourceKey;
+import net.minecraft.world.item.BlockItem;
 import net.minecraft.world.item.Item;
 import net.minecraft.world.level.block.Block;
@@ -9,4 +12,5 @@
 import net.minecraft.world.level.block.state.BlockBehaviour;
 import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
+import net.minecraft.world.level.levelgen.feature.Feature;
 import net.minecraft.world.level.material.MapColor;
 import net.minecraft.world.level.material.PushReaction;
@@ -21,4 +25,5 @@
     private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EvolutionCraft.ID);
     private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
+    private static final DeferredRegister<MapCodec<? extends Feature>> FEATURE_TYPES = DeferredRegister.create(Registries.FEATURE_TYPE, EvolutionCraft.ID);
 
     // Not block items: later, right-clicking with them does other things than putting them back down
@@ -31,4 +36,12 @@
     public static final DeferredBlock<LyingBlock> RED_OCHRE = lying("red_ochre", MapColor.COLOR_RED, BlockSoundSets.GRAVEL, Block.column(7, 0, 3));
 
+    public static final DeferredBlock<Block> DARK_EARTH = BLOCKS.registerSimpleBlock("dark_earth",
+            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.5F).sound(BlockSoundSets.GRAVEL));
+    public static final DeferredItem<BlockItem> DARK_EARTH_ITEM = ITEMS.registerSimpleBlockItem(DARK_EARTH);
+
+    static {
+        FEATURE_TYPES.register("dark_line", () -> DarkLineFeature.CODEC);
+    }
+
     private WorldContent() {
     }
@@ -37,4 +50,5 @@
         BLOCKS.register(modBus);
         ITEMS.register(modBus);
+        FEATURE_TYPES.register(modBus);
     }
 
```

- [x] **Step 4: Give the block a name, a look, a drop and a tool**

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -1,4 +1,5 @@
 {
   "itemGroup.evolutioncraft": "Evolution Craft",
+  "block.evolutioncraft.dark_earth": "Dark Earth",
   "block.evolutioncraft.fallen_branch": "Fallen Branch",
   "block.evolutioncraft.loose_flint": "Flint",
```

`tools/art.py`:

```diff
@@ -16,4 +16,5 @@
 BARK = ["#4c3d26", "#5f4a2b", "#745a36", "#917142"]
 OCHRE = ["#7f3e2c", "#8e4631", "#a8502f", "#bf6721"]
+SOOT = ["#151515", "#1f1e1e", "#2b2723", "#33302c", "#422e1f"]
 
 
@@ -83,4 +84,8 @@
 
 
+def block_item(name):
+    save_json(f"items/{name}", {"model": {"type": "minecraft:model", "model": f"evolutioncraft:block/{name}"}})
+
+
 # Files
 
@@ -127,4 +132,7 @@
     box((10, 0, 4), (11, 1, 5)),
 ])
+grain("dark_earth", SOOT, seed=5, stretch=0)
+block("dark_earth")
+block_item("dark_earth")
 
 drawing("loose_stone", {"o": "#3d3d3d", "d": "#616161", "m": "#7f7f7f", "l": "#a6a6a6", "h": "#c0c0c0"}, """
```

Run: `python3 tools/art.py`

`src/main/resources/data/evolutioncraft/loot_table/blocks/dark_earth.json`:

```json
{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [{"type": "minecraft:item", "name": "evolutioncraft:dark_earth"}],
      "condition": {"type": "minecraft:survives_explosion"}
    }
  ],
  "random_sequence": "evolutioncraft:blocks/dark_earth"
}
```

`src/main/resources/data/minecraft/tags/block/mineable/shovel.json`:

```json
{
  "values": ["evolutioncraft:dark_earth"]
}
```

- [x] **Step 5: See that only the line itself is missing**

Run: `./gradlew runGameTestServer`
Expected: `1 required tests failed`, with `Dark earth under only 0 of … columns`

- [x] **Step 6: Add it to the world, before ores and plants**

`src/main/resources/data/evolutioncraft/worldgen/feature/dark_line.json`:

```json
{
  "type": "evolutioncraft:dark_line"
}
```

`src/main/resources/data/evolutioncraft/worldgen/placed_feature/dark_line.json`:

```json
{
  "feature": "evolutioncraft:dark_line",
  "placement": []
}
```

`src/main/resources/data/evolutioncraft/neoforge/biome_modifier/dark_line.json`:

```json
{
  "type": "neoforge:add_features",
  "biomes": "#minecraft:is_overworld",
  "features": "evolutioncraft:dark_line",
  "step": "raw_generation"
}
```

- [x] **Step 7: See all pass**

Run: `./gradlew runGameTestServer`
Expected: `All 30 required tests passed`

- [x] **Step 8: Commit**

```bash
git add -A && git commit -m "feat: put the dark line under all land"
```

## Task 12: A warning in worlds made without the mod

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/WorldOriginTest.java`, `src/main/java/io/github/chabelabela/evolutioncraft/world/WorldOrigin.java`
- Modify: `…/test/GameTests.java`, `src/main/resources/assets/evolutioncraft/lang/en_us.json`

- [x] **Step 1: Write the test**

The test server makes a new world each time, so that world has to be signed. Task 13 checks the warning itself in the real game.

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/WorldOriginTest.java`:

```java
package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.WorldOrigin;
import net.minecraft.gametest.framework.GameTestHelper;

final class WorldOriginTest {
    static void aNewWorldIsSigned(GameTestHelper helper) {
        helper.assertTrue(WorldOrigin.isMadeForUs(helper.getLevel().getServer()), "The test world was made with the mod, but doesn't say so");
        helper.succeed();
    }
}
```

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/GameTests.java`:

```diff
@@ -38,5 +38,6 @@
             RecipesTest.class,
             RemovedFromLandTest.class,
-            StartingLandTest.class);
+            StartingLandTest.class,
+            WorldOriginTest.class);
 
     private GameTests() {
```

- [x] **Step 2: See that it doesn't compile yet**

Run: `./gradlew runGameTestServer`
Expected: `error: cannot find symbol` for `WorldOrigin`

- [x] **Step 3: Sign new worlds and warn in others**

`src/main/java/io/github/chabelabela/evolutioncraft/world/WorldOrigin.java`:

```java
package io.github.chabelabela.evolutioncraft.world;

import com.mojang.serialization.Codec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.ServerLevelData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/** A note in every world made with the mod: the version that made it. Whoever enters a world without it gets a warning. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class WorldOrigin extends SavedData {
    private static final Codec<WorldOrigin> CODEC = Codec.STRING.fieldOf("made_with").xmap(WorldOrigin::new, WorldOrigin::madeWith).codec();
    private static final SavedDataType<WorldOrigin> TYPE = new SavedDataType<>(EvolutionCraft.id("origin"), WorldOrigin::now, CODEC);

    private final String madeWith;

    private WorldOrigin(String madeWith) {
        this.madeWith = madeWith;
    }

    private static WorldOrigin now() {
        return new WorldOrigin(ModList.get().getModContainerById(EvolutionCraft.ID).orElseThrow().getModInfo().getVersion().toString());
    }

    public String madeWith() {
        return this.madeWith;
    }

    public static boolean isMadeForUs(MinecraftServer server) {
        return server.getDataStorage().get(TYPE) != null;
    }

    @SubscribeEvent
    static void signNewWorld(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD
                && level.getLevelData() instanceof ServerLevelData data && !data.isInitialized()) {
            level.getServer().getDataStorage().computeIfAbsent(TYPE);
        }
    }

    @SubscribeEvent
    static void warnAboutOtherWorlds(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !isMadeForUs(player.level().getServer())) {
            player.sendSystemMessage(Component.translatable("message.evolutioncraft.other_world").withStyle(ChatFormatting.GOLD));
        }
    }
}
```

`src/main/resources/assets/evolutioncraft/lang/en_us.json`:

```diff
@@ -7,4 +7,5 @@
   "block.evolutioncraft.red_ochre": "Red Ochre",
   "item.evolutioncraft.loose_stone": "Loose Stone",
-  "item.evolutioncraft.red_ochre": "Red Ochre"
+  "item.evolutioncraft.red_ochre": "Red Ochre",
+  "message.evolutioncraft.other_world": "This world wasn't made for Evolution Craft. Please open it without the mod."
 }
```

- [x] **Step 4: See all pass**

Run: `./gradlew runGameTestServer`
Expected: `All 31 required tests passed`

- [x] **Step 5: Commit**

```bash
git add -A && git commit -m "feat: warn in worlds that were made without the mod"
```

## Task 13: See it in the real game

**Files:**
- Create: `src/gametest/java/io/github/chabelabela/evolutioncraft/test/client/ScenePlayer.java`, `tools/play.sh`
- Create: `tools/scenes/start.txt`, `tools/scenes/hands.txt`, `tools/scenes/lands.txt`, `tools/scenes/other-world.txt`
- Modify: `build.gradle`

- [x] **Step 1: Write the player**

`src/gametest/java/io/github/chabelabela/evolutioncraft/test/client/ScenePlayer.java`:

```java
package io.github.chabelabela.evolutioncraft.test.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Plays scenes in the real game and takes pictures of them. tools/play.sh starts it and explains the steps of a scene. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class ScenePlayer {
    private static final Deque<String> STEPS = load(System.getProperty("evolutioncraft.scene"));

    private static boolean playing = !STEPS.isEmpty();
    private static int pause;
    private static int worlds;
    private static KeyMapping held;

    private ScenePlayer() {
    }

    /** Only the run "scene" has a file. Everywhere else this class does nothing. */
    private static Deque<String> load(String file) {
        if (file == null) {
            return new ArrayDeque<>();
        }
        try (var lines = Files.lines(Path.of(file))) {
            return new ArrayDeque<>(lines.map(line -> line.replaceFirst("#.*", "").strip()).filter(line -> !line.isEmpty()).toList());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!playing || minecraft.gui.overlay() != null || pause-- > 0) {
            return;
        }
        if (held != null) {
            held.setDown(false);
            held = null;
        }
        if (STEPS.isEmpty()) {
            playing = false;
            minecraft.stop();
            return;
        }
        String step = STEPS.removeFirst();
        System.out.println("[scene] " + step);
        play(minecraft, step, step.split(" "));
    }

    private static void play(Minecraft minecraft, String step, String[] words) {
        if (step.startsWith("/")) {
            minecraft.player.connection.sendCommand(step.substring(1));
            return;
        }
        switch (words[0]) {
            case "world" -> {
                if (minecraft.level != null) {
                    minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
                }
                worlds++;
                var settings = new LevelSettings(world(), GameType.byName(words[2]), LevelSettings.DifficultySettings.DEFAULT, true, WorldDataConfiguration.DEFAULT);
                minecraft.createWorldOpenFlows().createFreshLevel(world(), settings, new WorldOptions(Long.parseLong(words[1]), true, false),
                        WorldPresets::createNormalWorldDimensions, new TitleScreen());
            }
            case "wait" -> pause = Integer.parseInt(words[1]) * 20;
            case "look" -> {
                minecraft.player.setYRot(Float.parseFloat(words[1]));
                minecraft.player.setXRot(Float.parseFloat(words[2]));
            }
            case "hold" -> {
                held = KeyMapping.get("key." + words[1]);
                KeyMapping.click(held.getKey());
                held.setDown(true);
                pause = (int) (Float.parseFloat(words[2]) * 20);
            }
            case "shot" -> Screenshot.grab(minecraft.gameDirectory, words[1] + ".png", minecraft.gameRenderer.mainRenderTarget(), 1, message -> {
            });
            case "leave" -> minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
            case "delete" -> {
                try {
                    Files.delete(minecraft.getLevelSource().getLevelPath(world()).resolve(words[1]));
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
            case "open" -> minecraft.createWorldOpenFlows().openWorld(world(), STEPS::clear);
            default -> throw new IllegalArgumentException("Unknown step: " + step);
        }
    }

    private static String world() {
        return "scene-" + worlds;
    }
}
```

`build.gradle`:

```diff
@@ -32,4 +32,10 @@
             client()
         }
+        scene {
+            client()
+            gameDirectory = layout.buildDirectory.dir('scene')
+            programArguments.addAll '--width', '1280', '--height', '720'
+            systemProperty 'evolutioncraft.scene', file('build/scene/steps.txt').path
+        }
         gameTestServer {
             type = 'gameTestServer'
```

- [x] **Step 2: Write the script that starts it**

`tools/play.sh`:

```bash
#!/usr/bin/env bash
# Plays scenes in the real game on a virtual display and takes pictures of them.
# For machines without a screen, such as cloud sessions.
# Usage: tools/play.sh [scene.txt ...]     (without a scene: all of tools/scenes)
# The pictures end up in build/scene/screenshots, and what the game said in build/scene/game.log.
#
# A scene has one step per line, and # starts a comment:
#   world 1 survival   make a new world with this seed and game mode (commands are allowed)
#   wait 5             let the game run for 5 seconds
#   look 90 20         turn to this yaw and pitch
#   hold attack 3      hold a key for 3 seconds: attack, use, forward, sneak, jump, inventory, ...
#   hold use 0.1       one right-click. From 0.2 seconds on, Minecraft clicks again and again
#   /time set noon     any command
#   shot name          save a picture as name.png
#   leave              save the world and go back to the title screen
#   delete data/x.dat  delete a file of the world, after leaving it
#   open               open the world again
set -u
cd "$(dirname "$0")/.." || exit 1
[ $# -gt 0 ] || set -- tools/scenes/*.txt
game_dir=build/scene
log="$game_dir/game.log"
mkdir -p "$game_dir"
cat "$@" >"$game_dir/steps.txt" || exit 1
printf 'onboardAccessibility:false\npauseOnLostFocus:false\nguiScale:2\nrenderDistance:10\nsoundCategory_master:0.0\ntutorialStep:none\n' >"$game_dir/options.txt"

export DISPLAY=":${PLAY_DISPLAY:-98}"
export SDL_VIDEO_FORCE_EGL=1 # without this, Minecraft 26.4 finds no usable display on Xvfb
XDG_RUNTIME_DIR="$(mktemp -d)"
export XDG_RUNTIME_DIR

Xvfb "$DISPLAY" -screen 0 1280x720x24 +extension GLX +render -noreset >/dev/null 2>&1 &
xvfb=$!
game=

descendants() { local child; for child in $(pgrep -P "$1"); do descendants "$child"; echo "$child"; done; }

stop_game() {
  [ -n "$game" ] || return 0
  local all
  all="$(descendants "$game") $game"
  kill $all 2>/dev/null
  sleep 2
  kill -9 $all 2>/dev/null # a hung game ignores the first signal
  wait "$game" 2>/dev/null
  game=
}
trap 'stop_game; kill "$xvfb" 2>/dev/null; rm -rf "$XDG_RUNTIME_DIR"' EXIT

# The game has started but hasn't written anything for 30 seconds
hung() { grep -q '^> Task :runScene' "$log" && [ $(($(date +%s) - $(stat -c %Y "$log"))) -gt 30 ]; }

for attempt in 1 2 3; do
  rm -rf "$game_dir/saves" "$game_dir/screenshots"
  : >"$log"
  ./gradlew --no-daemon --console=plain runScene >"$log" 2>&1 &
  game=$!
  while kill -0 "$game" 2>/dev/null && ! hung; do sleep 1; done
  if ! kill -0 "$game" 2>/dev/null; then
    wait "$game" || { echo "The game stopped with an error. End of $log:"; tail -30 "$log"; exit 1; }
    game=
    ls "$game_dir"/screenshots/*.png
    exit
  fi
  stop_game
  echo "The game hung (try $attempt of 3). This happens now and then, see docs/DEV_NOTES.md."
done
exit 1
```

Run: `chmod +x tools/play.sh`

- [x] **Step 3: Write the scenes**

`tools/scenes/start.txt`:

```text
# A new player's first look around
world 1 survival
wait 8
shot start-south
look 90 10
wait 1
shot start-west
look 180 10
wait 1
shot start-north
look 270 10
wait 1
shot start-east
```

`tools/scenes/hands.txt`:

```text
# What bare hands can do: not a log, but earth, and picking up what lies around
world 1 survival
wait 6
/gamerule send_command_feedback false
/time set noon
/fill ~-2 ~-1 ~1 ~2 ~2 ~3 stone
/fill ~-2 ~ ~1 ~2 ~2 ~3 air
/fill ~-2 ~-1 ~1 ~2 ~-1 ~3 grass_block
/setblock ~ ~1 ~2 oak_log
look 0 0
hold attack 6
shot hands-log
/setblock ~ ~1 ~2 dirt
wait 1
hold attack 2
shot hands-dirt
/clear @s
/give @s dirt
/setblock ~2 ~ ~2 evolutioncraft:loose_flint
/setblock ~1 ~ ~2 evolutioncraft:fallen_branch
/setblock ~ ~ ~2 evolutioncraft:loose_stone
/setblock ~-1 ~ ~2 evolutioncraft:red_ochre
look 0 37
wait 1
shot hands-lying
hold use 0.1 # with dirt in the hand, which must stay there
wait 1
shot hands-stone-taken
```

`tools/scenes/lands.txt`:

```text
# What lies around in different lands, and a cut through the ground with the dark line
world 0 creative
wait 5
/gamerule send_command_feedback false
/time set noon
/tp 105 150 48
wait 3
/execute as @s positioned over motion_blocking_no_leaves run tp @s ~ ~ ~ 0 30
wait 3
shot lands-forest
/tp 200 150 220
wait 3
/execute as @s positioned over motion_blocking_no_leaves run tp @s ~ ~ ~ 0 35
wait 3
shot lands-savanna
/tp 981 150 563
wait 3
/execute as @s positioned over motion_blocking_no_leaves run tp @s ~ ~ ~ 0 35
wait 3
shot lands-stony-shore
/tp 612 150 -1720
wait 3
/execute as @s positioned over motion_blocking_no_leaves run tp @s ~ ~ ~ 0 35
wait 3
shot lands-badlands
/gamemode spectator
/tp 96 150 96
wait 3
/execute as @s positioned over motion_blocking_no_leaves run tp @s ~ ~ ~
/fill ~2 ~-14 ~-12 ~14 ~10 ~12 air
/effect give @s night_vision 1000 0 true
/tp @s ~13 ~-6 ~ 90 5
wait 3
shot lands-dark-line
```

`tools/scenes/other-world.txt`:

```text
# The warning in a world that wasn't made with the mod
world 1 survival
wait 5
leave
wait 2
delete data/evolutioncraft/origin.dat
open
wait 6
shot other-world
```

- [x] **Step 4: Play them all**

Run: `tools/play.sh`
Expected: after 2 to 3 minutes, a list of 14 pictures in `build/scene/screenshots`.

- [x] **Step 5: Look at every picture**

| Picture | Must show |
|---|---|
| `start-*` | Standing on the ground in a clearing. Hearts and hunger, but no experience bar and no level |
| `hands-log` | The log is still whole after 6 seconds of hitting it |
| `hands-dirt` | The earth is gone |
| `hands-lying` | From left to right: flint, a branch, a stone, ochre |
| `hands-stone-taken` | The stone is gone from the ground and is in the second slot. The dirt is still in the hand |
| `lands-forest` | Stones, flint and a branch |
| `lands-savanna`, `lands-stony-shore`, `lands-badlands` | Stones and red ochre |
| `lands-dark-line` | A cut through the ground with one dark layer, which rises and falls by a block |
| `other-world` | The warning in the chat, in gold |

Then check that nothing is broken: `grep -iE "error\]|missing (model|texture)" build/scene/game.log` should only find two lines, about Vulkan and about sound. Those are normal on a machine without a graphics card and speakers.

- [x] **Step 6: Commit**

```bash
git add -A && git commit -m "tools: play scenes in the real game and take pictures"
```

## Task 14: Leave it ready for the next session

**Files:**
- Modify: `README.md`, `docs/STATUS.md`, `docs/DEV_NOTES.md`

- [x] **Step 1: README**

Say what the mod is, that it isn't finished, how to build it (`./gradlew build`, then `build/libs`), where the documents are, and that no licence has been chosen.

- [x] **Step 2: Developer notes**

Take out what the project itself now shows (the build files, the example of a test, "there's no Gradle project yet") and add what this step found out:

- The commands: one class of tests with `-Ptests=`, `tools/play.sh`, `tools/art.py`, and where the test dimension `evolutioncraft:wild` comes from.
- The filter in `pack.mcmeta` only covers packs that load before ours, so the mod loads after NeoForge.
- `Level.getHeight` gives the bottom of the world for a chunk that isn't loaded. Load it first with `level.getChunk(pos)`.
- The same seed gives the same land and caves but slightly different trees each time, in plain Minecraft too. Tests must not expect exact places or numbers.
- Speed 0 in `PlayerEvent.BreakSpeed` makes a block without hardness unbreakable (0 divided by 0).
- A world without the Nether and the End counts as experimental. Data can't change that, only the mixin.
- Only the area of a test (`evolutioncraft:empty`, 5 by 5 by 5 blocks) is sure to be awake. Outside of it creatures may stand still, and that depends on where the test happens to run.
- `assertEntityNotPresent` without a position only looks inside that area, so it passes if the creature is next to it. `assertEntitiesPresent(type, pos, 0, distance)` looks around a place.
- A single run says little about whether a test is reliable. `-Ptests='evolutioncraft:*' -Prepeat=20` runs each one 20 times.
- Entity types are constants in `EntityTypes`, not `EntityType`. `Block.column` makes a shape, `BlockSoundSets` holds the sounds, `PushReaction.POPPED` was `DESTROY`.
- Animals that burn to death drop raw meat, because Minecraft looks up the cooked version in the smelting recipes, and those are gone.

- [x] **Step 3: Status**

Step 1 is done, next is the plan for step 2 (tribes with players only, discovery states and the Chronicle). Remove the paragraph about checking Java 25. Add the three open questions from the top of this plan, each with a recommendation.

- [x] **Step 4: Run everything once more, commit and push**

```bash
./gradlew build runGameTestServer
git add -A && git commit -m "docs: record that build step 1 is done"
git push -u origin HEAD
```

Expected: `BUILD SUCCESSFUL`, `All 31 required tests passed`, and a green run on GitHub.
