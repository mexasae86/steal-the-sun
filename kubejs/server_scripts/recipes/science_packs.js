// ============================================================
//  Science Pack recipes — Factorio-style progression
//
//  Red    — hand-craftable from day one (copper + cogwheel)
//  Green+ — sequenced assembly, each tier only uses machines
//           and materials available at the stage it unlocks:
//    Green : press + spout only (no deployer yet — deployers
//            unlock with Automation 3, a green-tier tech)
//    Black : deployers available (Automation 3 is a prereq of
//            Military science); gunpowder is mixable at red
//            tier (TFMG mixing: nitrate + charcoal + sulfur)
//    Blue  : oil-processing fluids (naphtha) — distillation is
//            a green-tier tech, the intended path to chemical
//            science
//    Purple/Yellow/White : chemical-era products (plastic,
//            circuit boards, sulfuric acid) for future tiers
//
//  NOTE: inside sequenced-assembly steps, item ingredients must
//  be concrete items, not #tags — KubeJS serializes bare tag
//  strings in processing steps as FLUID tags, which breaks the
//  recipe ("more fluid inputs than supported").
// ============================================================

ServerEvents.recipes(event => {
  // ---------- 1. RED (Automation) — easy, by hand ----------
  // Factorio: copper plate + iron gear wheel
  event.shapeless(
    Item.of('steal-the-sun:red_science', 1),
    [
      '#c:ingots/copper',
      'create:cogwheel'
    ]
  ).id('kubejs:red_science')

  // ---------- 2. GREEN (Logistics) ----------
  // Factorio: transport belt + inserter.
  // Step 1: combine the components (hand or mechanical crafter)
  event.shaped(
    Item.of('steal-the-sun:green_science_base', 1),
    [
      'BF',
      'ST'
    ],
    {
      B: 'create:belt_connector',
      F: 'create:andesite_funnel',
      S: '#c:plates/brass',
      T: 'create:electron_tube'
    }
  ).id('kubejs:green_science_base')

  // Step 2: finish via sequenced assembly (press + spout only)
  event.recipes.create.sequenced_assembly(
    [Item.of('steal-the-sun:green_science', 1)],
    'steal-the-sun:green_science_base',
    [
      event.recipes.create.pressing('steal-the-sun:incomplete_green_science', 'steal-the-sun:incomplete_green_science'),
      event.recipes.create.filling('steal-the-sun:incomplete_green_science', ['steal-the-sun:incomplete_green_science', Fluid.of('minecraft:water', 250)]),
      event.recipes.create.pressing('steal-the-sun:incomplete_green_science', 'steal-the-sun:incomplete_green_science')
    ]
  ).transitionalItem('steal-the-sun:incomplete_green_science').loops(1).id('kubejs:green_science_assembly')

  // ---------- 3. BLACK (Military) ----------
  // Factorio: piston + grenade + magazine → casing + gunpowder + plating
  event.recipes.create.sequenced_assembly(
    [Item.of('steal-the-sun:black_science', 1)],
    'create:brass_sheet',
    [
      event.recipes.create.deploying('steal-the-sun:incomplete_black_science', ['steal-the-sun:incomplete_black_science', 'minecraft:gunpowder']),
      event.recipes.create.deploying('steal-the-sun:incomplete_black_science', ['steal-the-sun:incomplete_black_science', 'create:iron_sheet']),
      event.recipes.create.pressing('steal-the-sun:incomplete_black_science', 'steal-the-sun:incomplete_black_science')
    ]
  ).transitionalItem('steal-the-sun:incomplete_black_science').loops(2).id('kubejs:black_science_assembly')

  // ---------- 4. BLUE (Chemical) ----------
  // Factorio: sulfur + advanced circuit + engine → petrochemicals + circuits
  event.recipes.create.sequenced_assembly(
    [Item.of('steal-the-sun:blue_science', 1)],
    'create:electron_tube',
    [
      event.recipes.create.filling('steal-the-sun:incomplete_blue_science', ['steal-the-sun:incomplete_blue_science', Fluid.of('tfmg:naphtha', 250)]),
      event.recipes.create.deploying('steal-the-sun:incomplete_blue_science', ['steal-the-sun:incomplete_blue_science', 'create:brass_sheet']),
      event.recipes.create.pressing('steal-the-sun:incomplete_blue_science', 'steal-the-sun:incomplete_blue_science')
    ]
  ).transitionalItem('steal-the-sun:incomplete_blue_science').loops(2).id('kubejs:blue_science_assembly')

  // ---------- 5. PURPLE (Production) ----------
  // Factorio: productivity module + electric furnace + rail
  event.recipes.create.sequenced_assembly(
    [Item.of('steal-the-sun:purple_science', 1)],
    'tfmg:plastic_sheet',
    [
      event.recipes.create.deploying('steal-the-sun:incomplete_purple_science', ['steal-the-sun:incomplete_purple_science', 'create:precision_mechanism']),
      event.recipes.create.deploying('steal-the-sun:incomplete_purple_science', ['steal-the-sun:incomplete_purple_science', 'tfmg:steel_ingot']),
      event.recipes.create.filling('steal-the-sun:incomplete_purple_science', ['steal-the-sun:incomplete_purple_science', Fluid.of('tfmg:lubrication_oil', 250)]),
      event.recipes.create.pressing('steal-the-sun:incomplete_purple_science', 'steal-the-sun:incomplete_purple_science')
    ]
  ).transitionalItem('steal-the-sun:incomplete_purple_science').loops(1).id('kubejs:purple_science_assembly')

  // ---------- 6. YELLOW (Utility) ----------
  // Factorio: processing unit + low density structure + robot frame
  event.recipes.create.sequenced_assembly(
    [Item.of('steal-the-sun:yellow_science', 1)],
    'tfmg:circuit_board',
    [
      event.recipes.create.deploying('steal-the-sun:incomplete_yellow_science', ['steal-the-sun:incomplete_yellow_science', 'tfmg:plastic_sheet']),
      event.recipes.create.filling('steal-the-sun:incomplete_yellow_science', ['steal-the-sun:incomplete_yellow_science', Fluid.of('tfmg:sulfuric_acid', 100)]),
      event.recipes.create.deploying('steal-the-sun:incomplete_yellow_science', ['steal-the-sun:incomplete_yellow_science', 'create:electron_tube']),
      event.recipes.create.pressing('steal-the-sun:incomplete_yellow_science', 'steal-the-sun:incomplete_yellow_science')
    ]
  ).transitionalItem('steal-the-sun:incomplete_yellow_science').loops(1).id('kubejs:yellow_science_assembly')

  // ---------- 7. WHITE (Space) ----------
  // Factorio: rocket + satellite — sturdy frame, precision parts, rocket fuel
  event.recipes.create.sequenced_assembly(
    [Item.of('steal-the-sun:white_science', 1)],
    'create:sturdy_sheet',
    [
      event.recipes.create.deploying('steal-the-sun:incomplete_white_science', ['steal-the-sun:incomplete_white_science', 'create:precision_mechanism']),
      event.recipes.create.deploying('steal-the-sun:incomplete_white_science', ['steal-the-sun:incomplete_white_science', 'tfmg:circuit_board']),
      event.recipes.create.filling('steal-the-sun:incomplete_white_science', ['steal-the-sun:incomplete_white_science', Fluid.of('tfmg:gasoline', 500)]),
      event.recipes.create.pressing('steal-the-sun:incomplete_white_science', 'steal-the-sun:incomplete_white_science')
    ]
  ).transitionalItem('steal-the-sun:incomplete_white_science').loops(2).id('kubejs:white_science_assembly')
})
