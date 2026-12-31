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
| `./gradlew test` | Runs the plain tests, without the game. `build` runs them too | 3 seconds |
| `./gradlew runGameTestServer` | Runs all tests inside the game and stops | 30 seconds |
| the same with `-Ptests='evolutioncraft:ground/*'` | Runs the tests of one class, here `GroundTest`. The pattern only understands `*` and `?`, so it can't list two classes | 15 seconds |
| the same with `-Ptests='evolutioncraft:*' -Prepeat=20` | Runs every test 20 times, to find unreliable ones | 2 minutes |
| `tools/play.sh` | Plays the scenes in `tools/scenes` in the real game, without a screen, and takes pictures. With file names it plays only those. The script explains how to write one | About 15 minutes, one scene 1 to 2 minutes |
| `tools/screenshot.sh picture.png` | Opens the real game up to its first screen and takes a picture | 45 seconds |
| `python3 tools/art.py` | Draws the textures and writes the models. Needs Pillow | 1 second |
| `python3 tools/chronicle_art.py` | Paints the Chronicle: the wall, the drawings and the button. Needs Pillow | 1 second |

- `runGameTestServer` doesn't need Minecraft's EULA. A normal server does, and the owner allowed Claude on 2026-12-26 to accept it for tests.
- GitHub builds and tests every push that changes more than documents. To see the result: `gh api "repos/chabelabela/evolution-craft/actions/runs?per_page=1" --jq '.workflow_runs[0] | {status, conclusion}'`

### A normal server

The finished `.jar` on a server as players would run it, in an empty folder outside the project:

```bash
export PATH=/usr/lib/jvm/java-25-openjdk-amd64/bin:$PATH
curl -sSfLO https://maven.neoforged.net/releases/net/neoforged/neoforge/26.4.1.5-beta/neoforge-26.4.1.5-beta-installer.jar
java -jar neoforge-26.4.1.5-beta-installer.jar --installServer .   # 8 seconds
mkdir mods && cp /path/to/the/project/build/libs/evolutioncraft-*.jar mods/
echo eula=true > eula.txt
printf 'server-ip=127.0.0.1\nonline-mode=false\nwhite-list=false\nlevel-seed=1\nspawn-protection=0\n' > server.properties   # only this machine can reach it
./run.sh nogui
```

- **Without `white-list=false` nobody gets in.** It's on by default in 26.4. And `whitelist add` doesn't help players of a development client: it looks the name up at Mojang and writes down the id of the real account with that name.
- **Without `spawn-protection=0`** players who aren't operators can't click on anything within 16 blocks of the start.
- `An exception occurred processing Appender DebugFile` in the log is Minecraft's own: it tries a network library for Macs.

**Two real players on it,** as tried on 2026-12-26 and 2026-12-27: two copies of the project, each with its own `--username` in the run `scene` of `build.gradle`, and `tools/play.sh` in both at the same time with a different `PLAY_DISPLAY`. The scene player still lacks two steps for this. One joins the server and then waits like `world` does:

```java
ConnectScreen.startConnecting(new TitleScreen(), minecraft, ServerAddress.parseString(address), new ServerData("test", address, ServerData.Type.OTHER), false, null);
```

The other goes on reading `build/scene/steps.txt` for new lines, so that both can act by turns while they play. A small program between them and the server that passes everything on 100 milliseconds late shows how it plays over the internet. In single-player the game hands its messages over in memory, so only this way are they really written and read.

### The game's source

The only complete documentation for 26.4. After the first build:

```bash
unzip -qo build/moddev/artifacts/minecraft-patched-26.4.1.5-beta-sources.jar -d build/mcsrc   # Minecraft's code and data files
unzip -qo ~/.gradle/caches/modules-2/files-2.1/net.neoforged/neoforge/26.4.1.5-beta/*/neoforge-26.4.1.5-beta-sources.jar -d build/neosrc
```

## How the project is laid out

