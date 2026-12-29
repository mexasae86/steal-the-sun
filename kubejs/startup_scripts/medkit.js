// Аптечка: поднимает упавшего игрока (config/reviveme/reviveme-items.json, docs/COMBAT.md)
StartupEvents.registry('item', event => {
  event.create('steal-the-sun:medkit').displayName('Medkit').maxStackSize(8)
    .tooltip(Text.gray('Hold it and use the revive key on a downed player'))
})
