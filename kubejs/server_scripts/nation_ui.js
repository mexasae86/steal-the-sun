// Данные для экранов нации (наш мод sts_nation_ui, docs/FACTIONS.md, раздел «Экраны нации»).
// Клиент знает от Warring Nations нации, роли, отношения и войны, но не знает столиц, казны, таймеров и наших правил.
// Раз в секунду каждому игроку уходит JSON, если он изменился. Чужие координаты столицы не отправляем: ее нужно найти.
const $WnConfig = Java.loadClass('dev.tacyeet.warringnations.config.WnServerConfig')
const $WarVotes = Java.loadClass('dev.sts.nationui.WarVotes') // наш мод, scripts/sts-nation-ui
const runningVotes = {}  // id нации -> голосование секунду назад
const sentToClient = {} // uuid игрока -> последний отправленный JSON

const secondsLeft = end => Math.max(0, Math.ceil((end - Date.now()) / 1000))
const minutesLeft = end => Math.ceil(secondsLeft(end) / 60)

function uiRules(server, config) {
  return {
    peaceMinutes: peaceMinutesLeft(server),       // peace_time.js
    holdSeconds: NATION_RULES.capitalHoldSeconds, // NATION_RULES: nation_rules.js
    truceHours: NATION_RULES.truceNoticeHours,
    pauseHours: NATION_RULES.warPauseHours,
    graceMinutes: WAR_PROTECTION.graceMinutes,    // WAR_PROTECTION: war_protection.js
    warningMinutes: Math.round(config.warDeclarationCooldownTicks() / 1200),
    warMinutes: Math.round(config.warEndCooldownTicks() / 1200),
    warCost: Number(config.warDeclarationCost()),
    sizeRatio: Number(config.warSizeParityMinRatio()),
    maxWars: config.maxConcurrentWarsPerNation(),
    memberClaims: config.claimsPerMemberBase(),
    maxClaims: config.claimsPerMemberMax(),
    maxForceLoaded: config.maxForceLoadedChunksPerNation()
  }
}

// Кто предложил мир: API этого не отдает
function peaceProposers(server) {
  const proposers = {}
  readWnData(server, 'wn_composable_wars').getList('composable_wars', 10).forEach(war => {
    if (war.contains('negotiation')) proposers[String(war.getString('warId'))] = String(war.getCompound('negotiation').getString('proposer'))
  })
  return proposers
}

function uiNations(server, api) {
  const nations = {}
  api.allNations().forEach(nation => {
    const members = nation.memberIds().toArray()
    nations[String(nation.id())] = {
      members: members.length,
      online: members.filter(id => server.playerList.getPlayer(id) != null).length,
      raidable: !isOffline(nation.id())
    }
  })
  return nations
}

function uiWars(server, api, state, config, ownId) {
  const own = api.activeWars().stream().filter(war => war.involves(UUID.fromString(ownId))).toList()
  if (own.isEmpty()) return {}
  const proposers = peaceProposers(server)
  const wars = {}
  own.forEach(war => {
    const id = String(war.warId())
    const enemy = String(war.opponentOf(UUID.fromString(ownId)))
    const record = state.wars[id] || { held: {}, contested: {} }
    const total = String(war.phase()) == 'DECLARED' ? config.warDeclarationCooldownTicks() : config.warEndCooldownTicks()
    const side = nationId => ({ held: record.held[nationId] || 0, contested: (record.contested || {})[nationId] })
    wars[id] = {
      left: Math.max(0, Math.ceil((total - war.elapsedTicks()) / 20)),
      own: side(ownId),
      enemy: side(enemy),
      peaceFrom: proposers[id]
    }
  })
  return wars
}

function uiForceLoaded(server, ownId) {
  let count = 0
  readWnData(server, 'wn_force_loaded_chunks').getList('entries', 10).forEach(entry => {
    if (String(entry.getString('nation')) == ownId) count++
  })
  return count
}