- The Java packages are the parts in section 14 of the spec. So far there are `world`, `tribe`, `knowledge`, `crafting`, `fire`, `animals`, `survival` and `client`, and `mixin` for changes to Minecraft's own classes. Each part registers its own content, as `world/WorldContent` does, and its own commands. Minecraft puts everything that starts with `/evolutioncraft` together.
- Rules that don't need Minecraft are plain Java, with plain tests in `src/test`. So far that's what a player and a tribe know (`PlayerKnowledge`, `TribeKnowledge`), what's needed to end the age (`StillNeeded`), what a strike breaks off a stone (`Cells`, `Strike`), what wood and rain do to a fire (`Fire`), and how cold somebody gets (`Warmth`). `WarmthTest` holds the table of section 5 of the spec, so change both together.
- `src/gametest` holds the tests inside the game and the player for scenes. They belong to the mod during development but aren't in the finished `.jar`.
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
- **Every solid block has to be on Minecraft's list** `data/minecraft/tags/block/blocks_motion_no_leaves.json`, or it rains and snows through it and it's no roof for the cold. Minecraft doesn't look at the shape. `ContentTest` fails when one is missing.
- **Something new that grows in a biome moves everything else there,** because Minecraft rolls its dice in order. So a version with a new feature makes slightly different worlds from the same seed.

## Tribes and discoveries

- **To add a discovery:** write its file in `data/evolutioncraft/evolutioncraft/knowledge` (place on the wall, kind, thoughts, needs), its words in `en_us.json` and its drawing in `tools/chronicle_art.py`. Then make it happen: with a hidden advancement `advancement/knowledge/<the same name>`, or by calling `Knowledge.discover(player, key)` where Minecraft has no trigger. `ChronicleTest` fails when a piece is missing.
- **To ask what a player may do:** `Knowledge.of(player).canUse(key)`. It also works on the player's own computer, but only for that player.
- **To keep something about a tribe:** a `Tribe` is an attachment holder like a player or a chunk. Register an `AttachmentType` with `serialize`, then use `Tribes.of(player).getData(type)` and `setData`. `tribe` itself doesn't have to change. Tribes are saved every time the world is, so nobody has to mark them as changed.
- **When a player moves to another tribe,** `JoinedTribeEvent` comes, with the old tribe still readable.
- **When a player may know something else,** `KnowledgeChangedEvent` comes, also when they enter the world and when they wake up after dying. That's the moment to refresh whatever their own computer shows.
- The player's own computer gets a copy of what the tribe knows (`tribe_view`). The server never reads that copy, because items someone already carries can cause a discovery before the copy is there. `Knowledge` refreshes it after every change.
- A hidden advancement is always taken back, also when it counted. That's safe inside the handler, because `getCompletedCriteria()` returns a new list.
- What only matters on the player's own computer, such as what they've looked at, is kept with `getConnection().getSessionData()`, separately for each world and server. Its attachment type has a serializer, no `sync`, and is registered on the client only (`client/Seen`).
- To try things out: `/evolutioncraft discover`, `tell`, `think`, `learn` and `join`. `discover` keeps to the rules, `learn` doesn't, and `learn everything` fills the wall.

## Stone, wood and recipes

- **To add a shape of stone:** a file in `data/evolutioncraft/evolutioncraft/knapping_shape` with its `cells`, what it `makes`, the discovery it's `drawn_at` in the Chronicle and, if finishing it is one, its `discovery`. `ShapesTest` fails when it takes more than 8 strikes, `ChronicleTest` when it names a discovery that doesn't exist.
- **To add a recipe:** a file in `data/evolutioncraft/recipe`, and its id under `opens` in the discovery it belongs to. The recipe book shows it from then on. If that discovery is an idea, nobody can make it before the tribe has thought it through. Set `"show_notification": false`, because Minecraft announces new recipes with a sound. `MadeInTheHandsTest` finds recipes that no discovery opens, or that aren't quiet.
- **A tool that also goes into the grid** extends `StoneTool`. It then loses one use there, and the recipe book takes it even when it's worn.
- **How often a tribe has made a shape** is in `ShapesMade`, on the tribe, with a copy on each player for their screen.
- The flint on the ground is drawn from its cells by `FlintCoreRenderer`. Its model file only says what its dust looks like.
- `tools/art.py` has helpers for items (`drawing`), spears, slabs and stairs.
- There's room for one short line above the hotbar, and `ShortLine` decides which. Add a new one in `HowTo.line`. It should only come while it matters and is new to the player.

