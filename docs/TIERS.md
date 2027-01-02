# Tier map: от старта до green science (P1)

Дизайн-заметка для [#83](https://github.com/mexasae86/steal-the-sun/issues/83). Решения Nikita. Нефть, бетон, металлургия, электричество и spout — на green, двигатели TFMG — потом, рецепты science packs — в «Пакеты». Основа — research tree v2 из 0.4 (`docs/REUSE.md`), урезанный и переложенный по правилу ниже. Меняем только через PR с OK от Nikita.

Это карта тиров, а не список рецептов: какие исследования есть, в каком порядке, что в каждом открывается и из какого мода. Точные ID рецептов собирает строитель.

## Главное правило: главы Create

Исследования открывают **главы Create в порядке самого Create**, а не отдельные машины вразнобой:

1. **Andesite:** валы, шестерни, пресс, миксер, ремни, воронки, дрели, пилы, вентиляторы.
2. **Brass:** нагрев, латунь, electron tube, precision mechanism, deployer, mechanical crafter, arm.
3. **Copper и жидкости:** трубы, насосы, баки, spout, drain.
4. **Сталь (TFMG):** coke, сталь.
5. **Поезда**, затем **логистика** (пакеты, stock link).

Каждое исследование red или green — «дверь» в главу, за которую платят пакетами (как в Factorio). Внутри исследования все работает вместе и использует только уже доступные материалы. **Ни одно исследование не может требовать предмет, закрытый более поздним исследованием.** Каждый предмет идет в исследование той главы, материалы которой ему нужны.

Пример ошибки из 0.4: green pack требует andesite funnel, а воронка была за green-исследованием Logistics 2 — green pack нельзя было сделать до green-исследований.

## Старт

- **Старт — только ванилла.** Весь Create закрыт исследованиями, кроме бесплатного минимума.
- **Бесплатно с начала:** andesite alloy, shaft, cogwheel, large cogwheel, gearbox, andesite casing, water wheel, hand crank. Это «железная шестерня» и «бур на топливе» Create: хватает, чтобы крутить механизмы и делать red packs.
- **Первые шаги — триггеры, как в Factorio 2.0**, а не одна плата предметами. Исследование открывается, когда игрок что-то сделал (в Researchd — проверки «есть предмет» и «потратить предмет», как в 0.4). Например:
  - поставил water wheel → рецепт red pack;
  - сделал 32 andesite alloy → открыто первое red-исследование.
  - Точный список триггеров — задача строителя.

## Пакеты

**Идея, как в Factorio** (решение Nikita): каждый новый тир пакетов заставляет расширять фабрику и производить больше. Пакет делают из того, что фабрике и так нужно в больших количествах.

| Пакет | Из чего | Где собирают | Какие фермы нужны |
| --- | --- | --- | --- |
| **Red** | cogwheel + iron ingot | руками или в миксере | булыжник (железо), бамбук (доски) |
| **Green** | belt + andesite funnel + 2 iron sheet | **только basin и миксер** | булыжник (железо), ламинария |

- **Green примерно вдвое дороже red** по железу, как в Factorio. Каждое green-исследование тратит еще и red packs, поэтому линию red тоже надо расширять.
- **Железо, а не медь:** на red медь можно только добыть, а железо фабрика делает сама: дрель на генераторе булыжника → millstone → gravel → промывка вентилятором (12,5 % iron nugget, около 72 булыжника на слиток).
- **Belt и funnel** до mechanical crafter (green) собирает ванильный Crafter.
- **Andesite** добывают, но его нужно мало. Деревья сами не сажаются до deployer (green), доски дает бамбук.
- **Black:** рецепт — заглушка, в Alpha 1 его ничто не тратит.

**Измерено на сервере** (узкое место — железо, растений нужно немного):

| Что | В час |
| --- | --- |
| Millstone на 64 / 128 RPM | 1135 / 2205 gravel, то есть 16 / 30 железа |
| Ряд железа: генератор с дрелью, millstone, лента промывки (128 RPM, около 1150 SU) | 30 железа |
| 4 ряда, только red | 117 red |
| 4 ряда, red и green вместе | по 38 каждого |
| Одно растение бамбука / ламинарии | 17 / 7 |

- Belt и funnel делает ванильный Crafter с воронками и тактовым генератором из двух observer.
- Воронка под basin забирает и сырье, поэтому выход basin лучше вести на depot или ленту.
- В basin для cogwheel поставь фильтр: из shaft и двух planks миксер может сделать large cogwheel.
- Flint после промывки надо отсортировать (hopper sorter).

Правило: каждый пакет собирается только из того, что открыто до него. Например, green pack — только из старта и red, поэтому spout и другие машины для жидкостей в нем использовать нельзя.

## Red

| Исследование | Открывает | Требует |
| --- | --- | --- |
| **Automation** | пресс, миксер, basin, depot, millstone, whisk, **Basic Burner (Create Low-Heated)** вместо Blaze Burner | первые триггеры |
| **Kinetic energy 1** | gearshift, clutch, chain drive, speedometer, stressometer, mechanical bearing, 6-way gearbox, **windmill bearing и паруса** | первые триггеры |
| **Logistics** | belt, chute, weighted ejector, **andesite funnel и tunnel** | Automation |
| **Electronics** | display board, nixie tube, pulse repeater и extender, rose quartz lamp, **electron tube**, Torchmaster (блокирует спавн мобов) | Automation |
| **Resource gathering** | дрель, пила, harvester, plough, encased fan, sandpaper, катализаторы вентилятора (Create Connected) | Automation |
| **Storage 1** | Sophisticated Storage: бочки, сундуки, апгрейды; item vault, toolbox | Logistics |
| **Military + Firearms I** | Firearms I (`docs/COMBAT.md`: пистолеты, двустволки, переломные ружья) и патроны через Create; target dummy | Automation |
| **Trade 1** | **Vendor** из Numismatics: простой магазин (решение по #129, пункт 3). В рецепте andesite casing вместо brass casing, потому что brass casing открывается на green | Electronics |
| **Logistic science pack** | рецепт green pack (см. «Пакеты») | Logistics, Electronics |

- Brass на red: Basic Burner дает нагрев для heated mixing (Nether закрыт, блейзов нет, D3). Если альтернатива Nether из D3 вернет блейзов — пересмотрим.
- Iron sword — бесплатно (ванилла).

## Green

**Brass**

| Исследование | Открывает | Требует |
| --- | --- | --- |
| **Automation 2** | brass casing, deployer, crushing wheel, precision mechanism, mechanical crafter, mechanical piston | Fluid handling |
| **Fast inserter** | mechanical arm | Automation 2 |
| **Logistics 2** | brass tunnel, фильтры, item silo, train observer (без andesite funnel/tunnel — они на red) | Automation 2 |
| **Circuit network** | redstone link, сенсоры | Automation 2 |
| **Kinetic energy 2** | тяжелая кинетика (Petrol's Parts, Create Connected и т. д.) | Kinetic energy 1, Automation 2 |

**Copper и жидкости**

| Исследование | Открывает | Требует |
| --- | --- | --- |
| **Fluid handling** | трубы, насос, бак, **spout**, drain, portable storage interface | Logistic science pack |
| **Steam power** | steam engine | Fluid handling |

**Сталь, нефть, металлургия и электричество**

| Исследование | Открывает | Требует |
| --- | --- | --- |
| **Coal coke production** | coke oven (TFMG), coke из обычной печи (Create Metallurgy) | Logistic science pack |
| **Steel processing** | сталь TFMG; **инструменты из стали и свинца** (в 0.4 были на red) | Coal coke production |
| **Mining drills** | бесконечные жилы (Create Ore Excavation), буры | Resource gathering, Steel processing |
| **Advanced material processing** | литье и сплавы Create Metallurgy | Steel processing |
| **Concrete** | бетон TFMG | Advanced material processing |
| **Oil gathering** | pumpjack и добыча нефти (TFMG) | Fluid handling, Steel processing |
| **Electric energy 1** | первые генераторы, провода и приборы **Create Power Grid** и Device Connector, через который питаются машины TFMG | Steam power, Coal coke production |

**Война, поезда, логистика, торговля и прочее**

| Исследование | Открывает | Требует |
| --- | --- | --- |
| **Firearms II** | Firearms II (`docs/COMBAT.md`: SMG, помповые дробовики, болтовые винтовки, магнумы, AK) и патроны; **открывает black pack** (как Military 2 в Factorio) | Military + Firearms I, Steel processing |
| **Railway** | рельсы, станция, детали поезда (Create, Create Train Parts, Steam 'n' Rails) | Logistics 2, Steel processing |
| **Rail signals** | расписание, сигналы, навигация | Railway |
| **Logistics network 1** | пакеты Create 6: packager, stock link, **stock ticker**, postbox, frogport; display link | Logistics 2 |
| **Trade 2** | Numismatics: Depositor, Bank Terminal, Salepoint (`docs/ECONOMY.md`) | Trade 1, Automation 2 (Salepoint — еще Fluid handling, магазины Table Cloth — Logistics network 1) |
| **Storage 2** | тиры Sophisticated Storage, controller, медные и железные сундуки (**без shulker boxes**, пока End закрыт) | Storage 1, Logistic science pack |
| **Toolbelt** | апгрейды Sophisticated Backpacks | Storage 1, Logistic science pack |
| **Agriculture** | tree fertilizer, Create Integrated Farming (сеть, насест, vacuum harvester) — **без Create Buzzy Beez** | Automation 2 |

## Что бесплатно, что позже, что вырезано

- **Без исследований:** claims, объявление войны, альянсы и перемирия (Warring Nations) — с самого начала. Бартер руками — всегда.
- **На black и позже:** Firearms III, двигатели TFMG (Engine), переработка нефти (Oil processing), Electric energy 2.
- **Не в Alpha 1:** Nature's Compass и Explorer's Compass (`docs/REGIONS.md`).
- **Вырезано из Alpha 1** (моды `позже` в `docs/MODS.md`): First aid, Log Cannon, Basic physics, Diving, Aviation, Automobilism, а также фото, музыка и ТВ (Exposure, Etched, Vista, WaterMedia).

## Стоимость

Числа стоят в `kubejs/server_scripts/research_tree.js`, их проверяет плейтест:

- **Red:** 10 → 75 пакетов за исследование, всего 245.
- **Green:** 10 → 45 каждого цвета, всего 475 (около 1500 железа). Сталь, Trade 2, Firearms II и Railway со всем, что им нужно, — 150 (около 500 железа): 2 часа на 8 рядах железа, это цель третьей сессии. Остальное — еще около 4 часов на тех же 8 рядах, то есть пара сессий.
- **Темп считаем от измеренных ферм** (см. «Пакеты»): 4 ряда железа во второй сессии, 8 в третьей. Промывку gravel не усиливаем (решение Nikita), подстраиваем стоимость исследований.

Форма:


- **Темп по сессиям** (цель charter: green за три 2-часовые сессии):
  - сессия 1: старт → red core (Automation, Logistics, Electronics, Kinetic energy 1) и первые боковые;
  - сессия 2: brass, линия green pack работает, первые green-исследования;
  - сессия 3: сталь, Firearms II, поезда, торговля. Добыча нефти, металлургия, бетон и электричество тоже на green: первые игроки знают пак, поэтому объем green больше (решение Nikita).
- **Кривая растет, как в Factorio:** в начале тира дешево, в конце дорого (в 0.4 было red 10 → 75, green 75 → 250 пакетов).
- **Одинаковая стоимость для всех команд.** Отмеченная опция на потом: стоимость растет с числом игроков в команде (нужен скрипт).

## Задачи для строителей

- Собрать дерево в Researchd по этой карте (или в системе, которую выберет P3 #90) и прогнать leak audit: ни один рецепт не утекает раньше своего исследования.
- Триггеры первых шагов.
- Изменения рецептов, без которых дерево не проходится (TFMG и Power Grid, общие материалы, Vein finder), — в #128. Кварц (нужен на red для electron tube) и вольфрам дает генерация верхнего мира: место — в `docs/REGIONS.md` (#121) (решение Nikita, 26 дек 2026).
- Подобрать числа стоимости на плейтесте.

## Что построено (Researchd)

34 исследования и около 4 600 закрытых рецептов: `kubejs/server_scripts/research_tree.js` (дерево, стоимость) и `research_recipes.js` (списки рецептов). Экран исследований — клавиша R.

**Первые шаги:** иметь water wheel → рецепт red pack; иметь 32 andesite alloy → первые red-исследования. Предметы не тратятся, но исследование надо выбрать и нажать Start.

**Отличия от карты выше.** Они нужны, чтобы ни одно исследование не требовало закрытый предмет. Ждут OK от Nikita:

| Что | Где на карте | Где в игре | Почему |
| --- | --- | --- | --- |
| Encased fan, propeller | Resource gathering | Automation | Basic Burner дает нагрев для brass только с вентилятором |
| Катализаторы вентилятора | Resource gathering | Automation | решение Nikita: открываются вместе с вентилятором, пустой катализатор стоит 4 brass и 4 iron bars |
| Sandpaper | Resource gathering | Electronics | electron tube нужен polished rose quartz |
| Clutch и chain drive, которым нужны electron tube или железные листы Create Connected, параллельные и brass gearbox | Kinetic energy 1 | Kinetic energy 2 | материалы открываются позже |
| Super glue | нет | Resource gathering | |
| Transmitter, elevator pulley | нет | Automation 2 | |
| Арматура (rebar), дробление limestone | Concrete | Steel processing | нужны для стали |
| Верстаки TaCZ | нет | после Alpha 1 | оружие и патроны делает Create (`docs/COMBAT.md`), верстак понадобится для обвесов |
| Переключатели и намотка TFMG | нет | после Alpha 1 | |
| Empty Blaze Burner, Blaze Cake | нет | после Alpha 1 | блейзов в Alpha 1 нет, греет Basic Burner |

Лишние стрелки по той же причине: Steel processing требует Automation 2; Mining drills — Logistics 2; Kinetic energy 2 — Resource gathering; Electric energy 1 — Automation 2 и Resource gathering; Logistics network 1 — Storage 1.

**Временное:**

- Рецепт black pack — заглушка (`science_pack_recipes.js`). Blue pack рецепта не имеет и держит закрытым узел After Alpha 1.
- Декор (палитры, бетонные блоки) отдельно не закрыт: его закрывают материалы. Рюкзаки можно найти в сундуках до Toolbelt.

**Leak audit:** по данным рецептов у каждого исследования есть все нужное из открытого до него, и ни одна машина или деталь не делается раньше своего исследования. Раньше срока можно получить только сырье и переработку в него.

**Прохождение по порядку:** все 32 исследования Alpha 1 пройдены на сервере подряд, с настоящими пакетами в Research Lab. До исследования его рецепты закрыты, после него открыты, пакетов уходит столько, сколько в таблице стоимости. Застрять негде: на пакеты, триггеры и саму лабораторию всегда хватает того, что уже открыто.

Некоторым предметам нужна еще и другая ветка. На дерево это не влияет:

| Предмет | Открывает | Еще нужно |
| --- | --- | --- |
| Лампы Create Metallurgy, расплавленный вольфрам | Advanced material processing | Electric energy 1 |
| Conductor caps, narrow и wide track | Rail signals, Railway | Resource gathering (mechanical saw) |
| Locometal flywheel | Railway | Kinetic energy 2 |
| Monorail track | Railway | Kinetic energy 1 |
| Vacuum harvester | Agriculture | Resource gathering |
| Redstone programmer | Kinetic energy 2 | Circuit network |
| Friction heater | Kinetic energy 2 | Electric energy 1 |
| Generator clutch | Electric energy 1 | Kinetic energy 1 |
| Portable Bank Terminal | Trade 2 | Circuit network |
| Bank meter | Logistics network 1 | Trade 2 |

Netherrack, blackstone и soul sand в Alpha 1 можно найти только в структурах, поэтому millstone и crushing wheel из них, haunting и smoking catalyst, haunted bell и cinder flour block — редкость.

## Открытые вопросы

- Электричество: сеть — Create Power Grid (решение Nikita). Какие части TFMG убираем (провода, генераторы и прочее) — в `docs/MODS.md`. Мотор TFMG от Device Connector в игре работает, остальные машины не проверены. По метаданным Power Grid 0.6.2 поддерживает TFMG от 1.3.0 до 1.4.0 (не включая).
- Алюминий: в TFMG 1.3.1 его получают только в chemical vat с электродами, а electrode holder в 0.4 открывался на blue (Advanced electronics). Поэтому на green алюминия нет, и предметы из него (инструменты, шестерни, caution blocks, катушка) ждут следующего тира вместе с Engine. Проверено по рецептам, не в игре.
- Нефть на green пока некуда тратить: переработка на black, двигатели позже.
- Нужен ли статус `нет` для Create Buzzy Beez (переносит предметы без соединения, `R8`), см. #85.
