// Казна нации на счете Numismatics (#124, docs/ECONOMY.md). Сам мост: startup_scripts/treasury_bridge.js.
// Здесь: каждой нации открывается счет, а при роспуске нации остаток получает ее последний лидер.
const $AccountType = Java.loadClass('dev.ithundxr.createnumismatics.content.backend.BankAccount$Type')

function updateTreasuries(server, api) {
  const saved = String(server.persistentData.getString('stsTreasuries'))
  const leaders = saved ? JSON.parse(saved) : {} // id нации -> лидер
  const bank = $Numismatics.BANK // $Numismatics: allowance.js
  api.allNations().forEach(nation => {
    const id = String(nation.id())
    if (!leaders[id]) {
      // Тип BLAZE_BANKER: общий счет без стартовых денег игрока
      bank.getOrCreateAccount(nation.id(), $AccountType.BLAZE_BANKER)
      server.runCommandSilent(`nation treasury bindtreasury ${JSON.stringify(String(nation.name()))} numismatics ${id}`)
    }
    leaders[id] = String(nation.leader())
  })
  Object.keys(leaders).forEach(id => {
    if (api.nationById(UUID.fromString(id)).isPresent()) return
    const account = bank['getAccount(java.util.UUID)'](UUID.fromString(id))
    const wallet = bank['getAccount(java.util.UUID)'](UUID.fromString(leaders[id]))
    if (account && wallet) {
      wallet['deposit(int)'](account.getBalance())
      bank.accounts.remove(UUID.fromString(id))
      bank.markBankDirty()
    }
    delete leaders[id]
  })
  server.persistentData.putString('stsTreasuries', JSON.stringify(leaders))
}

ServerEvents.tick(event => {
  const optional = $WnApi.get() // $WnApi: war_protection.js
  if (event.server.tickCount % 20 == 0 && optional.isPresent()) updateTreasuries(event.server, optional.get())
})
