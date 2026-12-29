// Скрывает в JEI то, что заменено или вырезано в kubejs/startup_scripts/materials.js.
const HIDDEN = Object.keys(global.MATERIALS.owner).concat(global.MATERIALS.cutParts)

RecipeViewerEvents.removeEntries('item', event => {
  HIDDEN.filter(id => Item.exists(id)).forEach(id => event.remove(id))
})

RecipeViewerEvents.removeEntries('fluid', event => {
  event.remove('createmetallurgy:molten_steel')
  event.remove('createmetallurgy:molten_slag')
})
