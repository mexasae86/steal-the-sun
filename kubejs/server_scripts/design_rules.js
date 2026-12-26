// Правила дизайна: нет зачарований, зелья только из белого списка, нет беспроводной передачи предметов.
// Списки: kubejs/startup_scripts/design_rules.js.
// Новые зачарования не появляются, потому что теги в data/minecraft/tags/enchantment/ пустые.
// Скрипт ниже убирает то, что уже есть в мире или приходит из других модов.
const $DataComponents = Java.loadClass('net.minecraft.core.component.DataComponents')
const $ItemEnchantments = Java.loadClass('net.minecraft.world.item.enchantment.ItemEnchantments')

const RULES = global.DESIGN_RULES

function potionAllowed(stack) {
  const contents = stack.get($DataComponents.POTION_CONTENTS)
  if (!contents || !contents.potion().isPresent()) return true
  return RULES.allowedPotions.includes(String(contents.potion().get().getRegisteredName()))
}

function isBanned(stack) {
  return RULES.bannedItems.includes(String(stack.id)) || !potionAllowed(stack)
}

function needsCleaning(stack) {
  return isBanned(stack) || stack.isEnchanted() || stack.id == 'minecraft:enchanted_book'
}

// Возвращает предмет, который должен остаться вместо stack.
function cleaned(stack) {
  if (isBanned(stack)) return Item.empty
  if (stack.id == 'minecraft:enchanted_book') return Item.of('minecraft:book', stack.count)
  stack.set($DataComponents.ENCHANTMENTS, $ItemEnchantments.EMPTY)
  return stack
}

function cleanInventory(player) {
  const inventory = player.inventory
  for (let slot = 0; slot < inventory.getContainerSize(); slot++) {
    let stack = inventory.getItem(slot)
    if (needsCleaning(stack)) inventory.setItem(slot, cleaned(stack))
  }
}

ServerEvents.recipes(event => {
  RULES.bannedItems.filter(id => Item.exists(id)).forEach(id => event.remove({ output: id }))
})

PlayerEvents.loggedIn(event => cleanInventory(event.player))

PlayerEvents.inventoryChanged(event => {
  if (needsCleaning(event.item)) cleanInventory(event.player)
})

// Dispenser может бросить зелье, которое не проходило через инвентарь игрока.
EntityEvents.spawned('minecraft:potion', event => {
  if (!potionAllowed(event.entity.getItem())) event.cancel()
})
EntityEvents.spawned('minecraft:arrow', event => {
  if (!potionAllowed(event.entity.getPickupItemStackOrigin())) event.cancel()
})

// Жители и странствующий торговец не продают запрещенное.
ItemEvents.entityInteracted(event => {
  const target = event.target
  if (target.type != 'minecraft:villager' && target.type != 'minecraft:wandering_trader') return
  const offers = target.getOffers()
  for (let i = offers.size() - 1; i >= 0; i--) {
    let result = offers.get(i).getResult()
    if (isBanned(result) || result.id == 'minecraft:enchanted_book') offers.remove(i)
    else if (result.isEnchanted()) cleaned(result)
  }
})
