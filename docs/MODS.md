# Список модов Alpha 1

Рабочий список для [#85](https://github.com/mexasae86/steal-the-sun/issues/85). Бюджет: около 80 модов, не считая библиотек.

**Состояние:** mexas, Aizen и Nikita одобрили список в [#129](https://github.com/mexasae86/steal-the-sun/issues/129#issuecomment-8066162281), все эти моды уже в `main`. Исключение — Distant Horizons (#205): он добавлен после голосования по решению Nikita, mexas и Aizen за него еще не голосовали.

**Как дать фидбек:** голосование в #129 закончено, поэтому пиши в #85, отдельным комментарием на каждый мод. Новый мод добавляйте строкой со статусом `кандидат` и причиной.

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
| Create | 0.3, 0.4 | progression | Основа фабрик |  | `берем` |
| KubeJS | 0.3, 0.4 | foundation | Свой контент и рецепты (charter 9) |  | `берем` |
| Rhino | 0.3, 0.4 | foundation | Библиотека для KubeJS |  | `берем` |
| KubeJS Create | 0.3, 0.4 | foundation | Рецепты Create из KubeJS |  | `берем` |
| [KubeJS TFMG](https://modrinth.com/mod/kubejs-tfmg) | новый | progression | Рецепты TFMG из KubeJS (coke, литье, дистилляция, vat). Ставить вместе с TFMG, нужна версия TFMG 1.3.3a или новее |  | `берем` |
| [LootJS](https://modrinth.com/mod/lootjs) | новый | foundation | Меняет добычу из сундуков и мобов: убрать зачарованные книги и другое, что запрещают правила дизайна |  | `берем` |
| Ponder for KubeJS | 0.3, 0.4 | quality | Свои сцены Ponder; когда появится свой контент |  | `позже` |
| ProbeJS | 0.3 | foundation | Типы для редактора; только для разработки, в пак не идет |  | `нет` |
| Create Heat JS | 0.4 | progression | Уровни нагрева Create из KubeJS; когда понадобятся |  | `позже` |
| TaCZ JS | 0.3, 0.4 | war | События TACZ в KubeJS | `D8` | `позже` (только если понадобится) |

## 2. Просмотр рецептов и интерфейс

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| JEI | 0.3, 0.4 | progression | Выбран в D5 |  | `берем` |
| EMI | 0.3, 0.4 | progression | D5: только JEI | `D5` | `нет` |
| Jade + Jade Addons | 0.3, 0.4 | quality | Подсказка о блоке под прицелом |  | `берем` |
| Polymorph | 0.3, 0.4 | quality | Обходит блокировку рецептов Researchd; конфликты рецептов исправляем в KubeJS (#128) (решение Nikita, 26 дек 2026) |  | `нет` |
| Better Advanced Tooltips | 0.4 | quality | Подробные подсказки |  | `позже` |
| Controlling | 0.3, 0.4 | quality | Поиск по клавишам |  | `берем` |
| Searchables | 0.3, 0.4 | lib | Нужен Controlling |  | `по родителю` |
| Mouse Tweaks | 0.4 | quality | Удобство инвентаря |  | `берем` |
| Inventory Essentials | 0.3, 0.4 | quality | Почти то же, что Mouse Tweaks |  | `нет` |

## 3. Исследования и квесты (D4)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Researchd | 0.4 | progression | Дерево как в Factorio; одобрен в #129. Проверен на облачном сервере с двумя командами; с 4 игроками еще нет | `OFFLINE` | `берем` |
| sts_researchd_sync | 0.4 | progression | Наш mixin-мод для Researchd 1.2.5, восемь исправлений: `docs/LOCAL-PATCHES.md` | raw jar | `берем` |
| FTB Quests | 0.3 | progression | Альтернатива в D4, плюс сюжет и flavor text |  | `кандидат` |
| ProgressiveStages | 0.3 | progression | Recipe stages для варианта с FTB Quests |  | `кандидат` |
| FTB Library | 0.3, 0.4 | lib | Для модов FTB |  | `по родителю` |
| FTB XMod Compat | 0.3, 0.4 | lib | Совместимость FTB с другими модами. Нужен только вместе с FTB Quests: без него дает ошибку в JEI |  | `по родителю` |

## 4. Электричество (D6: ровно одна система)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| [Create: TFMG Community Edition](https://modrinth.com/mod/tfmg-community-edition) | 0.4 (в 0.3 — оригинальный TFMG) | progression | Сталь, нефть, бетон и электрические машины; свои провода и генераторы вырезаны, см. ниже. Берем Community Edition: у оригинального TFMG последняя версия — январь 2026 | `D6` `D7` `D12` (нефть) | `берем` |
| [Create: Power Grid](https://modrinth.com/mod/power-grid) | 0.4 | progression | Единственная электросеть пака: провода и генераторы (решение Nikita). Ускоренный солвер требует нативных библиотек; в 0.4 на Linux-сервере работал медленный | `D6` `D9` | `берем` |
| Create: Power Loader | 0.3, 0.4 | foundation | Чанклоадеры; рецепт требует Respawn Anchor и живого гаста, и они обходят лимит 3 чанка на нацию из `docs/FACTIONS.md` | `D3` `C7` | `позже` |

**Одна электросеть (D6).** Сеть — Power Grid. Правило Nikita: электрические части TFMG остаются, только если работают с Power Grid и его коннекторами. **Device Connector** ставится вплотную к блоку TFMG и передает ток в одну сторону, из Power Grid в TFMG. Соприкасающиеся блоки TFMG делятся током без проводов.

| Часть TFMG | Работает через Device Connector? | Решение |
| --- | --- | --- |
| Electric motor, heavy electric motor, electric pump, polarizer, freezer, electrode holder | Да | Оставляем |
| Лампы, neon tube, traffic light, segmented display | Да | Оставляем |
| Switch, large switch, potentiometer, diode, transformer, large transformer | Да, в цепочке «коннектор — деталь — машина» | Оставляем |
| Voltage observer, voltmeter | Да, показывают только соседний блок TFMG, не провода Power Grid | Оставляем |
| Winding machine, capacitor, transistor, circuit board, катушки для рецептов | Не потребляют ток | Оставляем |
| Провода: cable connector, hub, post, tube, insulator | Нет, это вторая сеть | Вырезаем |
| Generator, stator, rotor, large coil | Нет, ток в Power Grid не идет | Вырезаем |
| Accumulator | Нет, забрать ток можно только проводом TFMG | Вырезаем |
| Resistor | Только сжигает ток | Вырезаем; в рецепте circuit board заменяем резистором Power Grid |

Скрипты по этой таблице — в #140: списки в `kubejs/startup_scripts/materials.js`, замены рецептов в `unify_materials.js`, скрытие в JEI в `hide_materials.js`.

- **Мощность:** один коннектор дает до 10 kW (`TFMGConnectorPower` в `powergrid-server.toml`), несколько складываются. Heavy electric motor на полной скорости просит около 30 kW.
- **Версии:** Power Grid 0.6.2 принимает TFMG от 1.3.0 до 1.4.0 (не включая). TFMG 1.4 не ставим, пока Power Grid его не поддержит.
- **Проверить на Linux-сервере:** polarizer, мотор и vat с медными электродами, каждый на одном коннекторе; может ли Power Grid дать 1500 V для графитовых электродов; `/spark tps` с большой сетью на медленном солвере.

Столбец «Работает» взят из кода Power Grid 0.6.2 и TFMG 1.3.1. В игре проверен только мотор TFMG от Device Connector: крутится.

## 5. Материалы, руды, унификация (D7)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Almost Unified | 0.3, 0.4 | progression | Не нужен: дубликатов мало, жидкости он не сводит, а в 0.4 сломал 22 рецепта литья. Вместо него скрипт KubeJS из #128 (решение Nikita, 26 дек 2026) | `D7` | `нет` |
| Create Metallurgy | 0.4 | progression | Литье: Advanced material processing на green. Руда вольфрама только в Nether: добавить ее в генерацию верхнего мира, место — в `docs/REGIONS.md` (решение Nikita, 26 дек 2026) | `D7` `D3` | `берем` |
| Create Ore Excavation + Better Finder | 0.3, 0.4 | economy | Бесконечные жилы, которые ищут сканером; можно раскидать по регионам (charter 7). В том же PR добавить `config/fml.toml`, иначе игра падает при старте (`docs/PITFALLS.md`) |  | `берем` |
| Create Geo-Resonance | 0.4 | progression | Поиск руды; не в Alpha 1, как и компасы |  | `позже` |
| Create Zinc Recipe / Crushing Quartz / Cobblestone | 0.4 | progression | Мелкие рецепты; при необходимости сделаем в KubeJS |  | `нет` |
| Create: Ultimate Factory | 0.3, 0.4 | progression | Рецепты Nether/End-предметов в верхнем мире | помогает с `D3` | `берем` |
| Create Blazing Hot | 0.4 | progression | Blaze gold, sturdy alloy; завязан на блейзов | `D3` | `позже` |
| Create Blaze Burner Fuels / Burner Fuel | 0.4 | progression | Топливо для Blaze Burner; у нас Basic Burner | `D3` | `позже` |
| Create Low-Heated | 0.3, 0.4 | progression | Basic Burner: нагрев без блейзов | помогает с `D3` | `берем` |
| Create Liquid Fuel | 0.4 | progression | Жидкое топливо для Blaze Burner; у нас Basic Burner |  | `нет` |

**Владельцы материалов (D7).** Решение Nikita. Рецепты не удаляем: в каждом рецепте дубликат заменяется на вариант владельца.

| Материал | Оставляем | Заменяем |
| --- | --- | --- |
| Стальной слиток и блок, жидкая сталь | TFMG | Create Metallurgy |
| Шлак, блок шлака, жидкий шлак | TFMG | Create Metallurgy |
| Coke и блок coke | TFMG (`coal_coke`) | Create Metallurgy |
| Цинковый лист | Power Grid | Create Deco |
| Медный провод (предмет) | Power Grid | TFMG |
| Магнит | Power Grid | TFMG |

- Удаляем только 5 точных копий рецептов: упаковка и распаковка блоков стали и coke, второй рецепт цинкового листа.
- У остальных материалов владелец один: цинк и латунь — Create; свинец, никель, литий и алюминий — TFMG; вольфрам — Create Metallurgy. Ни одна руда не добавлена дважды.
- Coke из обычной печи (рецепт Create Metallurgy) остается, но открывается вместе с Coal coke production.
- Оба casting basin остаются: это разные машины, и TFMG нужен раньше, для стали. Декоративные монеты Create Deco тоже остаются.
- Скрипт — в #140, остальные изменения рецептов — в #128 и #145. Новый мод с металлами: сначала проверить на дубликаты и дополнить таблицу.

## 6. Контент для фабрик

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Create Dragons Plus | 0.4 | progression | Библиотека: нужна Create Integrated Farming и Central Kitchen | помогает с `D3` | `берем` |
| Dreams n' Desires | 0.4 | progression | Дополнительная обработка вентилятором | `D3` (часть) | `позже` |
| Create Stuff 'N Additions | 0.4 | progression | Джетпаки, инструменты | `D3` (netherite) | `позже` |
| Petrol's Parts + Petrolpark | 0.4 | progression | Детали для Create |  | `берем` |
| Create Encased | 0.4 | progression | Варианты корпусов | `D3` (creative) | `позже` |
| Create Connected | 0.4 | progression | Катализаторы вентилятора и Kinetic energy 2 (`docs/TIERS.md`) |  | `берем` |
| Create Pipe Connector | 0.4 | progression | Быстрая прокладка труб |  | `берем` |
| Create Extra Casing | 0.4 | progression | Варианты корпусов |  | `позже` |
| CM Parallel Pipes, CM Vertical Additions | 0.4 | progression | Трубы и вертикальные детали |  | `позже` |
| Create Transmission, Cardan Shafts, Escalated | 0.4 | progression | Передачи и эскалаторы |  | `позже` |
| Water Wheel Bearing | 0.4 | progression | Свои водяные колеса из блоков |  | `берем` |
| Linear Bearing | 0.4 | progression | Требует Sable и Create Aeronautics (страница Modrinth) | `OUT-A1` | `позже` |
| Paddle Wheels | 0.4 | progression | Гребные колеса |  | `позже` |
| Create Treadmill | 0.4 | progression | Беговая дорожка |  | `нет` |
| Create Quality of Life | 0.4 | quality | Удобства для Create | `D3` (shadow steel) | `позже` |
| Create Fast Schematic Cannon | 0.4 | quality | Быстрая пушка схем | Пушка работает с обычной скоростью Create, поэтому мод не нужен (решение Nikita) | `нет` |
| Schematic Checker, Blueprinted | 0.4 | quality | Схемы |  | `позже` |
| Mech Trowel, Olaf's Relative Blocks | 0.4 | quality | Стройка | `D3` (шаблоны) | `позже` |
| Create Factory Controller | 0.4 | progression | Один экран для всех factory gauge |  | `берем` |
| Storage Terminal, CC Logistics | 0.4 | progression | Интерфейс логистики |  | `позже` |
| Create Mobile Packages + addons | 0.4 | progression | Дроны с посылками: переносят предметы без физического соединения (правило 8) | `R8`? | `нет` |
| Cardboarded Conveynience, Cardboard Things, Colored Packages | 0.4 | progression | Аддоны к посылкам |  | `нет` |
| Packager SPSIC | 0.4 | progression | Аддоны к посылкам |  | `позже` |
| Bits 'n' Bobs | 0.4 | progression | Мелкие блоки |  | `позже` |
| Create: Bits 'n' Tracks | 0.3, 0.4 | progression | Рельсовые детали |  | `позже` |
| Create Assembly Animation | 0.4 | quality | Анимация сборки; требует Create Aeronautics |  | `нет` |
| Stellar Create Optimization | 0.4 | quality | Производительность Create; только если spark покажет, что она нужна |  | `позже` |
| Create Covered | 0.4 | quality | Маскировка механизмов под блоки |  | `позже` |
| Backtank Trims, Safe Seating | 0.4 | quality | Косметика; Safe Seating еще и защищает AFK-игроков |  | `нет` |
| Gadgets and Gizmos | 0.4 | progression | Аддон для Create Aeronautics | `D3` | `нет` |
| Torchmaster | 0.4 | quality | Блокирует спавн мобов |  | `берем` |

## 7. Война: огнестрел (Alpha 1: только Firearms I–II, D8)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| [TaCZ](https://modrinth.com/mod/timeless-and-classics-zero) (официальный) | 0.3, 0.4 | war | Основа оружия. С ноября 2026 есть официальная версия для NeoForge 1.21.1; неофициальный порт заархивирован |  | `берем` |
| TaCZ Pack Upgrader | 0.3, 0.4 | lib | Нужен был только неофициальному порту TaCZ |  | `нет` |
| Elite x Quality Guns | 0.4 | war | Пак оружия; в Alpha 1 только дефолтный пак TACZ (`docs/COMBAT.md`) | `D3` (часть) | `нет` |
| TACZ Guns Lights addon, TaCZ Addon, TaCZ C, TaCZ Tweaks | 0.4 | war | Аддоны TACZ | `D8` | `позже` |
| TaCZ Mechanics | 0.3, 0.4 | war | Механики оружия | `D8` | `позже` |
| Create: Immersive TACZ Integration | 0.3, 0.4 | war | Детали оружия через Create. Готовые рецепты рассчитаны на пак Create Armorer, поэтому рецепты для дефолтного пака пишем сами (#101) |  | `берем` |
| First Aid, Marbled's First Aid, TACZ FirstAid compat | 0.4 | war | Слой ранений; в Alpha 1 ванильное HP (`docs/COMBAT.md`) | `D8` | `позже` |
| MmmMmmMmmMmm | 0.3, 0.4 | war | Манекен для тестов оружия |  | `берем` |
| Barehanded | 0.4 | war | Хватать и вращать блоки руками; требует Sable |  | `позже` |
| Protection Pixel | 0.4 | war | Броня; в Alpha 1 только ванильная (`docs/COMBAT.md`) | `D3` (43 предмета) | `позже` |
| Locometal Armor | 0.4 | war | Броня; в Alpha 1 только ванильная (`docs/COMBAT.md`) |  | `позже` |

## 8. Война: смерть, downed, респавн (D9, charter 5–6)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Corpse + Corpse x Curios compat | 0.3, 0.4 | war | Снаряжение остается на трупе (charter 6) |  | `берем` |
| Saros Player Ragdoll | 0.4 | war | Ragdoll при смерти | `D9` | `нет` |
| [Revive Me!](https://modrinth.com/mod/revive-me) | новый | war | Downed и revive, 50+ настроек; нужен Invocore. Стоит в паке (#92): на облачном сервере с двумя клиентами работает, нативных библиотек нет. Не проверен на exaroton | проверить на сервере | `берем` |
| [Second Wind!](https://www.curseforge.com/minecraft/mc-mods/secondwind) | новый | war | Запасной вариант для #92, не проверяли: Revive Me! подошел. Страница говорит только о revive союзниками; есть самовосстановление за килл, которого нет в `docs/COMBAT.md` | проверить на сервере | `кандидат` |
| [PlayerRevive](https://modrinth.com/mod/playerrevive) | новый | war | Downed с кровотечением (CreativeMD); вернемся, если первые два не пройдут spike | проверить на сервере | `нет` |
| [Simple Revive](https://modrinth.com/mod/player-revive) | новый | war | Минимальный downed и revive; вернемся, если первые два не пройдут spike |  | `нет` |
| [Respawn Delay](https://modrinth.com/mod/respawn-delay) | новый | war | Ожидание в свободном spectator, а `docs/COMBAT.md` его запрещает; нет режима «только во время войны». Пишем свой скрипт |  | `нет` |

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
| Steam 'n' Rails (Railways) | 0.4 | economy | Поезда; важны для регионов и торговых путей (charter 7) | `D3` (locometal boilers) | `берем` |
| Create Train Parts | 0.4 | economy | Детали поездов |  | `берем` |
| Movable Tracks | 0.4 | economy | Рельсы, которые двигаются с контрапциями |  | `позже` |
| Railway Evolution | 0.4 | economy | Поезда без сигналов: обесценивает исследование Rail signals |  | `нет` |
| Rail Grinding, TRMT | 0.4 | economy | Катание по рельсам; тропинки от ходьбы |  | `нет` |
| Create Railways Navigator + DragonLib | 0.4 | economy | Расписания и навигация |  | `берем` |
| Create: Tracks | 0.3, 0.4 | economy | Гусеницы для Create Aeronautics |  | `позже` |

## 12. Территория, команды, карта (D10, C7)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| FTB Teams | 0.3, 0.4 | economy | Команды; нужен Warring Nations (`docs/FACTIONS.md`); в 0.4 ломался на offline UUID | `OFFLINE` | `берем` |
| FTB Chunks | 0.4 | economy | Приваты для Warring Nations (`docs/FACTIONS.md`); карта заменена Xaero's | `OFFLINE` | `берем` |
| Warring Nations 4.0.0 | 0.4 | economy | Нации, приваты, войны, дипломатия (`docs/FACTIONS.md`); 5.0 — запасной вариант. Требует точные версии FTB: Library 2101.1.35, Teams 2101.1.11, Chunks 2101.1.22 (из самого jar) — packwiz ставит новее, их нужно вернуть и закрепить через `packwiz pin` | `OFFLINE` | `берем` |
| FTB Xaero compat | 0.4 | lib | Идет за FTB Chunks / Xaero |  | `по родителю` |
| FTB Chunks Aerospace | 0.4 | lib | Для Sable; идет вместе с авиацией | `OUT-A1` | `позже` |
| Xaero's Minimap + World Map | 0.3, 0.4 | quality | Карта; нужны на сервере для отслеживания команды |  | `берем` |
| Explorer's Compass, Nature's Compass | 0.4 | economy | Поиск структур и биомов; не в Alpha 1 (`docs/REGIONS.md`) |  | `позже` |
| Chunky | 0.3 | foundation | Прегенерация мира | `C7` | `берем` |
| Chunky Border | 0.3 | foundation | Хватает ванильной границы | `C7` | `нет` |
| [FlexBorder](https://modrinth.com/mod/flexborder) | новый | war | Граница по расписанию и режим battle royale; хватает ванильной границы | `C7` | `нет` |
| [BattleGround Worldborder](https://modrinth.com/mod/battleground-worldborder-blue-zone) | новый | war | Сужение зоны до 100 этапов; 52 скачивания, известный баг | `C7` | `нет` |
| [Distant Horizons](https://modrinth.com/mod/distanthorizons) | 0.4 | quality | Дальняя прорисовка. Версия 3.5.0 работает вместе с Chunky. Стоит и на сервере, чужие базы видно издалека, это нормально (решение Nikita). Без мода у игрока зайти на сервер можно. В `main` без голосов mexas и Aizen; если кто-то против, мод убираем отдельным PR | `C7` | `берем` |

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
| Farmer's Delight | 0.3, 0.4 | progression | Готовка |  | `берем` |
| AppleSkin | 0.3, 0.4 | quality | Показывает сытость |  | `берем` |
| Spice of Life: Carrot Edition | 0.4 | progression | Дает дополнительные сердца, а баланс в `docs/COMBAT.md` рассчитан на 20 HP |  | `нет` |
| Right Click Harvest | 0.4 | quality | Сбор урожая правым кликом |  | `берем` |
| Create Integrated Farming | 0.4 | progression | Agriculture на green (`docs/TIERS.md`) |  | `берем` |
| Create Central Kitchen | 0.4 | progression | Автоматизация Farmer's Delight |  | `берем` |
| Create Food, Bitterballen, Deep Fried, Ratatouille + Fried Delights | 0.4 | progression | Автоматизация еды | `D3` (часть) | `позже` |
| Create Buzzy Beez | 0.4 | progression | Механические пчелы-дроны для строительства и логистики; сами переносят предметы. Убраны из Agriculture (`docs/TIERS.md`) | `R8` | `нет` |
| Addictives | 0.4 | quality | Наркотики | `D3` `R8`? | `позже` |

## 15. Хранение

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Sophisticated Backpacks / Storage / Core + Create integrations | 0.4 | progression | Рюкзаки и хранилища; Ender Linker, Storage Link и Storage Tool убирает скрипт `design_rules.js` | `D3` `R8` | `берем` |
| Traveler's Backpack | 0.3 | progression | Дублирует Sophisticated Backpacks | `D3` | `нет` |
| Curios API | 0.3, 0.4 | lib | Слоты снаряжения |  | `по родителю` |

## 16. Стройка и декор

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Create Deco | 0.4 | quality | Декор | `D3` (синие лампы) | `берем` |
| Design n' Decor | 0.4 | quality | Декор |  | `берем` |
| Lift n' Load | 0.4 | quality | Подъемники; требует Create Aeronautics | `OUT-A1` | `позже` |
| Create: Copycats+ | 0.3, 0.4 | quality | Copycat-блоки |  | `берем` |
| Create Extra Copycats / Extra Copycats, Copy Foxies | 0.3, 0.4 | quality | Copycat-блоки |  | `позже` |
| Pipe Organs | 0.4 | quality | Музыка |  | `позже` |
| Rolling Tones | 0.4 | quality | Звуки колес для Create Aeronautics |  | `позже` |
| Etched | 0.4 | quality | Пластинки и музыка; не в Alpha 1 (`docs/TIERS.md`) |  | `позже` |

## 17. Компьютеры

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| CC: Tweaked | 0.4 | progression | Компьютеры |  | `позже` |
| Advanced Peripherals, CC Create, CCC Bridge, CC Redstone Link bridge, Create Redstone Link GUI, Power Chip | 0.4 | progression | Аддоны CC | `R8`? (беспроводные периферии) | `позже` |

## 18. Генерация мира и деревья

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Tectonic + Lithostitched | 0.3, 0.4 | foundation | Рельеф |  | `берем` |
| Midgard | 0.3, 0.4 | foundation | Биомы и деревья, ставить до создания мира. Команда одобрила в #129. Сборка 1.1 с CurseForge лежит в репо как jar, потому что автор закрыл загрузку через API (#175, `docs/LOCAL-PATCHES.md`) |  | `берем` |
| Oh The Trees You'll Grow, Treeplacer | 0.3, 0.4 | quality | Деревья; идут вместе с Midgard (`docs/REGIONS.md`). Oh The Trees You'll Grow — ровно 5.2.0: с 5.2.1 Midgard не запускается |  | `берем` |
| Leaves Be Gone | 0.3, 0.4 | quality | Быстрое опадание листвы |  | `берем` |
| Falling Leaves | 0.3, 0.4 | quality | Падающие листья |  | `позже` |
| Vista | 0.4 | quality | Мониторы и камеры; не в Alpha 1 (`docs/TIERS.md`) | `D3` | `позже` |
| Northstar | 0.4 | progression | Планеты и ракеты | `D12` `D7` `OUT-A1` | `позже` |
| Create Nuclear + radiation | 0.4 | progression | Ядерка | `D12` `D3` `OUT-A1` | `позже` |
| [The Afterdark](https://modrinth.com/mod/the-afterdark) | новый | war | Темное измерение с ресурсами; кандидат на альтернативу Nether/End (D3), но это снова измерение |  | `нет` |
| [Integrated Dungeons and Structures](https://modrinth.com/mod/idas) | новый | war | Данжи в стиле Create; тянет Quark и Supplementaries | `R8` бюджет | `нет` |
| [NoDim](https://modrinth.com/mod/no-dim) | новый | foundation | Не нужен: Nether и End закрывают наши файлы KubeJS, `close_dimensions.js` и `stronghold.json` (решение Nikita, 26 дек 2026) |  | `нет` |

## 19. Загрязнение (OUT-A1)

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| AdPother, Advanced Chimneys, ForgeEndertech | 0.4 | progression | Загрязнение; mixin Chimneys не работает с TFMG 1.3.1 | `OUT-A1` | `позже` |

## 20. Сервер и производительность

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| ServerCore, Lithium, FerriteCore, ModernFix | 0.3, 0.4 | quality | Производительность сервера |  | `берем` |
| Saturn | 0.3, 0.4 | quality | Экономию памяти уже дают FerriteCore и ModernFix |  | `нет` |
| Clumps, Alternate Current, Packet Fixer | 0.3, 0.4 | quality | Производительность и сеть |  | `берем` |
| FastFurnace, FastWorkbench, FastSuite | 0.3, 0.4 | quality | Обходят блокировку рецептов Researchd: игрок может скрафтить неисследованное (решение Nikita, 26 дек 2026) |  | `нет` |
| spark | 0.3, 0.4 | quality | Нужен для критерия TPS |  | `берем` |
| FTB Backups 3 | 0.3 | foundation | Не нужен: бэкапы делает система exaroton (решение Nikita, 26 дек 2026) |  | `нет` |
| I Have Slept | 0.3, 0.4 | quality | Хватает ванильного gamerule `playersSleepingPercentage` |  | `нет` |

## 21. Клиент: графика, звук

| Мод | Был в | Столп | Зачем | Флаги | Статус |
| --- | --- | --- | --- | --- | --- |
| Sodium, Reese's Sodium Options, Sodium Extras | 0.3, 0.4 | quality | Графика |  | `берем` |
| Sodium Dynamic Lights | 0.3, 0.4 | quality | Графика |  | `позже` |
| Iris + Iris Flywheel Compat | 0.3, 0.4 | quality | Шейдеры |  | `берем` |
| ImmediatelyFast, Entity Culling, Dynamic FPS | 0.4 | quality | Производительность клиента |  | `берем` |
| BadOptimizations, MRU | 0.4 | quality | Производительность клиента |  | `позже` |
| Sound Physics Remastered | 0.4 | quality | Выстрелы звучат иначе за стенами |  | `берем` |
| Ambient Sounds, Sounds | 0.4 | quality | Звук |  | `позже` |
| CustomSkinLoader | 0.3, 0.4 | quality | Скины в offline mode |  | `берем` |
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
| Placebo | 0.3/0.4 | lib | Была нужна только Fast-модам, ушла вместе с ними |  | `нет` |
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
| MezzConfig | новый | lib | Нужен JEI |  | `по родителю` |
| Sodium Options API | новый | lib | Настройки Sodium Extras в меню Sodium |  | `по родителю` |

## Открытые вопросы

- **Альтернатива Nether/End (D3):** ни один мод не подходит хорошо. Вариант — своя структура через KubeJS или datapack, одна спорная точка на регион (charter 9). Решает Nikita.
- **Таймер респавна только во время войны:** готового мода нет, пишем свой скрипт (`docs/COMBAT.md`).
- **Midgard (`docs/REGIONS.md`):** нужен OK от команды.
- **Рецепты патронов через Create:** в 0.4 их давал TaCZ Creatified, страницу мода найти не удалось. Свои рецепты написаны: `kubejs/server_scripts/gun_recipes.js` (#101).
