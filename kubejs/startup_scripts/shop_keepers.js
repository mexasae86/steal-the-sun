// Магазины Create (Table Cloth + Stock Ticker) внутри чужого привата (docs/ECONOMY.md).
// FTB Chunks не дает чужим кликать по мобам в привате, а оплата идет кликом по продавцу на сиденье.
// Пропускаем только покупателя со списком покупок в руке: без списка клик открыл бы весь склад владельца.
const $StockKeeper = Java.loadClass('com.simibubi.create.content.logistics.stockTicker.StockTickerInteractionHandler')

NativeEvents.onEvent('highest', 'net.neoforged.neoforge.event.entity.player.PlayerInteractEvent$EntityInteractSpecific', event => {
  const player = event.getEntity()
  const level = event.getLevel()
  if (level.isClientSide() || player.isSpectator()) return
  if (player.getMainHandItem().getId() != 'create:shopping_list') return
  const ticker = $StockKeeper.getStockTickerPosition(event.getTarget())
  if (ticker == null) return
  if (global.stsShopClosed(level.getServer(), player, level, ticker)) {
    player.displayClientMessage(Text.red('This shop is closed to your nation during the war.'), true)
    event.setCancellationResult('fail')
    event.setCanceled(true)
    return
  }
  if ($StockKeeper.interactWithLogisticsManagerAt(player, level, ticker)) {
    event.setCancellationResult('success')
    event.setCanceled(true)
  }
})
