// Правила наций поверх Warring Nations 4.0.0 (docs/FACTIONS.md):
//  1. столица: кто удержит чужую столицу в войне, тот побеждает, даже если земли наций не соприкасаются;
//  2. перемирие: отмена запускает срок уведомления, война раньше срока объявляется на весь сервер как нарушение;
//  3. союзники не строят в чужом привате;
//  4. админ создает нации командой /newnation <лидер> <название>;
//  5. нет телепорта домой, отказа от PvP и вступления в нацию без админа;
//  6. после войны те же две нации не могут объявить друг другу новую 48 часов;
//     если одна сторона сдалась, другая может объявить сразу.
// Настройки самого мода: config/warring-nations/wn-core-server.toml
const NATION_RULES = {
  capitalHoldSeconds: 300,  // сколько держать чужую столицу без защитников в чанке
  truceNoticeHours: 48,     // срок уведомления после отмены перемирия, реальное время
  warPauseHours: 48         // пауза между войнами одной пары наций, реальное время
}

const $WnSavedData = Java.loadClass('dev.tacyeet.warringnations.save.WnSavedDataIO')
const $NbtCompound = Java.loadClass('net.minecraft.nbt.CompoundTag')
const $FakePlayers = Java.loadClass('net.neoforged.neoforge.common.util.FakePlayerFactory')

// API мода не отдает столицы и перемирия, поэтому читаем их из его сохраняемых данных
function readWnData(server, name) {
  const saved = $WnSavedData.computeIfAbsent(server.overworld(), name, null, null)
  // Полная подпись, иначе Rhino не может выбрать между двумя методами save
  return saved['save(net.minecraft.nbt.CompoundTag,net.minecraft.core.HolderLookup$Provider)'](new $NbtCompound(), server.registryAccess())
}

function loadNationState(server) {
  const text = String(server.persistentData.getString('stsNations'))
  return text ? JSON.parse(text) : { truces: [], notices: {}, wars: {}, allyBuildOff: {} }
}

function nationName(api, id) {
  const nation = api.nationById(UUID.fromString(id))
  return nation.isPresent() ? String(nation.get().name()) : null
}

function broadcast(server, text) {
  server.tell(Text.gold(text))
}

function tellNation(server, api, id, text) {
  api.nationById(UUID.fromString(id)).get().memberIds().forEach(member => {
    const player = server.playerList.getPlayer(member)
    if (player) player.tell(Text.gold(text))
  })
}

// ---- Перемирия ----

function updateTruces(server, api, state) {
  const truces = []
  readWnData(server, 'wn_nonaggression_pacts').getList('active', 10).forEach(pact => {
    truces.push(`${pact.getString('low')}|${pact.getString('high')}`)
  })
  truces.forEach(pair => delete state.notices[pair])
  state.truces.filter(pair => !truces.includes(pair)).forEach(pair => {
    const names = pair.split('|').map(id => nationName(api, id))
    if (names.includes(null)) return // одной из наций больше нет
    state.notices[pair] = Date.now() + NATION_RULES.truceNoticeHours * 3600000
    broadcast(server, `The truce between ${names[0]} and ${names[1]} was cancelled. A war declared in the next ${NATION_RULES.truceNoticeHours} hours will break it.`)
  })
  state.truces = truces
  Object.keys(state.notices).forEach(pair => {
    if (state.notices[pair] < Date.now()) delete state.notices[pair]
  })
}

function announceBrokenTruce(server, state, war) {
  const attacker = String(war.attacker())
  const defender = String(war.defender())
  const pair = Object.keys(state.notices).find(key => key.includes(attacker) && key.includes(defender))
  if (!pair) return
  delete state.notices[pair]
  broadcast(server, `${war.attackerName()} broke the truce with ${war.defenderName()} by declaring war before the notice ended!`)
}

// ---- Столицы ----

// Назначенная столица, а если ее нет, то приват ближе всего к середине земли нации
function capitalOf(server, api, id) {
  let capital = null
  readWnData(server, 'wn_nation_capitals').getList('capitals', 10).forEach(entry => {
    if (String(entry.getString('nation')) == id) {
      capital = { dimension: String(entry.getString('dimension')), x: entry.getInt('x'), z: entry.getInt('z'), chosen: true }
    }
  })
  if (capital) return capital
  const claims = []
  api.claimsOf(UUID.fromString(id)).forEach(claim => {
    claims.push({ dimension: String(claim.dimension()), x: claim.chunkX(), z: claim.chunkZ(), chosen: false })
  })
  if (!claims.length) return null
  const home = claims.filter(claim => claim.dimension == claims[0].dimension)
  const middleX = home.reduce((sum, claim) => sum + claim.x, 0) / home.length
  const middleZ = home.reduce((sum, claim) => sum + claim.z, 0) / home.length
  const distance = claim => Math.pow(claim.x - middleX, 2) + Math.pow(claim.z - middleZ, 2)
  return home.reduce((best, claim) => distance(claim) < distance(best) ? claim : best)
}

