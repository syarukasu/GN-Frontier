ServerEvents.recipes(event => {
  // GN-118 (Part 4 1:45): Switch a conveyor belt to power mode in the 2×2 grid.
  if (Platform.isLoaded('create_biotech')) {
    event.shapeless('create_biotech:power_belt_connector', ['create:belt_connector'])
      .id('gnfrontier:power_belt_mode')
  }

  // GN-119 (Part 4 1:57–2:19): Reproduce the five visible industrial recipes.
  const iron = 'gnfrontier:rough_iron_ingot'
  const ironBlock = 'gnfrontier:rough_iron_block'
  event.shaped(ironBlock, ['III', 'III', 'III'], { I: iron })
    .id('gnfrontier:rough_iron_block')

  const recipePrefix = 'create:crafting/kinetics/'
  event.remove({ id: recipePrefix + 'whisk' })
  event.shaped('create:whisk', [' I ', 'AIA', 'AAA'], { I: iron, A: 'gnfrontier:aluminum_scrap' })
    .id(recipePrefix + 'whisk')

  event.remove({ id: recipePrefix + 'mechanical_mixer' })
  event.shaped('create:mechanical_mixer', ['G', 'I', 'W'], {
    G: 'tfmg:steel_cogwheel', I: ironBlock, W: 'create:whisk'
  }).id(recipePrefix + 'mechanical_mixer')

  event.remove({ id: recipePrefix + 'basin' })
  event.shaped('create:basin', ['I I', 'III'], { I: iron })
    .id(recipePrefix + 'basin')

  // GN-119: Use cobbled deepslate as the video’s dark road material until its ID is confirmed.
  event.remove({ id: recipePrefix + 'millstone' })
  event.shaped('create:millstone', ['RRR', 'III', 'SSS'], {
    R: 'minecraft:cobbled_deepslate', I: iron, S: 'minecraft:stone'
  }).id(recipePrefix + 'millstone')
})
