// Vanilla material tools are exploration loot, not a crafting progression.
// This also removes smithing/other-mod recipes that output the same equipment.
// GN-001: Remove craftable vanilla tools from the scavenging progression.
ServerEvents.recipes(event => {
  ['iron', 'golden', 'diamond', 'netherite'].forEach(material => {
    ['pickaxe', 'axe', 'shovel', 'hoe', 'sword'].forEach(tool => {
      event.remove({ output: 'minecraft:' + material + '_' + tool });
    });
  });
});