## Fire, cold and food

- **To add fuel:** `data_maps/item/fuel.json`, in minutes. **Something to cook:** a recipe of the type `minecraft:campfire_cooking`, opened by a discovery like any other recipe. **Warm clothes:** the item tag `warm_clothes`. **An animal with a hide:** the entity type tag `has_a_hide`. **Something that gives embers:** the block tag `burning_wood`.
- **Everything that burns, cooks or spoils asks `PassingTime.now(level)`** and works out how much has gone by since it last looked. Try such things also in a world whose clock is behind the game time (`/time set 0`), and open it again: that once made everything there billions of ticks old. Minecraft's own clocks don't fit: the game time doesn't count the hours that everyone sleeps through, and the time of day can be stopped and put back by commands.
- `Home` says where a tribe lives, and `TribeFires` which fires its players have lit. `FirePits` finds fires around a place. It's quick, because burning and glowing pits are on Minecraft's list of points of interest, the one that villagers find beds with. Both only know land that has been loaded once.
- The fire screen is a menu without slots (`FireMenu`). So Minecraft checks by itself that the player is still there, and two numbers go to the screen. What the player knows is on their own computer already.
- The strength of the cold is in `Settings`: `config/evolutioncraft-synced.toml`, on a server the server's. A change works at once. A copy in the folder `syncedconfig` of a world counts for that world only.
- By the formula of the spec a forest is a little cold even on a dry day (0.8 points). That costs about half the warmth in a whole day without fire.

## Animals

- **What's inside an animal** is its own loot table, plus `inside_an_animal` for all of them. `LeavesABody` puts both together, and a moment later, when the animal drops exactly these stacks, `AnimalBody` takes them and the animal's place. Everything else it drops (a saddle, a chest) falls down. The entity type tag `leaves_a_body` says which animals do this, `has_a_hide` which have one hide, `has_big_bones` and `gives_raw_meat` what else is in them.
- **To add a kind of fur:** a line in `Fur` and one in `FURS` in `tools/art.py`, which paints everything: three hides, four pieces of clothing, what they look like when worn, and the rug. `everyFurHasItsPictures` in `ContentTest` fails if something is missing. The name is the animal's own.
- **To keep the fur in a recipe:** the types `evolutioncraft:keeps_fur` (like `minecraft:crafting_shapeless`) and `evolutioncraft:smoking_keeps_fur` (like `minecraft:campfire_cooking`).
- **Something that cuts up animals:** the item tag `cuts_up_animals`. How long it takes is in `CuttingUp`.
- `BodyRenderer` makes the animal once more from its saved data and draws that, lying on its side. So every animal looks as it did when it was alive, also those of other mods.
- What wild wolves do is in `WildWolves`. Blood is on Minecraft's list of points of interest, as fires are, so they find it quickly.
- **Big animals are rarer than their weight says,** because most places between trees are too narrow for them. In taigas mammoths have a weight of 12, and there are about 4 herds in 1000 chunks. To count, load land with `/forceload add` on a server and ask `/execute if entity @e[type=…]`.
- `MammothModel` and the end of `tools/art.py` have the same boxes and the same places on the sheet. Change both together.

## Tests inside the game

