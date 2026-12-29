// Доплата за игру (docs/ECONOMY.md, «Откуда деньги»). Стартовые деньги дает сам Numismatics: config/numismatics-server.toml.
// Раз в реальный день игрок получает монеты на личный счет, когда пробыл на сервере нужное время.
const ALLOWANCE = {
  spurs: 512,     // сколько платить (1 crown = 512 spur, стартовые деньги = 4096)
  minutes: 30     // сколько минут пробыть на сервере в этот день
}

const $Numismatics = Java.loadClass('dev.ithundxr.createnumismatics.Numismatics')

ServerEvents.tick(event => {
  const server = event.server
  if (server.tickCount % 1200 != 0) return
  const now = new Date()
  const today = `${now.getFullYear()}-${now.getMonth() + 1}-${now.getDate()}`
  const text = String(server.persistentData.getString('stsAllowance'))
  let state = text ? JSON.parse(text) : { day: today, minutes: {} }
  // Новый день: счетчик минут начинается с нуля
  if (state.day != today) state = { day: today, minutes: {} }
  server.players.forEach(player => {
    const id = String(player.uuid)
    const minutes = (state.minutes[id] || 0) + 1
    state.minutes[id] = minutes
    if (minutes != ALLOWANCE.minutes) return
    $Numismatics.BANK['getAccount(net.minecraft.world.entity.player.Player)'](player)['deposit(int)'](ALLOWANCE.spurs)
    player.tell(Text.gold(`${ALLOWANCE.spurs} spurs were added to your bank account for playing today.`))
  })
  server.persistentData.putString('stsAllowance', JSON.stringify(state))
})
