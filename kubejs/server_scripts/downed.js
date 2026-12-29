// Downed и revive поверх Revive Me! (docs/COMBAT.md). Настройки мода: config/reviveme/
// Мод умеет либо полную неуязвимость упавшего, либо никакой. Нам нужна короткая: чтобы очередь,
// которая уронила игрока, не добила его сразу, а потом добить мог кто угодно.
const DOWNED_GRACE_SECONDS = 2

const $FallenData = Java.loadClass('invoker54.reviveme.common.capability.FallenData')
// uuid -> время (мс) последнего удара по игроку, пока он стоял
const lastHurt = {}

function isDowned(player) {
  return $FallenData.get(player).isFallen()
}

EntityEvents.beforeHurt('minecraft:player', event => {
  const id = String(event.entity.uuid)
  if (!isDowned(event.entity)) lastHurt[id] = Date.now()
  else if (Date.now() - (lastHurt[id] || 0) < DOWNED_GRACE_SECONDS * 1000) event.cancel()
})

ServerEvents.recipes(event => {
  event.shapeless('steal-the-sun:medkit', ['2x #minecraft:wool', 'minecraft:dried_kelp', '#c:plates/iron'])
    .id('steal-the-sun:medkit')
})