- A test is a static method with only a `GameTestHelper`, in a class that `GameTests` lists. `everythingHasAName` in `ContentTest` becomes `evolutioncraft:content/everything_has_a_name`. Private methods aren't tests.
- `Players.join(helper)` brings in a player who's treated like a real one, and `Players.leaveAndSucceed` ends the test. Minecraft's own `makeMockServerPlayerInLevel` gives everyone the same name, so commands can't tell them apart. They're in survival mode, although the world of the tests is a creative one.
- `Players.click` right-clicks a point of a block with what's in the main hand. To hold a button, click and then call `player.doTick()` once per tick.
- To make something in the grid: `player.inventoryMenu.getInputGridSlots().get(slot).set(stack)`. What it makes is in `getResultSlot()` at once, and `clicked(InventoryMenu.RESULT_SLOT, 0, ContainerInput.PICKUP, player)` takes it. The recipe book is `handlePlacement`. `MadeInTheHandsTest` has examples of all three.
- To run a command: `server.getCommands().performPrefixedCommand(source.withCallback((success, result) -> …), "evolutioncraft …")`. The callback says whether it worked. `CommandsTest` has an example.
- To check what's saved: `server.getDataStorage().saveAndJoin()`, then read the file again with a new `SavedDataStorage`. For a tribe, `Players.savedAndLoadedTribe` does both. Save once before the change too. New data always counts as changed, so a test with only one save passes even if no later change would ever be saved.
- The test server's own world is a flat desert. `Wild.level(helper)` is a second dimension with normal land and always the same seed. It only exists in tests, because `src/gametest/resources` replaces the world type that the test server uses (`flat_all_dimensions`).
- Each test has an empty area of 5 by 5 by 5 blocks (`evolutioncraft:empty`). Only that area is sure to be awake. Creatures next to it may stand still, depending on where the test happens to run.
- Nothing bigger than that area grows in it, trees and giant mushrooms for example. A test that they don't grow would always pass there, so it belongs in `Wild`.
- **There are four lists in `GameTests`:** tests that begin in the morning and may take a while, tests that turn the clock and make rain (`Sky`), tests of the evening, and tests of the night. All tests of a list run at the same time in one world, so whatever `Sky` changes has to be over within the same tick. What needs room or a forest goes far away with `FarAway`.
- The clock can't be set when the lists are made, because the game has none yet. A `.mcfunction` in `src/gametest/resources` does it when a list starts.
- Creatures more than a few blocks from their test only move with `level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing(pos), 5)`, which lasts 300 ticks. `WolvesTest` has an example.
- Nothing can hurt a player whose computer hasn't said yet that it has loaded the world. `Players.join` says it for them.
- `player.doTick()` can be called many times within one tick. It doesn't raise `tickCount`, and new items are only noticed after `player.inventoryMenu.broadcastChanges()`.
- `Bodies` makes dead animals, puts a player in front of them and holds the button. To let animals think without waiting, call `targetSelector.tick()` yourself, as `HuntingTest` does.
- An animal doesn't notice who hurts it in the very tick in which it appears. `thenIdle(3)` first.
- `runAtTickTime` and `onEachTick` inside another `onEachTick` crash the server. Use `helper.startSequence()`.
- Relative height 0 is the first free layer, so what needs ground there needs a block below it first.
- `assertEntityNotPresent` without a position only looks inside that area, so it passes when the creature is next to it. `assertEntitiesPresent(type, pos, 0, distance)` looks around a place.
- A test that has only failed to compile hasn't proved anything. Take its rule away once, see it fail, and put the rule back. In step 1 this uncovered three checks that looked at nothing, and two rules without any test.
- The same seed gives the same land and caves, but slightly different trees each time, in plain Minecraft too. The start of a new world is a clearing, so it moves with them. Don't expect exact places or numbers.

## What to use in 26.4

All of these are in the source of this version. Many guides still show older names.

