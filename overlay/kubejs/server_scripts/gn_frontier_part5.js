ServerEvents.recipes(event => {
  // GN-119 (Part 5 10:20–10:25): Use the early steel gear and rough iron casing.
  const press = 'create:crafting/kinetics/mechanical_press'
  event.remove({ id: press })
  event.shaped('create:mechanical_press', ['S', 'G', 'I'], {
    S: 'create:shaft', G: 'tfmg:steel_cogwheel', I: 'gnfrontier:rough_iron_block'
  }).id(press)

  // GN-006 (Part 5 10:38): The millstone can produce TFMG's existing lime sand.
  event.custom({
    type: 'create:milling',
    ingredients: [{ item: 'create:limestone' }],
    results: [{ item: 'tfmg:limesand' }],
    processingTime: 150
  }).id('gnfrontier:mill_lime_sand')

  // GN-009 (Part 5 10:45–10:52): Press the battery in a basin so it can collect the acid.
  event.custom({
    type: 'create:compacting',
    ingredients: [{ item: 'gnfrontier:waste_battery' }],
    results: [{ item: 'gnfrontier:metal_scrap' }, { fluid: 'gnfrontier:weak_acid', amount: 1000 }]
  }).id('gnfrontier:press_waste_battery')

  // GN-119 (Part 5 10:52–11:04): Mix lime sand, milk and weak acid without added heat.
  event.custom({
    type: 'create:mixing',
    ingredients: [{ item: 'tfmg:limesand' }, { fluidTag: 'forge:milk', amount: 250 },
      { fluid: 'gnfrontier:weak_acid', amount: 250 }],
    results: [{ item: 'gnfrontier:casein_adhesive' }]
  }).id('gnfrontier:mix_casein_adhesive')
})
