// Один владелец на каждый общий материал (D7, #84) и одна электросеть (D6). Таблицы и причины: docs/MODS.md, разделы 4 и 5.
// Менять списки здесь; после изменения нужен рестарт сервера и клиента.
global.MATERIALS = {
  // Старый предмет или жидкость -> вариант владельца. Во всех рецептах подставляется вариант владельца.
  owner: {
    'createmetallurgy:steel_ingot': 'tfmg:steel_ingot',
    'createmetallurgy:steel_block': 'tfmg:steel_block',
    'createmetallurgy:molten_steel': 'tfmg:molten_steel',
    'createmetallurgy:molten_steel_bucket': 'tfmg:molten_steel_bucket',
    'createmetallurgy:slag': 'tfmg:slag',
    'createmetallurgy:slag_block': 'tfmg:slag_block',
    'createmetallurgy:molten_slag': 'tfmg:molten_slag',
    'createmetallurgy:molten_slag_bucket': 'tfmg:molten_slag_bucket',
    'createmetallurgy:coke': 'tfmg:coal_coke',
    'createmetallurgy:coke_block': 'tfmg:coal_coke_block',
    'createdeco:zinc_sheet': 'powergrid:zinc_sheet',
    'tfmg:copper_wire': 'powergrid:wire',
    'tfmg:magnet': 'powergrid:magnet'
  },

  // Точные копии: у владельца уже есть такой же рецепт.
  copies: [
    'createmetallurgy:crafting/materials/steel_block',
    'createmetallurgy:crafting/materials/steel_ingot_from_block',
    'createmetallurgy:crafting/materials/coke_block',
    'createmetallurgy:crafting/materials/coke_from_block',
    'createdeco:pressing/zinc_sheet'
  ],

  // Провода, генераторы и накопители TFMG: это вторая сеть, с Power Grid они не работают. Рецептов нет, в JEI скрыты.
  cutParts: [
    'tfmg:cable_connector', 'tfmg:glass_cable_insulator', 'tfmg:glass_insulator_segment',
    'tfmg:unfired_insulator', 'tfmg:unfinished_insulator',
    'tfmg:electric_post', 'tfmg:concrete_encased_electric_post',
    'tfmg:cable_tube', 'tfmg:concrete_encased_cable_tube', 'tfmg:diagonal_cable_block',
    'tfmg:copycat_cable_block', 'tfmg:copycat_cable_base',
    'tfmg:copper_cable_hub', 'tfmg:brass_cable_hub', 'tfmg:aluminum_cable_hub',
    'tfmg:steel_cable_hub', 'tfmg:heavy_cable_hub', 'tfmg:steel_casing_cable_hub',
    'tfmg:generator', 'tfmg:unfinished_generator', 'tfmg:creative_generator',
    'tfmg:stator', 'tfmg:rotor', 'tfmg:large_coil',
    'tfmg:accumulator', 'tfmg:resistor', 'tfmg:unfinished_resistor'
  ],

  // Чем заменить вырезанные детали в рецептах того, что остается (switch, large switch, potentiometer, polarizer, circuit board).
  cutReplacement: {
    'tfmg:cable_connector': 'powergrid:wire_connector',
    'tfmg:electric_post': 'powergrid:wire_connector',
    'tfmg:steel_cable_hub': 'powergrid:conductive_casing',
    'tfmg:resistor': 'powergrid:resistor'
  }
}