// Голосование нации за войну. Мод хранит его в памяти и никому, кроме голосующего, о нем не говорит
function uiVote(server, config, api, nation) {
  const vote = $WarVotes.current(api, nation.id(), server.tickCount)
  if (vote == null) return undefined
  const votes = {}
  vote.yesVoters().forEach(id => votes[String(id)] = true)
  vote.noVoters().forEach(id => votes[String(id)] = false)
  const yes = vote.yesVoters().size()
  const cast = yes + vote.noVoters().size()
  const members = nation.memberIds().size()
  const needed = Math.max(0, Math.ceil(members * config.warVoteQuorumPercent() / 100) - cast)
  return {
    target: String(vote.target().value()),
    votes: votes,
    yes: yes,
    no: cast - yes,
    members: members,
    needed: needed,
    left: Math.max(0, Math.ceil((vote.expiresAtTick() - server.tickCount) / 20)),
    passed: needed == 0 && yes * 100 >= cast * config.warVoteApprovalPercent()
  }
}

// Начало, решение и провал голосования: всей нации в чат
function announceVote(server, api, ownId, vote) {
  const before = runningVotes[ownId]
  runningVotes[ownId] = vote
  const last = vote || before
  if (!last) return
  const target = api.nationById(UUID.fromString(last.target))
  if (!target.isPresent()) return
  const name = target.get().name()
  const tell = text => tellNation(server, api, ownId, text) // tellNation: nation_rules.js
  const atWar = api.activeWars().stream().anyMatch(war => war.involves(UUID.fromString(ownId)) && war.involves(UUID.fromString(last.target)))
  const started = vote && (!before || before.target != vote.target)
  if (vote && vote.passed && (started || !before.passed)) {
    tell(`Your nation voted for a war with ${name}. A leader can declare it in the nation menu.`)
  } else if (started) {
    tell(`Your nation is voting on a war with ${name}. Open the nation menu to vote, ${Math.ceil(vote.left / 60)} minutes left.`)
  } else if (!vote && !atWar) {
    tell(before.passed ? `Nobody declared the war with ${name} in time. A new vote is needed.` : `The vote on a war with ${name} did not pass.`)
  }
}

function uiForNation(server, api, state, config, nation) {
  const ownId = String(nation.id())
  const pauses = {}
  const notices = {}
  api.allNations().forEach(other => {
    const id = String(other.id())
    if (id == ownId) return
    const pause = minutesLeft(warPauseEnd(server, api, nation.id(), other.id()))
    if (pause) pauses[id] = pause
    const pair = Object.keys(state.notices).find(key => key.includes(ownId) && key.includes(id))
    if (pair) notices[id] = minutesLeft(state.notices[pair])
  })
  // Посреди войны считается столица, которая была в начале боев
  const inWar = Object.keys(state.wars).map(id => state.wars[id].capitals[ownId]).find(capital => capital)
  const capital = inWar || capitalOf(server, api, ownId)
  if (capital) capital.name = String(nation.capitalName() || '')
  const vote = uiVote(server, config, api, nation)
  server.scheduleInTicks(1, () => announceVote(server, api, ownId, vote)) // после карточки на экране
  const account = $Numismatics.BANK['getAccount(java.util.UUID)'](nation.id()) // $Numismatics: allowance.js
  return {
    capital: capital,
    treasury: account ? account.getBalance() : 0,
    shopsClosed: String(server.persistentData.getString('stsClosedShops')).split(',').includes(ownId), // nation_shops.js
    leaders: [nation.leader()].concat(nation.coLeaders().toArray()).map(id => String(id)),
    forceLoaded: uiForceLoaded(server, ownId),
    wars: uiWars(server, api, state, config, ownId),
    pauses: pauses,
    notices: notices,
    vote: vote
  }
}

ServerEvents.tick(event => {
  const server = event.server
  if (server.tickCount % 20 != 10) return // не в один тик с nation_rules.js
  const optional = $WnApi.get()           // $WnApi: war_protection.js
  if (!optional.isPresent() || !server.playerList.players.size()) return
  const api = optional.get()
  const state = loadNationState(server)
  const config = $WnConfig.get()
  const common = { rules: uiRules(server, config), nations: uiNations(server, api) }
  const ready = {} // id нации -> JSON, одинаковый для всех ее игроков
  server.playerList.players.forEach(player => {
    const nation = api.nationOf(player.uuid)
    const id = nation.isPresent() ? String(nation.get().id()) : ''
    if (!ready[id]) {
      const own = id ? uiForNation(server, api, state, config, nation.get()) : {}
      ready[id] = JSON.stringify(Object.assign(own, common))
    }
    if (sentToClient[player.uuid] == ready[id]) return
    sentToClient[player.uuid] = ready[id]
    player.sendData('sts_nation_ui', { json: ready[id] })
  })
})

PlayerEvents.loggedIn(event => delete sentToClient[event.player.uuid])