const pairKey = (one, two) => [String(one), String(two)].sort().join('|')

// Столица фиксируется в начале боев: перенести ее или снять приват посреди войны нельзя
function startWar(server, api, war) {
  const capitals = {}
  ;[String(war.attacker()), String(war.defender())].forEach(id => {
    const capital = capitalOf(server, api, id)
    if (!capital) return
    capitals[id] = capital
    const place = `around ${capital.x * 16 + 8}, ${capital.z * 16 + 8}`
    tellNation(server, api, id, capital.chosen
      ? `The war has started. Your capital is the chunk ${place}. Lose it and you lose the war.`
      : `The war has started. You have no capital, so the chunk ${place} counts as one. Lose it and you lose the war.`)
  })
  return { capitals: capitals, held: {}, contested: {}, pair: pairKey(war.attacker(), war.defender()) }
}

// Сколько бойцов этих наций стоит в чанке
function countInChunk(server, api, chunk, nationIds) {
  let count = 0
  server.playerList.players.forEach(player => {
    if (!player.alive || player.creative || player.spectator) return
    if (isDowned(player)) return // лежит без сознания (downed.js)
    if (isWaiting(player)) return // ждет респавна (respawn_timer.js): неуязвим, поэтому не защищает и не захватывает
    if (String(player.level.dimension) != chunk.dimension) return
    if (player.blockX >> 4 != chunk.x || player.blockZ >> 4 != chunk.z) return
    const nation = api.nationOf(player.uuid)
    if (nation.isPresent() && nationIds.includes(String(nation.get().id()))) count++
  })
  return count
}

// Нация и ее союзники, которые сами воюют с этим врагом: такой союзник тоже защищает столицу
function defendersOf(api, nationId, enemyId) {
  const defenders = [nationId]
  api.allNations().forEach(nation => {
    const id = String(nation.id())
    if (api.areAllied(UUID.fromString(id), UUID.fromString(nationId)) && hasActiveWar(api, id, enemyId)) defenders.push(id)
  })
  return defenders
}

// Счет и "contested" показывает на экране наш мод sts_nation_ui (nation_ui.js)
function updateCapital(server, api, record, loser, winner) {
  const capital = record.capitals[loser]
  delete record.contested[loser]
  if (!capital || isOffline(loser)) return false // isOffline: war_protection.js
  const held = record.held[loser] || 0
  const attackers = countInChunk(server, api, capital, [winner])
  const defenders = countInChunk(server, api, capital, defendersOf(api, loser, winner))
  if (!attackers) {
    record.held[loser] = Math.max(0, held - 1)
    return false
  }
  record.contested[loser] = defenders > 0
  if (!defenders) record.held[loser] = held + 1
  return record.held[loser] >= NATION_RULES.capitalHoldSeconds
}

// Команда "/war forcewin" заканчивает победой все войны нации, даже с теми, кого не победили.
// Поэтому заканчиваем одну войну: проигравшая нация сдается от имени лидера, он может быть оффлайн
function loseWar(server, api, loser, winner) {
  const leader = server.profileCache.get(api.nationById(UUID.fromString(loser)).get().leader())
  // Сервер забывает ник того, кто не заходил месяц. Тогда остается только команда мода
  if (!leader.isPresent()) return server.runCommandSilent(`war forcewin ${nationName(api, winner)}`)
  const source = $FakePlayers.get(server.overworld(), leader.get()).createCommandSourceStack().withSuppressedOutput()
  server.commands.performPrefixedCommand(source, `war surrender ${nationName(api, winner)}`)
  server.commands.performPrefixedCommand(source, 'war surrender confirm')
}

