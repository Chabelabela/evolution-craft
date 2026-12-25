# Status

_Updated 2026-12-25. Rewritten after every piece of work, never longer than 60 lines._

## Now

Version 0.1, the Stone Age, is designed but not built. The owner approved the outline and asked for one change: players choose whether they share a tribe. The detailed spec has that change and **waits for the owner's review**. There's no mod code yet.

## Next

1. The owner reads `docs/superpowers/specs/2026-12-25-stone-age-design.md` and says OK, or what to change.
2. Write the plan for build step 1, "Project and world" (section 17 of the spec), with the `writing-plans` skill. Save it in `docs/superpowers/plans/`.
3. Build step 1. `docs/DEV_NOTES.md` has build files and world rules that already work.

In the first new cloud session, check that `/usr/lib/jvm/java-25-openjdk-amd64` exists. The environment's setup script should install it, but it was only added on 2026-12-25 and hasn't run in a fresh session yet. If it's missing, `docs/DEV_NOTES.md` has the command. Remove this paragraph once it's confirmed.

## Open questions for the owner

- **Licence:** none chosen, so for now nobody else may copy or change the mod. Needed before the first release.
- **Name:** check that "Evolution Craft" is still free on Modrinth and CurseForge before the first release.

## Log

| Date | What happened |
|---|---|
| 2026-12-25 | Questions answered, outline approved, documents written. Checked that Minecraft 26.4.1 can be built, tested and opened in a cloud session, and that the world rules work |
