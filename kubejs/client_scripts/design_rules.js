// Скрывает в JEI все, что запрещено в kubejs/startup_scripts/design_rules.js.
const $BuiltInRegistries = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries')
const POTION_ITEMS = ['minecraft:potion', 'minecraft:splash_potion', 'minecraft:lingering_potion', 'minecraft:tipped_arrow']

RecipeViewerEvents.removeEntries('item', event => {
  global.DESIGN_RULES.bannedItems.filter(id => Item.exists(id)).forEach(id => event.remove(id))
  event.remove('minecraft:enchanted_book')

  $BuiltInRegistries.POTION.keySet().forEach(key => {
    const potion = String(key)
    if (global.DESIGN_RULES.allowedPotions.includes(potion)) return
    POTION_ITEMS.forEach(item => event.remove(item + '[potion_contents={potion:"' + potion + '"}]'))
  })
})