| To | Use |
|---|---|
| Allow or stop a single spawn | `FinalizeSpawnEvent` for natural ones, `Banished` for a kind of creature that must never appear |
| Name an entity type, or ask for its tags | Constants in `EntityTypes` (older: `EntityType`; for block entities `BlockEntityTypes`), `BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type).is(tag)` |
| Read what a biome spawns | `biome.getAttributes().applyModifier(EnvironmentAttributes.NATURAL_MOB_SPAWNS, MobSpawnSettings.EMPTY)`. Spawns are an environment attribute now |
| Choose the world spawn, or where someone wakes after dying | `LevelEvent.CreateSpawnPosition`, `PlayerRespawnPositionEvent` |
| Save data on a player, entity, chunk or block entity | `AttachmentType` with `serialize`, `copyOnDeath` and `sync` |
| Save data for the whole world | `SavedDataType(id, constructor, codec)` |
| Add a datapack registry or a data map | `NewDatapackRegistryEvent`, `RegisterDataMapTypesEvent` |
| Send messages between client and server | `RegisterPayloadHandlersEvent`, `PayloadRegistrar` |
| Notice an advancement, or take it back | `AdvancementEvent.AdvancementProgressEvent` with `getAdvancementProgress().isDone()`, and `PlayerAdvancements.revoke`. `AdvancementEarnEvent` never comes for hidden ones, which have no `display` |
| Add a command | `RegisterCommandsEvent`, `Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)`, `ResourceArgument` for an entry of a registry |
| Drop no experience | `EntityJoinLevelEvent`, stopping every `ExperienceOrb` |
| Decide which tool breaks what, and how fast | `PlayerEvent.HarvestCheck`, `PlayerEvent.BreakSpeed` |
| Stop a recipe for one player | A mixin, see `CraftingMenuMixin`. `CommonHooks.getCraftingPlayer()` doesn't help: it's only set while the grid works out what stays behind, and null while it works out what it makes |
| Leave something behind in the grid | Override `getCraftingRemainder(ItemInstance)` in the item |
| Notice that somebody made something | The trigger `minecraft:recipe_crafted` with the key `recipes`. A wrong key in an advancement stops the whole world from loading |
| Do something with Minecraft's own item on a block | `UseItemOnBlockEvent` in the phase `ITEM_AFTER_BLOCK`, and `cancelWithResult` |
| Do something while the button is held | `player.startUsingItem(hand)` in the item's `useOn`, then `onUseTick`. See the trap about quick clicks |
| Do something when a block breaks | `BreakBlockEvent` (older: `BlockEvent.BreakEvent`), or the item's `mineBlock`, which comes just before the block goes and only in survival mode. Drops see the tool as it was before |
| Add drops to one of Minecraft's blocks | A file in `loot_modifiers` with `neoforge:add_table`. All files there are loaded, there's no list to add them to |
| Make a block burn | `data/neoforge/data_maps/block/flammable.json` |
| Draw on the HUD | `RegisterHudLayersEvent`, `VanillaHudLayers` (older: GUI layers). `WarmthBar` has an example |
| Write a line above the hotbar | On the server `player.sendOverlayMessage(…)`, on the client `minecraft.gui.hud.setOverlayMessage(…)`. It stays for 60 ticks and fades in the last 20. `HudAccessor` tells how many are left, so that a line that keeps coming back doesn't wipe away another one |
| Make a screen | Override `extractRenderState` and `extractBackground`, draw with `GuiGraphicsExtractor` (older: `render`, `GuiGraphics`) |
| Open a screen | `minecraft.gui.setScreen(…)`. To come back to the screen before with Escape: `minecraft.gui.pushScreenLayer(…)` |
| Make something on a screen that can be clicked | Extend `Button` and override `extractContents`. The keyboard and the narrator work by themselves then |
| Add a button to one of Minecraft's screens | `ScreenEvent.Init.Post` and its `addListener`. When the recipe book opens, the inventory moves without a new `Init`, so `OpenChronicle` works out the button's place each time |
| Draw a block entity | `createRenderState`, `extractRenderState`, `submit`. Register the renderer in `ClientRegistries.BLOCK_ENTITY_RENDERER` with `RegisterEvent`, under the id of the block entity (older: `EntityRenderersEvent.RegisterRenderers`). The block's `getRenderShape` has to be `INVISIBLE`, and `dynamicShape()` if its shape depends on the block entity |
| Add a line to an item's tooltip | `ItemTooltipEvent`. The name is line 0. The player can be null |
| Save an entry of a datapack registry by its name | `RegistryFixedCodec`, now in `net.minecraft.core.registries.codec` |
| Add a key or an entity model | `RegisterKeyMappingsEvent`, `EntityRenderersEvent.RegisterLayerDefinitions` |
| Add things to world generation | `worldgen/feature` (older: `configured_feature`), `worldgen/placed_feature`, and a biome modifier `neoforge:add_features` |
| Write a loot table | `condition` with one object, `modifier` with one object or a list (older: `conditions`, `functions`) |
| Give a block its sound and what a piston does to it | `BlockSoundSets`, `PushReaction.POPPED` (older: `SoundType`, `DESTROY`) |
| Get what a block drops | `Block.getDrops(state, level, pos, blockEntity, entity, tool)`, all six |
| Change what creatures leave | A `LootModifier` with a file in `loot_modifiers`. Its conditions now begin with `"type"` (older: `"condition"`) |
| Find blocks of a kind quickly | A `PoiType` with the block states, in a `DeferredRegister` for `Registries.POINT_OF_INTEREST_TYPE`, then `level.getPoiManager()` |
| Open a screen that the server knows about | A `MenuType`, `player.openMenu(new SimpleMenuProvider(…))`, and the screen in `ClientRegistries.MENU_SCREEN` (older: `RegisterMenuScreensEvent`). Buttons: `gameMode.handleInventoryButtonClick`, then `clickMenuButton` on the server |
| Offer settings that the server decides | `ModConfigSpec` with `ModConfig.Type.SYNCED` (older: `SERVER`) |
| Stop somebody from falling asleep | `CanPlayerSleepEvent.setProblem(new Player.BedSleepingProblem(…))` |
| Let somebody move slower | An attribute modifier on `Attributes.MOVEMENT_SPEED`. Sprinting is a question of its own, see `PlayerMixin` |
| Send a creature away from a place | `LandRandomPos.getPosAway`. `DefaultRandomPos` finds nothing on flat land |

