// Из дерева Midgard нельзя было сделать casing Create: мод не добавляет свои stripped logs в общие теги.
const MIDGARD_WOOD = ['pine', 'aspen', 'maple']
const MIDGARD_TRUNK = MIDGARD_WOOD.concat(['oak', 'spruce', 'birch', 'jungle', 'acacia', 'dark_oak', 'mangrove', 'cherry'])

const addMidgardWood = event => {
  event.add('c:stripped_logs', MIDGARD_WOOD.map(w => `midgard:stripped_${w}_log`).concat(MIDGARD_TRUNK.map(w => `midgard:stripped_${w}_trunk`)))
  event.add('c:stripped_woods', MIDGARD_WOOD.map(w => `midgard:stripped_${w}_wood`))
}

ServerEvents.tags('item', addMidgardWood)
ServerEvents.tags('block', addMidgardWood)

// Пила Create ищет бревна только вверх, поэтому свисающие ветки Midgard оставались в воздухе.
// От блоков с тегом create:roots она ищет и вниз.
ServerEvents.tags('block', event => {
  event.add('create:roots', MIDGARD_TRUNK.map(w => `midgard:${w}_branch`).concat('midgard:rough_aspen_branch', MIDGARD_TRUNK.map(w => `midgard:${w}_trunk`), 'midgard:rough_aspen_trunk', 'midgard:furrowed_aspen_trunk'))
})
