package local.gnfrontier;

import mcjty.lostcities.worldgen.lost.cityassets.Palette;
import net.minecraft.nbt.Tag;

/** Only the selected ChaosZPack entries change. Palette objects are shared between generated chunks. */
public final class CityContents {
    public static final String BANDIT_ID = "tacz_bandits:bandit";
    public static final String INFANTRY = "gnfrontier_mall_infantry";

    private CityContents() {}

    public static Palette.Info assign(Palette.Info entry, char symbol, String name,
                                      boolean loot, boolean spawners, boolean bandits) {
        if (entry == null || entry.tag() == null
                || (entry.mobId() != null && !entry.mobId().isEmpty())
                || (entry.loot() != null && !entry.loot().isEmpty())) return entry;

        var original = entry.tag();
        // GN-119: The ground-floor barrel row and upstairs drawers under the microwave.
        // Let Lost Cities apply its normal empty-container chance and the pack's loot conditions.
        if (loot && (symbol == '头' || symbol == '商')
                && !original.contains("LootTable") && original.getList("Items", Tag.TAG_COMPOUND).isEmpty()) {
            String id = original.getString("id");
            if ((symbol == '头' && "minecraft:barrel".equals(id) && "bigmall_4_2_2".equals(name))
                    || (symbol == '商' && "refurbished_furniture:kitchen_drawer".equals(id) && "bigmall_4_3_3".equals(name))) {
                return new Palette.Info(entry.mobId(), "gnfrontier:gn119_mall", entry.isTorch(), original);
            }
        }

        if (!spawners || (symbol != '串' && symbol != 'ђ')
                || !"minecraft:mob_spawner".equals(original.getString("id"))
                || !original.getCompound("SpawnData").contains("entity", Tag.TAG_COMPOUND)
                || !original.getCompound("SpawnData").getCompound("entity").isEmpty()
                || !original.getList("SpawnPotentials", Tag.TAG_COMPOUND).isEmpty()) return entry;

        // GN-115: Hospital Lab Room 4A. GN-123, GN-125: Only the two above-ground mall floors.
        boolean hospital = symbol == '串' && "gianthospital_2_1_3".equals(name);
        boolean mall = symbol == 'ђ' && name.startsWith("bigmall_") && (name.endsWith("_2") || name.endsWith("_3"))
                && bandits;
        if (!hospital && !mall) return entry;

        var tag = original.copy();
        tag.getCompound("SpawnData").getCompound("entity").putString("id",
                mall ? BANDIT_ID : "minecraft:blaze");
        tag.putShort("SpawnCount", (short) 1);
        if (mall) {
            var data = tag.getCompound("ForgeData");
            data.putBoolean(INFANTRY, true);
            tag.put("ForgeData", data);
        }
        return new Palette.Info(entry.mobId(), entry.loot(), entry.isTorch(), tag);
    }
}
