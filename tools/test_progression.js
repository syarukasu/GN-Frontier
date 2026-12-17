// Run the KubeJS recipe callbacks without a client. Forge integration is checked separately.
const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')
const root = path.resolve(__dirname, '..')
const read = file => fs.readFileSync(path.join(root, file), 'utf8')
const json = file => JSON.parse(read(file))
const loaded = new Set(json('pack/runtime.lock.json').files.flatMap(f => (f.mods || []).map(m => m.modId)))
const recipes = new Map()
const removed = new Set()
const register = data => ({
  id(key) {
    assert(!recipes.has(key), 'Duplicate recipe ' + key)
    recipes.set(key, JSON.parse(JSON.stringify(data)))
  }
})
const event = {
  remove: filter => removed.add(filter.output || filter.id),
  shaped: (output, pattern, key) => register({output, pattern, key}),
  shapeless: (output, ingredients) => register({output, ingredients}),
  custom: register
}
const folder = 'overlay/kubejs/server_scripts'
for (const file of fs.readdirSync(path.join(root, folder)).filter(f => f.endsWith('.js'))) {
  const source = read(folder + '/' + file)
  assert.match(source, /\/\/ GN-\d{3}/, file)
  vm.runInNewContext(source, {
    Platform: {isLoaded: name => loaded.has(name)},
    ServerEvents: {recipes: callback => callback(event)}
  }, {filename: file})
}
const get = id => {
  assert(recipes.has(id), 'Missing ' + id)
  return recipes.get(id)
}

// GN-001, GN-021: Avoid accidentally restoring regular tool or bed crafting.
for (const material of ['wooden', 'stone', 'iron', 'golden', 'diamond', 'netherite']) {
  for (const piece of ['pickaxe', 'axe', 'shovel', 'hoe', 'sword']) assert(removed.has('minecraft:' + material + '_' + piece))
}
for (const material of ['leather', 'chainmail', 'iron', 'golden', 'diamond', 'netherite']) {
  for (const piece of ['helmet', 'chestplate', 'leggings', 'boots']) assert(removed.has('minecraft:' + material + '_' + piece))
}
assert(removed.has('minecraft:turtle_helmet'))
assert.equal([...removed].filter(id => id.endsWith('_bed')).length, 16)
assert.equal([...recipes.keys()].filter(id => id.endsWith('_bed')).length, 16)
for (const [id, recipe] of recipes) {
  if (id.endsWith('_bed') && id !== 'gnfrontier:white_bed') {
    assert.deepEqual(recipe.ingredients, ['minecraft:white_bed', recipe.output.replace('_bed', '_dye')])
  }
}
for (const id of ['crafting_table', 'rough_pickaxe', 'hand_crank', 'propeller', 'encased_fan', 'rough_iron_fan',
  'normal_iron_fan', 'ignite_torches', 'basic_wallet', 'rough_iron_block']) get('gnfrontier:' + id)
assert.deepEqual(get('gnfrontier:basic_wallet').pattern, ['C C', 'CCC'])
assert.deepEqual(get('minecraft:lantern').pattern, ['I', 'T'])
assert(get('suffuse:gun/aks74u').materials.some(m => m.item.item === 'gnfrontier:aks74u_blueprint'))
assert.equal(get('gnfrontier:power_belt_mode').output, 'create_biotech:power_belt_connector')

// GN-008: Follow the two steps visible in the 2x2 crafting grid in Part 2 (11:00-11:05).
const wrapped = get('gnfrontier:unlit_torch')
assert.deepEqual(wrapped.pattern.map(k => wrapped.key[k].item), ['survival_instinct:cloth', 'minecraft:stick'])
assert.equal(wrapped.result.count, 1)
const light = get('gnfrontier:ignite_torches')
assert.equal(light.type, 'gnfrontier:torch_lighting')
assert.deepEqual(light.ingredients, [{item: wrapped.result.item}, {item: 'minecraft:flint_and_steel'}])
assert.deepEqual(light.result, {item: 'minecraft:torch', count: 4})

