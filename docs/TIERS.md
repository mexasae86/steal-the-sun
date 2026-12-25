# Tier map: от старта до green science (P1)

Дизайн-заметка для [#83](https://github.com/mexasae86/steal-the-sun/issues/83). Решения Nikita от 17–18 дек 2026 (Q&A) и 25 дек 2026 (нефть, бетон, металлургия и электричество вернулись на green, двигатели TFMG остаются на потом, spout переехал на green, рецепты science packs проектируем в конце). Основа — research tree v2 из 0.4 (`docs/REUSE.md`), урезанный и переложенный по правилу ниже. Меняем только через PR с OK от Nikita.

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

**Рецепты всех science packs проектируем в самом конце** (решение Nikita, 25 дек 2026), когда содержимое тиров готово. Рецепты из 0.4 (`kubejs/server_scripts/recipes/science_packs.js`) — только справка, а не решение.

Одно правило уже действует: каждый пакет собирается только из того, что открыто до него. Например, green pack — только из старта и red, поэтому spout и другие машины для жидкостей в нем использовать нельзя.

## Red

| Исследование | Открывает | Требует |
| --- | --- | --- |
| **Automation** | пресс, миксер, basin, depot, millstone, whisk, **Basic Burner (Create Low-Heated)** вместо Blaze Burner | первые триггеры |
| **Kinetic energy 1** | gearshift, clutch, chain drive, speedometer, stressometer, mechanical bearing, 6-way gearbox, **windmill bearing и паруса** | первые триггеры |
| **Logistics** | belt, chute, weighted ejector, **andesite funnel и tunnel** | Automation |
| **Electronics** | display board, nixie tube, pulse repeater и extender, rose quartz lamp, **electron tube** | Automation |
| **Resource gathering** | дрель, пила, harvester, plough, encased fan, sandpaper, катализаторы вентилятора (Create Connected) | Automation |
| **Storage 1** | Sophisticated Storage: бочки, сундуки, апгрейды; item vault, toolbox | Logistics |
| **Military + Firearms I** | Firearms I (`docs/COMBAT.md`: пистолеты, двустволки, переломные ружья) и патроны через Create; target dummy | Automation |
| **Logistic science pack** | рецепт green pack (сам рецепт проектируем в конце) | Logistics, Electronics |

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
| **Kinetic energy 2** | тяжелая кинетика (Petrol's Parts, Linear Bearing, Create Connected и т. д.) | Kinetic energy 1, Automation 2 |

**Copper и жидкости**

| Исследование | Открывает | Требует |
| --- | --- | --- |
| **Fluid handling** | трубы, насос, бак, **spout**, drain, portable storage interface | Logistic science pack |
| **Steam power** | steam engine | Fluid handling |

**Сталь, нефть, металлургия и электричество**

| Исследование | Открывает | Требует |
| --- | --- | --- |
| **Coal coke production** | coke oven (TFMG) | Logistic science pack |
| **Steel processing** | сталь TFMG; **инструменты из стали и свинца** (в 0.4 были на red) | Coal coke production |
| **Mining drills** | бесконечные жилы (Create Ore Excavation), буры | Resource gathering, Steel processing |
| **Advanced material processing** | литье и сплавы Create Metallurgy | Steel processing |
| **Concrete** | бетон TFMG | Advanced material processing |
| **Oil gathering** | pumpjack и добыча нефти (TFMG) | Fluid handling, Steel processing |
| **Electric energy 1** | первые генераторы, провода и приборы; система одна, какая — решаем в #84 (D6) | Steam power, Coal coke production |

**Война, поезда, логистика, торговля и прочее**

| Исследование | Открывает | Требует |
| --- | --- | --- |
| **Firearms II** | Firearms II (`docs/COMBAT.md`: SMG, помповые дробовики, болтовые винтовки, магнумы, AK) и патроны; **открывает black pack** (как Military 2 в Factorio) | Military + Firearms I, Steel processing |
| **Railway** | рельсы, станция, детали поезда (Create, Create Train Parts, Steam 'n' Rails) | Logistics 2, Steel processing |
| **Rail signals** | расписание, сигналы, навигация | Railway |
| **Logistics network 1** | пакеты Create 6: packager, stock link, **stock ticker**, postbox, frogport; display link | Logistics 2 |
| **Trade** | Numismatics: Vendor, Depositor, Bank Terminal, Salepoint (`docs/ECONOMY.md`) | Automation 2 (Salepoint — еще Fluid handling, магазины Table Cloth — Logistics network 1) |
| **Storage 2** | тиры Sophisticated Storage, controller, медные и железные сундуки (**без shulker boxes**, пока End закрыт) | Storage 1, Logistic science pack |
| **Toolbelt** | апгрейды Sophisticated Backpacks | Storage 1, Logistic science pack |
| **Agriculture** | tree fertilizer, Create Integrated Farming (сеть, насест, vacuum harvester) — **без Create Buzzy Beez** | Automation 2 |

## Что бесплатно, что позже, что вырезано

- **Без исследований:** claims, объявление войны, альянсы и перемирия (Warring Nations) — с самого начала. Бартер руками — всегда.
- **На black и позже:** Firearms III, двигатели TFMG (Engine), переработка нефти (Oil processing), Electric energy 2.
- **Позже, решит #121:** Nature's Compass и Explorer's Compass (упрощают поиск редких регионов).
- **Вырезано из Alpha 1** (моды `позже` в `docs/MODS.md`): First aid, Log Cannon, Basic physics, Diving, Aviation, Automobilism, а также фото, музыка и ТВ (Exposure, Etched, Vista, WaterMedia).

## Стоимость

Точные числа не ставим: их подбирает строитель на плейтестах. Задана форма:

- **Темп по сессиям** (цель charter: green за три 2-часовые сессии):
  - сессия 1: старт → red core (Automation, Logistics, Electronics, Kinetic energy 1) и первые боковые;
  - сессия 2: brass, линия green pack работает, первые green-исследования;
  - сессия 3: сталь, Firearms II, поезда, торговля. Добыча нефти, металлургия, бетон и электричество тоже на green: первые игроки знают пак, поэтому объем green больше (решение Nikita, 25 дек).
- **Кривая растет, как в Factorio:** в начале тира дешево, в конце дорого (для сравнения: в 0.4 red 10 → 75, green 75 → 250 пакетов).
- **Одинаковая стоимость для всех команд.** Отмеченная опция на потом: стоимость растет с числом игроков в команде (нужен скрипт).

## Задачи для строителей

- Собрать дерево в Researchd по этой карте (или в системе, которую выберет P3 #90) и прогнать leak audit: ни один рецепт не утекает раньше своего исследования.
- Триггеры первых шагов.
- **Blaze Banker** (командный банк, `docs/ECONOMY.md`) делается из Blaze Burner, а его нет, пока Nether закрыт: заменить рецепт (например, на Basic Burner).
- Подобрать числа стоимости на плейтесте.

## Открытые вопросы

- Электричество: TFMG или Create Power Grid (D6, #84). Нужно решить до сборки Electric energy 1.
- Алюминий: в TFMG 1.3.1 его получают только в chemical vat с электродами, а electrode holder в 0.4 открывался на blue (Advanced electronics). Поэтому на green алюминия нет, и предметы из него (инструменты, шестерни, caution blocks, катушка) ждут следующего тира вместе с Engine. Проверено по рецептам, не в игре.
- Если выберем электричество TFMG: маленькому генератору нужны capacitor и магнит. В 0.4 capacitor и Polarizer, который делает магниты, были на blue, а сам Polarizer требует voltmeter с магнитом. Без Polarizer магнит дает только удар молнии. Нужно открыть capacitor на green и добавить рецепт первого магнита. Проверено по рецептам, не в игре.
- Нефть на green пока некуда тратить: переработка на black, двигатели позже.
- Вольфрам в Create Metallurgy: руда есть только в Nether, а он закрыт (D3). Нужна руда в верхнем мире или скрытие предметов из вольфрама.
- Возможный тупик на red (по описаниям рецептов, в игре не проверено): electron tube требует nether quartz, Nether закрыт, а дробление ради кварца идет через crushing wheel, который на green. Вариант: рецепт для millstone на red.
- Рецепты всех science packs: проектируем последними, см. «Пакеты» и #97.
- Компасы — после #121.
- Нужен ли статус `нет` для Create Buzzy Beez (переносит предметы без соединения, `R8`), см. #85.
