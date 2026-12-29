// ============================================================
//  Steal the Sun: keep Researchd teams in step with FTB Teams
//
//  Researchd (use_ftb_teams = true) is meant to put you in the research team
//  of your FTB team's owner, but its own handler (1.2.5):
//    - silently skips the move if your current research team has 2+ members
//    - leaves you OWNER of a fresh solo team, so lookups can find that first
//    - never moves you back to a personal team when you leave a party
//  This script checks every online player every 5 s (and on login) and fixes it:
//    party member  -> only in the research team owned by the party owner
//    no party      -> only in a research team they own (created if missing)
//  If the party gets a new owner, the research team passes to them, so the old
//  owner can't leave with the party's research.
//  The client gets the new team at once, so no relog is needed. A team made on the fly
//  must go out as AddTeamPayload: SyncTeamPayload ignores teams the client doesn't know.
//  Researchd also never tells the rest of the team that someone changed the queue:
//  their tree and the Nation tab show the old one. Checked once a second.
//
//  KubeJS shares one scope between server scripts: var + sts* names only.
// ============================================================

var $StsFtbApi = Java.loadClass('dev.ftb.mods.ftbteams.api.FTBTeamsAPI')
var $StsRdApi = Java.loadClass('com.portingdeadmods.researchd.api.ResearchdApi')
var $StsRdHelper = Java.loadClass('com.portingdeadmods.researchd.utils.researches.ResearchTeamHelperServer')
var $StsRdRole = Java.loadClass('com.portingdeadmods.researchd.api.team.ResearchTeamRole')
var $StsSyncTeam = Java.loadClass('com.portingdeadmods.researchd.networking.team.manager.SyncTeamPayload')
var $StsAddTeam = Java.loadClass('com.portingdeadmods.researchd.networking.team.manager.AddTeamPayload')
var $StsRemoveTeam = Java.loadClass('com.portingdeadmods.researchd.networking.team.manager.RemoveTeamPayload')
var $StsClearCache = Java.loadClass('com.portingdeadmods.researchd.networking.cache.ClearGraphCachePayload')
var $StsRefreshScreen = Java.loadClass('com.portingdeadmods.researchd.networking.client.RefreshResearchScreenData')
var $StsPackets = Java.loadClass('net.neoforged.neoforge.network.PacketDistributor')

var STS_RTS_INTERVAL = 100 // ticks between checks (100 = 5 s)
var stsRtsTick = 0

// The research team a UUID OWNS (first one found), or null.
function stsRtsOwnedTeam(stsMgr, stsUuid) {
  var stsIt = stsMgr.getTeams().iterator()
  while (stsIt.hasNext()) {
    var stsT = stsIt.next()
    if (stsT.isOwner(stsUuid)) return stsT
  }
  return null
}

function stsRtsSync(stsTeam) {
  try { stsTeam.setChanged() } catch (e) {}
  try { $StsPackets.sendToAllPlayers(new $StsSyncTeam(stsTeam)) } catch (e) { console.warn('[sts-rts] sync: ' + e) }
}

// The FTB party of a UUID (works offline), or null.
function stsRtsParty(stsUuid) {
  var stsFtb = $StsFtbApi.api().getManager().getTeamForPlayerID(stsUuid)
  return stsFtb.isPresent() && stsFtb.get().isPartyTeam() ? stsFtb.get() : null
}

// The party got a new owner: make them the owner of its research team too.
// Looks at every member of the player's team, so the order of players doesn't matter.
function stsRtsHandOver(stsMgr, stsUuid) {
  stsMgr.getTeams().forEach(function (stsT) {
    var stsOwner = stsT.getOwner()
    if (stsOwner == null || !stsT.hasMember(stsUuid)) return
    var stsOld = stsOwner.player()
    var stsOldParty = stsRtsParty(stsOld)
    if (stsOldParty != null && stsOldParty.getOwner().equals(stsOld)) return
    var stsNew = null
    stsT.getMembers().forEach(function (stsM) {
      var stsParty = stsRtsParty(stsM.player())
      if (stsParty != null && stsT.hasMember(stsParty.getOwner())) stsNew = stsParty.getOwner()
    })
    if (stsNew == null) return
    stsT.setRole(stsOld, $StsRdRole.MEMBER)
    stsT.setRole(stsNew, $StsRdRole.OWNER)
    stsRtsSync(stsT)
    console.info('[sts-rts] research team "' + stsT.getName() + '" passed to the new party owner')
  })
}