function updateWars(server, api, state) {
  const wars = {}
  api.activeWars().forEach(war => {
    announceBrokenTruce(server, state, war)
    if (String(war.phase()) != 'ACTIVE') return
    const id = String(war.warId())
    const attacker = String(war.attacker())
    const defender = String(war.defender())
    const record = state.wars[id] || startWar(server, api, war)
    record.contested = record.contested || {} // война началась до появления этого поля
    wars[id] = record
    const winner = updateCapital(server, api, record, defender, attacker) ? attacker
      : updateCapital(server, api, record, attacker, defender) ? defender : null
    if (!winner) return
    const loser = winner == attacker ? defender : attacker
    broadcast(server, `${nationName(api, winner)} captured the capital of ${nationName(api, loser)} and won the war.`)
    loseWar(server, api, loser, winner)
    delete wars[id]
  })
  // Мирный договор мод в историю войн не пишет, поэтому конец войны запоминаем сами (пауза после войны)
  const ended = state.ended || {}
  Object.keys(state.wars).forEach(id => {
    if (!wars[id] && state.wars[id].pair) ended[state.wars[id].pair] = { war: id, at: Date.now() }
  })
  Object.keys(ended).forEach(pair => {
    if (ended[pair].at < Date.now() - NATION_RULES.warPauseHours * 3600000) delete ended[pair]
  })
  state.ended = ended
  state.wars = wars
}

// ---- Союзники ----

// По умолчанию мод разрешает союзникам строить. Команда работает только от имени игрока,
// поэтому ждем, когда лидер нации зайдет на сервер
function updateAllyBuild(server, api, state) {
  api.allNations().forEach(nation => {
    const id = String(nation.id())
    const leader = server.playerList.getPlayer(nation.leader())
    if (state.allyBuildOff[id] || !leader) return
    server.runCommandSilent(`execute as ${leader.username} run nation allybuild off`)
    state.allyBuildOff[id] = true
  })
}

ServerEvents.tick(event => {
  const server = event.server
  if (server.tickCount % 20 != 0) return
  const optional = $WnApi.get() // $WnApi: war_protection.js
  if (!optional.isPresent()) return
  const api = optional.get()
  const state = loadNationState(server)
  updateTruces(server, api, state)
  updateWars(server, api, state)
  updateAllyBuild(server, api, state)
  server.persistentData.putString('stsNations', JSON.stringify(state))
})

// ---- Создание нации админом ----

// Команда мода "/nation create <название> <игрок>" не работает: ее перехватывает "/nation create <название>".
// Поэтому на один вызов разрешаем создание наций и создаем нацию от имени лидера.
// FTB Teams создает партию, только если игроку доступна команда "/ftbteams party create", а она убрана
// (suppressFtbCommands), чтобы игроки не делали партии сами. На время вызова даем ее заглушку
function createNation(server, source, leader, name) {
  const commands = Java.loadClass('net.minecraft.commands.Commands')
  const onlyNow = () => server.persistentData.getBoolean('stsCreatingNation')
  server.commands.dispatcher.register(commands.literal('ftbteams').requires(onlyNow)
    .then(commands.literal('party').then(commands.literal('create').requires(onlyNow))))
  let outcome
  server.persistentData.putBoolean('stsCreatingNation', true)
  server.runCommandSilent('config set access.playerCreationEnabled true')
  try {
    outcome = $WnApi.get().get().createNation(leader.uuid, name)
  } finally {
    server.runCommandSilent('config set access.playerCreationEnabled false')
    server.persistentData.putBoolean('stsCreatingNation', false)
  }
  source.sendSystemMessage(String(outcome.result()) == 'OK_CREATED'
    ? Text.green(`Nation "${outcome.name()}" created, leader: ${leader.username}.`)
    : Text.red(`Nation was not created: ${outcome.detail() || outcome.result()}`))
}

ServerEvents.commandRegistry(event => {
  const { commands, arguments: types } = event
  event.register(commands.literal('newnation')
    .requires(source => source.hasPermission(2))
    .then(commands.argument('leader', types.PLAYER.create(event))
      .then(commands.argument('name', types.GREEDY_STRING.create(event))
        .executes(context => {
          const leader = types.PLAYER.getResult(context, 'leader')
          const name = types.GREEDY_STRING.getResult(context, 'name')
          const server = context.source.server
          // Команды внутри команды ждут ее конца, поэтому создаем нацию в следующем тике
          server.scheduleInTicks(1, () => createNation(server, context.source, leader, name))
          return 1
        }))))
})

// ---- Закрытые команды (кнопки в меню нации отправляют эти же команды) ----

const CLOSED_COMMANDS = [
  [/^nation home go\b/, 'Teleports are disabled on this server.'],
  [/^nation allybuild (on|true|yes|enable)/, 'Allies can pass through your land but not build there.'],
  [/^nation (invite|accept|recruit)\b/, 'An admin assigns players to nations.'],
  [/^pvp (nation )?opt-out\b/, 'You cannot opt out of PvP on this server.'],
  [/^war bet\b/, 'War bets are disabled on this server.'] // заработали вместе с мостом к Numismatics (#124)
]

