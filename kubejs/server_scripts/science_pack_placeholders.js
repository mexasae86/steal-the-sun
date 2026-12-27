// ВРЕМЕННЫЕ рецепты пакетов, чтобы дерево можно было пройти. Настоящие рецепты проектирует Nikita в конце (#97).
// Каждый собирается только из того, что открыто до него (docs/TIERS.md).
ServerEvents.recipes(event => {
  const pack = color => Item.of('researchd:research_pack[researchd:research_pack="steal-the-sun:' + color + '_science"]')
  event.shapeless(pack('red'), ['create:cogwheel', 'minecraft:copper_ingot']).id('steal-the-sun:red_science_pack')
  event.shapeless(pack('green'), ['create:andesite_funnel', 'create:electron_tube', 'create:belt_connector']).id('steal-the-sun:green_science_pack')
  event.shapeless(pack('black'), ['#c:ingots/steel', 'minecraft:gunpowder', '#c:plates/iron']).id('steal-the-sun:black_science_pack')
})
