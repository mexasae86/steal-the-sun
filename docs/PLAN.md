# Rebuild plan (summary)

Full plan with rationale: the "Steal the Sun: rebuild plan" doc (ask Nikita for the link). This file is the short version the team works from.

## Why 0.4 got stuck

- Three copies of the pack (local instance, server, this repo) that didn't match, so "fixed" meant "fixed somewhere".
- Fixes written but never loaded in game; testing needed manual uploads and two players.
- About ten large systems started in one month, each touching the others.
- No milestone with a written scope, so no reason to stop adding.
- Knowledge lived in AI chats, so only one person could change anything.

## Pillars

The team defined three pillars. Every mod, system and issue belongs to one of them; foundation and quality work is shared.

| Pillar | Label | Covers |
| --- | --- | --- |
| Economy and player interactions | `pillar:economy` | Teams, trade and currency, diplomacy and alliances, territory claims, chat and maps between players |
| Factorio-style progression and factories | `pillar:progression` | Science packs, research tree, machines, power, materials, automation |
| War | `pillar:war` | Guns, artillery, armor, wounds, downed and revive, war declarations, raids |
| Foundation (shared) | `area:foundation` | Repo, CI, deploys, server, performance |
| Quality (shared) | `area:quality` | Smoke tests, playtests, triage, starter guide |

## Phases

| Phase | Dates | Gate |
| --- | --- | --- |
| 1 Design | 14 Dec 2026 – 3 Jan 2027 | Team signs off the design charter (`docs/CHARTER.md`), `DECISIONS.md` and the tier map from start set to green science |
| 2 Spikes | 4 – 17 Jan | Research system, offline-mode teams, gun balance and downed/revive each pass on the real Linux server |
| 3 Build Alpha 1 | 18 Jan – 14 Feb | Every exit criterion passes in a 2-person smoke test |
| 4 Playtest loop | 15 Feb – 7 Mar (feature freeze from 15 Feb) | Three Saturday playtests (20 Feb, 27 Feb, 6 Mar), then tag `alpha-1` |

After Alpha 1, each science tier (black, blue, purple, yellow, white) is its own milestone of about four weeks with its own playtest.

## Alpha 1 scope

4–6 players in two teams play three 2-hour sessions on the server, reach green science and fight with Firearms I–II, with no crash or lost world.

- **Economy and interactions:** two teams, territory, and one working way to trade between teams (a currency or a trading post); diplomacy through alliances or truces.
- **Progression and factories:** start set, red and green research shared per team; the machines and power for those tiers.
- **War:** Firearms I–II crafted through Create with armor balance; downed and revive; one declared war with a raid.
- **Shared:** a one-page starter guide.
- **Out:** black science and above, advanced economy (banks, taxes, markets), aircraft, pollution, map add-ons, new textures.

## Exit criteria

| Area | Criterion |
| --- | --- |
| Build | Server files match the `alpha-1` tag |
| Startup | 0 KubeJS errors; 0 recipe parse errors except listed known ones |
| Login | In the world within 60 s with 6 players online |
| Performance | TPS ≥ 18 with 6 players for 30 minutes (`/spark tps`, one saved profiler report) |
| Progression | Spawn to green science in survival using only the recipe viewer and the guide; no later-tier recipe craftable |
| Teams | Research shared within a team and separate between teams, after relogs, in offline mode |
| Economy | Two teams complete a trade through the in-game trade system |
| Combat | Every Firearms I–II gun damages a player; armor works as the caliber table says; revive works |
| Stability | Three 2-hour sessions with no crash, rollback or lost items |

## How we work

- **Board:** GitHub Project with columns Inbox → Ready → In progress → Needs test → Done, plus Later for out-of-scope ideas. At most two issues in progress per person.
- **Labels:** one pillar or area label per issue (`pillar:economy`, `pillar:progression`, `pillar:war`, `area:foundation`, `area:quality`); `type:design` for design and decision work; priority `P0` crash or data loss, `P1` blocks the milestone, `P2` balance, `P3` polish. The board is grouped by pillar.
- **Definition of done:** every issue has a "How to test" line written before work starts. An issue reaches Done only after someone other than its author has seen it work on the server.
- **Milestones:** fixed scope, not sprints. Dates are targets, not hard deadlines. Feature freeze two weeks before each milestone: only fixes and balance numbers after that. If the date is at risk, cut P2 scope first, move the date second.
- **Weekly rhythm:** Sunday 30-minute call (review the board, each person picks at most two issues); async during the week; Friday merge and deploy to the test server; Saturday 2-hour smoke test or playtest with a 15-minute debrief.
- **Playtests:** deploy a tag, run the 15-minute smoke test, give players a goal; one note-taker; run `/spark profiler` on lag and copy the log before any restart; QA lead files issues within 24 hours.

## Roles

Nikita designs and specs; mexas and Aizen build and document. There is no "decide inside your pillar" rule: builders decide *how* inside a spec, and any change to *what* a spec says needs Nikita's OK on the issue.

The two builder roles below are a starting split: mexas and Aizen each pick one in #82 before the kickoff call.

| Person | Role | Owns |
| --- | --- | --- |
| Nikita | Design lead | All `type:design` work: high-impact theoretical design such as the research and quest tree (P1, #83), combat (W1), factions and economy (E1, E2), the Alpha 1 mod list (F1), `DECISIONS.md` and the charter. Turns designs into detailed task specs with a "How to test" line, and reviews built work against the spec. |
| mexas | Builder: war, foundation, territory; integrator and QA lead | Implements war, foundation and territory tasks with their docs; merges to `main`, deploys, runs the server, smoke tests and playtests, playtest kit (Q2). |
| Aizen | Builder: progression and trade | Implements progression and trade loop tasks with their docs; proposes electricity, materials and recipe viewer (P2) for Nikita to decide; starter guide (Q3). |
