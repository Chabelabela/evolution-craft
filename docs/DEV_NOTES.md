# Developer notes

Technical facts for building this mod, checked against Minecraft 26.4.1 and NeoForge 26.4.1.5-beta on 2026-12-25. Add what you learn and correct what turns out to be wrong. How the game plays belongs in `docs/GAME_DESIGN.md`.

## Versions

| What | Version | Note |
|---|---|---|
| Minecraft | 26.4.1 | Not obfuscated, so the real names are in the code |
| NeoForge | 26.4.1.5-beta | No stable release for 26.4 yet. Keep it pinned and upgrade on purpose |
| ModDevGradle | 2.0.151 | Plugin `net.neoforged.moddev`, in `build.gradle` |
| Gradle | 9.9.4 | Needs 9.1 or newer. SHA-256 of the `-bin.zip`: `b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b` |
| Java | 25 | To compile and run the game. Gradle itself can run on Java 21 |
| Pack versions | Resources 104.0, data 129.0 | `min_format` and `max_format` in `pack.mcmeta` |

## Setting up a machine

```bash
apt-get update && apt-get install -y openjdk-25-jdk-headless libegl1 libegl-mesa0
```

Java 25 is for the game. The two EGL packages are for opening its window without a screen. Installing Java 25 also makes it the default `java`; switch back with `update-alternatives --set java /usr/lib/jvm/java-21-openjdk-amd64/bin/java` (same for `javac`) if other projects need 21.

The owner's cloud environment for mods has a setup script that does all of this when a new session starts, and keeps Java 21 as the default.

## Commands

| Command | Does | Takes |
|---|---|---|
| `./gradlew build` | Builds the mod into `build/libs`. The first time on a machine it also downloads and prepares the game | 5 seconds, the first time 3 minutes |
| `./gradlew runGameTestServer` | Runs all tests inside the game and stops | 20 seconds |
| the same with `-Ptests='evolutioncraft:ground/*'` | Runs the tests of one class, here `GroundTest` | 15 seconds |
| the same with `-Ptests='evolutioncraft:*' -Prepeat=20` | Runs every test 20 times, to find unreliable ones | 45 seconds |
| `tools/play.sh` | Plays the scenes in `tools/scenes` in the real game, without a screen, and takes pictures. With a file name it plays only that scene. The script explains how to write one | 3 minutes, one scene 1 to 2 minutes |
| `tools/screenshot.sh picture.png` | Opens the real game up to its first screen and takes a picture | 45 seconds |
| `python3 tools/art.py` | Draws the textures and writes the models. Needs Pillow | 1 second |

- `runGameTestServer` doesn't need Minecraft's EULA. A normal server (`runServer`) does, and accepting it is up to the owner.
- GitHub builds and tests every push that changes more than documents. To see the result: `gh api "repos/chabelabela/evolution-craft/actions/runs?per_page=1" --jq '.workflow_runs[0] | {status, conclusion}'`

### The game's source

The only complete documentation for 26.4. After the first build:

```bash
unzip -qo build/moddev/artifacts/minecraft-patched-26.4.1.5-beta-sources.jar -d build/mcsrc   # Minecraft's code and data files
unzip -qo ~/.gradle/caches/modules-2/files-2.1/net.neoforged/neoforge/26.4.1.5-beta/*/neoforge-26.4.1.5-beta-sources.jar -d build/neosrc
```

## How the project is laid out

- The Java packages are the parts in section 14 of the spec. So far there's `world`, and `mixin` for changes to Minecraft's own classes. Each part registers its own blocks and items, as `world/WorldContent` does.
- `src/gametest` holds the tests and the player for scenes. They belong to the mod during development but aren't in the finished `.jar`.
- Names (`en_us.json`) and drops (`loot_table`) are written by hand. Textures, models and blockstates come from `tools/art.py`. `ContentTest` fails when a block or item has no name, model or drop.

## The rules of the world

Most are data files under `src/main/resources/data`, and the rest is in `world`. What the files don't tell:

