# Работа в этом репозитории

Steal the Sun — модпак для Minecraft 1.21.1 / NeoForge под управлением `packwiz`. Кода приложения здесь нет: в репо лежат метаданные packwiz, конфиги модов и скрипты KubeJS. Этот файл и для людей, и для AI-ассистентов.

**Пак пересобирается с нуля.** Прочитай `docs/PLAN.md` про фазы и `docs/DECISIONS.md` перед добавлением любого мода. Пак 0.3.1 лежит в ветке `archive/0.3.1`; работа над 0.4.0 есть только в локальном инстансе GDLauncher и описана в `docs/REUSE.md` и `docs/PITFALLS.md`.

**Язык:** issues, PR, комментарии и документацию пишем по-русски. Термины и названия (моды, ID предметов, файлы, команды, код, labels, milestones, ники) остаются на английском. Подробности в `CONTRIBUTING.md`.

## Столпы (pillars)

Каждое изменение относится к одному из трех столпов: **экономика и взаимодействие игроков**, **прогрессия и фабрики в стиле Factorio** или **война**. Общая работа — foundation или quality. Ставь соответствующие labels на issues и PR (`pillar:economy`, `pillar:progression`, `pillar:war`, `area:foundation`, `area:quality`).

## Структура

- `pack.toml`, `index.toml`: описание пака и индекс файлов (хеши sha256).
- `mods/*.pw.toml`: по одному метафайлу на мод, их генерирует packwiz.
- `config/`: конфиги модов, которые получают клиенты и сервер.
- `kubejs/startup_scripts/`, `server_scripts/`, `client_scripts/`, `assets/`, `data/`: контент KubeJS. `research_tree.js` и `research_recipes.js` — дерево исследований (Researchd), science packs — это предмет `researchd:research_pack` с цветом, `close_dimensions.js` закрывает Nether и End, `design_rules.js` держит списки для правила 8.
- `server-overrides/`: файлы, которые получает только выделенный сервер (см. его README). Не входят в индекс packwiz.
- `docs/`: план, решения, грабли, список переиспользования, локальные патчи, план плейтеста (`PLAYTEST.md`). Не входят в индекс packwiz.
- `scripts/exaroton-deploy/`: скрипт деплоя на exaroton через API (см. `docs/DEPLOY.md`). Не входит в индекс packwiz.
- `.packwizignore`: файлы только для репо, которые packwiz не должен раздавать.

## Правила

1. `main` — это то, что работает на тестовом сервере. Никогда не коммить в него напрямую; каждое изменение — через PR.
2. Одна ветка на issue, с именем `<ID>-short-name` (например, `P3-red-tree`), где ID — это ID из бэклога в заголовке issue (E = экономика и взаимодействие, P = прогрессия и фабрики, W = война, F = foundation, Q = quality).
3. После любого изменения файлов запусти `packwiz refresh` и закоммить `index.toml`. CI падает, если `packwiz refresh` оставляет diff.
4. Моды добавляй только через `packwiz modrinth add <slug>` или `packwiz curseforge add <slug>`. Никогда не пиши `.pw.toml` руками. Каждому новому моду нужна принятая строка в `docs/DECISIONS.md` или в списке модов Alpha 1 и обоснование в PR. PR с новыми модами вливаем только после того, как mexas и Aizen одобрят эти моды.
5. Raw jars (не под управлением packwiz) требуют OK от design lead и записи в `docs/LOCAL-PATCHES.md`, плюс ручную запись в `index.toml`.
6. Никто не правит файлы на сервере руками. Значения только для сервера лежат в `server-overrides/`; сервер деплоится автоматически при merge в `main` (или по tag `v*`) через workflow `Deploy to exaroton`, если он выключен (`docs/DEPLOY.md`).
7. Каждый PR добавляет строку в `CHANGELOG.md` и пишет, как он проверен (локальный клиент, локальный сервер или тестовый сервер).
8. Правила дизайна для всего контента: никаких зачарований; зелья только из белого списка; ничего, что перемещает предметы без физического соединения (никаких ender chests и беспроводной передачи предметов). Исключение: toolbox и магнит рюкзака.

## Тестирование

- Локально: `packwiz serve`, затем инстанс Prism Launcher с packwiz-installer-bootstrap, направленный на `http://localhost:8080/pack.toml`.
- Локальный выделенный сервер и второй игрок на одном компьютере: `CONTRIBUTING.md`, раздел 5.
- Перезагружай KubeJS через `/kubejs reload startup_scripts` (некоторые изменения требуют рестарта) или `/reload` для серверных скриптов и data.
- Прежде чем назвать что-то готовым, проверь `logs/kubejs/server.log` и `logs/latest.log` на новые ошибки, а все, что связано с мультиплеером, проверь на выделенном сервере.
