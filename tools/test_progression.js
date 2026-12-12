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

// GN-006, GN-009, GN-119: Confirm that all stages connect to the next recipe.
const kinetics = 'create:crafting/kinetics/'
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
}
const fixtures = json('overlay/kubejs/data/gnfrontier/tags/blocks/fixture_drops.json').values
assert.deepEqual(fixtures.sort(), ['doomsday_decoration:cashregister', 'doomsday_decoration:firehydrant_2'])
for (const id of fixtures) {
  const [mod, block] = id.split(':')
  assert(json('overlay/kubejs/data/' + mod + '/loot_tables/blocks/' + block + '.json').pools.length)
}
for (const locale of ['ja_jp', 'en_us']) {
  const file = 'assets/gnfrontier/lang/' + locale + '.json'
  const core = json('addon/src/main/resources/' + file)
  const overlay = json('overlay/kubejs/' + file)
  for (const key in core) if (key in overlay) assert.equal(core[key], overlay[key], key)
}
console.log('PROGRESSION_OK', recipes.size, 'recipes, preset', profile)
