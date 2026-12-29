// Таймер респавна во время войны (docs/COMBAT.md): 30 секунд с момента смерти, для каждого игрока отдельно.
// Возродившийся раньше срока стоит на месте вслепую, ничего не может делать и не получает урон.
const RESPAWN_WAIT_SECONDS = 30

const $Attributes = Java.loadClass('net.minecraft.world.entity.ai.attributes.Attributes')
const $AttributeModifier = Java.loadClass('net.minecraft.world.entity.ai.attributes.AttributeModifier')
const FREEZE_ID = 'steal-the-sun:respawn_wait'
// uuid -> время (мс), до которого игрок ждет
const respawnWait = {}

function isWaiting(entity) {
  return !!entity && entity.isPlayer() && respawnWait[String(entity.uuid)] > Date.now()
}

function setFrozen(player, frozen) {
  ;[$Attributes.MOVEMENT_SPEED, $Attributes.JUMP_STRENGTH].forEach(key => {
    const attribute = player.getAttribute(key)
    // Полная подпись, иначе Rhino не может выбрать между двумя методами
    attribute['removeModifier(net.minecraft.resources.ResourceLocation)'](FREEZE_ID)
    if (frozen) attribute.addTransientModifier(new $AttributeModifier(FREEZE_ID, -1, 'add_multiplied_total'))
  })
}

function isAtWar(player) {
  const optional = $WnApi.get() // $WnApi, hasActiveWar: war_protection.js
  if (!optional.isPresent()) return false
  const nation = optional.get().nationOf(player.uuid)
  return nation.isPresent() && hasActiveWar(optional.get(), nation.get().id(), null)
}

EntityEvents.death('minecraft:player', event => {
  if (!isAtWar(event.entity)) return
  respawnWait[String(event.entity.uuid)] = Date.now() + RESPAWN_WAIT_SECONDS * 1000
})

ServerEvents.tick(event => {
  if (event.server.tickCount % 5 != 0) return
  event.server.playerList.players.forEach(player => {
    const id = String(player.uuid)
    if (!(id in respawnWait) || !player.alive) return
    const left = respawnWait[id] - Date.now()
    if (left <= 0 || !isAtWar(player)) {
      delete respawnWait[id]
      setFrozen(player, false)
      player.removeEffect('minecraft:blindness')
      event.server.runCommandSilent(`title ${player.username} reset`)
      return
    }
    setFrozen(player, true)
    player.potionEffects.add('minecraft:blindness', 60, 0, true, false)
    // Не в строке над хотбаром: там счет захвата столицы (nation_rules.js)
    event.server.runCommandSilent(`title ${player.username} times 0 15 5`)
    event.server.runCommandSilent(`title ${player.username} subtitle {"text":"You are back in the war in ${Math.ceil(left / 1000)} s","color":"red"}`)
    event.server.runCommandSilent(`title ${player.username} title ""`)
  })
})

EntityEvents.beforeHurt(event => {
  if (isWaiting(event.entity) || isWaiting(event.source.actual)) event.cancel()
})
const blockWhileWaiting = event => {
  if (isWaiting(event.player)) event.cancel()
}
BlockEvents.broken(blockWhileWaiting)
BlockEvents.placed(blockWhileWaiting)
BlockEvents.rightClicked(blockWhileWaiting)
ItemEvents.rightClicked(blockWhileWaiting)
ItemEvents.entityInteracted(blockWhileWaiting)
