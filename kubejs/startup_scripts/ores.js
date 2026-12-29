// Кварц и вольфрам в игре только из Nether, а он закрыт: руда лежит в камне Overworld (docs/REGIONS.md).
// Каменный вид дают текстуры в kubejs/assets поверх исходных блоков; для deepslate нужны свои блоки.
StartupEvents.registry('block', event => {
  const ore = (id, name) => event.create(id)
    .displayName(name)
    .soundType('deepslate')
    .mapColor('deepslate')
    .hardness(4.5)
    .resistance(3)
    .requiresTool(true)
    .tagBlock('minecraft:mineable/pickaxe')
    .tagBoth('c:ores')
    .tagBoth('c:ores_in_ground/deepslate')

  ore('steal-the-sun:deepslate_quartz_ore', 'Deepslate Quartz Ore')
    .tagBoth('c:ores/quartz')

  ore('steal-the-sun:deepslate_wolframite_ore', 'Deepslate Wolframite Ore')
    .tagBoth('c:ores/tungsten')
    .tagBlock('minecraft:needs_diamond_tool')
})
