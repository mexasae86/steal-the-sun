# Changelog

Одна строка на каждый смерженный PR, новые сверху, под следующей версией.

## 0.1.0-dev (rebuild)

- Research Lab дожигает последний пакет (P4, #96): раньше на исследование за 10 пакетов нужно было 11 (`sts_researchd_sync` 1.4.0).
- Дерево исследований пройдено по порядку (P4, #96): застрять негде. Blaze Burner и Blaze Cake закрыты до конца Alpha 1, дробление obsidian и coal coke и rebar из rebar pile открываются там, где их уже можно сделать.
- Downed и revive (W3, #92): Revive Me! и Invocore, предмет Medkit, поднять может кто угодно, упавшего можно добить.
- Сдача не дает паузы (W5, #102): победитель может объявить новую войну сразу, сдавшийся ждет 48 часов.
- Пауза 48 часов после войны (W5, #102): те же две нации не могут сразу объявить друг другу новую.
- Таймер респавна на войне (W5, #102): 30 секунд с момента смерти, скрипт `respawn_timer.js`; кто ждет, стоит на месте, неуязвим и не считается у столицы. Война двух наций сыграна целиком на сервере.
- Стоимость green-исследований подогнана под измеренную скорость ферм (P5, #97): весь green — 475 пакетов каждого цвета вместо 1050; в `docs/TIERS.md` записаны измерения.
- Рецепты science packs и стоимость исследований (P5, #97): red — cogwheel и iron ingot, green — belt, andesite funnel и 2 iron sheet, только в миксере; весь green теперь около 1050 пакетов каждого цвета вместо 2600. Ванильный Crafter больше не делает закрытые предметы (`sts_researchd_sync` 1.3.0).
- Salepoint снова включен (E5, #100): наш мод `sts_numismatics_fix` 1.0.0 чинит падение выделенного сервера.
- Торговый цикл (E5, #100): 1 sun новым игрокам, 1 crown в день за 30 минут игры, магазины Create (Table Cloth) работают для чужих внутри привата, как и Vendor. Salepoint выключен: он роняет выделенный сервер. Новых модов нет.
- Урон оружия и броня (W2, #91): урон и пробитие по калибру для всех 31 оружия Firearms I–II, подобраны под цели `docs/COMBAT.md`: AK убивает за 2 попадания без брони, 3 через железо и 6 через алмаз. Попадание в голову равно попаданию в тело. Новых модов нет.
- Оружие и патроны через Create (W4, #101): 31 оружие и 13 калибров Firearms I–II делаются на press, basin и mechanical crafter, каждое закрыто своим исследованием; верстак TaCZ их больше не делает. Press и mixer над basin видят новые рецепты сразу после исследования, а не после рестарта. Новых модов нет.
- Docs: в `docs/FACTIONS.md` записаны решения Nikita по #99: стартовые числа войны, награда за столицу, координаты столицы скрыты.
- Нации и территория (E4, #99): настройки Warring Nations по `docs/FACTIONS.md` и скрипт `nation_rules.js`: война выигрывается удержанием столицы, срок уведомления у перемирий, союзники не строят, нации создает админ (`/newnation`), телепорт домой закрыт. Проверено на локальном сервере с двумя клиентами.
- Дерево исследований от старта до green (P3 и P4, #90, #96): Researchd, 33 исследования по `docs/TIERS.md`, около 4 600 закрытых рецептов, у каждой нации свой прогресс. Science packs теперь предмет Researchd с нашими 3D-моделями; их рецепты пока заглушки (#97). `sts_researchd_sync` 1.2.0 чинит общий прогресс новых команд обход блокировки в верстаках TaCZ и crafting upgrade и вылет игроков при одновременном входе. Проверено на локальном сервере с двумя клиентами.
- Руды и пилы (E6, #121): кварц и вольфрам теперь выглядят как руда в stone и deepslate, пилы Create валят деревья Midgard вместе со свисающими ветками; vein finder, drilling machine и pumpjack проверены в клиенте.
- Регионы и ресурсы в генерации мира (E6, #121): Midgard, шесть регионов по биомам, особые руды и бесконечные жилы только дома, кварц, сера, вольфрам и nether wart в верхнем мире. Нужен новый мир: `docs/REGIONS.md`, раздел «Что построено».
- Убраны FastFurnace, FastWorkbench, FastSuite и их библиотека Placebo; Polymorph не берем: все четыре мода обходят блокировку рецептов Researchd (#90).
- Проверены все рецепты полного набора модов (#128): список — в `docs/RECIPES.md`, `recipe_fixes.js` убирает бесконечный металл из провода, рецепты с одинаковой сеткой, оружие несуществующего пака и ингредиенты из Nether.
- Docs: `docs/REGIONS.md` — регионы и ресурсы Alpha 1 (E6, #121): шесть регионов по биомам с ресурсами как в реальной жизни, Midgard, граница 3000 блоков, общий старт в центре, бесконечные жилы только в домашнем регионе. Обновлены `docs/TIERS.md`, `docs/ECONOMY.md` и `docs/MODS.md`.
- Скрипт правил дизайна (#98): нет зачарований, зелья только из белого списка, нет ender chest и других беспроводных хранилищ; списки — в `kubejs/startup_scripts/design_rules.js`.
- Один владелец на каждый общий материал (#84, #128): `unify_materials.js` переводит 62 рецепта на вариант владельца и вырезает провода, генераторы и накопители TFMG; старые варианты скрыты в JEI (`hide_materials.js`). Списки — в `kubejs/startup_scripts/materials.js`.
- Партия модов 6 (#137): Farmer's Delight, Sophisticated Backpacks и Storage, Design n' Decor, Copycats+, Tectonic, Jade, Iris и клиентские моды.
- Партия модов 5 (#137): Steam 'n' Rails, Create Train Parts, Create Railways Navigator, Numismatics и Numismatics Utils; `claim_shops.js` пускает чужих к магазинам внутри claim.
- Партия модов 4 (#137): Create Ore Excavation, Low-Heated, Ultimate Factory, Create Connected, Petrol's Parts и другие аддоны фабрик; `config/fml.toml` чинит падение KubeJS при старте.
- Партия модов 3 (#137): TFMG Community Edition, Create: Power Grid, Create Metallurgy, Create Deco, KubeJS TFMG, LootJS; `fix_tags.js` чинит рецепты пластиковых труб TFMG.
- Партия модов 2 (#137): TaCZ, Create: Immersive TaCZ Integration, манекен MmmMmmMmmMmm, Corpse и совместимость с Curios.
- Партия модов 1 (#137): FTB Teams и Chunks, Warring Nations 4.0.0, Xaero's Minimap и World Map, Chunky; `war_protection.js` защищает приваты оффлайн-наций, до начала войны и от взрывов без автора.
- Nether и End закрыты без мода: скрипт KubeJS не дает зажечь портал в Nether, strongholds больше не генерируются (только в новых чанках).
- Docs: по итогам запуска всех модов `берем` в `docs/MODS.md` исправлены версии FTB для Warring Nations, убраны FTB Backups 3 (бэкапы делает exaroton) и NoDim, добавлены LootJS и KubeJS TFMG; у каждого общего материала один мод-владелец, Almost Unified убран (#84); в `docs/PITFALLS.md` добавлены найденные проблемы и исправление падения KubeJS.
- Docs: документация приведена к текущему состоянию. В `docs/MODS.md` Polymorph, FastFurnace, FastWorkbench и FastSuite — `нет`, добавлены статус голосования (#129) и ссылки на скрипты; в `docs/FACTIONS.md`, `docs/COMBAT.md` и `docs/ECONOMY.md` записано, что показали тесты; в `docs/PLAN.md` и `CLAUDE.md` — деплой при merge и правило об одобрении модов.
- Деплой на exaroton запускается автоматически при merge в `main`, если изменились файлы пака; `docs/DEPLOY.md` и правило 6 в `CLAUDE.md` обновлены.
- Текстуры: новый вид science packs — железная колба вместо бутылки, 7 цветов, незавершенные версии и заготовка green science. Это 3D-модели, одинаковые в инвентаре, в руке, на земле, в рамках, на depot и на конвейерах Create.
- Первая партия модов Alpha 1 из `docs/MODS.md` (#85): Create, KubeJS Create, JEI, моды производительности для сервера и клиента и их библиотеки. В CONTRIBUTING.md исправлена версия NeoForge (21.1.268).
- Docs: `docs/TIERS.md` — на green вернулись Oil gathering, Concrete, Advanced material processing и Electric energy 1, туда же переехал spout; сеть электричества — Create Power Grid; рецепты science packs проектируем в конце, остальные изменения рецептов — в #128 (#83). Командный банк убран из Alpha 1 в `docs/ECONOMY.md`. Строки 4, 6, 11 и 12 в `docs/DECISIONS.md` обновлены.
- Docs: `docs/TIERS.md` — tier map от старта до green science (P1, #83): исследования открывают главы Create по порядку, старт — только ванилла с триггерами как в Factorio 2.0, Firearms I на red и II на green, торговля на green, claims и война свободны. В `docs/MODS.md` фото, музыка и ТВ — `позже`, добавлен Create Buzzy Beez; строка 4 в `docs/DECISIONS.md` обновлена.
- Docs: `docs/ECONOMY.md` переработан (#87): магазины Create 6 и Numismatics где угодно, цены ставят игроки, заявки на покупку, оптовая торговля через Salepoint, командный банк, стартовые деньги из конфига Numismatics, свой мост Numismatics → казна Warring Nations. Строка 11 в `docs/DECISIONS.md` и `docs/MODS.md` обновлены.
- Docs: `docs/ECONOMY.md` — торговый цикл Alpha 1 (E2, #87): монеты Numismatics и бартер, магазины на базах команд, стартовые деньги на игрока, цены из рецептов. Региональный дефицит вынесен в #121. Строка 11 в `docs/DECISIONS.md` и `docs/MODS.md` обновлены.
- Docs: `docs/COMBAT.md` — дизайн боя (W1, #88): TTK как в Tarkov на ванильных 20 HP, баланс только конфигом в Alpha 1, Firearms I–II из дефолтного пака TACZ (AK во II), таймер респавна 30 s в войну. `docs/MODS.md` и строка 8 в `docs/DECISIONS.md` обновлены.
- Docs: `docs/FACTIONS.md` — дизайн фракций (E1, #86): Warring Nations 4.0.0, защита приватов в мире и в оффлайне, объявление и ход войны, команды, дипломатия. Решение 10 закрыто; в `docs/MODS.md` FTB Teams, FTB Chunks и Warring Nations — `берем`.
- Docs: `docs/MODS.md` — Nikita просмотрел весь список модов Alpha 1 (#85): 59 строк `берем`, около 76 модов без библиотек. Электросеть — Create: Power Grid, TFMG Community Edition остается без своих проводов и генераторов (#84); оружие — официальный TaCZ вместо неофициального порта.
- Docs: `docs/MODS.md` — список кандидатов в моды Alpha 1 (F1, #85) со столпом, причиной, флагами по решениям и статусом; команда дает фидбек в PR.
- Деплой на exaroton: папки скриптов KubeJS теперь целиком принадлежат паку, старые скрипты 0.4 на сервере удаляются (из-за них сервер падал при запуске).
- Деплой на exaroton: исправлена загрузка файлов (ошибка `duplex option is required` в Node 22) и сборка пака вне репо, чтобы `packwiz serve` не затягивал в пак jar установщика.
- Деплой на exaroton: можно деплоить на сервер со статусом Crashed; понятная ошибка, если сервер запустили во время деплоя; в `docs/DEPLOY.md` нужные права ключа (Start и Files) и что делать, если деплой оборвался.
- Деплой на exaroton (F4, #95): workflow `Deploy to exaroton` собирает серверный пак через `packwiz-installer`, кладет `server-overrides/` и заливает только изменения через API exaroton. Dry run вручную, настоящий деплой по tag `v*`. Инструкция в `docs/DEPLOY.md`. NeoForge 21.1.233 → 21.1.268: единственный билд для 1.21.1 в панели exaroton.
- Docs: итоги kickoff-созвона 16 дек. Добавлен `docs/CHARTER.md` (10 пунктов, пункт 7 с изменением), в `docs/DECISIONS.md` заполнен столбец «Решено» для всех 12 строк; хостинг — exaroton.
- Docs: в PLAN.md убраны роли строителей; каждый берет с доски любую задачу. Nikita по-прежнему пишет дизайн и спеки, mexas ведет репо, сервер и QA.
- Docs: вся документация репо, шаблоны issue и PR переведены на русский; термины, названия, ID и команды остаются на английском. В CONTRIBUTING.md добавлено правило: issues, PR и документацию пишем по-русски.
- Docs: новые роли в PLAN.md. Nikita занимается дизайном и пишет спеки задач; mexas и Aizen делают и документируют. Правила 48 h нет.
- Docs: design charter теперь идет перед 12 решениями; голосование по обоим в issue #82, а Design gate включает `docs/CHARTER.md`. Даты milestones — ориентиры, а не жесткие дедлайны.
- Исправлена ошибка KubeJS при запуске `Unknown type 'create:sequenced_assembly'`: незавершенные предметы science packs регистрируются только когда загружен KubeJS Create.
- Добавлен CONTRIBUTING.md: как тестировать пак локально через Prism Launcher и packwiz, с локального `packwiz serve` или прямо с GitHub.
- Репо сброшено до чистого каркаса для пересборки. Пак 0.3.1 лежит в ветке `archive/0.3.1`. Оставлены: предметы и текстуры science packs, KubeJS и Rhino. Добавлены документация, шаблоны issue и PR и проверка packwiz в CI.
