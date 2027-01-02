// В одиночной игре Distant Horizons не создает дальнюю землю: это сильно нагружает процессор.
// Через конфиг это не выключить: с generatorPlan = "DISABLED" клиент не просит землю и у сервера.
// Значение живет только в памяти, файл настроек игрока не меняется.
const dhGeneratorPlan = () => Java.loadClass('com.seibel.distanthorizons.api.DhApi$Delayed').configs.worldGenerator().GeneratorPlan()

ClientEvents.loggedIn(event => {
  if (!Platform.isLoaded('distanthorizons') || !Client.isLocalServer()) return
  dhGeneratorPlan().setValue(Java.loadClass('com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiGeneratorPlan').DISABLED)
})

// Возвращаем при выходе из мира, а не при входе на сервер: при входе это может сорвать запрос земли
ClientEvents.loggedOut(event => {
  if (Platform.isLoaded('distanthorizons') && dhGeneratorPlan().getApiValue() != null) dhGeneratorPlan().clearValue()
})
