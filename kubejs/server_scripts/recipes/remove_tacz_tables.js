// Removes crafting recipes for TACZ workstations:
// Gun Smith Table, Ammo Assembly Table, Attachment Table (+ any workbench_b variant)
ServerEvents.recipes(event => {
	// Remove by recipe ID (TACZ's own recipes)
	event.remove({ id: 'tacz:gun_smith_table' })
	event.remove({ id: 'tacz:ammo_workbench' })
	event.remove({ id: 'tacz:attachment_workbench' })

	// Catch-all: remove any recipe (from any mod/datapack) outputting these items
	event.remove({ output: 'tacz:gun_smith_table' })
	event.remove({ output: 'tacz:workbench_a' }) // Ammo Assembly Table
	event.remove({ output: 'tacz:workbench_b' }) // Weapon Station (create_armorer gunpack)
	event.remove({ output: 'tacz:workbench_c' }) // Attachment Table
})