function stsRtsCheck(stsPlayer) {
  var stsLevel = stsPlayer.server.overworld()
  var stsMgr = $StsRdApi.getTeamManager(stsLevel)
  if (stsMgr == null) return
  var stsMe = stsPlayer.uuid
  stsRtsHandOver(stsMgr, stsMe)
  var stsParty = stsRtsParty(stsMe)

  // 1. which research team this player should be in
  var stsTarget
  if (stsParty != null) {
    stsTarget = stsRtsOwnedTeam(stsMgr, stsParty.getOwner())
    if (stsTarget == null) return // party owner has no research team yet (never logged in) - try later
  } else {
    stsTarget = stsRtsOwnedTeam(stsMgr, stsMe)
  }

  var stsChanged = false

  // 2. leave every other team (drop teams left empty)
  var stsDrop = []
  var stsIt = stsMgr.getTeams().iterator()
  while (stsIt.hasNext()) {
    var stsT = stsIt.next()
    if (stsTarget != null && stsT.getId().equals(stsTarget.getId())) continue
    if (!stsT.hasMember(stsMe)) continue
    stsT.removeMember(stsMe)
    stsChanged = true
    if (stsT.getMembers().isEmpty()) stsDrop.push(stsT.getId())
    else stsRtsSync(stsT)
  }
  stsDrop.forEach(function (stsId) {
    stsMgr.removeTeam(stsId)
    try { $StsPackets.sendToAllPlayers(new $StsRemoveTeam(stsId)) } catch (e) {}
  })

  // 3. join the target (or make a personal team if there is none)
  if (stsTarget == null) {
    stsTarget = stsMgr.createDefaultTeam(stsMe, stsLevel)
    stsMgr.addTeam(stsTarget)
    try { $StsPackets.sendToAllPlayers(new $StsAddTeam(stsTarget)) } catch (e) { console.warn('[sts-rts] add: ' + e) }
    stsChanged = true
  } else if (!stsTarget.hasMember(stsMe)) {
    stsTarget.addMember(stsMe, $StsRdRole.MEMBER)
    stsChanged = true
  }

  if (!stsChanged) return
  try { stsMgr.setChanged() } catch (e) {}
  stsRtsSync(stsTarget)
  try { $StsRdHelper.refreshPlayerManagement(stsTarget, stsLevel) } catch (e) {}
  try { $StsPackets.sendToPlayer(stsPlayer, $StsClearCache.INSTANCE) } catch (e) {}
  try { $StsPackets.sendToPlayer(stsPlayer, $StsRefreshScreen.ALL) } catch (e) {} // an open research tree shows the new team
  console.info('[sts-rts] ' + stsPlayer.getName().getString() + ' -> research team "' + stsTarget.getName() + '"')
  stsPlayer.tell(Text.gold(stsParty != null ? 'You now share research with your nation.' : 'You now research on your own.'))
}

var stsRtsQueues = {} // team id -> its queue as text, as last sent

function stsRtsCheckQueues(stsServer) {
  var stsMgr = $StsRdApi.getTeamManager(stsServer.overworld())
  if (stsMgr == null) return
  stsMgr.getTeams().forEach(function (stsT) {
    var stsQueue = stsT.getQueue()
    var stsNow = ''
    for (var stsI = 0; stsI < stsQueue.size(); stsI++) stsNow += stsQueue.get(stsI).location() + ' '
    var stsId = String(stsT.getId())
    var stsBefore = stsRtsQueues[stsId]
    stsRtsQueues[stsId] = stsNow
    if (stsBefore === undefined || stsBefore === stsNow) return // everyone gets all teams at login
    stsRtsSync(stsT)
    stsT.getMembers().forEach(function (stsM) {
      var stsP = stsServer.getPlayerList().getPlayer(stsM.player())
      if (stsP != null) $StsPackets.sendToPlayer(stsP, $StsRefreshScreen.ALL)
    })
  })
}

function stsRtsSafe(stsPlayer) {
  try { stsRtsCheck(stsPlayer) } catch (e) { console.warn('[sts-rts] ' + e) }
}

ServerEvents.tick(event => {
  if (stsRtsTick % 20 === 0) {
    try { stsRtsCheckQueues(event.server) } catch (e) { console.warn('[sts-rts] queue: ' + e) }
  }
  if (++stsRtsTick < STS_RTS_INTERVAL) return
  stsRtsTick = 0
  event.server.getPlayerList().getPlayers().forEach(stsP => stsRtsSafe(stsP))
})

PlayerEvents.loggedIn(event => stsRtsSafe(event.player))
