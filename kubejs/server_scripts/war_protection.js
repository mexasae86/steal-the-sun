// Защита приватов там, где Warring Nations 4.0.0 ее снимает (docs/FACTIONS.md):
//  1. война объявлена, но еще не началась: блоки и контейнеры защищены, как в мире;
//  2. защитники оффлайн: полная защита, даже посреди войны, после grace-периода;
//  3. взрывы без автора (TNT из dispenser, creeper) не ломают чужой приват.
const WAR_PROTECTION = {
  onlineShare: 0,         // какая доля нации должна быть онлайн для рейда; 0 = хватает одного игрока. Порог еще обсуждаем (#129, пункт 8)
  graceMinutes: 5         // сколько приват остается открытым после выхода защитников
}

const $WnApi = Java.loadClass('dev.tacyeet.warringnations.api.WnApi')
// id нации -> когда защитников стало слишком мало
const offlineSince = {}

function isOnline(server, nation) {
  const members = nation.memberIds().toArray()
  const online = members.filter(id => server.playerList.getPlayer(id) != null).length
  return online >= Math.max(1, Math.ceil(members.length * WAR_PROTECTION.onlineShare))
}

function updateOnline(server, afterRestart) {
  const api = $WnApi.get()
  if (!api.isPresent()) return
  api.get().allNations().forEach(nation => {
    const id = String(nation.id())
    if (isOnline(server, nation)) delete offlineSince[id]
    else if (!(id in offlineSince)) offlineSince[id] = afterRestart ? 0 : Date.now()
  })
}

function isOffline(ownerId) {
  const since = offlineSince[String(ownerId)]
  return since !== undefined && Date.now() - since >= WAR_PROTECTION.graceMinutes * 60000
}

// Идет ли у владельца война в стадии боев; attackerId = null значит с кем угодно
function hasActiveWar(api, ownerId, attackerId) {
  return api.activeWars().stream().anyMatch(war => {
    const sides = [String(war.attacker()), String(war.defender())]
    return String(war.phase()) == 'ACTIVE' && sides.includes(String(ownerId)) &&
      (attackerId == null || sides.includes(String(attackerId)))
  })
}

// true, если этому игроку (или взрыву без автора) нельзя менять блок
function isProtected(level, pos, player) {
  const optional = $WnApi.get()
  if (!optional.isPresent()) return false
  const api = optional.get()
  const owner = api.claimOwner(String(level.dimension), pos.x >> 4, pos.z >> 4)
  if (!owner.isPresent()) return false
  if (!player) return isOffline(owner.get()) || !hasActiveWar(api, owner.get(), null)
  const nation = api.nationOf(player.uuid)
  // Без нации или не на войне: решает сам Warring Nations
  if (!nation.isPresent()) return false
  const attacker = nation.get().id()
  if (String(attacker) == String(owner.get()) || !api.areAtWar(attacker, owner.get())) return false
  return isOffline(owner.get()) || !hasActiveWar(api, owner.get(), attacker)
}

function deny(event) {
  if (!event.player || !isProtected(event.level, event.block.pos, event.player)) return
  event.player.displayClientMessage(Text.red('This land is protected right now.'), true)
  event.cancel()
}

// После рестарта grace-периода нет: кто оффлайн, тот сразу защищен
ServerEvents.loaded(event => updateOnline(event.server, true))
ServerEvents.tick(event => {
  if (event.server.tickCount % 100 == 0) updateOnline(event.server, false)
})

BlockEvents.broken(deny)
BlockEvents.placed(deny)
BlockEvents.rightClicked(event => {
  // Магазины и банки из claim_shops.js остаются открытыми для всех
  if (!event.block.hasTag('ftbchunks:interact_whitelist')) deny(event)
})

LevelEvents.afterExplosion(event => {
  const cause = event.exploder
  const player = cause && cause.isPlayer() ? cause : null
  event.affectedBlocks.forEach(block => {
    if (isProtected(event.level, block.pos, player)) event.removeAffectedBlock(block)
  })
})
