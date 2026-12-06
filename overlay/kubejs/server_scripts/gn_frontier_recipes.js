// GN Frontier 0.1.0: pack-wide recipe changes. All unconfirmed numbers are prototypes.
ServerEvents.recipes(event => {
  event.remove({"output": "minecraft:wooden_pickaxe"});
  event.remove({"output": "minecraft:wooden_axe"});
  event.remove({"output": "minecraft:wooden_shovel"});
  event.remove({"output": "minecraft:wooden_hoe"});
  event.remove({"output": "minecraft:wooden_sword"});
  event.remove({"output": "minecraft:stone_pickaxe"});
  event.remove({"output": "minecraft:stone_axe"});
  event.remove({"output": "minecraft:stone_shovel"});
  event.remove({"output": "minecraft:stone_hoe"});
  event.remove({"output": "minecraft:stone_sword"});
  event.remove({"output": "minecraft:furnace"});
  event.remove({"output": "minecraft:blast_furnace"});
  event.remove({"output": "minecraft:iron_ingot"});
  event.remove({"output": "minecraft:torch"});
  event.remove({"output": "minecraft:bucket"});
  event.remove({"output": "create:propeller"});
  event.remove({"output": "create:encased_fan"});
  event.remove({"output": "create:hand_crank"});
  event.remove({"output": "create:shaft"});
  event.remove({"output": "minecraft:crafting_table"});
  event.remove({"output": "minecraft:turtle_helmet"});
  event.remove({"output": "minecraft:leather_helmet"});
  event.remove({"output": "minecraft:leather_chestplate"});
  event.remove({"output": "minecraft:leather_leggings"});
  event.remove({"output": "minecraft:leather_boots"});
  event.remove({"output": "minecraft:chainmail_helmet"});
  event.remove({"output": "minecraft:chainmail_chestplate"});
  event.remove({"output": "minecraft:chainmail_leggings"});
  event.remove({"output": "minecraft:chainmail_boots"});
  event.remove({"output": "minecraft:iron_helmet"});
  event.remove({"output": "minecraft:iron_chestplate"});
  event.remove({"output": "minecraft:iron_leggings"});
  event.remove({"output": "minecraft:iron_boots"});
  event.remove({"output": "minecraft:golden_helmet"});
  event.remove({"output": "minecraft:golden_chestplate"});
  event.remove({"output": "minecraft:golden_leggings"});
  event.remove({"output": "minecraft:golden_boots"});
  event.remove({"output": "minecraft:diamond_helmet"});
  event.remove({"output": "minecraft:diamond_chestplate"});
  event.remove({"output": "minecraft:diamond_leggings"});
  event.remove({"output": "minecraft:diamond_boots"});
  event.remove({"output": "minecraft:netherite_helmet"});
  event.remove({"output": "minecraft:netherite_chestplate"});
  event.remove({"output": "minecraft:netherite_leggings"});
  event.remove({"output": "minecraft:netherite_boots"});
  event.remove({"output": "minecraft:white_bed"});
  event.remove({"output": "minecraft:orange_bed"});
  event.remove({"output": "minecraft:magenta_bed"});
  event.remove({"output": "minecraft:light_blue_bed"});
  event.remove({"output": "minecraft:yellow_bed"});
  event.remove({"output": "minecraft:lime_bed"});
  event.remove({"output": "minecraft:pink_bed"});
  event.remove({"output": "minecraft:gray_bed"});
  event.remove({"output": "minecraft:light_gray_bed"});
  event.remove({"output": "minecraft:cyan_bed"});
  event.remove({"output": "minecraft:purple_bed"});
  event.remove({"output": "minecraft:blue_bed"});
  event.remove({"output": "minecraft:brown_bed"});
  event.remove({"output": "minecraft:green_bed"});
  event.remove({"output": "minecraft:red_bed"});
  event.remove({"output": "minecraft:black_bed"});
  event.custom({"type":"minecraft:crafting_shaped","pattern":[" F","SS"],"key":{"F":{"item":"minecraft:flint"},"S":{"item":"minecraft:stick"}},"result":{"item":"gnfrontier:prybar","count":1}}).id("gnfrontier:prybar");
  // r11: no hand-crafted rough iron; the observed route uses lava fan processing.
  // GN-002: Craft the workbench with rough iron and planks.
  // Ep.01 05:52: rough iron x2 above planks x2, in the player's 2x2 crafting grid.
  event.custom({"type":"minecraft:crafting_shaped","pattern":["RR","PP"],"key":{"P":{"tag":"minecraft:planks"},"R":{"item":"gnfrontier:rough_iron_ingot"}},"result":{"item":"minecraft:crafting_table","count":1}}).id("gnfrontier:crafting_table");
  event.custom({"type":"minecraft:crafting_shaped","pattern":["SSS","SSS","SSS"],"key":{"S":{"item":"gnfrontier:metal_scrap"}},"result":{"item":"gnfrontier:scrap_bundle","count":1}}).id("gnfrontier:scrap_bundle");
  // GN-006: Process bundled scrap through the fan-blasting recipe.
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
  event.custom({"type":"minecraft:crafting_shaped","pattern":["R","R"],"key":{"R":{"item":"gnfrontier:rough_iron_ingot"}},"result":{"item":"create:shaft","count":8}}).id("gnfrontier:shaft");
  event.custom({"type":"minecraft:crafting_shaped","pattern":["R R"," R "],"key":{"R":{"item":"gnfrontier:rough_iron_ingot"}},"result":{"item":"minecraft:bucket","count":1}}).id("gnfrontier:bucket");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"gnfrontier:rough_iron_ingot"},{"item":"create:limestone"}],"result":{"item":"gnfrontier:fluxed_iron","count":1}}).id("gnfrontier:fluxed_iron");
  event.custom({"type":"minecraft:blasting","ingredient":{"item":"gnfrontier:fluxed_iron"},"result":"minecraft:iron_ingot","experience":0.0,"cookingtime":100}).id("gnfrontier:normal_iron_fan");
  event.custom({"type":"minecraft:blasting","ingredient":{"item":"gnfrontier:aluminum_scrap"},"result":"tfmg:aluminum_ingot","experience":0.0,"cookingtime":100}).id("gnfrontier:aluminum_recovery");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"tag":"minecraft:wool"}],"result":{"item":"survival_instinct:cloth","count":4}}).id("gnfrontier:cloth_from_wool");
  event.custom({"type":"minecraft:crafting_shaped","pattern":["C","S"],"key":{"C":{"item":"survival_instinct:cloth"},"S":{"item":"minecraft:stick"}},"result":{"item":"gnfrontier:unlit_torch","count":1}}).id("gnfrontier:unlit_torch");
  event.custom({"type":"gnfrontier:torch_lighting","category":"misc","ingredients":[{"item":"gnfrontier:unlit_torch"},{"item":"minecraft:flint_and_steel"}],"result":{"item":"minecraft:torch","count":4}}).id("gnfrontier:ignite_torches");
  event.custom({"type":"minecraft:crafting_shaped","pattern":["CCC","CSC","CCC"],"key":{"C":{"item":"survival_instinct:cloth"},"S":{"item":"minecraft:string"}},"result":{"item":"gnfrontier:tough_cloth","count":1}}).id("gnfrontier:tough_cloth");
  event.custom({"type":"minecraft:crafting_shaped","pattern":["CCC","PPP"],"key":{"C":{"item":"gnfrontier:tough_cloth"},"P":{"tag":"minecraft:planks"}},"result":{"item":"minecraft:white_bed","count":1}}).id("gnfrontier:white_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:orange_dye"}],"result":{"item":"minecraft:orange_bed","count":1}}).id("gnfrontier:orange_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:magenta_dye"}],"result":{"item":"minecraft:magenta_bed","count":1}}).id("gnfrontier:magenta_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:light_blue_dye"}],"result":{"item":"minecraft:light_blue_bed","count":1}}).id("gnfrontier:light_blue_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:yellow_dye"}],"result":{"item":"minecraft:yellow_bed","count":1}}).id("gnfrontier:yellow_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:lime_dye"}],"result":{"item":"minecraft:lime_bed","count":1}}).id("gnfrontier:lime_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:pink_dye"}],"result":{"item":"minecraft:pink_bed","count":1}}).id("gnfrontier:pink_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:gray_dye"}],"result":{"item":"minecraft:gray_bed","count":1}}).id("gnfrontier:gray_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:light_gray_dye"}],"result":{"item":"minecraft:light_gray_bed","count":1}}).id("gnfrontier:light_gray_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:cyan_dye"}],"result":{"item":"minecraft:cyan_bed","count":1}}).id("gnfrontier:cyan_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:purple_dye"}],"result":{"item":"minecraft:purple_bed","count":1}}).id("gnfrontier:purple_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:blue_dye"}],"result":{"item":"minecraft:blue_bed","count":1}}).id("gnfrontier:blue_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:brown_dye"}],"result":{"item":"minecraft:brown_bed","count":1}}).id("gnfrontier:brown_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:green_dye"}],"result":{"item":"minecraft:green_bed","count":1}}).id("gnfrontier:green_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:red_dye"}],"result":{"item":"minecraft:red_bed","count":1}}).id("gnfrontier:red_bed");
  event.custom({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:white_bed"},{"item":"minecraft:black_dye"}],"result":{"item":"minecraft:black_bed","count":1}}).id("gnfrontier:black_bed");
  // PDA is opened by its key binding; the retired terminal is not craftable.
  event.remove({ output: 'gnfrontier:pda' });
});
