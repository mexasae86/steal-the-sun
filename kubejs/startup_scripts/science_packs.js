StartupEvents.registry('item', event => {
  // Сами пакеты: предмет researchd:research_pack с id пакета внутри (лаборатория принимает только его).
  // Пакеты описаны в server_scripts/research_tree.js, 3D-модели подставляет research_pack_models.js.

  // --- Crafting intermediates ---

  // Green science pre-assembly (combined by hand / mechanical crafter, finished via sequenced assembly)
  event.create('steal-the-sun:green_science_base')
    .displayName('Unassembled Green Science Pack')
    .maxStackSize(64)

  // --- Sequenced assembly transitional items ---
  // The 'create:sequenced_assembly' item type comes from KubeJS Create, so skip these until Create is in the pack.
  if (!Platform.isLoaded('kubejs_create')) return

  event.create('steal-the-sun:incomplete_green_science', 'create:sequenced_assembly')
    .displayName('Incomplete Green Science Pack')

  event.create('steal-the-sun:incomplete_black_science', 'create:sequenced_assembly')
    .displayName('Incomplete Black Science Pack')

  event.create('steal-the-sun:incomplete_blue_science', 'create:sequenced_assembly')
    .displayName('Incomplete Blue Science Pack')

  event.create('steal-the-sun:incomplete_purple_science', 'create:sequenced_assembly')
    .displayName('Incomplete Purple Science Pack')

  event.create('steal-the-sun:incomplete_yellow_science', 'create:sequenced_assembly')
    .displayName('Incomplete Yellow Science Pack')

  event.create('steal-the-sun:incomplete_white_science', 'create:sequenced_assembly')
    .displayName('Incomplete White Science Pack')
})
