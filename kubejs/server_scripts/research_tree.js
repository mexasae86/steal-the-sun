// Дерево исследований Alpha 1: старт, red, green (docs/TIERS.md, Researchd 1.2.5).
// Списки рецептов лежат в research_recipes.js, тексты в kubejs/assets/steal-the-sun/lang.
// Стоимость: docs/TIERS.md, «Стоимость». Весь red — 245 пакетов, весь green — 475 каждого цвета (#97).

ResearchdEvents.registerResearchPacks(event => {
  const pack = (color, r, g, b, order) => event.create('steal-the-sun:' + color + '_science')
    .translatableName('item.steal-the-sun.' + color + '_science').color(r, g, b).sortingValue(order)
  pack('red', 170, 26, 0, 0)
  pack('green', 34, 153, 0, 1)
  pack('black', 42, 42, 42, 2)
  pack('blue', 0, 85, 204, 3) // рецепта в Alpha 1 нет, держит закрытым исследование later
})

ResearchdEvents.registerResearches(event => {
  const RM = ResearchMethodHelper
  const $RecipeUnlockEffect = Java.loadClass('com.portingdeadmods.researchd.impl.research.effect.RecipeUnlockEffect')
  const $ResourceLocation = Java.loadClass('net.minecraft.resources.ResourceLocation')

  // Один эффект на исследование, а не один на рецепт. ResearchEffectHelper.unlockRecipes делает второе,
  // и вход на сервер отправляет каждому игроку гигабайты (docs/PITFALLS.md, Researchd).
  const unlock = id => {
    const ids = []
    ;(stsResearchRecipes[id] || []).forEach(r => { ids.push($ResourceLocation.parse(r)) })
    return ids.length ? new $RecipeUnlockEffect(ids) : ResearchEffectHelper.empty()
  }
  const full = id => 'steal-the-sun:' + id
  // icon: предмет или цвет пакета (red, green, black, blue)
  const research = (id, icon, parents, method) => {
    const r = event.create(full(id))
      .translatableName('research.steal-the-sun.' + id)
      .translatableDescription('research.steal-the-sun.' + id + '.desc')
      .method(method)
      .effect(unlock(id))
    if (icon.includes(':')) r.icon(icon)
    else r.iconPack('steal-the-sun:' + icon + '_science')
    if (parents.length) r.parents(parents.map(full))
  }

  // Первые шаги: триггеры, предметы не тратятся
  research('automation_science_pack', 'red', [],
    RM.checkItemPresence('create:water_wheel', 1))
  research('andesite_alloy', 'create:andesite_alloy', ['automation_science_pack'],
    RM.checkItemPresence('create:andesite_alloy', 32))

  // [id, иконка, требует, пакеты, сколько каждого, тиков на пакет]
  ;[
    // Red
    ['automation', 'create:mechanical_press', ['andesite_alloy'], ['red'], 10, 200],
    ['kinetic_energy_1', 'create:mechanical_bearing', ['andesite_alloy'], ['red'], 10, 200],
    ['logistics', 'create:belt_connector', ['automation'], ['red'], 15, 200],
    ['electronics', 'create:electron_tube', ['automation'], ['red'], 20, 200],
    ['resource_gathering', 'create:mechanical_drill', ['automation'], ['red'], 25, 200],
    ['storage_1', 'sophisticatedstorage:chest', ['logistics'], ['red'], 30, 200],
    ['firearms_1', 'steal-the-sun:pistol_frame', ['automation'], ['red'], 40, 200],
    ['trade_1', 'numismatics:vendor', ['electronics'], ['red'], 20, 200],
    ['logistic_science_pack', 'green', ['logistics', 'electronics'], ['red'], 75, 200],
    // Green
    ['fluid_handling', 'create:fluid_pipe', ['logistic_science_pack'], ['red', 'green'], 10, 400],
    ['coal_coke', 'tfmg:coal_coke', ['logistic_science_pack'], ['red', 'green'], 10, 400],
    ['storage_2', 'sophisticatedstorage:controller', ['storage_1', 'logistic_science_pack'], ['red', 'green'], 10, 400],
    ['toolbelt', 'sophisticatedbackpacks:backpack', ['storage_1', 'logistic_science_pack'], ['red', 'green'], 10, 400],
    ['automation_2', 'create:precision_mechanism', ['fluid_handling'], ['red', 'green'], 15, 400],
    ['steel_processing', 'tfmg:steel_ingot', ['coal_coke', 'automation_2'], ['red', 'green'], 20, 400],
    ['steam_power', 'create:steam_engine', ['fluid_handling'], ['red', 'green'], 15, 400],
    ['fast_inserter', 'create:mechanical_arm', ['automation_2'], ['red', 'green'], 15, 400],
    ['logistics_2', 'create:brass_tunnel', ['automation_2'], ['red', 'green'], 20, 400],
    ['circuit_network', 'create:redstone_link', ['automation_2'], ['red', 'green'], 20, 400],
    ['kinetic_energy_2', 'create:rotation_speed_controller', ['kinetic_energy_1', 'automation_2', 'resource_gathering'], ['red', 'green'], 20, 400],
    ['agriculture', 'create:tree_fertilizer', ['automation_2'], ['red', 'green'], 20, 400],
    ['trade', 'numismatics:bank_terminal', ['trade_1', 'automation_2'], ['red', 'green'], 20, 400],
    ['advanced_material_processing', 'createmetallurgy:foundry_mixer', ['steel_processing'], ['red', 'green'], 20, 400],
    ['firearms_2', 'black', ['firearms_1', 'steel_processing'], ['red', 'green'], 25, 400],
    ['mining_drills', 'createoreexcavation:drilling_machine', ['resource_gathering', 'steel_processing', 'logistics_2'], ['red', 'green'], 25, 400],
    ['electric_energy_1', 'powergrid:voltage_gauge', ['steam_power', 'coal_coke', 'automation_2', 'resource_gathering'], ['red', 'green'], 25, 400],
    ['oil_gathering', 'tfmg:pumpjack_base', ['fluid_handling', 'steel_processing'], ['red', 'green'], 30, 400],
    ['railway', 'create:track', ['logistics_2', 'steel_processing'], ['red', 'green'], 30, 400],
    ['logistics_network_1', 'create:stock_ticker', ['logistics_2', 'storage_1'], ['red', 'green'], 35, 400],
    ['concrete', 'tfmg:concrete', ['advanced_material_processing'], ['red', 'green'], 35, 400],
    ['rail_signals', 'create:track_signal', ['railway'], ['red', 'green'], 45, 400],
  ].forEach(([id, icon, parents, packs, count, ticks]) =>
    research(id, icon, parents, RM.consumePacks(packs.map(p => 'steal-the-sun:' + p + '_science'), count, ticks)))

  // Все, что дальше Alpha 1. Открыть нельзя: у blue pack нет рецепта.
  research('later', 'minecraft:barrier', ['firearms_2'],
    RM.consumePacks(['red', 'green', 'black', 'blue'].map(p => 'steal-the-sun:' + p + '_science'), 1000, 600))
})
