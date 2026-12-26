# Evolution Craft

A mod for Minecraft 26.4.1 with NeoForge. A tribe grows from the first sharp stone to the stars, in a realistic world where an earlier humanity did it all before.

**It isn't finished.** So far it has the first parts of version 0.1, the Stone Age:

- **The world:** no monsters, villages, fantasy lands or Minecraft recipes, trees that don't fall to bare hands, and stones, flint and branches to pick up from the ground.
- **Stone, cord and wood:** strike a flint into a hand axe, twist grass into cord, weave a basket, build a hut of thatch and fell whole trees.
- **The Chronicle:** a painted cave wall that shows what your tribe has discovered and hints at what could come next.

Fire, cold, food, other people and the ruins aren't built yet. So the first four discoveries can be played, and the other eight only happen with commands.

[docs/STATUS.md](docs/STATUS.md) says what comes next.

## Try it

It needs NeoForge 26.4.1.5-beta and a new world. Worlds made without the mod don't fit.

- **Ready-built:** open the newest green run on the [Actions page](https://github.com/Chabelabela/evolution-craft/actions), download `evolutioncraft` at the bottom of it, unzip it and put the `.jar` into the `mods` folder. GitHub wants you to be signed in for this.
- **From source,** with Java 25 installed: `./gradlew build` puts the `.jar` into `build/libs`, and `./gradlew runClient` starts the game with it.

### The first hour

1. Pick up a flint and a loose stone. Both lie around on the ground.
2. Sneak and right-click the ground with the flint to put it down. Then right-click its edge with the loose stone. The first strike gives you a sharp flake, and your first discovery.
3. Open the Chronicle with J and click the blurred drawing next to the stone. It hints at the hand axe and shows its shape. Break away the rest of the flint until it glows, and pick up the axe with an empty hand.
4. Cut long grass with the flake. Put a fibre into each of three fields of the crafting grid in your inventory, and they make a cord. The recipe book there shows what else you can make.
5. Break the trunk of a tree with the hand axe, and the whole tree comes down.

At first a discovery is only yours, and it's lost if you die. It's safe once your tribe has heard of it. That will happen at the fire, which isn't built yet. Until then, allow cheats when you create the world and type this now and then:

```
/evolutioncraft tell
```

For the flint spear the tribe also has to think. Once you know the hand axe and cord, finish a spear point, tell the tribe, and type:

```
/evolutioncraft think evolutioncraft:bound_stone 6
```

To see the whole wall of the Chronicle, type `/evolutioncraft learn everything`.

### With others

Everyone needs the mod, on the server too. Each player starts with a tribe of their own. This puts Bela into Anna's tribe:

```
/evolutioncraft join Bela Anna
```

On a server, only operators can type these commands.

## Documents

- [The whole game](docs/GAME_DESIGN.md), and what has been decided
- [Version 0.1, the Stone Age](docs/superpowers/specs/2026-12-25-stone-age-design.md)
- [Notes for developers](docs/DEV_NOTES.md)

## Licence

None has been chosen yet, so all rights are reserved.
