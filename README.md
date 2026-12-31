# Evolution Craft

A mod for Minecraft 26.4.1 with NeoForge. A tribe grows from the first sharp stone to the stars, in a realistic world where an earlier humanity did it all before.

**It isn't finished.** So far it has the first parts of version 0.1, the Stone Age:

- **The world:** no monsters, villages, fantasy lands or Minecraft recipes, trees that don't fall to bare hands, and stones, flint and branches to pick up from the ground.
- **Stone, cord and wood:** strike a flint into a hand axe, twist grass into cord, weave a basket, build a hut of thatch and fell whole trees.
- **Fire:** lightning brings the first one. Carry it home as an ember, keep it alive, cook on it and tell your tribe at it what you've found out.
- **Cold and food:** nights are cold, and colder in snow. Fire, a roof and clothes made of hides keep you warm. Raw meat can make you ill.
- **Animals:** a dead animal stays as a body. Drag it home with a cord and cut it up: its hide, its innards, its meat, its bones. A hide keeps the look of its animal, as a rug and as clothes. At night, wolves hunt you and smell blood. Mammoths live in the cold land.
- **The Chronicle:** a painted cave wall that shows what your tribe has discovered and hints at what could come next.

Other people and the ruins aren't built yet. So nine of the twelve discoveries can be played alone and two more with a friend. The last one only happens with a command.

[docs/STATUS.md](docs/STATUS.md) says what comes next.

## Try it

It needs NeoForge 26.4.1.5-beta and a new world. Worlds made without the mod don't fit.

- **Ready-built:** open the newest green run on the [Actions page](https://github.com/Chabelabela/evolution-craft/actions), download `evolutioncraft` at the bottom of it, unzip it and put the `.jar` into the `mods` folder. GitHub wants you to be signed in for this.
- **From source,** with Java 25 installed: `./gradlew build` puts the `.jar` into `build/libs`, and `./gradlew runClient` starts the game with it.

### The first hour

1. Pick up a flint and a loose stone. Both lie around on the ground.
2. Sneak and right-click the ground with the flint to put it down. Then right-click its edge with the loose stone. The first strike gives you a sharp flake, and your first discovery.
3. Open the Chronicle with J and click the blurred drawing next to the stone. It hints at the hand axe and shows its shape. Break away the rest of the flint until it glows, and pick up the axe with an empty hand.
4. Cut long grass with the flake. Put a fibre into each of three fields of the crafting grid in your inventory, and they make a cord. The recipe book there shows what else you can make. A flake and a cord make a knife, which lasts longer.
5. Break the trunk of a tree with the hand axe, and the whole tree comes down.

At first a discovery is only yours, and it's lost if you die. It's safe once your tribe has heard of it, and you tell them at the fire.

### The first evening

1. At sunset, lightning strikes a tree 30 to 50 blocks from you. Look for the column of smoke, and take some fibre with you.
2. Right-click the glowing trunk with the fibre. Now you carry an ember. It lives for 3 minutes, and rain or water kills it at once.
3. Four loose stones make a fire pit. Put it down where you want to live, right-click it with the ember, and then with sticks or logs. A stick burns for 1 minute and a log for 5. Two logs last until morning.
4. Hold the right button on a dead animal with a flake or a knife to cut it up. Its hide comes off first. Then right-click the fire with the raw meat to cook it.
5. Right-click it with an empty hand to sit down, and tell your tribe what you've found out.
6. Stay near the fire, or build a roof. The bar above the hotbar shows how warm you are. While you're getting colder you can't fall asleep.

Do the cutting at your fire. Wild wolves come to dead animals and blood at night, but not to a burning fire. To bring an animal home, right-click it with a cord. Right-click it again to let it go.

If you miss the ember, lightning comes back two evenings later. Once your tribe knows how a fire lives through the night, it can make a fire drill and doesn't need lightning any more.

For some discoveries the tribe also has to think. That will happen in the evening at the fire, but it isn't built yet. Until then, allow cheats when you create the world, tell the tribe about it at the fire, and type one of these:

```
/evolutioncraft think evolutioncraft:bound_stone 6
/evolutioncraft think evolutioncraft:kindling 4
/evolutioncraft think evolutioncraft:hides 6
/evolutioncraft think evolutioncraft:second_skin 8
```

They stand for the flint spear, the fire drill, smoked hides and clothes. To see the whole wall of the Chronicle, type `/evolutioncraft learn everything`.

If the cold is too hard or too easy for you, change `strength` in the file `config/evolutioncraft-synced.toml` in the game's folder (`run/` if you start it with Gradle), or in the server's. 1 is normal, and 0 switches the cold off. It works at once, also while you play.

### With others

Everyone needs the mod, on the server too. Each player starts with a tribe of their own. This puts Bela into Anna's tribe:

```
/evolutioncraft join Bela Anna
```

From then on you share a home, and whatever one of you tells at its fire, both of you know.

On a server, only operators can type these commands.

## Documents

- [The whole game](docs/GAME_DESIGN.md), and what has been decided
- [Version 0.1, the Stone Age](docs/superpowers/specs/2026-12-25-stone-age-design.md)
- [Notes for developers](docs/DEV_NOTES.md)

## Licence

None has been chosen yet, so all rights are reserved.
