StartupEvents.registry('item', event => {
  // 1. Automation Science Pack — Red
  event.create('steal-the-sun:red_science')
    .displayName('Red Science Pack')
    .maxStackSize(200)

  // 2. Logistic Science Pack — Green
  event.create('steal-the-sun:green_science')
    .displayName('Green Science Pack')
    .maxStackSize(200)

  // 3. Military Science Pack — Black/Gray
  event.create('steal-the-sun:black_science')
    .displayName('Black Science Pack')
    .maxStackSize(200)

  // 4. Chemical Science Pack — Blue
  event.create('steal-the-sun:blue_science')
    .displayName('Blue Science Pack')
    .maxStackSize(200)

  // 5. Production Science Pack — Purple
  event.create('steal-the-sun:purple_science')
    .displayName('Purple Science Pack')
    .maxStackSize(200)

  // 6. Utility Science Pack — Yellow
  event.create('steal-the-sun:yellow_science')
    .displayName('Yellow Science Pack')
    .maxStackSize(200)

  // 7. Space Science Pack — White
  event.create('steal-the-sun:white_science')
    .displayName('White Science Pack')
    .maxStackSize(200)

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
