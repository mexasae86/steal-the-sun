// Магазины и банк работают для чужих игроков внутри привата.
// Warring Nations берет список разрешенных кликов из тега FTB Chunks. Ломать эти блоки чужие по-прежнему не могут.
ServerEvents.tags('block', event => {
  event.add('ftbchunks:interact_whitelist', [
    'numismatics:vendor',
    'numismatics:salepoint',
    'numismatics:bank_terminal',
    'numismatics:andesite_depositor',
    'numismatics:brass_depositor'
  ])
})
