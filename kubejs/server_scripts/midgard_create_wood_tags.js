// Fix: Midgard wood can't be used to make Create casings.
//
// Create 6 casing recipes (item application / deployer) take inputs from the
// tags `c:stripped_logs` and `c:stripped_woods`. Midgard never adds its wood
// to those tags — it ships data/create/tags/items/vanilla_stripped_logs.json,
// which is doubly wrong: 'tags/items' (plural) is the pre-1.21 path and is
// silently ignored in 1.21.1, and Create 6 doesn't read that tag anyway.
// This script adds Midgard's stripped logs/woods/trunks to the correct tags.

const MIDGARD_STRIPPED_LOGS = [
	// new wood types
	'midgard:stripped_pine_log',
	'midgard:stripped_aspen_log',
	'midgard:stripped_maple_log',
	// midgard "trunk" (thick log) variants
	'midgard:stripped_pine_trunk',
	'midgard:stripped_aspen_trunk',
	'midgard:stripped_maple_trunk',
	'midgard:stripped_oak_trunk',
	'midgard:stripped_spruce_trunk',
	'midgard:stripped_birch_trunk',
	'midgard:stripped_jungle_trunk',
	'midgard:stripped_acacia_trunk',
	'midgard:stripped_dark_oak_trunk',
	'midgard:stripped_mangrove_trunk',
	'midgard:stripped_cherry_trunk'
]

const MIDGARD_STRIPPED_WOODS = [
	'midgard:stripped_pine_wood',
	'midgard:stripped_aspen_wood',
	'midgard:stripped_maple_wood'
]

ServerEvents.tags('item', event => {
	event.add('c:stripped_logs', MIDGARD_STRIPPED_LOGS)
	event.add('c:stripped_woods', MIDGARD_STRIPPED_WOODS)
})

// Block tags too, for consistency (some interactions check block tags)
ServerEvents.tags('block', event => {
	event.add('c:stripped_logs', MIDGARD_STRIPPED_LOGS)
	event.add('c:stripped_woods', MIDGARD_STRIPPED_WOODS)
})
