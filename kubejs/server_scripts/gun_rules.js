// Пули и выстрелы TaCZ (docs/CONFIGS.md)

const $GunOperator = Java.loadClass('com.tacz.guns.api.entity.IGunOperator')
const $SoundPacket = Java.loadClass('net.minecraft.network.protocol.game.ClientboundSoundPacket')
const $Registries = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries')

// Ошибка внутри NativeEvents роняет весь сервер, поэтому ловим ее и пишем в лог
function onGunEvent(name, handler) {
  NativeEvents.onEvent(name, event => {
    try {
      handler(event)
    } catch (error) {
      console.error('gun_rules: ' + error)
    }
  })
}

// Можно ли этому стрелку ломать стекло здесь: на своей и ничьей земле да,
// на чужой только в активной войне, пока защитники онлайн (war_protection.js)
function canShootGlass(level, pos, shooter) {
  const optional = $WnApi.get()
  if (!optional.isPresent()) return true
  const api = optional.get()
  const owner = api.claimOwner(String(level.dimension), pos.x >> 4, pos.z >> 4)
  if (!owner.isPresent()) return true
  if (!shooter || !shooter.isPlayer()) return false
  const nation = api.nationOf(shooter.uuid)
  if (!nation.isPresent()) return false
  const id = nation.get().id()
  if (String(id) == String(owner.get())) return true
  return !isOffline(owner.get()) && hasActiveWar(api, owner.get(), id)
}

// TaCZ ломает стекло в обход приватов, поэтому в config/tacz-common.toml DestroyGlass = false,
// а стекло ломает этот скрипт
onGunEvent('com.tacz.guns.api.event.server.AmmoHitBlockEvent', event => {
  const pos = event.hitResult.blockPos
  const block = event.level.getBlock(pos)
  if (!block.hasTag('c:glass_blocks') && !block.hasTag('c:glass_panes')) return
  const hardness = event.state.getDestroySpeed(event.level, pos)
  if (hardness < 0 || hardness > 1) return
  const shooter = event.ammo.owner
  if (canShootGlass(event.level, pos, shooter)) event.level.destroyBlock(pos, false, shooter)
})

// TaCZ шлет звук выстрела только тем, у кого загружен chunk стрелка (view distance 10 = 160 блоков).
// Остальным в пределах DefaultGunFireSoundDistance играем далекий хлопок с той же стороны
onGunEvent('com.tacz.guns.api.event.common.GunFirePostEvent', event => {
  const shooter = event.shooter
  const level = shooter.level
  if (level.isClientSide()) return
  const range = $GunOperator.fromLivingEntity(shooter).cacheProperty.getCache('silence').left()
  const near = level.chunkSource.chunkMap.getPlayers(shooter.chunkPosition(), false)
  level.players.forEach(player => {
    if (player.uuid == shooter.uuid || player.distanceToEntity(shooter) >= range || near.contains(player)) return
    // громкость 16 = слышно на 256 блоков, с расстоянием тише
    player.connection.send(new $SoundPacket(
      $Registries.SOUND_EVENT.wrapAsHolder($Registries.SOUND_EVENT.get('minecraft:entity.firework_rocket.large_blast_far')),
      'players', shooter.x, shooter.y, shooter.z, range / 16, 0.8, 0))
  })
})
