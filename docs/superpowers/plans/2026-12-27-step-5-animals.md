# Step 5: Animals Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A dead animal stays as a body. You cut it up on the spot, or tie a cord to it and drag it home before the wolves smell the blood. Its hide keeps the look of the animal, as a rug and as clothes. Wolves hunt at night, and mammoths walk through the snow.

**Architecture:** One entity, `AnimalBody`, holds what the animal would have dropped and remembers what it looked like, so it works for every animal with a hide, also for those of other mods. Minecraft's own rope code draws and keeps the cord. A hide has one new component, `fur`, that goes along through scraping, smoking and sewing. Wolves get three goals more. The mammoth is an ordinary creature with one goal of its own, the charge.

**Tech Stack:** As in step 4. Nothing new.

**Spec:** `docs/superpowers/specs/2026-12-25-stone-age-design.md`, section 6 and step 5 of section 17. From section 2, The Great Beast and Others Like Us. From section 3, the flint knife. From section 5, the rug under you.

---

## How this plan is written

Unlike the plans before it, this one doesn't hold all code twice. For each task it says which files, names, numbers and tests there are. The code is written directly in the repository, tests first. After each task: all tests pass, each new rule was taken away once and a test noticed, one commit.

## How it reads the spec

| The spec says | Built as |
|---|---|
| An animal with a hide doesn't fall apart into things | What the tag `cut_from_a_body` names goes into the body. A saddle or what a donkey carries still falls down at once |
| Its body stays | It takes the animal's place in the moment of death and tips over by itself. An animal's body is as wide as the animal, and nobody bumps into it |
| Hold the right button on it with a flake, a knife or a hand axe | Items in the tag `cuts_up_animals`. Looking away starts the piece again, as with the fire drill |
| The hide comes off first, then innards and meat, and bones last | Wool comes off with the hide. Everything that isn't a hide, wool or food counts as bones |
| Small and big animals when dragging | By volume, so that it works for every animal: up to 1.2 blocks is small (wolf, fox, pig, goat, sheep, cow), up to 10 is big (horse, llama, camel, bear), above that nobody can move it (mammoth) |
| Blood is gone after a day, or as soon as it has rained on it for 30 seconds | Both are looked at every 30 seconds |
| Wolves come to blood and bodies within 48 blocks and eat a piece of meat every 10 seconds | They only care for bodies that still have meat or innards. Where there's only blood they sniff around and leave |
| Left alone, a body is gone after a day. Its bones and tusks stay | They lie on the ground as items, as long as items lie |
| They also live in plains, … | With NeoForge's `add_spawns`, about as often as in Minecraft's forests |
| At night, wild wolves hunt players, people and prey within 24 blocks | Night is as long as you could sleep. They have to see you, so a hut hides you. Pups don't hunt. When it gets light, they let go. People come with step 8 |
| Do 10 damage with a charge | It turns to you and trumpets for 1.5 seconds, then runs in a straight line, past you, and rests for 2 seconds. Whoever steps aside isn't hit |
| Every mammoth within 16 blocks fights back | As polar bears and wolves call each other |
| Everyone in the tribe who hurt it has helped to kill it | Everyone who hurt it, so two tribes can hunt together too |
| A hide keeps the look of its animal | One look for each kind of animal: every horse gives the same brown hide |
| Clothes look like the animal that most of their hides came from | If two are even, the first in the grid decides |
| A smoked hide on the ground under you takes away one more point | The block your feet are in is a rug |

Not in the spec, decided here:

- Animals that leave no meat in Minecraft (horses, donkeys, mules, llamas, camels, polar bears, wolves, foxes) and mammoths give "Raw Meat". It cooks to "Meat" and is worth as much as beef.
- A rug is 2 blocks long, but you put it down on one block. A hit or a right-click picks it up.
- Mammoths have sounds of Minecraft's, slower and deeper, under their own names in the subtitles.
- There are spawn eggs for nothing but the mammoth.
- Others Like Us happens now when another player joins the tribe. Until step 8 brings people, that's the only way to it, besides the command.

## Files

New package `animals`: it uses `fire` (wolves) and `knowledge` (The Great Beast). `survival` uses it for clothes and the rug.

| File | Holds |
|---|---|
| `animals/AnimalsContent.java` | Everything that's registered: entities, items, the rug, blood, the component, sounds |
| `animals/Fur.java` | The kinds of fur, and which animal has which |
| `animals/LeavesABody.java` | The loot modifier: a hide instead of leather, and what else is in the animal |
| `animals/AnimalBody.java` | The body: its pieces, falling, spoiling, being dragged |
| `animals/CuttingUp.java` | Holding the button on a body |
| `animals/Dragging.java` | The cord, and how much slower it makes you |
| `animals/Blood.java`, `BloodBlock.java` | Where it lies, and when it goes |
| `animals/HideRug.java` | The rug |
| `animals/FurRecipes.java` | Smoking and sewing that keep the fur |
| `animals/WildWolves.java`, `AfraidOfFire.java`, `HuntAtNight.java`, `SmellBlood.java` | What we add to wolves |
| `animals/Mammoth.java`, `Charge.java`, `StayWithTheHerd.java` | The mammoth |
| `client/BodyRenderer.java`, `MammothRenderer.java`, `MammothModel.java` | What they look like |

