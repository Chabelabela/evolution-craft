# Status

_Updated 2026-12-25. Rewritten after every piece of work, never longer than 60 lines._

## Now

Version 0.1, the Stone Age, is designed and approved. **Build step 1 of 9, "Project and world", is done.** The mod builds and starts, and new worlds follow every rule in section 1 of the spec. There's nothing to play yet beyond walking around and picking things up.

- 30 tests in the game pass, here and on GitHub, which checks every push.
- Seen in the real game, with pictures from `tools/play.sh`: the start in a clearing, no experience bar, a log that survives bare hands, picking up a stone, stones, flint, branches and ochre in four lands, the dark line in a cut, and the warning in a world made without the mod.
- Not tried: a normal dedicated server, because that needs Minecraft's EULA, and only the owner can accept it.

## Next

1. Ask the owner the first three questions below. The answers are small changes to step 1.
2. Write the plan for build step 2, "Discoveries" (sections 2 and 17 of `docs/superpowers/specs/2026-12-25-stone-age-design.md`), with the `writing-plans` skill, and build it.

## Later

- After the first version, the owner mostly wants to expand the ruins of the last humanity. What exactly is still open, so talk it through before designing it.

## Open questions for the owner

- **Fantasy landscape:** the spec takes out creatures and structures, but not landscape. So there's still the deep dark with its sculk, giant mushrooms (on mushroom islands and in dark forests), the pale garden, and glowing plants in caves. Suggestion: take them out, because the design says "Real, not fantasy". Later versions can't change land that has already been explored.
- **Minecraft's tutorial:** it tells new players to punch a tree and make planks, and neither works here. Suggestion: stop it after the part about looking and moving. Already tried, a small change.
- **The bar that points to other players:** Minecraft shows it where the warmth display will be, and it gives away where everyone is. Suggestion: switch it off.
- **Licence:** none chosen, so for now nobody else may copy or change the mod. Needed before the first release.
- **Name:** check that "Evolution Craft" is still free on Modrinth and CurseForge before the first release.

## Log

| Date | What happened |
|---|---|
| 2026-12-25 | Questions answered, outline approved, documents written. Checked that Minecraft 26.4.1 can be built, tested and opened in a cloud session, and that the world rules work |
| 2026-12-25 | Spec approved, everything merged into `main`. New wish: expand the last humanity's ruins later |
| 2026-12-25 | Build step 1 planned and built: the project, checks on GitHub, and the world. On the branch `claude/eloquent-franklin-k48apu`, not merged into `main` yet |