- They only change new worlds. A world that already has a Nether keeps it.
- The filter in `pack.mcmeta` removes every recipe and advancement in the `minecraft` namespace, so ours must be in `evolutioncraft`. It only covers packs that load before ours. NeoForge brings its own copies of some vanilla files, so the mod has to load after NeoForge (`ordering = "AFTER"` in `neoforge.mods.toml`).
- Minecraft calls a world without a Nether and an End experimental and shows warnings. Data can't change that, so `WorldDimensionsMixin` does.
- Which land belongs to which climate is code, not data, and the same for every normal world type. `OverworldBiomeBuilderMixin` puts real land in place of the three fantasy lands. The world type "Single Biome" still offers them, because there the player picks one.
- `neoforge:remove_features` only reaches what a biome lists itself. Giant mushrooms are inside `dark_forest_vegetation` and grow from bone meal too, and some glow berries are inside `moss_patch_ceiling`. Those features are replaced with `{"type": "minecraft:no_op"}`, which places nothing, wherever it's used.
- The default of a game rule is code too. `GameRulesMixin` changes it for `locator_bar`, so a player or server can still switch the bar on.
- `TutorialStepsMixin` ends Minecraft's tutorial after its first step, moving and looking around. The player's settings remember the next step, so without the mod the tutorial goes on from there.
- Every new creature passes through `EntityType.create`. Vanilla returns null there for monsters on peaceful difficulty, so everything that calls it can cope with that. `Banished` uses it.
- Phantoms, patrols, village cats, sieges and wandering traders don't come from biomes. They're five separate spawners, removed with `ModifyCustomSpawnersEvent`.
- Animals that burn to death drop raw meat, because Minecraft looks up the cooked version in the smelting recipes, and those are gone.

## Tests inside the game

- A test is a static method with a `GameTestHelper`, in a class that `GameTests` lists. `everythingHasAName` in `ContentTest` becomes `evolutioncraft:content/everything_has_a_name`.
- The test server's own world is a flat desert. `Wild.level(helper)` is a second dimension with normal land and always the same seed. It only exists in tests, because `src/gametest/resources` replaces the world type that the test server uses (`flat_all_dimensions`).
- Each test has an empty area of 5 by 5 by 5 blocks (`evolutioncraft:empty`). Only that area is sure to be awake. Creatures next to it may stand still, depending on where the test happens to run.
- Nothing bigger than that area grows in it, trees and giant mushrooms for example. A test that they don't grow would always pass there, so it belongs in `Wild`.
- `assertEntityNotPresent` without a position only looks inside that area, so it passes when the creature is next to it. `assertEntitiesPresent(type, pos, 0, distance)` looks around a place.
- A test that has only failed to compile hasn't proved anything. Take its rule away once, see it fail, and put the rule back. In step 1 this uncovered three checks that looked at nothing, and two rules without any test.
- The same seed gives the same land and caves, but slightly different trees each time, in plain Minecraft too. The start of a new world is a clearing, so it moves with them. Don't expect exact places or numbers.

## What to use in 26.4

All of these are in the source of this version. Many guides still show older names.

| To | Use |
|---|---|
| Allow or stop a single spawn | `FinalizeSpawnEvent` for natural ones, `Banished` for a kind of creature that must never appear |
| Name an entity type, or ask for its tags | Constants in `EntityTypes` (older: `EntityType`), `BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type).is(tag)` |
| Read what a biome spawns | `biome.getAttributes().applyModifier(EnvironmentAttributes.NATURAL_MOB_SPAWNS, MobSpawnSettings.EMPTY)`. Spawns are an environment attribute now |
| Choose the world spawn, or where someone wakes after dying | `LevelEvent.CreateSpawnPosition`, `PlayerRespawnPositionEvent` |
| Save data on a player, entity, chunk or block entity | `AttachmentType` with `serialize`, `copyOnDeath` and `sync` |
| Save data for the whole world | `SavedDataType(id, constructor, codec)` |
| Add a datapack registry or a data map | `NewDatapackRegistryEvent`, `RegisterDataMapTypesEvent` |
| Send messages between client and server | `RegisterPayloadHandlersEvent`, `PayloadRegistrar` |
| Notice an advancement, or take it back | `AdvancementEvent.AdvancementEarnEvent`, `PlayerAdvancements.award` and `revoke` |
| Drop no experience | `EntityJoinLevelEvent`, stopping every `ExperienceOrb` |
| Decide which tool breaks what, and how fast | `PlayerEvent.HarvestCheck`, `PlayerEvent.BreakSpeed` |
| Know who is crafting, inside a recipe | `CommonHooks.getCraftingPlayer()` |
| Draw on the HUD | `RegisterHudLayersEvent`, `VanillaHudLayers` (older: GUI layers) |
| Make a screen | Override `extractRenderState` and `extractBackground`, draw with `GuiGraphicsExtractor` (older: `render`, `GuiGraphics`) |
| Draw a block entity | `createRenderState`, `extractRenderState`, `submit` |
| Add a key or an entity model | `RegisterKeyMappingsEvent`, `EntityRenderersEvent.RegisterLayerDefinitions` |
| Add things to world generation | `worldgen/feature` (older: `configured_feature`), `worldgen/placed_feature`, and a biome modifier `neoforge:add_features` |
| Write a loot table | `condition` with one object, `modifier` with one object or a list (older: `conditions`, `functions`) |
| Give a block its sound and what a piston does to it | `BlockSoundSets`, `PushReaction.POPPED` (older: `SoundType`, `DESTROY`) |
| Get what a block drops | `Block.getDrops(state, level, pos, blockEntity, entity, tool)`, all six |

