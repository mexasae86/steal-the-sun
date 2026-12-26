// TFMG 1.21.1: рецепты пластиковых труб просят тег c:plates/plastic, но в нем пусто (лист лежит только в c:ingots/plastic)
ServerEvents.tags('item', event => {
  event.add('c:plates/plastic', 'tfmg:plastic_sheet')
})