// GN-016: Each roll exchanges one $10 legacy unit, without changing the soldier cash roll.
const cash = json('overlay/kubejs/data/gnfrontier/loot_tables/entities/bandit_cash.json')
assert.equal(cash.pools.length, 1)
const [pool] = cash.pools
assert.equal(pool.rolls, 1)
const bills = new Map([['dollar_bill', 1], ['five_dollar_bill', 5], ['ten_dollar_bill', 10]])
assert.equal(pool.entries.length, bills.size)
for (const [name, value] of bills) {
  const bill = pool.entries.find(entry => entry.name === 'jackseconomy:' + name)
  assert.equal(bill.type, 'minecraft:item')
  assert.equal(bill.weight ?? 1, 1)
  assert.deepEqual(bill.functions || [], value === 10 ? [] : [{function: 'minecraft:set_count', count: 10 / value}])
}

// GN-006, GN-009, GN-119: Confirm that all stages connect to the next recipe.
const kinetics = 'create:crafting/kinetics/'
// GN-010, GN-119: The mill and fan may still be built before steel, new shafts may not.
assert(removed.has(kinetics + 'shaft') && removed.has('create:cutting/andesite_alloy'))
assert(!removed.has('create:shaft'), 'Do not remove unrelated assembly recipes with shaft by-products')
assert.deepEqual(get('gnfrontier:shaft'), { output: '8x create:shaft', pattern: ['S', 'S'], key: { S: 'tfmg:steel_ingot' } })
for (const part of ['whisk', 'basin', 'mechanical_mixer', 'millstone', 'mechanical_press']) {
  assert(removed.has(kinetics + part))
  assert.equal(get(kinetics + part).output, 'create:' + part)
}
const press = get(kinetics + 'mechanical_press')
assert.deepEqual(press.pattern.map(k => press.key[k]), ['create:shaft', 'tfmg:steel_cogwheel', 'gnfrontier:rough_iron_block'])
const mill = get('gnfrontier:mill_lime_sand')
assert.equal(mill.ingredients[0].item, 'create:limestone')
assert.equal(mill.results[0].item, 'tfmg:limesand')
assert(get('gnfrontier:fluxed_iron').ingredients.some(i => i.item === mill.results[0].item))
const battery = get('gnfrontier:press_waste_battery')
assert.equal(battery.type, 'create:compacting')
assert.deepEqual(battery.ingredients, [{item: 'gnfrontier:waste_battery'}])
assert.deepEqual(battery.results, [{item: 'gnfrontier:metal_scrap'}, {fluid: 'gnfrontier:weak_acid', amount: 1000}])
const mix = get('gnfrontier:mix_casein_adhesive')
assert.equal(mix.type, 'create:mixing')
assert.deepEqual(mix.ingredients, [mill.results[0], {fluidTag: 'forge:milk', amount: 250}, {fluid: battery.results[1].fluid, amount: 250}])
const cloth = get('gnfrontier:tough_cloth')
assert.deepEqual(cloth.ingredients, ['survival_instinct:cloth', mix.results[0].item])
assert.deepEqual(get('gnfrontier:white_bed'), {output: 'minecraft:white_bed', pattern: ['CCC', 'LLL'], key: {C: cloth.output, L: '#minecraft:logs'}})

