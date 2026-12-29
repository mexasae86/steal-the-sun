// Магазины и банк работают для чужих игроков внутри привата.
// Warring Nations берет список разрешенных кликов из тега FTB Chunks. Ломать эти блоки чужие по-прежнему не могут.
// Оплата у продавца Create: kubejs/startup_scripts/shop_keepers.js
const $ClaimManager = Java.loadClass('dev.ftb.mods.ftbchunks.data.ClaimedChunkManagerImpl')
const $Protection = Java.loadClass('dev.ftb.mods.ftbchunks.api.Protection')

ServerEvents.tags('block', event => {
  event.add('ftbchunks:interact_whitelist', [
    'numismatics:vendor',
    'numismatics:salepoint',
    'numismatics:bank_terminal',
    'numismatics:andesite_depositor',
    'numismatics:brass_depositor',
    '#create:table_cloths'
  ])
})

// Купленный товар выходит пакетом: покупатель может поднять пакет с земли
ServerEvents.tags('entity_type', event => {
  event.add('ftbchunks:entity_interact_whitelist', 'create:package')
})

// Table Cloth открыт чужим только как магазин: брать с него выставленные предметы и достраивать скатерть нельзя
BlockEvents.rightClicked(event => {
  const { block, player, level } = event
  if (!block.hasTag('create:table_cloths')) return
  const item = player.mainHandItem.id
  const cloth = level.getBlockEntity(block.pos)
  if (cloth && cloth.isShop() && !String(item).endsWith('_table_cloth')) return
  if ($ClaimManager.getInstance().shouldPreventInteraction(player, event.hand, block.pos, $Protection.EDIT_BLOCK, null)) event.cancel()
})
