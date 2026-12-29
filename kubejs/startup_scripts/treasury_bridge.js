// Мост Numismatics -> казна Warring Nations (#124, docs/ECONOMY.md). 1 единица казны = 1 spur.
// Личный кошелек = счет игрока в Numismatics. Казна нации = отдельный счет Numismatics с id нации.
// Счета казны открывает и привязывает server_scripts/nation_treasury.js.
// Скрипт в startup: Warring Nations ищет провайдера из economyProviderId при старте сервера.
const $WnAccount = Java.loadClass('dev.tacyeet.warringnations.api.economy.EconomyAccountRef')
const $WnResult = Java.loadClass('dev.tacyeet.warringnations.api.economy.EconomyResult')
const $WnProvider = Java.loadClass('dev.tacyeet.warringnations.api.economy.EconomyProvider')
const $WnProviders = Java.loadClass('dev.tacyeet.warringnations.api.economy.EconomyProviderRegistry')
const $WnCapability = Java.loadClass('dev.tacyeet.warringnations.api.economy.EconomyCapability')
const $WnWallet = Java.loadClass('dev.tacyeet.warringnations.api.WnEconomyBridge')
const $WnWalletHolder = Java.loadClass('dev.tacyeet.warringnations.api.WnEconomyBridge$Holder')
const $Future = Java.loadClass('java.util.concurrent.CompletableFuture')
const $Optional = Java.loadClass('java.util.Optional')
const $JavaLong = Java.loadClass('java.lang.Long')
const $JavaSet = Java.loadClass('java.util.Set')

const TREASURY_PROVIDER = 'numismatics' // economyProviderId в wn-core-server.toml
const MAX_BALANCE = 1073741823          // больше Numismatics на счете не показывает и теряет при перезапуске

// Класс мода грузим при первом обращении: во время startup-скриптов он еще не готов
const numismaticsBank = () => Java.loadClass('dev.ithundxr.createnumismatics.Numismatics').BANK
const treasuryAccount = ref => numismaticsBank()['getAccount(java.util.UUID)'](UUID.fromString(ref.externalId()))
// Счет игрока появляется при первом обращении, вместе со стартовыми деньгами
const walletAccount = player => numismaticsBank().getOrCreateAccount(player, 'PLAYER')

// Оба метода возвращают причину отказа или null
function addMoney(account, amount) {
  if (!account) return 'account not found'
  if (amount <= 0 || amount + account.getBalance() > MAX_BALANCE) return 'amount out of range'
  account['deposit(int)'](amount)
  return null
}

function takeMoney(account, amount) {
  if (!account) return 'account not found'
  if (amount <= 0 || amount > account.getBalance()) return 'not enough money'
  return account['deduct(int,boolean)'](amount, false) ? null : 'not enough money'
}

function treasuryResult(ref, change, amount) {
  const account = treasuryAccount(ref)
  const error = change(account, Number(amount))
  return $Future.completedFuture(error ? $WnResult.failure(error) : $WnResult.success(account.getBalance()))
}

$WnProviders.register(new $WnProvider({
  id: () => TREASURY_PROVIDER,
  available: () => true,
  capabilities: () => $JavaSet.of($WnCapability.INSTITUTION_ACCOUNTS, $WnCapability.PLAYER_WALLETS),
  balanceOf: ref => {
    const account = treasuryAccount(ref)
    return $Future.completedFuture(account ? $Optional.of($JavaLong['valueOf(java.lang.String)'](String(account.getBalance()))) : $Optional.empty())
  },
  deposit: (ref, amount, key, reason) => treasuryResult(ref, addMoney, amount),
  withdraw: (ref, amount, key, reason) => treasuryResult(ref, takeMoney, amount),
  primaryWalletOf: player => $Future.completedFuture($Optional.of(new $WnAccount(TREASURY_PROVIDER, String(player))))
}))

$WnWalletHolder.install(new $WnWallet({
  available: () => true,
  tryWithdrawFromWallet: (player, amount) => $Future.completedFuture(takeMoney(walletAccount(player), Number(amount)) == null),
  depositToWallet: (player, amount) => $Future.completedFuture(addMoney(walletAccount(player), Number(amount)) == null)
}))