// GN-094, GN-119, GN-120, GN-121: Follow the active preset, not an unused style.
const profile = read('overlay/defaultconfigs/lostcities-server.toml').match(/selectedProfile\s*=\s*"([^"]+)"/)[1]
const config = json('overlay/config/lostcities/profiles/' + profile + '.json').lostcity
assert(config.generateLoot && config.generateSpawners)
const assets = 'addon/src/main/resources/data/gnfrontier/lostcities/'
const styles = json(assets + 'worldstyles/' + config.worldStyle.split(':')[1] + '.json').citystyles
assert(styles.some(s => s.citystyle === 'gnfrontier:residential_city' && s.factor > 0))
for (const suffix of ['city', 'edge']) {
  const choices = json(assets + 'citystyles/residential_' + suffix + '.json').selectors.multibuildings
  for (const building of ['bigmall', 'floodedmalll3ya', 'gianthospital']) {
    assert(choices.some(s => s.value === 'lostcities:' + building && s.factor > 0), suffix + '/' + building)
  }
  assert.equal(choices.some(s => s.value === 'lostcities:mbd' && s.factor > 0), suffix === 'city')
}
const fixtures = json('overlay/kubejs/data/gnfrontier/tags/blocks/fixture_drops.json').values
// GN-012, GN-015, GN-121: The unstocked shelf and second ATM are intentionally absent.
const shelves = [2, 3, 4, 5, 6].map(n => 'goodsshelves_' + n)
const machines = ['', '_2', '_3', '_4'].map(s => 'vendingmachine' + s)
const blocks = ['cashregister', 'firehydrant_2', 'atm', ...shelves, ...machines]
assert.deepEqual([...fixtures].sort(), blocks.map(name => 'doomsday_decoration:' + name).sort())
const shipped = new Set(json('pack/source-paths.json').map(row => row.source))
function poolAt(mod, block) {
  const file = 'overlay/kubejs/data/' + mod + '/loot_tables/blocks/' + block + '.json'
  assert(shipped.has(file), file)
  return json(file).pools[0]
}
for (const id of fixtures) {
  const [mod, block] = id.split(':')
  const pool = poolAt(mod, block)
  assert(pool.conditions.some(c => c.condition === 'minecraft:survives_explosion'))
  if (shelves.includes(block) || machines.includes(block)) {
    const table = shelves.includes(block) ? 'goods_shelf' : 'vending'
    assert.deepEqual(pool.entries, [{type: 'minecraft:loot_table', name: 'gnfrontier:blocks/' + table}])
    const entries = poolAt('gnfrontier', table).entries
    assert(entries.length && entries.every(row => row.name.startsWith('survival_instinct:')))
  }
  if (block === 'atm') assert(pool.entries[0].name.startsWith('jackseconomy:'))
}
// GN-031, GN-069: Compare the normal board with the saved, time-coded PDA reference.
const reference = json('pack/pda-reference-0.2.8.json')
const catalog = json('overlay/kubejs/data/gnfrontier/daily_missions/catalog.json')
for (const task of [...reference.observations.filter(row => row.title), reference.additionalReference]) {
  const template = catalog.templates.find(t => t.featured && t.title === task.title)
  assert(template, task.title)
  const target = template.targets[0]
  assert.equal(target.counts[0] * target.unit_reward + target.base_reward, task.reward, task.title)
}
// GN-019, GN-126: Fintastic 3.2 and the corrected resources must ship on the appropriate sides.
assert(loaded.has('fintastic'))
for (const [name, item, count] of [['insaniquarium', 'baby_coelacanth_bucket', 15], ['green_aquatic_thumb', 'amazon_sword', 12]]) {
  const file = 'overlay/kubejs/data/fintastic/advancements/fintastic/' + name + '.json'
  assert(shipped.has(file), file)
  const advancement = json(file)
  const condition = advancement.criteria[advancement.requirements[0][0]]
  const items = new Set(condition.conditions.items.flatMap(ingredient => ingredient.items))
  assert.equal(items.size, count)
  assert(items.has('fintastic:' + item))
}
const ceiling = 'overlay/kubejs/assets/fintastic/blockstates/anubias.json'
assert(shipped.has(ceiling))
const variants = json(ceiling).variants
assert.equal(Object.keys(variants).length, 4)
for (const side of ['north', 'south', 'east', 'west']) assert.equal(variants['face=ceiling,facing=' + side].x, 180)
// GN-022, GN-037: Exact on-screen wording from Part 2 and consistent terminology.
assert.equal(json('overlay/kubejs/assets/gnfrontier/lang/ja_jp.json')['message.gnfrontier.shelter_enter'], 'セーフゾーンに入りました')
const zone = json('overlay/kubejs/assets/anomalyzone/lang/ja_jp.json')
assert.equal(zone['anomalyzone.emission.warning'], 'エミッション警報。屋内に避難してください')
assert(!Object.values(zone).some(v => v.includes('大放出')))
for (const locale of ['ja_jp', 'en_us']) {
  const file = 'assets/gnfrontier/lang/' + locale + '.json'
  const core = json('addon/src/main/resources/' + file)
  const overlay = json('overlay/kubejs/' + file)
  for (const key in core) if (key in overlay) assert.equal(core[key], overlay[key], key)
}
console.log('PROGRESSION_OK', recipes.size, 'recipes, preset', profile)
