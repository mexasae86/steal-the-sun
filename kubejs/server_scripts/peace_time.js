// Мирное время в начале мира (#129, пункт 9): войну нельзя объявить, пока оно идет (docs/FACTIONS.md).
// Отсчет начинается, когда в новый мир зашел первый игрок. Считаем время работы сервера: пока он выключен, отсчет стоит.
// /peace — сколько осталось; админ: /peace set <минуты>, /peace end
const PEACE_TIME = {
  hours: 6  // длина мирного времени, часы работы сервера; 0 = без мирного времени
}
const PEACE_TICKS = PEACE_TIME.hours * 72000

// Сколько минут мира осталось, 0 = кончился. Нужна и другим скриптам
function peaceMinutesLeft(server) {
  const start = String(server.persistentData.getString('stsPeaceStart'))
  if (!start) return 0
  return Math.max(0, Math.ceil((Number(start) + PEACE_TICKS - server.overworld().getLevelData().getGameTime()) / 1200))
}

// "" — мир кончился
function peaceLeftText(server) {
  const minutes = peaceMinutesLeft(server)
  if (!minutes) return ''
  return minutes < 60 ? `${minutes} min` : `${Math.floor(minutes / 60)} h ${minutes % 60} min`
}

function setPeaceLeft(server, ticks) {
  server.persistentData.putString('stsPeaceStart', String(server.overworld().getLevelData().getGameTime() + ticks - PEACE_TICKS))
  server.persistentData.putBoolean('stsPeaceOver', !ticks && !PEACE_TICKS) // о конце мира один раз скажет tick ниже
}

PlayerEvents.loggedIn(event => {
  const { server, player } = event
  if (!String(server.persistentData.getString('stsPeaceStart'))) setPeaceLeft(server, PEACE_TICKS)
  const left = peaceLeftText(server)
  if (left) player.tell(Text.green(`Peace time: nobody can declare war for another ${left} of server time.`))
})

ServerEvents.tick(event => {
  const { server } = event
  if (server.tickCount % 100 != 50) return
  const data = server.persistentData
  if (!String(data.getString('stsPeaceStart')) || data.getBoolean('stsPeaceOver') || peaceMinutesLeft(server)) return
  data.putBoolean('stsPeaceOver', true)
  server.tell(Text.gold('Peace time is over. Nations can declare war now.'))
})

// Кнопки в меню нации отправляют эти же команды
ServerEvents.command('war', event => {
  const player = event.parseResults.context.source.player
  if (!player || !/^\/?war (?:declare|declare-as|reinforce)\b/.test(String(event.input).trim())) return
  const left = peaceLeftText(event.server)
  if (!left) return
  player.tell(Text.red(`It is peace time. You can declare war in ${left} of server time.`))
  event.cancel()
})

ServerEvents.commandRegistry(event => {
  const { commands, arguments: types } = event
  const answer = context => {
    const left = peaceLeftText(context.source.server)
    context.source.sendSystemMessage(left ? Text.green(`Peace time: ${left} of server time left.`) : Text.gold('Peace time is over. Nations can declare war.'))
    return 1
  }
  const change = (context, minutes) => {
    setPeaceLeft(context.source.server, minutes * 1200)
    return answer(context)
  }
  event.register(commands.literal('peace').executes(answer)
    .then(commands.literal('end').requires(source => source.hasPermission(2)).executes(context => change(context, 0)))
    .then(commands.literal('set').requires(source => source.hasPermission(2))
      .then(commands.argument('minutes', types.INTEGER.create(event))
        .executes(context => change(context, types.INTEGER.getResult(context, 'minutes'))))))
})
