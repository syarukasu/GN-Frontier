// GN-009: A bucketable acid from the mechanical press.
StartupEvents.registry('fluid', event => {
  event.create('gnfrontier:weak_acid')
    .thinTexture(0xD7A43C)
    .bucketColor(0xD7A43C)
})

// GN-119: The casein adhesive used in the Part 5 bed progression.
StartupEvents.registry('item', event => {
  event.create('gnfrontier:casein_adhesive')
    .texture('minecraft:item/honeycomb')
})
