# Status

_Updated 2026-12-26. Rewritten after every piece of work, never longer than 60 lines._

## Now

Version 0.1, the Stone Age, is designed and approved. **Build steps 1 and 2 of 9, "Project and world" and "Discoveries", are done and in `main`.** Step 3 is being built on the branch `claude/keen-archimedes-9xjjo4`.

New since step 2:

- Everyone who comes into a world founds a tribe. A discovery belongs to one player until they tell their tribe, and is lost if they die first. Ideas have to be thought through before anyone knows them.
- The Chronicle opens with J or with a button in the inventory. It's a painted cave wall with 17 drawings, and each grows from a smudge to a finished picture.
- **For now, nothing can be discovered without commands:** `/evolutioncraft discover`, `tell`, `think`, `learn` and `join`. The game already notices two discoveries by itself, Cooked Meat when you eat it and Hands on the Wall when you pick up red ochre. But both build on earlier ones, and those come with later steps, as do telling and thinking at the fire.

How it was checked:

- 56 tests in the game and 19 plain ones pass, here and on GitHub, which checks every push. Each new rule was taken away once, to see that a test notices.
- Seen in the real game, with pictures from `tools/play.sh`: every state of a drawing, small and large windows, Minecraft's other font, keyboard and mouse, dying before telling, and coming back to a world.
- Not tried: a normal dedicated server, because that needs Minecraft's EULA and only the owner can accept it. And two real players in one world. The tests do that with players nobody sits behind.

## Next

Build step 3, "Stone, cord and wood", task by task as `docs/superpowers/plans/2026-12-26-step-3-stone-cord-and-wood.md` says. What's done has a tick there. All of its code has been tried out already, so copy it exactly. The owner gave the go-ahead on 2026-12-25. It makes the first four discoveries possible without commands (Sharp Edge, Hand Axe, Cord and Bound Stone) and puts the stone shapes next to their hints in the Chronicle.

## Later

- After the first version, the owner mostly wants to expand the ruins of the last humanity. What exactly is still open, so talk it through before designing it.

## Open questions for the owner

- **Ice crystals:** Minecraft's new ice caves have crystals that glow and chime. The owner keeps them and will change their purpose. To what is still open, so don't change them until the owner says.
- **Licence:** none chosen, so for now nobody else may copy or change the mod. Needed before the first release.
- **Name:** check that "Evolution Craft" is still free on Modrinth and CurseForge before the first release.

## Log

| Date | What happened |
|---|---|
| 2026-12-25 | Questions answered, outline approved, documents written. Checked that Minecraft 26.4.1 can be built, tested and opened in a cloud session, and that the world rules work |
| 2026-12-25 | Spec approved, everything merged into `main`. New wish: expand the last humanity's ruins later |
| 2026-12-25 | Build step 1 planned and built: the project, checks on GitHub, and the world |
| 2026-12-25 | The owner approved three more changes to the world: no fantasy landscape, no tutorial about trees, no bar that points to others. Built, and step 1 merged into `main` |
| 2026-12-25 | The owner keeps the ice crystals and will change their purpose. Nothing built for it |
| 2026-12-25 | The owner gave the go-ahead for build step 2. Planned and built it: tribes, discoveries, commands to try them, and the Chronicle |
| 2026-12-25 | The owner had step 2 merged into `main`, decided that a discovery makes no sound, and gave the go-ahead for build step 3 |
| 2026-12-26 | Build step 3 planned. All of its code was tried out in a copy first |
