# Evolution Craft

A mod for Minecraft 26.4.1 with NeoForge. A tribe grows from the first sharp stone to the stars, in a realistic world where an earlier humanity did it all before.

**It isn't finished, and there isn't much to play yet.** So far it has two parts of the first version, the Stone Age:

- **The world:** no monsters, villages, fantasy lands or recipes, trees that don't fall to bare hands, and stones, flint and branches to pick up from the ground.
- **The Chronicle:** a painted cave wall that shows what your tribe has discovered and hints at what could come next. Shaping stone, carrying fire and everything else that leads to a discovery isn't built yet, so for now you need commands to try it.

[docs/STATUS.md](docs/STATUS.md) says what comes next.

## Try it

It needs NeoForge 26.4.1.5-beta and a new world. Worlds made without the mod don't fit.

- **Ready-built:** open the newest green run on the [Actions page](https://github.com/Chabelabela/evolution-craft/actions), download `evolutioncraft` at the bottom of it, unzip it and put the `.jar` into the `mods` folder. GitHub wants you to be signed in for this.
- **From source,** with Java 25 installed: `./gradlew build` puts the `.jar` into `build/libs`, and `./gradlew runClient` starts the game with it.

**The Chronicle** opens with J. To watch it grow, allow cheats when you create the world, and type these one after the other:

```
/evolutioncraft discover evolutioncraft:sharp_edge
/evolutioncraft tell
/evolutioncraft learn everything
```

The first is a discovery that only you know about. The second tells your tribe, which so far is only you. The third fills the whole wall.

## Documents

- [The whole game](docs/GAME_DESIGN.md), and what has been decided
- [Version 0.1, the Stone Age](docs/superpowers/specs/2026-12-25-stone-age-design.md)
- [Notes for developers](docs/DEV_NOTES.md)

## Licence

None has been chosen yet, so all rights are reserved.
