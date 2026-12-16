# Changelog

Одна строка на каждый смерженный PR, новые сверху, под следующей версией.

## 0.1.0-dev (rebuild)

- Деплой на exaroton (F4, #95): workflow `Deploy to exaroton` собирает серверный пак через `packwiz-installer`, кладет `server-overrides/` и заливает только изменения через API exaroton. Dry run вручную, настоящий деплой по tag `v*`. Инструкция в `docs/DEPLOY.md`. NeoForge 21.1.233 → 21.1.268: единственный билд для 1.21.1 в панели exaroton.
- Docs: итоги kickoff-созвона 16 дек. Добавлен `docs/CHARTER.md` (10 пунктов, пункт 7 с изменением), в `docs/DECISIONS.md` заполнен столбец «Решено» для всех 12 строк; хостинг — exaroton.
- Docs: в PLAN.md убраны роли строителей; каждый берет с доски любую задачу. Nikita по-прежнему пишет дизайн и спеки, mexas ведет репо, сервер и QA.
- Docs: вся документация репо, шаблоны issue и PR переведены на русский; термины, названия, ID и команды остаются на английском. В CONTRIBUTING.md добавлено правило: issues, PR и документацию пишем по-русски.
- Docs: новые роли в PLAN.md. Nikita занимается дизайном и пишет спеки задач; mexas и Aizen делают и документируют. Правила 48 h нет.
- Docs: design charter теперь идет перед 12 решениями; голосование по обоим в issue #82, а Design gate включает `docs/CHARTER.md`. Даты milestones — ориентиры, а не жесткие дедлайны.
- Исправлена ошибка KubeJS при запуске `Unknown type 'create:sequenced_assembly'`: незавершенные предметы science packs регистрируются только когда загружен KubeJS Create.
- Добавлен CONTRIBUTING.md: как тестировать пак локально через Prism Launcher и packwiz, с локального `packwiz serve` или прямо с GitHub.
- Репо сброшено до чистого каркаса для пересборки. Пак 0.3.1 лежит в ветке `archive/0.3.1`. Оставлены: предметы и текстуры science packs, KubeJS и Rhino. Добавлены документация, шаблоны issue и PR и проверка packwiz в CI.
