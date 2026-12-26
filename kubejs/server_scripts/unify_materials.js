// Сводит дубликаты материалов к одному владельцу и вырезает электросеть TFMG.
// Списки: kubejs/startup_scripts/materials.js.
const MATERIALS = global.MATERIALS

ServerEvents.tags('item', event => {
  Object.keys(MATERIALS.owner).concat(MATERIALS.cutParts)
    .filter(id => Item.exists(id))
    .forEach(id => event.removeAllTagsFrom(id))
  // Теги, которые были только у старого варианта
  event.add('c:coal_coke', 'tfmg:coal_coke')
  event.add('minecraft:coals', 'tfmg:coal_coke')
  event.add('createmetallurgy:slag', 'tfmg:slag')
})

ServerEvents.recipes(event => {
  MATERIALS.copies.forEach(id => event.remove({ id: id }))
  // Potentiometer остается: electric post у него только побочный результат
  MATERIALS.cutParts.filter(id => Item.exists(id)).forEach(id => {
    event.remove({ output: id, not: { id: 'tfmg:sequenced_assembly/potentiometer' } })
  })

  // Рецепты не теряются: в JSON каждого рецепта старый ID заменяется на новый.
  const replacements = Object.assign({}, MATERIALS.owner, MATERIALS.cutReplacement)
  const changed = []
  event.forEachRecipe({}, recipe => {
    const before = String(recipe.json)
    let after = before
    Object.keys(replacements).forEach(old => {
      after = after.split('"' + old + '"').join('"' + replacements[old] + '"')
    })
    if (after != before) changed.push({ id: String(recipe.getId()), json: after })
  })

  changed.forEach(recipe => {
    event.remove({ id: recipe.id })
    event.custom(JSON.parse(recipe.json)).id(recipe.id)
  })
  console.info('unify_materials: ' + changed.length + ' recipes changed')
})