**Vanilla parts to reuse:** `Item.Properties.spear(...)` and `wooden_spear`; `straw_bed` (for sleeping, never sets the spawn, breaks when you leave it); `RecipeType.CAMPFIRE_COOKING`; `MenuType.GENERIC_9x2` (two-row container); `MultifaceBlock` (for hand prints); `HumanoidMobRenderer`; the berry features `patch_berry_common`, `patch_berry_bush` and `patch_berry_rare`; brushable blocks.

**Wolves** spawn only in forest, grove, old growth pine and spruce taiga, savanna plateau, snowy taiga, sparse jungle, taiga and wooded badlands.

## Traps

- **The height of land that isn't loaded** is the bottom of the world, without any error. Call `level.getChunk(pos)` before `getHeightmapPos`.
- **`hasChunk` on the client's level** always says yes. Ask `level.getChunkSource().hasChunk(x, z)`.
- **Pictures can come too early.** A busy machine draws only a few frames per second, so new land or a changed block shows up late. `wait` in a scene waits until the land is there and ten finished frames have been drawn, for up to 2 minutes. On 4 cores, play at most two scenes at the same time.
- **Speed 0 in `PlayerEvent.BreakSpeed`** makes blocks without hardness (dead coral) unbreakable, because 0 is divided by 0.
- **The game sometimes hangs while starting** (once in about 25 starts here). The last line in the log is `Backend library: LWJGL ...`, and `jstack` gets no answer. It's a deadlock inside Minecraft's own start-up, not our code: LWJGL looks up a library (`SharedLibraryUtil.getLibraryPath`) while the online-services thread loads Java's `libextnet.so`, and each holds a lock the other needs. End it with `kill -9` and start again. Both scripts in `tools` do that by themselves.
- **`Couldn't find matching GLX visual`:** on a virtual display the game needs `SDL_VIDEO_FORCE_EGL=1`, which both scripts set. Minecraft 26.4 opens its window with SDL, not GLFW.
- **`Failed to create backend Vulkan` and `Failed to open OpenAL device`** in the log are normal on a machine without a graphics card or sound. The game carries on with OpenGL and without sound.

## Other mods

On 2026-12-25, for NeoForge 26.4.1:

- **Available:** JEI (beta), Jade, GeckoLib, SmartBrainLib, TerraBlender (beta), Lithostitched, GuideME (alpha), YACL, Cloth Config, Sodium, Iris, JourneyMap, Distant Horizons.
- **Not available:** Create, KubeJS, Patchouli, Modonomicon, Curios, TerraFirmaCraft, Immersive Engineering.

## Not tried yet

- A normal dedicated server (it needs the EULA), and the mod in the normal launcher. The finished `.jar` does load in a normal NeoForge server installation. That was tried with the installation's test server, which starts there but never finishes, with or without our mod.
- Our own entities, screens and HUD, and JUnit through ModDevGradle (`unitTest { enable() }`).
