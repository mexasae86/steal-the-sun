// Детали оружия Firearms I-II (#101). Рецепты: server_scripts/gun_recipes.js.
// Ствол и спуск берем готовые: createimmersivetacz:gun_barrel и createimmersivetacz:gun_trigger.
StartupEvents.registry('item', event => {
  event.create('steal-the-sun:pistol_frame').displayName('Pistol Frame')
  event.create('steal-the-sun:wooden_stock').displayName('Wooden Gun Stock')
  event.create('steal-the-sun:rifled_barrel').displayName('Rifled Barrel')
  event.create('steal-the-sun:bolt_assembly').displayName('Bolt Assembly')
  event.create('steal-the-sun:light_receiver').displayName('Light Receiver')
  event.create('steal-the-sun:gas_operated_action').displayName('Gas-Operated Action')

  // Заготовки для sequenced assembly
  event.create('steal-the-sun:incomplete_rifled_barrel', 'create:sequenced_assembly').displayName('Incomplete Rifled Barrel')
  event.create('steal-the-sun:incomplete_bolt_assembly', 'create:sequenced_assembly').displayName('Incomplete Bolt Assembly')
  event.create('steal-the-sun:incomplete_light_receiver', 'create:sequenced_assembly').displayName('Incomplete Light Receiver')
  event.create('steal-the-sun:incomplete_gas_operated_action', 'create:sequenced_assembly').displayName('Incomplete Gas-Operated Action')
})
