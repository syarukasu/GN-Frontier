// GN-119: Register the rough iron block used as the mixer casing in Part 4.
StartupEvents.registry('block', event => {
  event.create('gnfrontier:rough_iron_block')
    .displayName('Rough Iron Block')
    .model('create:block/industrial_iron_block')
    .hardness(3)
    .resistance(6)
    .requiresTool()
    .tagBlock('minecraft:mineable/pickaxe')
})
