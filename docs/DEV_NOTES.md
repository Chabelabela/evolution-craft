# Developer notes

Technical facts for building this mod, checked against Minecraft 26.4.1 and NeoForge 26.4.1.5-beta on 2026-12-25. Add what you learn and correct what turns out to be wrong. How the game plays belongs in `docs/GAME_DESIGN.md`.

There's no Gradle project in the repository yet. Build step 1 creates it, and the commands below work from then on. They were tried in a throwaway project with the build files shown here.

## Versions

| What | Version | Note |
|---|---|---|
| Minecraft | 26.4.1 | Not obfuscated, so the real names are in the code |
| NeoForge | 26.4.1.5-beta | No stable release for 26.4 yet. Keep it pinned and upgrade on purpose |
| ModDevGradle | 2.0.151 | Plugin `net.neoforged.moddev` |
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
| `./gradlew createMinecraftArtifacts` | Downloads and prepares the game, needed once per machine | 3 minutes |
| `./gradlew runGameTestServer` | Runs the tests inside the game and stops | 40 to 60 seconds |
| `tools/screenshot.sh picture.png` | Opens the real game without a screen and takes a picture | 45 seconds |

`runGameTestServer` doesn't need Minecraft's EULA. A normal server (`runServer`) does, and accepting it is up to the owner.

### The game's source

The only complete documentation for 26.4. After `createMinecraftArtifacts`:

```bash
unzip -qo build/moddev/artifacts/minecraft-patched-26.4.1.5-beta-sources.jar -d build/mcsrc   # Minecraft's code and data files
unzip -qo ~/.gradle/caches/modules-2/files-2.1/net.neoforged/neoforge/26.4.1.5-beta/*/neoforge-26.4.1.5-beta-sources.jar -d build/neosrc
```

## Build files that work

`settings.gradle`:

```groovy
pluginManagement { repositories { gradlePluginPortal(); maven { url = 'https://maven.neoforged.net/releases' } } }
rootProject.name = 'evolutioncraft'
```

`build.gradle`:

```groovy
plugins { id 'java-library'; id 'net.neoforged.moddev' version '2.0.151' }
java.toolchain.languageVersion = JavaLanguageVersion.of(25)
neoForge {
    version = '26.4.1.5-beta'
    runs {
        client { client() }
        gameTestServer { type = 'gameTestServer'; systemProperty 'neoforge.enabledGameTestNamespaces', 'evolutioncraft' }
    }
    mods { evolutioncraft { sourceSet sourceSets.main } }
}
```

`gradle.properties`: `org.gradle.jvmargs=-Xmx3G`, `org.gradle.parallel=true`, `org.gradle.caching=true`.

`META-INF/neoforge.mods.toml` needs `modLoader="javafml"`, `loaderVersion="[1,)"`, `license`, and a `[[mods]]` block with `modId`, `version` and `displayName`.

## World rules that need only data files

Tried with tests in the game. Paths are under `src/main/resources`.

| Rule | File | Content | Result |
|---|---|---|---|
| No vanilla recipes and advancements | `pack.mcmeta` | `"filter": {"block": [{"namespace": "^minecraft$", "path": "^recipe/.*"}, {"namespace": "^minecraft$", "path": "^advancement/.*"}]}` | 2107 and 1919 down to 0 |
| Only the overworld | `data/minecraft/worldgen/world_preset/normal.json` | Vanilla's file with only the `minecraft:overworld` entry | No Nether, no End |
| No structures | All 52 files in `data/minecraft/tags/worldgen/biome/has_structure/` | `{"replace": true, "values": []}` | 52 down to 0 |
| No monsters | `data/evolutioncraft/neoforge/biome_modifier/banish.json` | `{"type": "neoforge:remove_spawns", "biomes": {"type": "neoforge:any"}, "entity_types": "#evolutioncraft:banished"}` | Only ocelots are left, in the two jungle biomes. All 44 biomes with animals still have them |

- These change new worlds. A world that already has a Nether keeps it.
- Phantoms, patrols, village cats, sieges and wandering traders don't come from biomes. They're five separate spawners, removed in code with `ModifyCustomSpawnersEvent`.
- Our own recipes and advancements must be in the `evolutioncraft` namespace, or the filter removes them too.

## A test inside the game

In the mod's constructor, with `modBus` as its `IEventBus`:

```java
DeferredRegister<Consumer<GameTestHelper>> tests = DeferredRegister.create(Registries.TEST_FUNCTION, "evolutioncraft");
tests.register("only_overworld", () -> helper -> {
    int extra = helper.getLevel().registryAccess().lookupOrThrow(Registries.WORLD_PRESET)
        .getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions().dimensions().size() - 1;
    if (extra == 0) helper.succeed(); else helper.fail(Component.literal(extra + " extra dimensions"));
});
tests.register(modBus);
```

