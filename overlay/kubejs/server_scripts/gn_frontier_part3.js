ServerEvents.recipes(event => {
  // GN-030: The basic wallet uses five pieces of scavenged cloth.
  if (Platform.isLoaded('jackseconomy')) {
    event.remove({ output: 'jackseconomy:basic_wallet' })
    event.shaped('jackseconomy:basic_wallet', ['C C', 'CCC'], { C: 'survival_instinct:cloth' })
      .id('gnfrontier:basic_wallet')
    event.shapeless('jackseconomy:ten_dollar_bill', ['survival_instinct:money'])
      .id('gnfrontier:wallet_cash_exchange')
  }

  // GN-116: An iron ingot above a torch makes the belt lantern in the 2×2 grid.
  event.remove({ id: 'minecraft:lantern' })
  event.shaped('minecraft:lantern', ['I', 'T'], { I: 'minecraft:iron_ingot', T: 'minecraft:torch' })
    .id('minecraft:lantern')

  // GN-063: Gate the AKS-74U from the gun pack identified by the Part 3 ammo icon.
  const id = 'suffuse:gun/aks74u'
  event.remove({ id: id })
  event.custom({
    type: 'tacz:gun_smith_table_crafting',
    materials: [
      { item: { tag: 'forge:ingots/iron' }, count: 32 },
      { item: { tag: 'minecraft:logs' }, count: 8 },
      { item: { tag: 'forge:gems/quartz' }, count: 4 },
      { item: { item: 'gnfrontier:aks74u_blueprint' }, count: 1 }
    ],
    result: { type: 'gun', id: 'suffuse:aks74u' }
  }).id(id)
})
