// GN-001: Vanilla tools and armor are scavenged, including smithing and modded outputs.
ServerEvents.recipes(event => {
  const metals = ['iron', 'golden', 'diamond', 'netherite'];
  const removeGear = (materials, pieces) => {
    materials.forEach(material => {
      pieces.forEach(piece => event.remove({ output: 'minecraft:' + material + '_' + piece }));
    });
  };
  removeGear(['wooden', 'stone'].concat(metals), ['pickaxe', 'axe', 'shovel', 'hoe', 'sword']);
  removeGear(['leather', 'chainmail'].concat(metals), ['helmet', 'chestplate', 'leggings', 'boots']);
  event.remove({ output: 'minecraft:turtle_helmet' });
});
