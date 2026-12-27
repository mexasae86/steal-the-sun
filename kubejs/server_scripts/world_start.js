// Точка старта и граница карты Alpha 1 (docs/REGIONS.md). Ставятся один раз, при первом запуске нового мира.
// Без этого Midgard ставит старт на голой вершине горы, где до реки и песка почти 300 блоков.
const START_SEED = '184'
const START_X = 40
const START_Z = 24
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
  server.runCommandSilent('worldborder set ' + BORDER_WIDTH)
  server.persistentData.putBoolean('stsWorldStart', true)
  console.info('Старт: ' + START_X + ' ' + y + ' ' + START_Z + ', граница ' + BORDER_WIDTH)
})
