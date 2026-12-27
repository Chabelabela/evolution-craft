# Status

_Updated 2026-12-27. Rewritten after every piece of work, never longer than 60 lines._

## Now

Version 0.1, the Stone Age, is designed and approved. **Build steps 1 to 4 of 9 are done.** Steps 1 to 3 are in `main`. Step 4, "Fire, cold and food", is on the work branch and waits for the owner's word to merge it.

New in step 4 (README, "The first evening", says how it plays):

- **Fire:** lightning strikes a tree on the first evening. An ember from it lights a fire pit, which needs wood, goes out in the rain, cooks, and keeps wild wolves away. Later the tribe makes fire with a drill.
- **Home:** the first fire is the tribe's home. Sitting there, you tell the tribe what you've found out. The command `tell` isn't needed any more.
- **Cold:** a bar shows your warmth. Night, snow and wet clothes take it, and fire, a roof and hide clothes keep it. Whoever gets colder can't fall asleep.
- **Food:** raw meat can make you ill. Berries grow in more places.
- Animals already leave hides, otherwise there would be no clothes until step 5.
- `think` still stands in for the evenings at the fire, which come with step 6.

**A mistake from step 3 is still in `main`:** it rains through thatch roofs there. Step 4 corrects it.

How it was checked:

- 165 tests in the game and 50 plain ones pass, here and on GitHub. Each new rule was taken away once, to see that a test notices.
- Seen in the real game: all 17 scenes of `tools/play.sh`, with every picture looked at.
- Two real players on a normal server: light, feed and cook together, tell, freeze and get warm, sleep, a second tribe with its own home. Home, fire and warmth are still there after a restart.
- Not tried: how it sounds, because there are no speakers here.

## Next

The owner sent a video as the model for the survival part. It's compared with ours in `docs/GAME_DESIGN.md`, "Survival", with a proposal for each point. **Don't plan step 5 before the owner has decided about that,** because it changes how animals work. Then: change the spec, get the owner's OK for it, plan step 5. The owner also still decides about merging step 4 into `main`.

## Later

- After the first version, the owner mostly wants to expand the ruins of the last humanity. What exactly is still open, so talk it through before designing it.

## Open questions for the owner

- **Small things in step 4** that the spec leaves open are the rows of 2026-12-27 in the table of `docs/GAME_DESIGN.md`. The owner can change any of them.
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
| 2026-12-27 | The owner sent a video as the model for the survival part. Compared it with ours, nothing built for it yet |
