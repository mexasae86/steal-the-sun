# Decisions to re-weigh

These rows follow from the design charter (what the game is: core loop, end goal, seasons, teams, war rules). Before the kickoff call, everyone votes on the charter points and on these rows in [issue #82](https://github.com/mexasae86/steal-the-sun/issues/82); the agreed charter goes into `docs/CHARTER.md`.

The three pillars are economy and player interactions, Factorio-style progression and factories, and war. Each option is scored 1–5 on four criteria: serves a pillar (counts double), multiplayer safety on an offline-mode Linux server (a low score rules the option out), maintenance cost, and test cost. Decide in order: later rows depend on earlier ones. Record the choice and date in the last column; change a row only through a PR.

| # | Pillar | Decision | Options | What decides it | Starting recommendation | Decided |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | shared | Pack size | ~300 mods as in 0.4 · a core of 80–120 that grows by tier | Every mod adds configs, recipes, conflicts and test time | Core of about 80; a mod gets in only if a tier needs it; a mod budget per tier | open |
| 2 | economy | Hosting and accounts | exaroton in offline mode · a host with full file and log access · an auth mod | Logs and crash reports weren't readable on exaroton; offline mode broke FTB Teams on clients | Full log access required; test the offline-mode team fix in the first spike | open |
| 3 | shared | Nether and End | Closed · open · Nether open as a contested PvP zone | Closing them in 0.4 cost an audit of hundreds of items and many replacement recipes | Decide in week 1; if closed, filter mods when choosing them | open |
| 4 | progression | Research system | Researchd · FTB Quests plus recipe stages · custom KubeJS | The progression pillar wants a Factorio tree; Researchd needed a sync mod, an effect wrapper and EMI scripts | Keep Researchd only if the spike passes with 2 teams and 4 players; gate machines and key parts (a few hundred recipes), not everything | open |
| 5 | progression | Recipe viewer | JEI only · EMI plus JEI · EMI only | Create has JEI-only integration; EMI hiding needed a generated script and slow reloads | JEI only, removed items hidden | open |
| 6 | progression | Electricity | TFMG native · Create Power Grid · both with a bridge | Two systems meant replacement scripts and an untested bridge | Exactly one system, no bridge | open |
| 7 | progression | Material mods and unification | Many overlapping metal mods plus Almost Unified · one owner mod per metal | Almost Unified broke 22 casting recipes and widened 186 ore recipes in 0.4 | One owner mod per metal; unify only the rest, configured from day one | open |
| 8 | war | Gun balance | TACZ config-only balance by caliber · TACZ plus KubeJS ballistics and wounds | The wounds layer was four scripts plus FirstAid | Config-only (`armor_ignore` by caliber) for Alpha 1 | open |
| 9 | war | Downed and revive | Saros Ragdoll · a simpler downed mod · none | Ragdoll physics needs native libraries that failed on the Linux server | A mod without native libraries, tested on the server | open |
| 10 | economy | Territory | Warring Nations plus claims (safe in peace, raidable in war) · teams only, territory purely physical | Warring Nations needed offline-protection scripts, cost tuning and an economy bridge | Decide by the faction design: is a base safe while its owners sleep? | open |
| 11 | economy | Economy | Numismatics (currency, shops) · a nation treasury bridge · barter and trading posts only | Economy is now a pillar; the 0.4 treasury bridge was never tested with a deposit | One simple, tested trade loop between teams in Alpha 1 (currency or trading post, no custom bridge); banks, taxes and markets later | open |
| 12 | shared | Late tiers (oil, nuclear, space, aircraft) | All in from the start · one tier at a time | None of these were played in 0.4 | One tier at a time, each with a playtest | open |
