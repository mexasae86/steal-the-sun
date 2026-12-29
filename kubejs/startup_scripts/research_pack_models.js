// Показывает пакеты Researchd нашими 3D-моделями: свойство читает assets/researchd/models/item/research_pack.json.
ItemEvents.modelProperties(event => {
  const order = ['red', 'green', 'black', 'blue', 'purple', 'yellow', 'white']
  const $Components = Java.loadClass('com.portingdeadmods.researchd.data.ResearchdDataComponents')
  event.register('researchd:research_pack', 'steal-the-sun:pack', (stack, level, entity, seed) => {
    const pack = stack.get($Components.RESEARCH_PACK.get())
    if (pack == null || !pack.researchPackKey().isPresent()) return 0
    const id = String(pack.researchPackKey().get().location())
    return (order.findIndex(c => id == 'steal-the-sun:' + c + '_science') + 1) / 10
  })
})