function closeCommand(event) {
  const input = String(event.input).replace(/^\//, '')
  const closed = CLOSED_COMMANDS.find(entry => entry[0].test(input))
  const player = event.parseResults.context.source.player
  if (!closed || !player) return
  player.tell(Text.red(closed[1]))
  event.cancel()
}
ServerEvents.command('nation', closeCommand)
ServerEvents.command('pvp', closeCommand)
ServerEvents.command('war', closeCommand)

// ---- Пауза после войны ----

// Когда снова можно воевать этой паре, мс. Историю войн хранит сам мод (без мирных договоров, см. updateWars), поэтому рестарт паузу не сбрасывает
function warPauseEnd(server, api, ownId, targetId) {
  let last = null
  api.warHistoryOf(ownId, 100).forEach(war => {
    const sides = [String(war.attacker()), String(war.defender())]
    if (sides.includes(String(targetId)) && (!last || war.endedAt() > last.endedAt())) last = war
  })
  const state = loadNationState(server)
  const ended = (state.ended || {})[pairKey(ownId, targetId)]
  if (ended && (!last || String(last.warId()) != ended.war && last.endedAt() < ended.at)) {
    return ended.at + NATION_RULES.warPauseHours * 3600000 // закончилась мирным договором
  }
  if (!last) return 0
  // Сдача бесплатна, поэтому она не дает сдавшемуся защиты: победитель не ждет
  const surrendered = state.surrendered || {}
  if (surrendered[String(last.warId())] && String(last.winner()) == String(ownId)) return 0
  return Number(last.endedAt()) + NATION_RULES.warPauseHours * 3600000
}

// В истории мода сдача выглядит как обычное поражение, поэтому запоминаем такие войны сами
function rememberSurrender(server, api, nationId) {
  const state = loadNationState(server)
  const surrendered = state.surrendered || {}
  Object.keys(surrendered).forEach(id => {
    if (surrendered[id] < Date.now() - NATION_RULES.warPauseHours * 3600000) delete surrendered[id]
  })
  api.warHistoryOf(nationId, 100).forEach(war => {
    const justEnded = Number(war.endedAt()) > Date.now() - 5000
    if (justEnded && String(war.loser()) == String(nationId)) surrendered[String(war.warId())] = Number(war.endedAt())
  })
  state.surrendered = surrendered
  server.persistentData.putString('stsNations', JSON.stringify(state))
}

ServerEvents.command('war', event => {
  const player = event.parseResults.context.source.player
  const optional = $WnApi.get()
  if (!player || player.fake) return // fake: столица захвачена, см. loseWar
  if (!optional.isPresent() || !/^\/?war surrender\b/.test(String(event.input).trim())) return
  const nation = optional.get().nationOf(player.uuid)
  if (!nation.isPresent()) return
  const server = event.server
  // Команда выполнится после этого события
  server.scheduleInTicks(2, () => rememberSurrender(server, optional.get(), nation.get().id()))
})

// Вступить в войну союзника (reinforce) — тоже новая война. Кнопка в меню отправляет эту же команду.
// Проверяем первый шаг: без него "confirm" не работает
ServerEvents.command('war', event => {
  const declared = /^\/?war (?:declare|declare-as \S+|reinforce (?:"[^"]*"|\S+)) (.+)$/.exec(String(event.input).trim())
  const player = event.parseResults.context.source.player
  const optional = $WnApi.get() // $WnApi: war_protection.js
  if (!declared || !player || !optional.isPresent()) return
  const api = optional.get()
  const own = api.nationOf(player.uuid)
  // Мод сравнивает названия без учета регистра и считает "_" пробелом
  const normal = name => String(name).trim().replace(/_/g, ' ').toLowerCase()
  const target = api.allNations().stream().filter(nation => normal(nation.name()) == normal(declared[1])).findFirst()
  if (!own.isPresent() || !target.isPresent()) return
  const left = warPauseEnd(event.server, api, own.get().id(), target.get().id()) - Date.now()
  if (left <= 0) return
  const minutes = Math.ceil(left / 60000)
  player.tell(Text.red(`Your last war with ${target.get().name()} ended recently. You can declare a new one in ${Math.floor(minutes / 60)} h ${minutes % 60} min.`))
  event.cancel()
})
