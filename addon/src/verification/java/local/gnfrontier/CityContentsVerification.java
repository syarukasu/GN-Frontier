package local.gnfrontier;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import mcjty.lostcities.worldgen.lost.cityassets.Condition;
import mcjty.lostcities.worldgen.lost.cityassets.ConditionContext;
import mcjty.lostcities.worldgen.lost.cityassets.Palette;
import mcjty.lostcities.worldgen.lost.regassets.ConditionRE;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

/** GN-115, GN-119, GN-123: Check routing, data preservation and the real Lost Cities condition codec. */
public final class CityContentsVerification {
    private static Condition read(Path file) throws Exception {
        try (var reader = Files.newBufferedReader(file)) {
            return new Condition(ConditionRE.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).result().orElseThrow());
        }
    }

    private static void distribution(Condition condition, String part, Map<String, Integer> expected) {
        var context = new ConditionContext(1, 1, 2, 6, part, "<none>", "bigmall_4_2", null) {
            public boolean isSphere() { return false; }
            public ResourceLocation getBiome() { return null; }
        };
        Map<String, Integer> results = new HashMap<>();
        // Sample every interval midpoint so all four ratios are exact and reproducible.
        float[] value = {0};
        var random = (RandomSource) Proxy.newProxyInstance(RandomSource.class.getClassLoader(),
                new Class<?>[]{RandomSource.class}, (proxy, method, args) -> value[0]);
        for (int i = 0; i < 4200; i++) {
            value[0] = (i + .5f) / 4200;
            results.merge(condition.getRandomValue(random, context), 1, Integer::sum);
        }
        if (!results.equals(expected)) throw new AssertionError(part + " " + results);
    }

    private static Palette.Info entry(String tag) throws Exception {
        return new Palette.Info(null, null, false, TagParser.parseTag(tag));
    }

    public static void main(String[] args) throws Exception {
        var path = Path.of(args[0]);
        var kitchen = read(path.resolve("lostcities/lostcities/conditions/bigbuildingsloot.json"));
        var mall = read(path.resolve("gnfrontier/lostcities/conditions/gn119_mall.json"));
        String base = "chaoszpack_lc_loot:chests/bigbuildings", ammo = "chaoszpack_lc_loot:chests/ammo";
        distribution(kitchen, "bigmall_4_2_3", Map.of(base, 1800, ammo, 300, "gnfrontier:chests/gn119_mall_kitchen", 2100));
        distribution(kitchen, "bigmall_4_3_3", Map.of(base, 3600, ammo, 600));
        distribution(mall, "bigmall_4_2_2", Map.of("gnfrontier:chests/gn119_mall_barrel", 1050, "gnfrontier:chests/residential", 3150));
        distribution(mall, "bigmall_4_3_3", Map.of("gnfrontier:chests/gn119_mall_upper", 2800, "gnfrontier:chests/drawer", 1400));

        var barrel = entry("{id:'minecraft:barrel',Items:[]}");
        var drawer = entry("{id:'refurbished_furniture:kitchen_drawer'}");
        assert "gnfrontier:gn119_mall".equals(CityContents.assign(barrel, '头', "bigmall_4_2_2", true, true, true).loot());
        assert "gnfrontier:gn119_mall".equals(CityContents.assign(drawer, '商', "bigmall_4_3_3", true, true, true).loot());
        assert CityContents.assign(drawer, '计', "bigmall_4_3_3", true, true, true) == drawer;
        assert CityContents.assign(barrel, '头', "bigmall_4_2_3", true, true, true) == barrel;
        assert CityContents.assign(barrel, '头', "bigmall_4_2_2", false, true, true) == barrel;
        for (String existing : new String[]{"LootTable:'example:chest'", "Items:[{id:'minecraft:apple'}]"}) {
            var filled = entry("{id:'minecraft:barrel'," + existing + "}");
            assert CityContents.assign(filled, '头', "bigmall_4_2_2", true, true, true) == filled;
        }
        var original = entry("{id:'minecraft:mob_spawner',SpawnData:{entity:{}},SpawnCount:4s,ForgeData:{old:1b}}");
        var soldier = CityContents.assign(original, 'ђ', "bigmall_4_2_2", true, true, true).tag();
        assert soldier.getCompound("ForgeData").getBoolean(CityContents.INFANTRY);
        assert soldier.getCompound("ForgeData").getBoolean("old") && soldier.getShort("SpawnCount") == 1;
        assert CityContents.BANDIT_ID.equals(soldier.getCompound("SpawnData").getCompound("entity").getString("id"));
        assert original.tag().getShort("SpawnCount") == 4 && original.tag().getCompound("SpawnData").getCompound("entity").isEmpty();
        var hospital = CityContents.assign(original, '串', "gianthospital_2_1_3", true, true, false).tag();
        assert "minecraft:blaze".equals(hospital.getCompound("SpawnData").getCompound("entity").getString("id"));
        assert !hospital.getCompound("ForgeData").getBoolean(CityContents.INFANTRY);
        assert CityContents.assign(original, 'ђ', "bigmall_4_2_1", true, true, true) == original;
        assert CityContents.assign(original, 'ђ', "bigmall_4_2_3", true, false, true) == original;
        assert CityContents.assign(original, 'ђ', "bigmall_4_2_3", true, true, false) == original;
        assert CityContents.assign(original, 'ђ', "bigmall_4_2_3_parts2", true, true, true) == original;
        var occupied = entry("{id:'minecraft:mob_spawner',SpawnData:{entity:{id:'minecraft:pig'}}}");
        assert CityContents.assign(occupied, 'ђ', "bigmall_4_2_3", true, true, true) == occupied;
        System.out.println("CITY_CONTENTS_OK samples=16800 control=other_parts,existing_contents,disabled,basement,hospital");
    }
}
