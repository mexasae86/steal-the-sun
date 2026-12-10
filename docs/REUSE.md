# What to reuse from 0.3 and 0.4

The rebuild starts empty, but much earlier work is design data and knowledge that still holds. Reuse it as input; don't copy files across wholesale. The 0.4.0 files exist only in Nikita's local GDLauncher instance (`steal-the-sun 0.4.0.zip1`); bring a file in through a PR when an issue needs it.

| Item | Where it is | Reuse as |
| --- | --- | --- |
| Science pack items and textures | This repo, `kubejs/` | As is (already kept) |
| Research tree v2: Factorio names, tiers, costs, prerequisites (113 researches) | 0.4 instance `kubejs/server_scripts/steal_the_sun_tree.js`, catalogue workbook | Draft tier map, trimmed to coarse gating |
| Tree generator and leak audit (`audit.py`, `tree.py`, `assign.py`, `emi_gen.py`) | Nikita's `Claude outputs/research-audit/` | Proves no recipe leaks past its tier, if Researchd stays |
| `RE` single-effect wrapper and the `sts_researchd_sync` mixin mod | 0.4 instance | Required if Researchd stays (see PITFALLS) |
| Caliber table and armor classes | 0.4 instance `kubejs/startup_scripts/sts_ballistics.js` | Design data for the config-only gun balance |
| Config review decisions (claim caps, backpacks, ComputerCraft limits, performance) | Project notes, `config-review-0.4.0` | Checklist when configuring the new roster |
| Nether/End item audit | Project notes | Filter when choosing mods, if they stay closed |
| Almost Unified ignore lists | 0.4 instance `config/almostunified/` | Starting config, if Almost Unified stays |
| The 0.3.1 pack: ProgressiveStages tree, FTB Quests chapter, Midgard wood tags | `archive/0.3.1` branch | Reference only |

**Leave behind:** the ~300-mod roster as a baseline, hand-moved per-recipe placements, the TFMG to Power Grid replacement scripts, the patched Aeronautics jar, and any fix that only works around a mod the decisions drop.