**Vanilla parts to reuse:** `Item.Properties.spear(...)` and `wooden_spear`; `straw_bed` (for sleeping, never sets the spawn, breaks when you leave it); `RecipeType.CAMPFIRE_COOKING`; `MenuType.GENERIC_9x2` (two-row container); `MultifaceBlock` (for hand prints); `HumanoidMobRenderer`; the berry features `patch_berry_common`, `patch_berry_bush` and `patch_berry_rare`; brushable blocks.

**Wolves** spawn only in forest, grove, old growth pine and spruce taiga, savanna plateau, snowy taiga, sparse jungle, taiga and wooded badlands.

## Traps

- **The height of land that isn't loaded** is the bottom of the world, without any error. Call `level.getChunk(pos)` before `getHeightmapPos`.
- **`hasChunk` on the client's level** always says yes. Ask `level.getChunkSource().hasChunk(x, z)`.
- **Pictures can come too early.** A busy machine draws only a few frames per second, so new land or a changed block shows up late. `wait` in a scene waits until the land is there and ten finished frames have been drawn, for up to 2 minutes. On 4 cores, play at most two scenes at the same time.
- **A record that holds a lambda or a method reference** is never equal to another one. `PlayerKnowledge` is such a record, and because of it the Chronicle once rebuilt itself 20 times a second. Compare something simpler, as it does now.
- **Screens have to fit into 320 by 180.** Usually Minecraft allows no less than 320 by 240. But with the option "Force Unicode Font" it rounds an odd scale up, and a window of 1280 by 720 then gives only 320 by 180. To see that, put `guiScale:3` and `forceUnicodeFont:true` into the options that `tools/play.sh` writes. Otherwise Minecraft's default window gives 427 by 240, full HD 480 by 270, and our scenes 640 by 360.
- **In a scene, put `wait 1` after every `press` that opens a screen.** Opening one moves the mouse to the middle, and a click before that is lost. Between `look` and `shot` it's needed too, otherwise the picture still shows the old view.
- **Animals push the player,** and then every look in a scene misses. Begin with `/gamerule spawn_mobs false` and `/kill @e[type=!player]` twice, because the first one leaves bodies, and put the player in the middle of a block. Build trees by command: leaves of a grown one can be at head height, and then the player crawls. Drops fly in random directions, so cut grass at the player's own feet.
- **`/tick sprint 600t` and then `wait 2`** lets half a minute of the game pass at once in a scene.
- **An entity that isn't in the world has no number,** and Minecraft doesn't draw anything without one. `setId(-1)`, as for the animal in a spawner.
- **A `Leashable` that's saved or torn off gives a lead,** whatever it was tied with. `AnimalBody` overrides `dropLeash` and doesn't save the leash at all, only that there was a cord.
- **Which animals live in a biome** isn't under `spawners` any more, but under `attributes`, `minecraft:gameplay/natural_mob_spawns`. NeoForge's `add_spawns` still works, only with `count` instead of `minCount` and `maxCount`.
- **Twice the speed makes an animal four times as fast,** because Minecraft multiplies its speed by itself. For players it doesn't.
- **`MOTION_BLOCKING_NO_LEAVES` counts water too,** so a player under water seems to have a roof. `Cold.hasRoof` asks for both.
- **A new world doesn't always start at the same place,** even with the same seed. How far a loose stone or flint lies to one side depends on the place, so a scene that clicks on one has to go to a fixed place first, as `first-hour.txt` does.
- **What a right-click asks, in this order:** the event `RightClickBlock`, the item's `onItemUseFirst`, the block's `useItemOn` and `useWithoutItem` (neither while sneaking with something in a hand), then the item's `useOn`. `useWithoutItem` also comes when there's something in the hand that does nothing here. The other hand is only asked when the main hand did nothing.
- **While an item counts as used, clicks are lost.** The server's word that it's in use can arrive after the button was let go, and then the next quick click does nothing. So `LooseStoneItem` only calls `startUsingItem` on the server when holding the button really does something.
- **`new ItemStack(deferredItem, 2)`** doesn't compile, because two constructors fit. Use `deferredItem.toStack(2)`.
- **`Item.Properties.spear`** needs a material whose repair tag exists. An empty tag file is enough.
- **`ComponentUtils.formatList`** writes grey commas. Give it `Component.literal(", ")` as the separator for commas in the colour of the text.
- **Speed 0 in `PlayerEvent.BreakSpeed`** makes blocks without hardness (dead coral) unbreakable, because 0 is divided by 0.
- **The game sometimes hangs while starting** (once in about 25 starts here). The last line in the log is `Backend library: LWJGL ...`, and `jstack` gets no answer. It's a deadlock inside Minecraft's own start-up, not our code: LWJGL looks up a library (`SharedLibraryUtil.getLibraryPath`) while the online-services thread loads Java's `libextnet.so`, and each holds a lock the other needs. End it with `kill -9` and start again. Both scripts in `tools` do that by themselves.
- **`Couldn't find matching GLX visual`:** on a virtual display the game needs `SDL_VIDEO_FORCE_EGL=1`, which both scripts set. Minecraft 26.4 opens its window with SDL, not GLFW.
- **`Failed to create backend Vulkan` and `Failed to open OpenAL device`** in the log are normal on a machine without a graphics card or sound. The game carries on with OpenGL and without sound. `ClosedChannelException` at the moment when a scene leaves its world is normal too: Minecraft was still sending something.

## Other mods

On 2026-12-25, for NeoForge 26.4.1:

- **Available:** JEI (beta), Jade, GeckoLib, SmartBrainLib, TerraBlender (beta), Lithostitched, GuideME (alpha), YACL, Cloth Config, Sodium, Iris, JourneyMap, Distant Horizons.
- **Not available:** Create, KubeJS, Patchouli, Modonomicon, Curios, TerraFirmaCraft, Immersive Engineering.

## Not tried yet

- The mod in the normal launcher.
- Plain tests that use Minecraft's classes (`unitTest { enable() }` in ModDevGradle).
