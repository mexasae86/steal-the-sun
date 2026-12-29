// Лидер нации закрывает ее магазины для врагов по войне: /nation shops close, open, status (docs/ECONOMY.md).
// Сначала магазины открыты всем. Bank Terminal не магазин, он работает всегда. Само правило: startup_scripts/nation_shops_rule.js
const SHOP_BLOCKS = ['numismatics:vendor', 'numismatics:salepoint', 'numismatics:andesite_depositor', 'numismatics:brass_depositor']

function shopsCommand(source, action) {
  const player = source.player
  const optional = Java.loadClass('dev.tacyeet.warringnations.api.WnApi').get()
  const nation = player && optional.isPresent() ? optional.get().nationOf(player.uuid) : null
  if (!nation || !nation.isPresent()) {
    source.sendFailure(Text.of('You are not in a nation.'))
    return 0
  }
  const data = source.server.persistentData
  const id = String(nation.get().id())
  let closed = String(data.getString('stsClosedShops')).split(',').filter(other => other)
  if (action != 'status') {
    if (!nation.get().isAnyLeader(player.uuid)) {
      source.sendFailure(Text.of('Only the leader or a co-leader can do this.'))
      return 0
    }
    closed = closed.filter(other => other != id)
    if (action == 'close') closed.push(id)
    data.putString('stsClosedShops', closed.join(','))
  }
  player.tell(closed.includes(id)
    ? Text.yellow('Your nation\'s shops are closed to nations you are at war with. Everyone else can trade.')
    : Text.green('Your nation\'s shops are open to everyone, also to war enemies.'))
  return 1
}

ServerEvents.commandRegistry(event => {
  const { commands } = event
  const shops = commands.literal('shops')
  ;['close', 'open', 'status'].forEach(action => {
    shops.then(commands.literal(action).executes(context => shopsCommand(context.source, action)))
  })
  event.register(commands.literal('nation').then(shops))
})

BlockEvents.rightClicked(event => {
  const { block, player, level } = event
  if (!player || !(SHOP_BLOCKS.includes(String(block.id)) || block.hasTag('create:table_cloths'))) return
  if (!global.stsShopClosed(event.server, player, level, block.pos)) return
  player.displayClientMessage(Text.red('This shop is closed to your nation during the war.'), true)
  event.cancel()
})
