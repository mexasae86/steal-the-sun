# Проверка рецептов

Проверены все 10 750 рецептов полного набора модов (ветки #133 и #138–#143, скрипт материалов и правила #136) при закрытых Nether и End. Искали: предметы, которых нельзя получить; пустые теги; рецепты с одинаковой сеткой; циклы, которые дают предметы из ничего; результаты, которых нет в паке.

Проверка сделана по данным запущенного сервера. Машины в игре не запускались, кроме отмеченного.

**Кто чинит:** «рецепт» — `kubejs/server_scripts/recipe_fixes.js`; «генерация» — #121; «решение» — нужен ответ Nikita.

## Генерация мира (#121)

| Чего нет | Что из-за этого нельзя сделать | Важность |
| --- | --- | --- |
| **Кварц** | Electron tube, а за ним mechanical crafter, crushing wheels, deployer и почти все фабрики: 867 предметов. Нужен только первый кварц: потом его дает diorite в crushing wheels (25 %) | Блокирует red |
| **Сера TFMG** (`tfmg:sulfur`) — раньше не замечали, руда только в Nether | Серная кислота, резина, circuit board, transistor, diode, electric pump, fireproof chemical vat, flamethrower: 19 предметов | Блокирует электронику TFMG |
| **Вольфрам** (`createmetallurgy:wolframite_ore`) | Вся ветка вольфрама и obdurium, industrial crucible, цветные light bulb | Green |
| **Nether wart** | Зелья из белого списка, кроме weakness | Зелья |
| **Soul sand** | Есть только в ancient city. Дальше размножается вентилятором. Нужен для haunting, blackstone, части модификаторов патронов | Средняя |
| **Netherite upgrade template** | Вся netherite-экипировка, netherite drill, netherite backpack: 16 предметов. Подойдет и добыча из сундука | После Alpha 1 |
| Crimson и warped дерево, end stone | Декор и рельсы из этих материалов | Низкая |

## Рецепты: исправлено в `recipe_fixes.js`

| Рецепт | Что было не так | Что сделано |
| --- | --- | --- |
| Плавка железного, медного и золотого провода | Лист (90 mB) → 4 провода → 180 mB: бесконечный металл | Провод дает 20 mB |
| Faucet и Basic Burner | Одинаковая сетка, получается только один | В faucet одна andesite alloy заменена на fluid pipe |
| Brass pipe и brass chute | Одинаковая вертикальная сетка | У brass pipe остался горизонтальный рецепт |
| Belt connector (декор) и bellow | Одинаковая сетка 2x2 | Belt connector: 3 уголком |
| Hazard stripes, черные и белые | Две пары с одинаковой сеткой | Осталось по одному рецепту |
| Limestone в crushing wheels | Два рецепта, второй дает еще кварц и лазурит | Остался второй |
| Шлак | Блок = 9 шлака руками, но 2,3 в crushing wheels; цена в двух casting basin разная (20 и 810 mB) | Везде 9 шлака в блоке, 10 mB за шлак |
| Vein radar (Create Ore Excavation) | Ender eye | Electron tube |
| Прицелы `scope_reap_ir`, `scope_xl50`, `sight_infitac_fmp13` | Shroomlight есть только в Nether | Glowstone |
| Цветные industrial cogwheel | Обычной шестерни нет в теге, ни одну цветную нельзя начать | Добавлена в тег |
| Cabbage rolls в миксере | Пустой тег | Тег заполнен |
| 40 рецептов Create: Immersive TACZ | Дают оружие, патроны и обвес пака Create Armorer, которого у нас нет | Убраны; свои рецепты — `gun_recipes.js` (#101) |
| Nitropowder, 3 рецепта | Нужен Create Big Cannons | Убраны |

## Нужно решение

- **Shulker box** (8 рецептов): shulker shell есть только в End. Оставить недоступными или дать рецепт?
- **HE-патроны** (`ammo_mod_he`): нужен end crystal, а для него ghast tear.
- **Alchemy и everlasting upgrade** рюкзаков: ghast tear и end crystal. Alchemy мало полезен с белым списком зелий.

## Не проблема

- **Superheated** рецепты возможны без блейзов: basin heater из Power Grid дает этот нагрев (проверено на сервере: Create видит его как `SEETHING`).
- **Ender eye** можно сделать: жемчуг из эндерменов, blaze powder из scoria.
- Жидкие олово, серебро, осмий, бронза, electrum и necromium из Create Metallurgy: их руды в паке нет, и нигде больше они не нужны.
- Gravel на разделочной доске Farmer's Delight возвращает gravel и иногда flint: как в ванилле, тратится прочность лопаты.
