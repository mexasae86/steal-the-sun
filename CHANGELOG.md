# Changelog

One line per merged PR, newest first, under the next version.

## 0.1.0-dev (rebuild)

- Docs: new roles in PLAN.md. Nikita designs and writes task specs; mexas and Aizen build and document. No 48 h rule.
- Docs: the design charter now comes before the 12 decisions; both are voted on in issue #82, and the Design gate includes `docs/CHARTER.md`. Milestone dates are targets, not hard deadlines.
- Fixed the KubeJS startup error `Unknown type 'create:sequenced_assembly'`: the incomplete science pack items are only registered when KubeJS Create is loaded.
- Added CONTRIBUTING.md: how to test the pack locally with Prism Launcher and packwiz, from a local `packwiz serve` or straight from GitHub.
- Reset the repo to a clean skeleton for the rebuild. The 0.3.1 pack is on the `archive/0.3.1` branch. Kept: science pack items and textures, KubeJS and Rhino. Added docs, issue and PR templates, and a packwiz CI check.
