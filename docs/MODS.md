# Список модов Alpha 1

Рабочий список для [#85](https://github.com/mexasae86/steal-the-sun/issues/85). Бюджет: около 80 модов, не считая библиотек.

**Как дать фидбек:** в PR откройте «Files changed», нажмите + у строки и оставьте комментарий или «suggest a change». Новый мод добавляйте строкой со статусом `кандидат` и причиной.

**Статусы:** `кандидат` (еще не решили) · `берем` · `нет` · `позже` (не в Alpha 1) · `по родителю` (библиотека, идет за модом).

**Столбец «Был в»:** 0.3 — ветка `archive/0.3.1`, 0.4 — локальный инстанс 0.4.0, «новый» — не было ни в одном паке.

**Флаги:**

| Флаг | Значение |
| --- | --- |
| `D3` | Есть предметы, которым нужны ресурсы Nether/End: нужны замены рецептов или скрытие |
| `D5` | Противоречит «только JEI» |
| `D6` | Электричество: ровно одна система |
| `D7` | Добавляет руды или металлы: один мод-владелец на ресурс, унифицируем все ресурсы |
| `D8` | Больше, чем «только конфиг, только самый необходимый баланс оружия» |
| `D9` | Нативные библиотеки; не загрузились на Linux-сервере |
| `D10` | Приваты (решено в `docs/FACTIONS.md`: Warring Nations) |
| `D11` | Торговля сложнее одного простого цикла |
| `D12` | Поздний тир (нефть, ядерка, космос, авиация) |
| `OUT-A1` | По `docs/PLAN.md` не входит в Alpha 1 |
| `R8` | Правило 8: без зачарований, зелья по белому списку, без перемещения предметов без физического соединения |
| `OFFLINE` | Проверить в offline mode до того, как брать |
| `C7` | Charter 7: игроки не должны расходиться далеко, сервер должен это выдерживать |
| проверить на сервере | Новый мод: страница не упоминает нативные библиотеки, но по D9 нужен прогон на Linux-сервере |


## 1. Ядро

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Create | 0.3, 0.4 | progression | Основа фабрик |  | `кандидат` |
| KubeJS | 0.3, 0.4 | foundation | Свой контент и рецепты (charter 9) |  | `кандидат` |
| Rhino | 0.3, 0.4 | foundation | Библиотека для KubeJS |  | `кандидат` |
| KubeJS Create | 0.3, 0.4 | foundation | Рецепты Create из KubeJS |  | `кандидат` |
| Ponder for KubeJS | 0.3, 0.4 | quality | Свои сцены Ponder для нашего контента |  | `кандидат` |
| ProbeJS | 0.3 | foundation | Типы для редактора; только для разработки, в пак не идет |  | `нет` |
| Create Heat JS | 0.4 | progression | Уровни нагрева Create из KubeJS |  | `кандидат` |
| TaCZ JS | 0.3, 0.4 | war | События TACZ в KubeJS | `D8` | `позже` (только если понадобится) |

## 2. Просмотр рецептов и интерфейс

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| JEI | 0.3, 0.4 | progression | Выбран в D5 |  | `кандидат` |
| EMI | 0.3, 0.4 | progression | D5: только JEI | `D5` | `нет` |
| Jade + Jade Addons | 0.3, 0.4 | quality | Подсказка о блоке под прицелом |  | `кандидат` |
| Polymorph | 0.3, 0.4 | quality | Выбор при конфликте рецептов |  | `кандидат` |
| Better Advanced Tooltips | 0.4 | quality | Подробные подсказки |  | `кандидат` |
| Controlling | 0.3, 0.4 | quality | Поиск по клавишам |  | `кандидат` |
| Searchables | 0.3, 0.4 | lib | Нужен Controlling |  | `по родителю` |
| Mouse Tweaks | 0.4 | quality | Удобство инвентаря |  | `кандидат` |
| Inventory Essentials | 0.3, 0.4 | quality | Удобство инвентаря |  | `кандидат` |

## 3. Исследования и квесты (D4)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Researchd | 0.4 | progression | Дерево как в Factorio; только если spike пройдет с 2 командами и 4 игроками | `OFFLINE` | `кандидат` |
| sts_researchd_sync | 0.4 | progression | Наш mixin-мод для Researchd 1.2.5; raw jar, нужен `LOCAL-PATCHES.md` и OK design lead | raw jar | `кандидат` |
| FTB Quests | 0.3 | progression | Альтернатива в D4, плюс сюжет и flavor text |  | `кандидат` |
| ProgressiveStages | 0.3 | progression | Recipe stages для варианта с FTB Quests |  | `кандидат` |
| FTB Library | 0.3, 0.4 | lib | Для модов FTB |  | `по родителю` |
| FTB XMod Compat | 0.3, 0.4 | lib | Совместимость FTB с другими модами |  | `по родителю` |

## 4. Электричество (D6: ровно одна система)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| [Create: TFMG Community Edition](https://modrinth.com/mod/tfmg-community-edition) | 0.4 (в 0.3 — оригинальный TFMG) | progression | Сталь, нефть, бетон и электрические машины; своя электросеть вырезана, см. ниже. Берем Community Edition: у оригинального TFMG последняя версия — январь 2026 | `D6` `D7` `D12` (нефть) | `берем` |
| [Create: Power Grid](https://modrinth.com/mod/power-grid) | 0.4 | progression | Единственная электросеть пака: провода и генераторы (решение Nikita, 25 дек 2026). Ускоренный солвер требует нативных библиотек; в 0.4 на Linux-сервере работал медленный | `D6` `D9` | `берем` |
| Create: Power Loader | 0.3, 0.4 | foundation | Чанклоадеры; нагрузка на сервер | `D3` `C7` | `кандидат` |

**Одна электросеть (D6).** Сеть — Power Grid. Машины TFMG остаются и получают ток через **Device Connector** из Power Grid: ставится вплотную к машине, с другой стороны — провод Power Grid. Это не второй источник тока, а только питание машин.

| Часть TFMG | Что делаем |
| --- | --- |
| Электромоторы, electric pump, polarizer, electrode holder, freezer, winding machine, лампы и дисплеи | Оставляем |
| Capacitor, transistor, circuit board, катушки | Оставляем как детали для рецептов |
| Провода: cable connector, hub, post, tube, insulator | Вырезаем |
| Генераторы: generator, stator, rotor, large coil | Вырезаем: иначе в паке два способа получать ток |
| Трансформаторы, accumulator, переключатели, резисторы, диоды, приборы | Вырезаем: без проводов TFMG они бесполезны; в рецептах заменяем аналогами из Power Grid |

Основа для скриптов — `kubejs/server_scripts/tfmg_powergrid.js` и `kubejs/client_scripts/hide_tfmg_electricity.js` из инстанса 0.4 (в игре не проверялись).

- **Версии:** Power Grid 0.6.2 принимает TFMG от 1.3.0 до 1.4.0 (не включая). TFMG 1.4 не ставим, пока Power Grid его не поддержит.
- **Проверить на Linux-сервере:** машина TFMG работает через Device Connector; `/spark tps` с большой сетью на медленном солвере.

## 5. Материалы, руды, унификация (D7)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Almost Unified | 0.3, 0.4 | progression | Унификация всех ресурсов (D7); взять ignore-списки из 0.4 | `D7` | `кандидат` |
| Create Metallurgy | 0.4 | progression | Литье, вольфрам (руда только в Nether) | `D7` `D3` | `кандидат` |
| Create Ore Excavation + Better Finder | 0.3, 0.4 | economy | Бесконечные жилы, которые ищут сканером; можно раскидать по регионам (charter 7) |  | `кандидат` |
| Create Geo-Resonance | 0.4 | progression | Поиск руды |  | `кандидат` |
| Create Zinc Recipe / Crushing Quartz / Cobblestone | 0.4 | progression | Мелкие рецепты; можно заменить KubeJS |  | `кандидат` |
| Create: Ultimate Factory | 0.3, 0.4 | progression | Рецепты Nether/End-предметов в верхнем мире | помогает с `D3` | `кандидат` |
| Create Blazing Hot | 0.4 | progression | Blaze gold, sturdy alloy | `D3` | `кандидат` |
| Create Blaze Burner Fuels / Burner Fuel | 0.4 | progression | Топливо для Blaze Burner | `D3` | `кандидат` |
| Create Low-Heated | 0.3, 0.4 | progression | Basic Burner: нагрев без блейзов | помогает с `D3` | `кандидат` |
| Create Liquid Fuel | 0.4 | progression | Жидкости как топливо |  | `кандидат` |

## 6. Контент для фабрик

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Create Dragons Plus | 0.4 | progression | Обработка «ending»; библиотека для аддонов | помогает с `D3` | `кандидат` |
| Dreams n' Desires | 0.4 | progression | Дополнительная обработка вентилятором | `D3` (часть) | `кандидат` |
| Create Stuff 'N Additions | 0.4 | progression | Джетпаки, инструменты | `D3` (netherite) | `кандидат` |
| Petrol's Parts + Petrolpark | 0.4 | progression | Детали для Create |  | `кандидат` |
| Create Encased | 0.4 | progression | Варианты корпусов | `D3` (creative) | `кандидат` |
| Create Connected, Extra Casing, Pipe Connector | 0.4 | progression | Мелкие кинетические детали |  | `кандидат` |
| CM Parallel Pipes, CM Vertical Additions | 0.4 | progression | Трубы и вертикальные детали |  | `кандидат` |
| Create Transmission, Cardan Shafts, Escalated | 0.4 | progression | Передачи и эскалаторы |  | `кандидат` |
| Linear Bearing, Water Wheel Bearing, Paddle Wheels, Create Treadmill | 0.4 | progression | Источники и подшипники |  | `кандидат` |
| Create Quality of Life | 0.4 | quality | Удобства для Create | `D3` (shadow steel) | `кандидат` |
| Create Fast Schematic Cannon, Schematic Checker, Blueprinted | 0.4 | quality | Схемы |  | `кандидат` |
| Mech Trowel, Olaf's Relative Blocks | 0.4 | quality | Стройка | `D3` (шаблоны) | `кандидат` |
| Create Factory Controller, Storage Terminal, CC Logistics | 0.4 | progression | Интерфейс логистики |  | `кандидат` |
| Create Mobile Packages + addons | 0.4 | progression | Дроны с посылками | `R8`? | `кандидат` |
| Cardboarded Conveynience, Cardboard Things, Colored Packages, Packager SPSIC | 0.4 | progression | Аддоны к посылкам |  | `кандидат` |
| Bits 'n' Bobs | 0.4 | progression | Мелкие блоки |  | `кандидат` |
| Create: Bits 'n' Tracks | 0.3, 0.4 | progression | Рельсовые детали |  | `кандидат` |
| Create Assembly Animation | 0.4 | quality | Анимация сборки |  | `кандидат` |
| Stellar Create Optimization | 0.4 | quality | Производительность Create |  | `кандидат` |
| Create Covered, Backtank Trims, Safe Seating | 0.4 | quality | Косметика и удобства |  | `кандидат` |
| Gadgets and Gizmos | 0.4 | progression | Апгрейды обработки | `D3` | `кандидат` |
| Torchmaster | 0.4 | quality | Блокирует спавн мобов |  | `кандидат` |

## 7. Война: огнестрел (Alpha 1: только Firearms I–II, D8)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| TACZ (unofficial NeoForge port) | 0.3, 0.4 | war | Основа оружия |  | `кандидат` |
| TaCZ Pack Upgrader | 0.3, 0.4 | lib | Нужен TACZ |  | `по родителю` |
| Elite x Quality Guns | 0.4 | war | Пак оружия; в Alpha 1 только дефолтный пак TACZ (`docs/COMBAT.md`) | `D3` (часть) | `нет` |
| TACZ Guns Lights addon, TaCZ Addon, TaCZ C, TaCZ Tweaks | 0.4 | war | Аддоны TACZ | `D8` | `кандидат` |
| TaCZ Mechanics | 0.3, 0.4 | war | Механики оружия | `D8` | `кандидат` |
| Create: Immersive TACZ Integration | 0.3, 0.4 | war | Крафт оружия через Create |  | `кандидат` |
| First Aid, Marbled's First Aid, TACZ FirstAid compat | 0.4 | war | Слой ранений; в Alpha 1 ванильное HP (`docs/COMBAT.md`) | `D8` | `позже` |
| MmmMmmMmmMmm | 0.3, 0.4 | war | Манекен для тестов оружия |  | `кандидат` |
| Barehanded | 0.4 | war | Бой без оружия |  | `кандидат` |
| Protection Pixel | 0.4 | war | Броня; в Alpha 1 только ванильная (`docs/COMBAT.md`) | `D3` (43 предмета) | `позже` |
| Locometal Armor | 0.4 | war | Броня; в Alpha 1 только ванильная (`docs/COMBAT.md`) |  | `позже` |

## 8. Война: смерть, downed, респавн (D9, charter 5–6)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Corpse + Corpse x Curios compat | 0.3, 0.4 | war | Снаряжение остается на трупе (charter 6) |  | `кандидат` |
| Saros Player Ragdoll | 0.4 | war | Ragdoll при смерти | `D9` | `нет` |
| [Revive Me!](https://modrinth.com/mod/revive-me) | новый | war | Downed и revive, 50+ настроек; нужен Invocore | проверить на сервере | `кандидат` |
| [Second Wind!](https://www.curseforge.com/minecraft/mc-mods/secondwind) | новый | war | Downed, revive удержанием, самовосстановление за килл; вероятно нужен Lodestone | проверить на сервере | `кандидат` |
| [PlayerRevive](https://modrinth.com/mod/playerrevive) | новый | war | Downed с кровотечением (CreativeMD); 1.21.1 не подтвержден | проверить на сервере | `кандидат` |
| [Simple Revive](https://modrinth.com/mod/player-revive) | новый | war | Минимальный downed и revive |  | `кандидат` |
| [Respawn Delay](https://modrinth.com/mod/respawn-delay) | новый | war | Таймер респавна в spectator; работает с Corpse; только во время войны нужен KubeJS; нужен Collective |  | `кандидат` |

## 9. Война: артиллерия и радары (вне Firearms I–II)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Create Big Cannons + Ritchie's Projectile Library | 0.3, 0.4 | war | Пушки | `D3` `OUT-A1` | `позже` |
| CBC: Going Ballistic, More Shells, Advanced Technology, Aeronautics Missiles, fuze Sable fix | 0.3, 0.4 | war | Аддоны CBC | `D3` `OUT-A1` | `позже` |
| CC: CBC, CBC Peripheral | 0.4 | war | Компьютеры для CBC | `OUT-A1` | `позже` |
| Create Radar, Create Aero Radar | 0.4 | war | Радары | `OUT-A1` | `позже` |

## 10. Авиация, корабли, физика (D12, OUT-A1)

Все стоит на Sable и/или Create Aeronautics. PLAN не берет авиацию в Alpha 1.

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Sable | 0.3, 0.4 | war | Физика контрапций | `D12` `OUT-A1` | `позже` |
| Create Aeronautics + bundled, lift patch, Harness, Compatibility, Kinetic Grip | 0.3, 0.4 | war | Авиация | `D12` `OUT-A1` | `позже` |
| Climbable Ropes, Throwable Rope Connector, Transmission Linkage, Placeable Wheels, Automated Logistics, FTB Chunks compat, Curios compat, windsound, joystick, aero cam sync | 0.3, 0.4 | war | Аддоны Aeronautics | `OUT-A1` | `позже` |
| Aeroworks, AeroEngine, More Propulsion, Create Propulsion, Create Avionics, Create Flight Control, Create Aviation, Create Wings Plus, Create Parachute | 0.4 | war | Двигатели и авионика | `D3` `OUT-A1` | `позже` |
| Create Submarine + Submarine Fix, CC Deep Seas | 0.4 | war | Подлодки | `D3` `OUT-A1` | `позже` |
| Create Simulated Additions, Simulated Gauges, Simulated Coasters, Coasters Extras | 0.4 | progression | Аддоны Simulated | `OUT-A1` | `позже` |
| Copycat Aeronautics Sails / Copycat Sails and Compat, Aero Copycats / Copycats+ aeronautics weight | 0.3, 0.4 | war | Copycats для Aeronautics | `OUT-A1` | `позже` |
| Drive-By-Wire + Typewriter, Recipes, TFMG engine controller | 0.3, 0.4 | war | Управление техникой | `OUT-A1` | `позже` |
| Big Tires, More Wheels, Sticky Wheels, Tire Tracks, Car Winch, Towed, Absolute Kinematics | 0.4 | war | Наземная техника | `OUT-A1` | `позже` |
| VS Sable Hose Connectors, Sable Collision Damage, Sable x Xaero Bridge, CC Sable, Canvas Contraptions, Sable Jade | 0.3, 0.4 | war | Аддоны Sable | `OUT-A1` | `позже` |
| Create Tweaked Controllers, TACZ Aeronautics compat, Create Dyn Light (Sable), Northstar Sable Iris bridge | 0.4 | war | Мосты к Sable | `OUT-A1` | `позже` |

## 11. Поезда

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Steam 'n' Rails (Railways) | 0.4 | economy | Поезда; важны для регионов и торговых путей (charter 7) | `D3` (locometal boilers) | `кандидат` |
| Create Train Parts, Railway Evolution, Rail Grinding, Movable Tracks, TRMT | 0.4 | economy | Аддоны поездов |  | `кандидат` |
| Create Railways Navigator + DragonLib | 0.4 | economy | Расписания и навигация |  | `кандидат` |
| Create: Tracks | 0.3, 0.4 | economy | Рельсы |  | `кандидат` |

## 12. Территория, команды, карта (D10, C7)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| FTB Teams | 0.3, 0.4 | economy | Команды; нужен Warring Nations (`docs/FACTIONS.md`); в 0.4 ломался на offline UUID | `OFFLINE` | `берем` |
| FTB Chunks | 0.4 | economy | Приваты для Warring Nations (`docs/FACTIONS.md`); карта заменена Xaero's | `OFFLINE` | `берем` |
| Warring Nations 4.0.0 | 0.4 | economy | Нации, приваты, войны, дипломатия (`docs/FACTIONS.md`); 5.0 — запасной вариант | `OFFLINE` | `берем` |
| FTB Chunks Aerospace, FTB Xaero compat | 0.4 | lib | Идут за FTB Chunks / Xaero |  | `по родителю` |
| Xaero's Minimap + World Map | 0.3, 0.4 | quality | Карта; нужны на сервере для отслеживания команды |  | `кандидат` |
| Explorer's Compass, Nature's Compass | 0.4 | economy | Поиск структур и биомов; влияет на региональный дефицит; тир после green, решит #121 (`docs/TIERS.md`) |  | `кандидат` |
| Chunky + Chunky Border | 0.3 | foundation | Прегенерация и статичная граница мира | `C7` | `кандидат` |
| [FlexBorder](https://modrinth.com/mod/flexborder) | новый | war | Граница, которая двигается и сужается по расписанию; показывает зону на карте Xaero's | `C7` | `кандидат` |
| [BattleGround Worldborder](https://modrinth.com/mod/battleground-worldborder-blue-zone) | новый | war | Сужение зоны до 100 этапов; 52 скачивания, известный баг | `C7` | `кандидат` |
| Distant Horizons | 0.4 | quality | Дальняя прорисовка; крашится вместе с Chunky | `C7` | `кандидат` |

## 13. Экономика (D11)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Create: Numismatics + Numismatics Utils | 0.3, 0.4 | economy | Валюта и магазины (Vendor) для торгового цикла Alpha 1 (`docs/ECONOMY.md`) |  | `берем` |
| [Creative Costs Numismatics](https://www.curseforge.com/minecraft/mc-mods/creativecostsnumismatics) | новый | economy | Дает 1 sun новому игроку; не нужен: стартовые деньги есть в конфиге Numismatics, цены ставят игроки |  | `нет` |
| Tradeworks | 0.4 | economy | Торговля | `D11` `OUT-A1` | `позже` |
| Create Stock Market | 0.4 | economy | Обзор цен всех магазинов; показывает их координаты, в конфиге не выключается (`docs/ECONOMY.md`) | `D11` `OUT-A1` | `позже` |
| Create Auction House | 0.4 | economy | Глобальный аукцион и цены от сервера; удаленная торговля против правила 8 | `D11` | `нет` |

## 14. Еда и фермы

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Farmer's Delight | 0.3, 0.4 | progression | Готовка |  | `кандидат` |
| AppleSkin | 0.3, 0.4 | quality | Показывает сытость |  | `кандидат` |
| Spice of Life: Carrot Edition | 0.4 | progression | Бонус за разнообразную еду |  | `кандидат` |
| Right Click Harvest | 0.4 | quality | Сбор урожая правым кликом |  | `кандидат` |
| Create Integrated Farming, Central Kitchen, Food, Bitterballen, Deep Fried, Ratatouille + Fried Delights | 0.4 | progression | Автоматизация еды | `D3` (часть) | `кандидат` |
| Create Buzzy Beez | 0.4 | progression | Механические пчелы-дроны для строительства и логистики; сами переносят предметы. Убраны из Agriculture (`docs/TIERS.md`) | `R8` | `кандидат` |
| Addictives | 0.4 | quality | Наркотики | `D3` `R8`? | `кандидат` |

## 15. Хранение

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Sophisticated Backpacks / Storage / Core + Create integrations | 0.4 | progression | Рюкзаки и хранилища; убрать Ender Linker и беспроводные апгрейды | `D3` `R8` | `кандидат` |
| Traveler's Backpack | 0.3 | progression | Рюкзаки | `D3` | `кандидат` |
| Curios API | 0.3, 0.4 | lib | Слоты снаряжения |  | `по родителю` |

## 16. Стройка и декор

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Create Deco | 0.4 | quality | Декор | `D3` (синие лампы) | `кандидат` |
| Design n' Decor, Lift n' Load | 0.4 | quality | Декор и подъемники |  | `кандидат` |
| Create: Copycats+, Create Extra Copycats / Extra Copycats, Copy Foxies | 0.3, 0.4 | quality | Copycat-блоки |  | `кандидат` |
| Pipe Organs, Rolling Tones | 0.4 | quality | Музыка |  | `кандидат` |
| Etched | 0.4 | quality | Пластинки и музыка; не в Alpha 1 (`docs/TIERS.md`) |  | `позже` |

## 17. Компьютеры

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| CC: Tweaked | 0.4 | progression | Компьютеры |  | `кандидат` |
| Advanced Peripherals, CC Create, CCC Bridge, CC Redstone Link bridge, Create Redstone Link GUI, Power Chip | 0.4 | progression | Аддоны CC | `R8`? (беспроводные периферии) | `кандидат` |

## 18. Генерация мира и деревья

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Tectonic + Lithostitched | 0.3, 0.4 | foundation | Рельеф |  | `кандидат` |
| Midgard | 0.3, 0.4 | foundation | Генерация мира |  | `кандидат` |
| Oh The Trees You'll Grow, Treeplacer, Leaves Be Gone, Falling Leaves | 0.3, 0.4 | quality | Деревья |  | `кандидат` |
| Vista | 0.4 | quality | Мониторы и камеры; не в Alpha 1 (`docs/TIERS.md`) | `D3` | `позже` |
| Northstar | 0.4 | progression | Планеты и ракеты | `D12` `D7` `OUT-A1` | `позже` |
| Create Nuclear + radiation | 0.4 | progression | Ядерка | `D12` `D3` `OUT-A1` | `позже` |
| [The Afterdark](https://modrinth.com/mod/the-afterdark) | новый | war | Темное измерение с ресурсами; кандидат на альтернативу Nether/End (D3), но это снова измерение |  | `кандидат` |
| [Integrated Dungeons and Structures](https://modrinth.com/mod/idas) | новый | war | Данжи в стиле Create; тянет Quark и Supplementaries | `R8` бюджет | `кандидат` |
| [NoDim](https://modrinth.com/mod/no-dim) | новый | foundation | Закрывает Nether/End gamerule; только сервер. Альтернатива: скрипт KubeJS из 0.4 |  | `кандидат` |

## 19. Загрязнение (OUT-A1)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| AdPother, Advanced Chimneys, ForgeEndertech | 0.4 | progression | Загрязнение; mixin Chimneys не работает с TFMG 1.3.1 | `OUT-A1` | `позже` |

## 20. Сервер и производительность

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| ServerCore, Lithium, FerriteCore, ModernFix, Saturn | 0.3, 0.4 | quality | Производительность сервера |  | `кандидат` |
| Clumps, Alternate Current, Packet Fixer | 0.3, 0.4 | quality | Производительность и сеть |  | `кандидат` |
| FastFurnace, FastWorkbench, FastSuite | 0.3, 0.4 | quality | Быстрые рецепты |  | `кандидат` |
| spark | 0.3, 0.4 | quality | Нужен для критерия TPS |  | `кандидат` |
| FTB Backups 3 | 0.3 | foundation | Бэкапы |  | `кандидат` |
| I Have Slept | 0.3, 0.4 | quality | Сон в мультиплеере |  | `кандидат` |

## 21. Клиент: графика, звук

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Sodium, Reese's Sodium Options, Sodium Extras, Sodium Dynamic Lights | 0.3, 0.4 | quality | Графика |  | `кандидат` |
| Iris + Iris Flywheel Compat | 0.3, 0.4 | quality | Шейдеры |  | `кандидат` |
| ImmediatelyFast, Entity Culling, Dynamic FPS, BadOptimizations, MRU | 0.4 | quality | Производительность клиента |  | `кандидат` |
| Sound Physics Remastered, Ambient Sounds, Sounds | 0.4 | quality | Звук |  | `кандидат` |
| CustomSkinLoader | 0.3, 0.4 | quality | Скины в offline mode |  | `кандидат` |
| Exposure + Catalog, Expanded, Polaroid, Exposure Detective | 0.4 | quality | Фотоаппараты; не в Alpha 1 (`docs/TIERS.md`) |  | `позже` |
| WaterMedia + YouTube plugin | 0.4 | quality | Видео в игре; не в Alpha 1 (`docs/TIERS.md`) |  | `позже` |

## 22. Библиотеки

Идут вместе с модом, которому нужны.

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Architectury | 0.3/0.4 | lib |  |  | `по родителю` |
| Azimuth | 0.3/0.4 | lib |  |  | `по родителю` |
| BaguetteLib | 0.3/0.4 | lib |  |  | `по родителю` |
| Balm | 0.3/0.4 | lib |  |  | `по родителю` |
| Cloth Config | 0.3/0.4 | lib |  |  | `по родителю` |
| CreativeCore | 0.3/0.4 | lib |  |  | `по родителю` |
| Cynosure | 0.3/0.4 | lib |  |  | `по родителю` |
| DragonLib | 0.3/0.4 | lib |  |  | `по родителю` |
| Fluid | 0.3/0.4 | lib |  |  | `по родителю` |
| GeckoLib | 0.3/0.4 | lib |  |  | `по родителю` |
| GnKinetics | 0.3/0.4 | lib |  |  | `по родителю` |
| JamLib | 0.3/0.4 | lib |  |  | `по родителю` |
| Kotlin for Forge | 0.3/0.4 | lib |  |  | `по родителю` |
| Modern GUI | 0.3/0.4 | lib |  |  | `по родителю` |
| Moonlight/Selene | 0.3/0.4 | lib |  |  | `по родителю` |
| owo-lib | 0.3/0.4 | lib |  |  | `по родителю` |
| Placebo | 0.3/0.4 | lib |  |  | `по родителю` |
| Player Animation Lib | 0.3/0.4 | lib |  |  | `по родителю` |
| Porting Dead Libs | 0.3/0.4 | lib |  |  | `по родителю` |
| Puzzles Lib | 0.3/0.4 | lib |  |  | `по родителю` |
| Rubberworks | 0.3/0.4 | lib |  |  | `по родителю` |
| SN Assets | 0.3/0.4 | lib |  |  | `по родителю` |
| Struts/Strut Your Stuff | 0.3/0.4 | lib |  |  | `по родителю` |
| YACL | 0.3/0.4 | lib |  |  | `по родителю` |
| Deployer | 0.3/0.4 | lib |  |  | `по родителю` |
| Arcon | 0.3/0.4 | lib |  |  | `по родителю` |
| CN Bridge | 0.3/0.4 | lib |  |  | `по родителю` |
| Compact Flap | 0.3/0.4 | lib |  |  | `по родителю` |
| Extra Gauges | 0.3/0.4 | lib |  |  | `по родителю` |
| Create Simulated tank fix | 0.3/0.4 | lib |  |  | `по родителю` |

## Открытые вопросы

- **Альтернатива Nether/End (D3):** ни один мод не подходит хорошо. Вариант — своя структура через KubeJS или datapack, одна спорная точка на регион (charter 9). Решает Nikita.
- **Таймер респавна только во время войны:** у Respawn Delay нет такого переключателя; нужен KubeJS или смена конфига. Пока ждет респавна, игрок в spectator может разведывать — это вопрос дизайна.
