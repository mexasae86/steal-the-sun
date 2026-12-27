// Правила дизайна (CLAUDE.md, правило 8). Менять списки здесь; после изменения нужен рестарт сервера и клиента.
global.DESIGN_RULES = {
  // Зелья не из списка нельзя держать, пить и бросать. Действует на все формы: обычное, splash, lingering, стрелы.
  allowedPotions: [
    'minecraft:water',
    'minecraft:slowness', 'minecraft:long_slowness', 'minecraft:strong_slowness',
    'minecraft:harming', 'minecraft:strong_harming',
    'minecraft:poison', 'minecraft:long_poison', 'minecraft:strong_poison',
    'minecraft:weakness', 'minecraft:long_weakness'
  ],

  // Нет рецепта, нет в JEI, пропадают из инвентаря. Предмет из мода, которого нет в паке, просто пропускается.
  bannedItems: [
    'minecraft:enchanting_table',
    // Перемещают предметы без физического соединения
    'minecraft:ender_chest',
    'sophisticatedcore:ender_linker',
    'sophisticatedstorage:storage_link',
    // Подключает сундук к controller на расстоянии, без соединения
    'sophisticatedstorage:storage_tool',
    // Не про правило 8: настроенный Salepoint роняет выделенный сервер (Numismatics 1.1.0, docs/PITFALLS.md)
    'numismatics:salepoint'
  ]
}
