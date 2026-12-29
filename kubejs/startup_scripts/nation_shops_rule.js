// Закрыты ли магазины нации для этого покупателя (docs/ECONOMY.md). Открывает и закрывает их лидер: server_scripts/nation_shops.js.
// Функция в startup, потому что ее вызывают и shop_keepers.js, и серверный скрипт.
global.stsShopClosed = (server, player, level, pos) => {
  const closed = String(server.persistentData.getString('stsClosedShops'))
  if (!closed) return false
  const optional = Java.loadClass('dev.tacyeet.warringnations.api.WnApi').get()
  if (!optional.isPresent()) return false
  const api = optional.get()
  const owner = api.claimOwner(String(level.dimension), pos.getX() >> 4, pos.getZ() >> 4)
  const buyer = api.nationOf(player.uuid)
  if (!owner.isPresent() || !buyer.isPresent()) return false
  return closed.split(',').includes(String(owner.get())) && api.areAtWar(buyer.get().id(), owner.get())
}
