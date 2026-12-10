# Pitfalls from 0.1–0.4

Problems we already paid for. Check this list before choosing a mod or writing a script.

## Researchd (1.2.5)

- `ResearchEffectHelper.unlockRecipes` makes one effect per recipe, and each effect syncs the team's whole blocked-recipe list to every player. With 5,909 recipes this sent ~2 GB on login and froze clients. Fix: build one `RecipeUnlockEffect` per research (the `RE` wrapper).
- Researchd re-initialises every team on every login and `/reload`, sending teams × researches packets to every player. Fixed in 0.4 with a small mixin mod, `sts_researchd_sync`, pinned to Researchd 1.2.5.
- With `use_ftb_teams = true`, the research team screen crashes the client (NullPointerException). Its default key is M, the same as Xaero's world map. Unbind it in the shipped `options.txt`.

## Offline mode

- In offline mode the server knows players by offline UUIDs, while clients use their Mojang UUID. FTB Teams logs "Local player id … was not found" on every join and FTB × Xaero compat switches off. Test any team-based mod in offline mode before adopting it.

## Recipe viewers

- Create 6 has JEI integration only. If the pack has one viewer, keep JEI.
- Create: Simulated (bundled in Create Aeronautics 1.3.0) has a mixin that crashes with JEI 19.53 when the inventory opens. 0.4 patched the inner jar by hand; any re-download undoes it.
- Per-team hiding in EMI needed a generated script, and each research completion triggered an 18–40 s EMI reload.

## Almost Unified

- It rewrote Create Metallurgy casting results from tags to items, which the casting codec rejects: 22 recipes failed. Add `createmetallurgy:casting_in_table` and `casting_in_basin` to `ignored_recipe_types`.
- It widened 186 ore recipes to the whole `c:ores/<metal>` tag, so overworld ore could give planet ore and back. Exclude those recipe ids.
- Without the planet `stone_variants`, it turns every Northstar planet ore into the overworld ore.
- Never put backup JSON files inside `config/almostunified/unification/`: every JSON there is loaded.

## Linux server

- Saros Player Ragdoll's Bullet physics and Power Grid's accelerated solver need native libraries that failed to load on the Linux host. Test every mod with native code on the real server.

## Other mods

- Distant Horizons 3.3.3 with Chunky crashes on chunk promotion (`Chunky is not loaded`). Pregenerate without DH on the server.
- Advanced Chimneys' TFMG exhaust mixin fails on TFMG 1.3.1 ("Invalid descriptor").
- Power Grid's built-in TFMG bridge only supports specific TFMG version ranges; check it before updating either.
- Warring Nations needs an economy provider for war and upkeep costs; with costs set and no working bridge, no nation can declare war.

## Process

- A KubeJS error in one recipe event aborts the whole event (`'INDUSTRIAL' is not a valid enum constant` removed a dozen recipes). Read `logs/kubejs/server.log` after every change.
- exaroton kept only the last run's log, and the run with the server stall was lost. Copy the log and take a spark report before restarting.
- Dev-only scripts (a recipe dump that held 19k recipes in memory) must never ship.
