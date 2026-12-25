# Evolution Craft

A Minecraft mod (26.4.1, NeoForge, Java 25). A tribe grows from the first sharp stone to the stars, in a realistic world where an earlier humanity did it all before.

@docs/STATUS.md

## Where to find what

| You need | Read |
|---|---|
| The whole game, and what's already decided and why | `docs/GAME_DESIGN.md` |
| Exactly what version 0.1 (Stone Age) does | `docs/superpowers/specs/2026-12-25-stone-age-design.md` |
| Versions, commands, working examples and traps | `docs/DEV_NOTES.md` |
| The plan for the current build step | `docs/superpowers/plans/`, once there is one |

These files replace the old conversations. Read only the ones your task needs.

## How we work

- One age per version. Each goes through: design, the owner's OK, a plan for each build step, build, play.
- No code for something the owner hasn't approved in a spec.
- Decisions in the table in `docs/GAME_DESIGN.md` stay as they are unless the owner reopens them. Ask the owner about how the game plays. Decide technical details yourself and write them down.
- Minecraft 26.4 is newer than most guides and than what you remember. Look names up in the game's source first (`docs/DEV_NOTES.md` says where it is).
- A build step is done when its tests pass and you've seen it work in the running game.

## Leave it ready for the next session

Do this after every finished piece of work, because a session can end without warning:

1. Rewrite `docs/STATUS.md`: what's true now, what's next, what's open, and one new line in the log. Keep it under 60 lines.
2. A new decision by the owner goes into the table in `docs/GAME_DESIGN.md`, and into the spec if it changes something there.
3. A new technical fact or trap goes into `docs/DEV_NOTES.md`.
4. Commit and push it together with the work.
