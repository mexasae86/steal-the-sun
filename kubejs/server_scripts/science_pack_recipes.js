// Рецепты science packs (#97, решения Nikita). Каждый собирается только из того, что открыто до него (docs/TIERS.md).
ServerEvents.recipes(event => {
  const pack = color => Item.of('researchd:research_pack[researchd:research_pack="steal-the-sun:' + color + '_science"]')
  // Red: руками или в миксере
  event.shapeless(pack('red'), ['create:cogwheel', 'minecraft:iron_ingot']).id('steal-the-sun:red_science_pack')
  // Green: только basin и миксер, руками нельзя
  event.recipes.create.mixing(pack('green'), ['create:belt_connector', 'create:andesite_funnel', '2x create:iron_sheet'])
    .id('steal-the-sun:green_science_pack')
  // Black: заглушка, в Alpha 1 его ничто не тратит
  event.shapeless(pack('black'), ['#c:ingots/steel', 'minecraft:gunpowder', '#c:plates/iron']).id('steal-the-sun:black_science_pack')
})
