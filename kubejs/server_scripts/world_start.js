// Точка старта, центр и граница карты Alpha 1 (docs/REGIONS.md). Ставятся один раз, при первом запуске нового мира.
// Центр карты — море с kelp, поэтому он не в 0, 0. Старт на западном берегу этого моря.
const START_SEED = '1102'
const CENTER_X = 2400
const CENTER_Z = 4000
const START_X = 1576
const START_Z = 3896
const BORDER_WIDTH = 6000

ServerEvents.loaded(event => {
  const server = event.server
  if (server.persistentData.getBoolean('stsWorldStart')) return
  const level = server.overworld()
  if (String(level.getSeed()) != START_SEED) return
  // Тестовый плоский мир с тем же seed не трогаем
  let midgard = false
  level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().forEach(biome => {
    if (String(biome.unwrapKey().get().location()).startsWith('midgard:')) midgard = true
  })
  if (!midgard) return

  const y = level.getChunk(START_X >> 4, START_Z >> 4).getHeight('motion_blocking_no_leaves', START_X & 15, START_Z & 15) + 1
  server.runCommandSilent('setworldspawn ' + START_X + ' ' + y + ' ' + START_Z)
  server.runCommandSilent('worldborder center ' + CENTER_X + ' ' + CENTER_Z)
  server.runCommandSilent('worldborder set ' + BORDER_WIDTH)
  server.persistentData.putBoolean('stsWorldStart', true)
  console.info('Старт: ' + START_X + ' ' + y + ' ' + START_Z + ', центр ' + CENTER_X + ' ' + CENTER_Z + ', граница ' + BORDER_WIDTH)
})
