# Contributing: test the pack locally with Prism Launcher

This is how to play the pack straight from this repo, so what you test is exactly what is on your branch. It takes about 15 minutes the first time. After that, every launch pulls the latest pack automatically.

How we work (board, branches, PRs) is in [CLAUDE.md](CLAUDE.md) and [docs/PLAN.md](docs/PLAN.md).

## What you need

| Tool | Why | Get it |
|---|---|---|
| [Prism Launcher](https://prismlauncher.org/) | Runs the game and calls the packwiz installer before each launch | prismlauncher.org |
| Java 21 | Minecraft 1.21.1 needs it | Let Prism download it (Settings → Java → Auto-detect / Download), or install [Temurin 21](https://adoptium.net/) |
| [Git](https://git-scm.com/) | To clone the repo | git-scm.com |
| [packwiz](https://packwiz.infra.link/) | Only if you edit the pack (not needed to just play) | `go install github.com/packwiz/packwiz@latest` or a build from [GitHub Actions](https://github.com/packwiz/packwiz/actions) |
| [packwiz-installer-bootstrap.jar](https://github.com/packwiz/packwiz-installer-bootstrap/releases) | Prism runs it before launch to sync mods | GitHub releases |

Java on your `PATH` does not matter: Prism uses its own Java per instance. Check the instance's Settings → Java shows a Java 21.

## 1. Clone the repo

```powershell
git clone https://github.com/mexasae86/steal-the-sun.git
cd steal-the-sun
```

Make sure you are on an up-to-date `main` (or your feature branch) with `git pull`. The old 0.3.1 pack lives on `archive/0.3.1`; don't serve that by accident.

## 2. Create the Prism instance

1. In Prism: **Add Instance → Vanilla**, version **1.21.1**, name it `Steal The Sun`.
2. Open the instance's **Version** page → **Install Loader → NeoForge**, and pick the exact version in [`pack.toml`](pack.toml) under `[versions] neoforge` (currently `21.1.233`).
3. Right-click the instance → **Folder**, open the `minecraft` folder (called `.minecraft` in some versions) and put `packwiz-installer-bootstrap.jar` in it.
4. Instance **Settings → Custom commands**: tick it, and set **Pre-launch command** to one of the options below.
5. Instance **Settings → Java**: give it at least 6 GB of memory (8 GB is comfortable).

## 3. Choose where the pack comes from

### Option A: your local repo (for people editing the pack)

Pre-launch command:

```
"$INST_JAVA" -jar packwiz-installer-bootstrap.jar http://localhost:8080/pack.toml
```

Before you launch, serve the pack from the repo folder and leave the window open:

```powershell
packwiz refresh
packwiz serve
```

`packwiz serve` serves whatever folder you run it in. If you have more than one clone, run it in the one that has your current branch checked out. Only one `packwiz serve` can use port 8080 at a time, so stop an old one (Ctrl+C) before starting another.

### Option B: straight from GitHub (for testers, no packwiz needed)

Pre-launch command for `main`:

```
"$INST_JAVA" -jar packwiz-installer-bootstrap.jar https://raw.githubusercontent.com/mexasae86/steal-the-sun/main/pack.toml
```

To test someone's branch, swap `main` for the branch name. GitHub's raw files can be cached for a few minutes after a push, so wait a moment if a fresh change doesn't show up.

## 4. Launch and check it worked

Press **Launch**. A small packwiz window appears and downloads the mods, then the game starts.

- In the instance folder, `minecraft/packwiz.json` exists and `minecraft/mods/` has the pack's jars.
- In game, the **Mods** button on the title screen lists the pack's mods (KubeJS and Rhino at minimum).

## Troubleshooting

| Symptom | Cause and fix |
|---|---|
| Game starts with no mods | The installer never finished. Check `packwiz serve` is running and the pre-launch URL is right. In Prism, enable instance **Settings → Miscellaneous → Log pre/post output** (or check the instance log) to see what the installer printed. |
| "Please go to curseforge.com … and save this file" | A CurseForge mod blocks third-party downloads. Download that file manually into `minecraft/mods/` with the exact name it asks for, then launch again. When adding mods, prefer the Modrinth version to avoid this. |
| `listen tcp :8080: bind: Only one usage…` | Another `packwiz serve` is already running. Close it (Ctrl+C in its window) or find it in Task Manager as `packwiz.exe`. |
| Wrong pack version installs | You are serving the wrong clone or branch. Check `version` in the served `pack.toml` at http://localhost:8080/pack.toml. |
| Index/hash errors | Someone edited a file without `packwiz refresh`. Run it, commit `index.toml`, serve again. |
| Java version error on launch | Instance **Settings → Java** is pointing at Java 8 or 17. Pick a Java 21 there. |

## When you change the pack

- Add mods only with `packwiz modrinth add <slug>` or `packwiz curseforge add <slug>`. Don't hand-write `.pw.toml` files or commit raw jars (exceptions go in [docs/LOCAL-PATCHES.md](docs/LOCAL-PATCHES.md)).
- After any manual edit to a tracked file, run `packwiz refresh` and commit `index.toml`. CI fails otherwise.
- Iterate on KubeJS in game with `/kubejs reload` or `/reload` instead of restarting.
- Never commit `*.zip` exports, and never edit a launcher instance or the live server by hand: the repo is the source of truth.
- Every PR has a "How to test" line and a line in [CHANGELOG.md](CHANGELOG.md).