## Tasks

### Task 1: The flint knife

- [ ] `crafting`: item `flint_knife` (`FlintFlakeItem`, 60 uses, 3 damage, 2 hits per second), recipe 1 flake + 1 cord, opened by Cord. The wooden spear takes a knife too. The loot modifier `fibre_from_grass` takes the tag `cuts_grass` (flake, knife).
- [ ] Tests: `ToolsTest` cuts grass with it and wears it; `RecipesTest` makes it and a spear with it.
- [ ] Picture and tooltip.

### Task 2: Hides remember their animal

- [ ] Hides move from `SurvivalContent` to `AnimalsContent`, with the same ids. Component `fur` (`Fur`, saved and synced). `Fur.of(EntityType)` finds it by name, or nothing for unknown animals, which leave a plain hide.
- [ ] `LeavesABody` replaces `HideInsteadOfLeather`: takes leather out, adds a hide with fur, and rolls `evolutioncraft:inside_an_animal` (1 innards; bones by the tag `has_big_bones`; meat by the tag `gives_raw_meat`).
- [ ] Recipes that keep the fur: `evolutioncraft:keeps_fur` for the grid and `evolutioncraft:smoking_keeps_fur` for the fire. Clothes also get the equipment asset of their fur.
- [ ] `tools/art.py`: for each fur a raw, scraped and smoked hide, four clothes, and what they look like when worn.
- [ ] Tests: each animal's hide has its fur; scraping, smoking and sewing keep it; the fur of most hides wins; every fur has all of its files.

### Task 3: Bodies

- [ ] `AnimalBody`: spawn data (the animal's saved data without its id, position, leash and passengers), synced "without hide" and "how much is left". `leaveOne(LivingEntity, List<ItemStack>)`, `cutOff(Player)`, `eatPiece()`, `hasMeat()`. Falls, floats, slides to a stop. Nothing hurts it, only creative players can break it. One day in passing time, then bones fall out and it's gone.
- [ ] `CuttingUp`: `EntityInteract` starts it, the use events count 20 ticks for a knife and 40 for the others.
- [ ] `BodyRenderer`: makes the animal from its data once, and draws it lying on its side with its feet to one side; red without its hide; thinner with every piece.
- [ ] Tests: every animal with a hide leaves one body and no things; the order of the pieces; how long each tool takes and what it wears; an empty hand does nothing; saddles fall down; young ones leave nothing; chickens as in Minecraft; gone after a day, also when everyone slept; saved and loaded again it's the same.

### Task 4: Dragging

- [ ] Right-click with a cord ties it, right-click again unties it and gives the cord back. The rope is Minecraft's. 30% or 50% slower, no sprinting (`PlayerMixin`). Only one body for each player. The cord comes back when it's stretched too far (10 blocks), when the player dies or leaves, and when the world is loaded again.
- [ ] Tests: it follows; speed and sprinting; the cord is never lost and never doubled, in all of these cases; a mammoth is too heavy.

### Task 5: Blood and wolves

- [ ] `BloodBlock` lies flat on solid ground, gives way to everything, and drops nothing. A place that Minecraft can find, as with fires.
- [ ] `HuntAtNight`, `SmellBlood`, and `add_spawns` for the new land. `AfraidOfFire` moves here.
- [ ] Tests: blood when cutting, and not in the air or water; gone after a day and in rain; wolves hunt at night and not by day, not when tame, not on peaceful; they find a body 40 blocks away and eat from it; at a burning fire they don't; they live in plains.

### Task 6: Mammoths

- [ ] `Mammoth` (`Animal`, 2.6 wide, 3.4 high, 120 health, speed 0.22), herds of 2 to 4, `Charge`, `StayWithTheHerd`, loot table, spawn rule and places, egg, sounds, The Great Beast, Others Like Us.
- [ ] Model and texture. The numbers of its boxes are in `MammothModel` and in `tools/art.py`.
- [ ] Tests: leaves you alone; all within 16 blocks fight back; the charge does 10 damage and misses who steps aside; what's in the body; who gets the discovery and who doesn't; they live in snowy plains and not in plains.

### Task 7: The rug, and clothes with fur

- [ ] `HideRug`: 14 furs and a plain one, four directions. It's what a smoked hide puts down. Under your feet: 1 point less cold.
- [ ] Tests: put down, picked up, the fur stays; the cold.

### Task 8: See it in the game

- [ ] Lines above the hotbar (cut it up, tie it, too heavy) and tooltips.
- [ ] Scenes: `bodies.txt`, `dragging.txt`, `wolves.txt`, `mammoths.txt`, `rugs.txt`, and `hides.txt` as it is now. Look at every picture.
- [ ] Two players on a normal server: hunt a mammoth together, drag, cut up the same body, leave while dragging, start the server again.
- [ ] README, STATUS, GAME_DESIGN, spec and DEV_NOTES.
