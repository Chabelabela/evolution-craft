# Status

_Updated 2026-12-26. Rewritten after every piece of work, never longer than 60 lines._

## Now

Version 0.1, the Stone Age, is designed and approved. **Build steps 1 to 3 of 9 are done and in `main`.** The newest is step 3, "Stone, cord and wood".

New in step 3:

- **The first four discoveries happen by playing:** Sharp Edge, Hand Axe, Cord and Bound Stone. README, "The first hour", says how.
- A flint on the ground is struck into a hand axe, a scraper or a spear point. After three of a kind, the tribe can make that shape by holding the button.
- Grass gives fibre, fibre gives cord, and nine things can be made in the inventory's grid, from a basket to a flint spear. A hand axe brings down whole trees.
- Tooltips, and a short line above the hotbar, say which button does what.
- **Commands still stand in for the fire:** `/evolutioncraft tell` and `think`. And the scraper has nothing to scrape yet, because hides come with the next two steps.
- Small things that the spec leaves open are decided in the table of `docs/GAME_DESIGN.md`, in the rows marked "Default". The owner can change any of them.

How it was checked:

- 101 tests in the game and 27 plain ones pass, here and on GitHub, which checks every push. Each new rule was taken away once, to see that a test notices.
- Seen in the real game, with pictures from `tools/play.sh`: the whole first hour in one go, from picking up a flint to the flint spear. Then each part more closely: shaping, mastering, all tools and tooltips, felling, a hut of thatch, the basket, the recipe book, and a small window.
- The finished `.jar` runs on a normal dedicated server. Two real players did all this there together: strike the same stone, share a tribe, tell, master a shape, die, use one basket, fell a tree, leave and come back, also after a restart. Shaping and crafting work over a slow connection too.
- Not tried: how it sounds, because there are no speakers here.

## Next

Build step 4, "Fire, cold and food" (sections 4 and 5 of `docs/superpowers/specs/2026-12-25-stone-age-design.md`): write the plan with the `writing-plans` skill, then build it. **It needs the owner's go-ahead first.** From then on you tell your tribe at the fire and not with a command. So far the others only see a red dot in their Chronicle when somebody tells something new. Proposal: the short line above the hotbar for them too. Thinking in the evening follows in step 6.

## Later

- After the first version, the owner mostly wants to expand the ruins of the last humanity. What exactly is still open, so talk it through before designing it.

## Open questions for the owner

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