And `data/evolutioncraft/test_instance/only_overworld.json`:

```json
{"type": "minecraft:function", "function": "evolutioncraft:only_overworld", "environment": "minecraft:default",
 "structure": "minecraft:empty", "max_ticks": 20, "setup_ticks": 1, "required": true}
```

## What to use in 26.4

All of these are in the source of this version. Many guides still show older names.

| To | Use |
|---|---|
| Allow or stop a single spawn | `FinalizeSpawnEvent` |
| Read what a biome spawns | `biome.getAttributes().applyModifier(EnvironmentAttributes.NATURAL_MOB_SPAWNS, MobSpawnSettings.EMPTY)`. Spawns are an environment attribute now |
| Choose the world spawn, or where someone wakes after dying | `LevelEvent.CreateSpawnPosition`, `PlayerRespawnPositionEvent` |
| Save data on a player, entity, chunk or block entity | `AttachmentType` with `serialize`, `copyOnDeath` and `sync` |
| Save data for the whole world | `SavedDataType(id, constructor, codec)` |
| Add a datapack registry or a data map | `NewDatapackRegistryEvent`, `RegisterDataMapTypesEvent` |
| Send messages between client and server | `RegisterPayloadHandlersEvent`, `PayloadRegistrar` |
| Notice an advancement, or take it back | `AdvancementEvent.AdvancementEarnEvent`, `PlayerAdvancements.award` and `revoke` |
| Drop no experience | `LivingExperienceDropEvent`, `BlockDropsEvent` |
| Decide which tool breaks what, and how fast | `PlayerEvent.HarvestCheck`, `PlayerEvent.BreakSpeed` |
| Know who is crafting, inside a recipe | `CommonHooks.getCraftingPlayer()` |
| Draw on the HUD | `RegisterHudLayersEvent`, `VanillaHudLayers` (older: GUI layers) |
| Make a screen | Override `extractRenderState` and `extractBackground`, draw with `GuiGraphicsExtractor` (older: `render`, `GuiGraphics`) |
| Draw a block entity | `createRenderState`, `extractRenderState`, `submit` |
| Add a key or an entity model | `RegisterKeyMappingsEvent`, `EntityRenderersEvent.RegisterLayerDefinitions` |
| Add things to world generation | `worldgen/feature` (older: `configured_feature`), `worldgen/placed_feature` |

**Vanilla parts to reuse:** `Item.Properties.spear(...)` and `wooden_spear`; `straw_bed` (for sleeping, never sets the spawn, breaks when you leave it); `RecipeType.CAMPFIRE_COOKING`; `MenuType.GENERIC_9x2` (two-row container); `MultifaceBlock` (for hand prints); `HumanoidMobRenderer`; the berry features `patch_berry_common`, `patch_berry_bush` and `patch_berry_rare`; brushable blocks.

**Wolves** spawn only in forest, grove, old growth pine and spruce taiga, savanna plateau, snowy taiga, sparse jungle, taiga and wooded badlands.

## Traps

- **The game sometimes hangs while starting** (once in about 25 starts here). The last line in the log is `Backend library: LWJGL ...`, and `jstack` gets no answer. It's a deadlock inside Minecraft's own start-up, not our code: LWJGL looks up a library (`SharedLibraryUtil.getLibraryPath`) while the online-services thread loads Java's `libextnet.so`, and each holds a lock the other needs. End it with `kill -9` and start again. `tools/screenshot.sh` does that by itself.
- **`Couldn't find matching GLX visual`:** on a virtual display the game needs `SDL_VIDEO_FORCE_EGL=1`, which `tools/screenshot.sh` sets. Minecraft 26.4 opens its window with SDL, not GLFW.
- **`Failed to create backend Vulkan` and `Failed to open OpenAL device`** in the log are normal on a machine without a graphics card or sound. The game carries on with OpenGL and without sound.

## Other mods

On 2026-12-25, for NeoForge 26.4.1:

- **Available:** JEI (beta), Jade, GeckoLib, SmartBrainLib, TerraBlender (beta), Lithostitched, GuideME (alpha), YACL, Cloth Config, Sodium, Iris, JourneyMap, Distant Horizons.
- **Not available:** Create, KubeJS, Patchouli, Modonomicon, Curios, TerraFirmaCraft, Immersive Engineering.

## Not tried yet

Creating and playing a world through the real window, our own entities, screens and models, and JUnit through ModDevGradle (`unitTest { enable() }`).
