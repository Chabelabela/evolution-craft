# Status

_Updated 2026-12-31. Rewritten after every piece of work, never longer than 60 lines._

## Now

Version 0.1, the Stone Age, is designed and approved. Build steps 1 to 4 are in `main`. **Build step 5, "Animals", is built and waits on the branch `claude/keen-archimedes-9xjjo4`** for the owner's go-ahead to merge.

New in step 5 (README, "The first evening", says how it plays):

- **Bodies:** a dead animal stays as a body. You drag it home with a cord and cut it up piece by piece with a flake, a flint knife or a hand axe: hide, innards, meat, bones. It leaves blood on the ground, and after a day it's gone.
- **Hides:** 14 kinds that look like their animal, raw, scraped, smoked, as clothes with ears or horns, and as a rug that keeps you a little warmer.
- **Wolves:** they live in more places, hunt you at night, and come to blood and bodies, but not to a burning fire.
- **Mammoths:** herds in the cold land. If you hurt one, all of them nearby warn and charge. Step aside in time.
- Others Like Us happens when a second player is in your tribe, The Great Beast when you've helped to kill a mammoth. The command is still needed for `think`, until step 8.

How it was checked:

- 235 tests in the game and 51 plain ones pass, here and on GitHub. Each new rule was taken away once, to see that a test notices.
- Seen in the real game: all 23 scenes of `tools/play.sh`, with every picture looked at.
- Two real players on a normal server: hunt a mammoth together, cut up the same body, drag, leave while dragging, and start the server again. In 1000 chunks of cold land there were 4 herds of mammoths and packs of wolves.
- That showed a mistake from step 4, which is still in `main` until step 5 is merged: when a world was opened again whose clock had been changed by a command, every fire was out. Fixed.
- Not tried: how it sounds, because there are no speakers here.

## Next

When the owner says so: merge step 5 into `main`, then build step 6, "Wood, water and supplies" (spec, sections 3 and 5): the axe with a handle, trees that tip over, bare hands, charcoal, thirst, food that spoils, smoking. It needs its plan first.

## Later

- After the first version, the owner mostly wants to expand the ruins of the last humanity. What exactly is still open, so talk it through before designing it.

## Open questions for the owner

- **Small things in steps 4 and 5** that the spec leaves open are the rows marked "Default" of 2026-12-27 and 2026-12-31 in the table of `docs/GAME_DESIGN.md`. The owner can change any of them.
- **Forests are a little cold by day too,** by the spec's own formula. A whole day there without fire costs about half your warmth. Say so if that's annoying.
- **Flakes:** every flint leaves 2 or 3 of them, and they don't stack, because each one wears. After three flints they fill the hotbar. If that's annoying when you play, a flint could give fewer.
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
| 2026-12-26 | Build step 3 planned and built: shaping stone, cord, basket, thatch, spears and felling trees |
| 2026-12-26 | The owner had step 3 merged into `main` and allowed Claude to accept Minecraft's EULA for tests. Tried the mod on a normal server with two real players |
| 2026-12-27 | The owner gave the go-ahead for build step 4. Planned it. All of its code has run in a copy first |
| 2026-12-27 | Build step 4 built: fire, home, telling at the fire, cold, hides and food. Tried on a server with two real players |
| 2026-12-27 | The owner sent a video as the model for the survival part and agreed to what we take from it. Step 4 merged into `main`, go-ahead for step 5 |
| 2026-12-31 | Build step 5 planned and built: bodies, hides that look like their animal, wolves at night, mammoths |
