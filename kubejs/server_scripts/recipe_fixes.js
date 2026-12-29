// Точечные исправления рецептов на полном наборе модов (#128). Полный список с причинами: docs/RECIPES.md.
// Материалы, которых нет в верхнем мире (кварц, сера, вольфрам, nether wart), сюда не входят: их дает генерация мира (#121).

ServerEvents.tags('item', event => {
  // Design n' Decor забыл обычную шестерню в теге, поэтому ни одну цветную нельзя было скрафтить
  event.add('dndecor:industrial_cogwheels', 'dndecor:industrial_cogwheel')

  // Create: Low-Heated просит тег, которого в Farmer's Delight 1.3.4 уже нет
  event.add('farmersdelight:cabbage_roll_ingredients', ['#c:foods/raw_meat', '#c:foods/safe_raw_fish', '#c:foods/vegetable', '#c:mushrooms'])
})

ServerEvents.recipes(event => {
  // Заменяет в рецепте один ID на другой
  const swap = (id, from, to) => {
    let json = null
    event.forEachRecipe({ id: id }, recipe => {
      json = String(recipe.json).split('"' + from + '"').join('"' + to + '"')
    })
    if (json == null) {
      console.warn('recipe_fixes: no recipe ' + id)
      return
    }
    event.remove({ id: id })
    event.custom(JSON.parse(json)).id(id)
  }

  // --- Бесконечный металл: лист (90 mB) пилится на 4 провода, а каждый плавился в 45 mB ---
  ;['iron', 'copper', 'gold'].forEach(metal => {
    let id = 'createmetallurgy:melting/' + metal + '/wire'
    event.remove({ id: id })
    event.custom({
      type: 'createmetallurgy:melting',
      ingredients: [{ tag: 'c:wires/' + metal }],
      results: [{ id: 'createmetallurgy:molten_' + metal, amount: 20 }],
      processing_time: 16,
      heat_requirement: 'heated'
    }).id(id)
  })

  // --- Шлак: блок = 9 шлака и руками, и в crushing wheels; 1 шлак = 10 mB в обоих casting basin ---
  event.remove({ id: 'tfmg:crushing/slag_block' })
  event.recipes.create.crushing('9x tfmg:slag', 'tfmg:slag_block').id('tfmg:crushing/slag_block')
  const slagCasting = (id, type, amount, time, result) => {
    event.remove({ id: id })
    event.custom(Object.assign({
      type: type,
      ingredients: [{ type: 'neoforge:single', fluid: 'tfmg:molten_slag', amount: amount }],
      processing_time: time
    }, result)).id(id)
  }
  slagCasting('tfmg:casting/slag_block', 'tfmg:casting', 90, 50, { results: [{ id: 'tfmg:slag_block' }] })
  slagCasting('createmetallurgy:casting_in_basin/slag_block_casting', 'createmetallurgy:casting_in_basin', 90, 480, { result: { item: { id: 'tfmg:slag_block', count: 1 } } })
  slagCasting('createmetallurgy:casting_in_table/slag_casting', 'createmetallurgy:casting_in_table', 10, 60, { result: { item: { id: 'tfmg:slag', count: 1 } } })

  // --- Два рецепта с одинаковой сеткой: игра дает только один из предметов ---
  // Faucet и Basic Burner были оба из 3 andesite alloy, а Basic Burner — наш основной нагрев
  event.shaped('createmetallurgy:faucet', ['A A', ' P '], { A: 'create:andesite_alloy', P: 'create:fluid_pipe' }).id('createmetallurgy:crafting/content/faucet')
  // Brass pipe остается горизонтальным рецептом, вертикальный занимает brass chute
  event.remove({ id: 'tfmg:brass_pipe_vertical' })
  // Декоративный belt connector: 3 уголком, пару и квадрат 2x2 занимают bellow
  event.shaped('3x dndecor:belt_connector', ['C ', 'CC'], { C: 'create:belt_connector' }).id('dndecor:crafting/belt_connector')
  // Диагональные полосы: пара _b повторяла сетку пары _a
  event.remove({ id: 'railways:crafting/palettes/hazard_stripes_b/white_hazard_stripes_diagonal_on_black' })
  event.remove({ id: 'railways:crafting/palettes/hazard_stripes_b/black_hazard_stripes_diagonal_on_white' })
  // Limestone в crushing wheels: оставлен рецепт, который кроме limesand дает кварц и лазурит
  event.remove({ id: 'tfmg:crushing/limestone' })

  // --- Предметы Nether и End в рецептах ---
  swap('createoreexcavation:vein_finder', 'minecraft:ender_eye', 'create:electron_tube')
  ;['tacz:attachments/scope_reap_ir', 'tacz:attachments/scope_xl50', 'tacz:attachments/sight_infitac_fmp13']
    .forEach(id => swap(id, 'minecraft:shroomlight', 'minecraft:glowstone'))

  // --- Vendor открывается на red (#129, пункт 3), а brass casing есть только на green ---
  event.shaped('numismatics:vendor', ['o', '#', 'I'], { o: 'create:framed_glass', '#': 'create:andesite_casing', I: 'create:electron_tube' }).id('numismatics:crafting/vendor')

  // --- Мертвые рецепты: для них нужен Create Big Cannons, которого в паке нет ---
  ;['nitropowder_fluid', 'nitropowder_item_from_fluid', 'primer_from_nitropowder']
    .forEach(name => event.remove({ id: 'createimmersivetacz:' + name }))

  // --- Оружие из пака Create Armorer, которого у нас нет: получался пустой предмет. Свои рецепты — в #101 ---
  event.forEachRecipe({ mod: 'createimmersivetacz' }, recipe => {
    if (String(recipe.json).includes('"create_armorer:')) event.remove({ id: recipe.getId() })
  })
})
