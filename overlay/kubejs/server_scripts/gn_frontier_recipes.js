// Early scavenging, processing and crafting. Unconfirmed numbers are reproduction settings.
ServerEvents.recipes(event => {
  // GN-007: Remove the vanilla furnace and blast furnace outputs.
  event.remove({"output": "minecraft:furnace"});
  event.remove({"output": "minecraft:blast_furnace"});
  event.remove({"output": "minecraft:iron_ingot"});
  event.remove({"output": "minecraft:torch"});
  event.remove({"output": "minecraft:bucket"});
  event.remove({"output": "create:propeller"});
  event.remove({"output": "create:encased_fan"});
  event.remove({"output": "create:hand_crank"});
  // GN-006, GN-010, GN-119: Remove the two shaft production paths, keep unrelated assembly by-products.
  event.remove({ id: 'create:crafting/kinetics/shaft' })
  event.remove({ id: 'create:cutting/andesite_alloy' })
  event.remove({"output": "minecraft:crafting_table"});
  // GN-021: Recolor only an existing white bed. Keep all sixteen vanilla outputs covered.
  const dyes = ['orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray',
    'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black'];
  event.remove({ output: 'minecraft:white_bed' });
  dyes.forEach(color => event.remove({ output: 'minecraft:' + color + '_bed' }));
  // GN-009: Start salvaging with basic materials.
  event.custom({"type":"minecraft:crafting_shaped","pattern":[" F","SS"],"key":{"F":{"item":"minecraft:flint"},"S":{"item":"minecraft:stick"}},"result":{"item":"gnfrontier:prybar","count":1}}).id("gnfrontier:prybar");
  // GN-002: Craft the workbench with rough iron and planks.
  // Ep.01 05:52: rough iron x2 above planks x2, in the player's 2x2 crafting grid.
  event.custom({"type":"minecraft:crafting_shaped","pattern":["RR","PP"],"key":{"P":{"tag":"minecraft:planks"},"R":{"item":"gnfrontier:rough_iron_ingot"}},"result":{"item":"minecraft:crafting_table","count":1}}).id("gnfrontier:crafting_table");
  // GN-006: Bundle scrap for fan processing.
  event.custom({"type":"minecraft:crafting_shaped","pattern":["SSS","SSS","SSS"],"key":{"S":{"item":"gnfrontier:metal_scrap"}},"result":{"item":"gnfrontier:scrap_bundle","count":1}}).id("gnfrontier:scrap_bundle");
  event.custom({"type":"minecraft:blasting","ingredient":{"item":"gnfrontier:scrap_bundle"},"result":"gnfrontier:rough_iron_ingot","experience":0.0,"cookingtime":100}).id("gnfrontier:rough_iron_fan");
  event.custom({"type":"minecraft:blasting","ingredient":{"item":"minecraft:raw_iron"},"result":"gnfrontier:rough_iron_ingot","experience":0.0,"cookingtime":100}).id("gnfrontier:rough_iron_from_ore");
  // GN-005: Replace the propeller and encased fan recipes.
  event.custom({"type":"minecraft:crafting_shaped","pattern":[" A ","ARA"," A "],"key":{"A":{"item":"gnfrontier:aluminum_scrap"},"R":{"item":"gnfrontier:rough_iron_ingot"}},"result":{"item":"create:propeller","count":1}}).id("gnfrontier:propeller");
  event.custom({"type":"minecraft:crafting_shaped","pattern":["RRR","RPR","RRR"],"key":{"R":{"item":"gnfrontier:rough_iron_ingot"},"P":{"item":"create:propeller"}},"result":{"item":"create:encased_fan","count":1}}).id("gnfrontier:encased_fan");
  // GN-004: Craft the crank from rough iron and copper wire.
  event.custom({"type":"minecraft:crafting_shaped","pattern":["RRR","  W"],"key":{"R":{"item":"gnfrontier:rough_iron_ingot"},"W":{"item":"tfmg:copper_wire"}},"result":{"item":"create:hand_crank","count":1}}).id("gnfrontier:hand_crank");
  // GN-003: Craft the rough iron pickaxe used in the early progression.
  event.custom({"type":"minecraft:crafting_shaped","pattern":["RRR"," W "," S "],"key":{"R":{"item":"gnfrontier:rough_iron_ingot"},"W":{"item":"tfmg:copper_wire"},"S":{"item":"minecraft:stick"}},"result":{"item":"gnfrontier:rough_iron_pickaxe","count":1}}).id("gnfrontier:rough_pickaxe");
  event.custom({"type":"minecraft:crafting_shaped","pattern":["RR","RW"," W"],"key":{"R":{"item":"gnfrontier:rough_iron_ingot"},"W":{"item":"tfmg:copper_wire"}},"result":{"item":"gnfrontier:rough_iron_axe","count":1}}).id("gnfrontier:rough_axe");
  // GN-010, GN-119 (Part 4 0:40): Salvage shafts before steel. Keep GN's existing two-to-eight ratio.
  event.shaped('8x create:shaft', ['S', 'S'], { S: 'tfmg:steel_ingot' }).id('gnfrontier:shaft')
  event.custom({"type":"minecraft:crafting_shaped","pattern":["R R"," R "],"key":{"R":{"item":"gnfrontier:rough_iron_ingot"}},"result":{"item":"minecraft:bucket","count":1}}).id("gnfrontier:bucket");
  // GN-006 (Part 5 10:38): Refine rough iron using milled lime sand.
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"gnfrontier:rough_iron_ingot"},{"item":"tfmg:limesand"}],"result":{"item":"gnfrontier:fluxed_iron","count":1}}).id("gnfrontier:fluxed_iron");
  event.custom({"type":"minecraft:blasting","ingredient":{"item":"gnfrontier:fluxed_iron"},"result":"minecraft:iron_ingot","experience":0.0,"cookingtime":100}).id("gnfrontier:normal_iron_fan");
  event.custom({"type":"minecraft:blasting","ingredient":{"item":"gnfrontier:aluminum_scrap"},"result":"tfmg:aluminum_ingot","experience":0.0,"cookingtime":100}).id("gnfrontier:aluminum_recovery");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"tag":"minecraft:wool"}],"result":{"item":"survival_instinct:cloth","count":4}}).id("gnfrontier:cloth_from_wool");
  // GN-008 (Part 2 11:00-11:05): One wrapped stick per cloth, four torches per flint and steel use.
  event.custom({"type":"minecraft:crafting_shaped","pattern":["C","S"],"key":{"C":{"item":"survival_instinct:cloth"},"S":{"item":"minecraft:stick"}},"result":{"item":"gnfrontier:unlit_torch","count":1}}).id("gnfrontier:unlit_torch");
  event.custom({"type":"gnfrontier:torch_lighting","category":"misc","ingredients":[{"item":"gnfrontier:unlit_torch"},{"item":"minecraft:flint_and_steel"}],"result":{"item":"minecraft:torch","count":4}}).id("gnfrontier:ignite_torches");
  // GN-021 (Part 5 11:06–11:12): Reinforce cloth with casein, then use cloth over logs for a bed.
  event.shapeless('gnfrontier:tough_cloth', ['survival_instinct:cloth', 'gnfrontier:casein_adhesive'])
    .id('gnfrontier:tough_cloth');
  event.shaped('minecraft:white_bed', ['CCC', 'LLL'], { C: 'gnfrontier:tough_cloth', L: '#minecraft:logs' })
    .id('gnfrontier:white_bed');
  dyes.forEach(color => {
    event.shapeless('minecraft:' + color + '_bed', ['minecraft:white_bed', 'minecraft:' + color + '_dye'])
      .id('gnfrontier:' + color + '_bed');
  });
  // GN-075: Retire crafting for the handheld PDA.
  event.remove({ output: 'gnfrontier:pda' });
});
