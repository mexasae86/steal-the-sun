// Nether закрыт: портал не загорается (docs/DECISIONS.md, строка 3).
// End закрыт отдельно: data/minecraft/tags/worldgen/biome/has_structure/stronghold.json убирает strongholds.
NativeEvents.onEvent('net.neoforged.neoforge.event.level.BlockEvent$PortalSpawnEvent', event => {
  event.setCanceled(true)
})
