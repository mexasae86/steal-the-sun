// Общие правила сервера (решения Nikita, docs/CONFIGS.md). Ставятся при каждом запуске,
// чтобы server.properties и команды не расходились с паком.
ServerEvents.loaded(event => {
  const server = event.server
  server.runCommandSilent('difficulty normal')
  server.runCommandSilent('gamerule playersSleepingPercentage 50') // ночь пропускает половина игроков
})

// Creeper ранит игроков, но не ломает блоки. Остальные мобы (жители, овцы) работают как обычно,
// поэтому это скрипт, а не gamerule mobGriefing
LevelEvents.afterExplosion(event => {
  const cause = event.exploder
  if (cause && String(cause.type) == 'minecraft:creeper') event.removeAllAffectedBlocks()
})
