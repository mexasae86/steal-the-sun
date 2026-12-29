// Оружие и патроны Firearms I-II на машинах Create (#101, docs/COMBAT.md, раздел «Как делается оружие»).
// Firearms I (red): mechanical press над basin, потому что mechanical crafter и deployer открываются только на green.
// Firearms II (green): детали на sequenced assembly, сборка на mechanical crafter, патроны на press и basin.
// Новое оружие или патрон: добавь строку здесь и ID рецепта в research_recipes.js.
//
// В basin фильтр не отличает одно оружие TaCZ от другого (один предмет, разный NBT). Поэтому у каждого рецепта
// есть своя особая добавка, и ни один набор не входит в другой.

ServerEvents.recipes(event => {
  const PART = 'steal-the-sun:'
  const BARREL = 'createimmersivetacz:gun_barrel'
  const TRIGGER = 'createimmersivetacz:gun_trigger'
  const IRON = 'create:iron_sheet'
  const COPPER = 'create:copper_sheet'
  const BRASS = 'create:brass_sheet'
  const GOLD = 'create:golden_sheet'
  const STEEL = 'tfmg:steel_ingot'
  const POWDER = 'minecraft:gunpowder'

  const ingredient = id => id.startsWith('#') ? { tag: id.substring(1) } : { item: id }

  // items: [количество, предмет или #тег]
  const press = (recipeId, items, result) => {
    const ingredients = []
    items.forEach(([count, id]) => {
      for (let i = 0; i < count; i++) ingredients.push(ingredient(id))
    })
    event.custom({ type: 'create:compacting', ingredients: ingredients, results: [result] }).id(PART + recipeId)
  }

  // То же, что выдавал верстак TaCZ: пустой магазин, режим огня и заводской приклад или прицел
  const gunStack = (gun, mode, builtin) => ({
    id: 'tacz:modern_kinetic_gun',
    count: 1,
    components: {
      'minecraft:custom_data': '{GunId:"tacz:' + gun + '",GunFireMode:"' + mode + '",GunCurrentAmmoCount:0,HasBulletInBarrel:0b' + (builtin || '') + '}'
    }
  })
  const stock = id => ',AttachmentSTOCK:{id:"tacz:attachment",count:1,components:{"minecraft:custom_data":{AttachmentId:"tacz:' + id + '",VirtualOemAttachment:1b}}}'
  const SCOPE = ',AttachmentSCOPE:{id:"tacz:attachment",count:1,components:{"minecraft:custom_data":{AttachmentId:"tacz:scope_contender"}}}'

  // ---------- Верстак TaCZ больше не делает оружие и патроны Firearms I-II ----------
  const replaced = id => event.remove({ id: 'tacz:' + id })

  // ---------- Детали Firearms I ----------
  ;['gun_barrel', 'gun_trigger', 'firing_mechanism'].forEach(id => event.remove({ id: 'createimmersivetacz:' + id }))
  press('gun_part/gun_barrel', [[5, IRON], [1, 'create:shaft']], { id: BARREL })
  press('gun_part/gun_trigger', [[1, IRON], [1, 'minecraft:lever']], { id: TRIGGER })
  press('gun_part/pistol_frame', [[3, IRON], [1, '#minecraft:wooden_buttons']], { id: PART + 'pistol_frame' })
  press('gun_part/wooden_stock', [[1, IRON], [3, '#minecraft:wooden_slabs']], { id: PART + 'wooden_stock' })

  // ---------- Firearms I ----------
  const basinGun = (gun, mode, items, builtin) => {
    replaced('gun/' + gun)
    press('gun/' + gun, items, gunStack(gun, mode, builtin))
  }
  const pistol = (gun, mode, iron, extra) =>
    basinGun(gun, mode, [[1, PART + 'pistol_frame'], [1, BARREL], [1, TRIGGER], [iron, IRON], [1, extra]])
  pistol('taurus943', 'SEMI', 2, 'create:cogwheel')
  pistol('glock_17', 'SEMI', 3, 'minecraft:black_dye')
  pistol('m9a4', 'SEMI', 4, 'create:andesite_alloy')
  pistol('cz75', 'AUTO', 4, 'create:zinc_ingot')
  pistol('tec_9', 'AUTO', 5, COPPER)
  pistol('m1911', 'SEMI', 5, 'minecraft:leather')
  pistol('b93r', 'BURST', 5, 'minecraft:redstone')
  pistol('p320', 'SEMI', 5, GOLD)
  pistol('hk_mk23', 'SEMI', 6, 'minecraft:lapis_lazuli')

  const longGun = (gun, mode, barrels, iron, extra, builtin) =>
    basinGun(gun, mode, [[1, PART + 'wooden_stock'], [barrels, BARREL], [1, TRIGGER], [iron, IRON], [1, extra]], builtin)
  longGun('springfield1873', 'SEMI', 1, 4, 'create:andesite_alloy')
  longGun('db_short', 'BURST', 2, 2, 'minecraft:leather', stock('oem_stock_tactical'))
  longGun('db_long', 'SEMI', 2, 4, COPPER)

  // ---------- Детали Firearms II ----------
  const assembly = (part, start, steps) => {
    const unfinished = PART + 'incomplete_' + part
    event.recipes.create.sequenced_assembly([PART + part], start, steps(unfinished))
      .transitionalItem(unfinished).loops(1).id(PART + 'gun_part/' + part)
  }
  const create = event.recipes.create
  assembly('rifled_barrel', BARREL, u => [
    create.deploying(u, [u, STEEL]),
    create.pressing(u, u),
    create.filling(u, [Fluid.water(250), u])
  ])
  assembly('bolt_assembly', BRASS, u => [
    create.deploying(u, [u, STEEL]),
    create.deploying(u, [u, 'create:cogwheel']),
    create.pressing(u, u)
  ])
  assembly('light_receiver', STEEL, u => [
    create.deploying(u, [u, IRON]),
    create.deploying(u, [u, 'create:precision_mechanism']),
    create.pressing(u, u)
  ])
  assembly('gas_operated_action', PART + 'bolt_assembly', u => [
    create.deploying(u, [u, STEEL]),
    create.deploying(u, [u, COPPER]),
    create.pressing(u, u)
  ])

  // ---------- Firearms II ----------
  // У каждого оружия своя форма: mechanical crafter различает рецепты только по ней
  const KEYS = {
    B: PART + 'rifled_barrel',
    A: PART + 'bolt_assembly',
    R: PART + 'light_receiver',
    Q: PART + 'gas_operated_action',
    F: PART + 'pistol_frame',
    S: PART + 'wooden_stock',
    G: BARREL,
    T: TRIGGER,
    P: STEEL,
    K: 'create:cogwheel',
    O: GOLD
  }
  const crafterGun = (gun, mode, pattern, builtin) => {
    replaced('gun/' + gun)
    const key = {}
    pattern.join('').split('').filter(c => c != ' ').forEach(c => { key[c] = ingredient(KEYS[c]) })
    event.custom({
      type: 'create:mechanical_crafting',
      accept_mirrored: false,
      pattern: pattern,
      key: key,
      result: gunStack(gun, mode, builtin)
    }).id(PART + 'gun/' + gun)
  }
  // Магнумы
  crafterGun('rhino357', 'SEMI', ['BFP', 'KT '])
  crafterGun('deagle_golden', 'SEMI', ['BFO', 'AT '])
  crafterGun('deagle', 'SEMI', ['BFP', 'AT '])
  crafterGun('timeless50', 'SEMI', ['BFP', 'ATP'])
  crafterGun('lonetrail', 'SEMI', ['BBF', ' PT'], SCOPE)
  crafterGun('taurus500', 'SEMI', ['BBFP', 'PKT '])
  // SMG
  crafterGun('uzi', 'AUTO', ['BR ', 'PTA'], stock('oem_stock_unfolded'))
  crafterGun('hk_mp5a5', 'AUTO', ['BRP', ' TA'], stock('oem_stock_unfolded'))
  crafterGun('hk_mp7a1', 'AUTO', ['BRA', ' TP'], stock('oem_stock_unfolded'))
  crafterGun('ump45', 'AUTO', ['BRP', 'PTA'])
  crafterGun('vector45', 'AUTO', ['BRP', 'PTA', ' P '], stock('oem_stock_light'))
  crafterGun('p90', 'AUTO', ['PBR', 'PTA'])
  // Дробовики
  crafterGun('m1897', 'AUTO', ['GRS', 'PT '])
  crafterGun('m870', 'SEMI', ['GRS', 'PTP'])
  crafterGun('m1014', 'SEMI', ['GRS', 'ATP'])
  // Винтовки
  crafterGun('m1866', 'AUTO', ['BRS', 'KTP'])
  crafterGun('kar98', 'SEMI', ['BRS', 'AT '])
  crafterGun('m700', 'SEMI', ['BBRS', 'PAT '], SCOPE)
  crafterGun('ak47', 'AUTO', ['BQRS', 'PPT '], stock('oem_stock_tactical'))

  // ---------- Патроны ----------
  // stack: сколько патронов в стопке у TaCZ, иначе скрафченные не сложатся с выданными
  const ammo = (caliber, count, stack, items) => {
    replaced('ammo/' + caliber)
    press('ammo/' + caliber, items, {
      id: 'tacz:ammo',
      count: count,
      components: {
        'minecraft:max_stack_size': stack,
        'minecraft:custom_data': '{AmmoId:"tacz:' + caliber + '"}'
      }
    })
  }
  // Firearms I: гильза из меди
  ammo('22wmr', 50, 64, [[5, COPPER], [1, POWDER], [1, 'create:zinc_ingot']])
  ammo('9mm', 25, 60, [[5, COPPER], [1, POWDER], [1, IRON]])
  ammo('45acp', 16, 60, [[5, COPPER], [1, POWDER], [1, 'create:andesite_alloy']])
  ammo('45_70', 12, 48, [[10, COPPER], [2, POWDER], [2, 'minecraft:lapis_lazuli']])
  ammo('12g', 6, 36, [[3, COPPER], [2, POWDER], [2, 'minecraft:paper'], [2, 'minecraft:flint']])
  // Firearms II: гильза из латуни
  ammo('357mag', 12, 48, [[6, BRASS], [2, POWDER], [1, IRON]])
  ammo('50ae', 12, 48, [[10, BRASS], [2, POWDER], [1, GOLD]])
  ammo('500mag', 8, 42, [[10, BRASS], [3, POWDER], [2, 'minecraft:lapis_lazuli']])
  ammo('46x30', 24, 60, [[6, BRASS], [1, POWDER], [1, 'tfmg:screw']])
  ammo('57x28', 24, 60, [[7, BRASS], [1, POWDER], [1, 'create:andesite_alloy']])
  ammo('762x39', 20, 60, [[8, BRASS], [2, POWDER], [1, STEEL]])
  ammo('30_06', 16, 36, [[10, BRASS], [3, POWDER], [2, COPPER]])
  ammo('792x57', 16, 36, [[7, BRASS], [2, POWDER], [1, 'create:zinc_ingot']])
})
