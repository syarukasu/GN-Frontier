package local.gnfrontier.core;

import java.nio.file.*;
import java.lang.reflect.*;
import cpw.mods.jarhandling.SecureJar;
import com.google.gson.*;

public final class IntegrationVerification {
    public static void main(String[] args) throws Exception {
        Class<?> contextClass = Class.forName("dev.latvian.mods.rhino.Context");
        Class<?> scriptable = Class.forName("dev.latvian.mods.rhino.Scriptable");
        Object context = contextClass.getMethod("enter").invoke(null);
        Object scope = contextClass.getMethod("initStandardObjects").invoke(context);
        Method evaluate = contextClass.getMethod("evaluateString", scriptable, String.class, String.class, int.class, Object.class);
        // GN-082: Execute the current scripts in the pinned Rhino engine, including the KubeJS helpers.
        String harness = """
                var added = [], removed = [];
                var Platform = {isLoaded: function(name){return true;}};
                function register(result){return {id:function(id){added.push({id:id, recipe:result});}};}
                var ServerEvents = {recipes: function(callback) { callback({
                    remove:function(f){removed.push(f);}, custom:register, shaped:register, shapeless:register
                });}};
                """;
        evaluate.invoke(context, scope, harness, "verification-harness", 1, null);
        try (var scripts = Files.list(Path.of(args[0]))) {
            for (Path script : scripts.filter(f -> f.toString().endsWith(".js")).sorted().toList()) {
                evaluate.invoke(context, scope, Files.readString(script), script.getFileName().toString(), 1, null);
            }
        }
        String json = evaluate.invoke(context, scope, "JSON.stringify({added:added, removed:removed})", "verification-result", 1, null).toString();
        JsonObject result = JsonParser.parseString(json).getAsJsonObject();
        var ids = new java.util.HashSet<String>();
        for (var row : result.getAsJsonArray("added")) {
            String id = row.getAsJsonObject().get("id").getAsString();
            if (!ids.add(id) || id.equals("gnfrontier:pda")) throw new AssertionError(id);
        }
        if (!ids.containsAll(java.util.Set.of("gnfrontier:white_bed","gnfrontier:rough_iron_fan","gnfrontier:basic_wallet",
                "gnfrontier:press_waste_battery","gnfrontier:mix_casein_adhesive","gnfrontier:power_belt_mode")))
            throw new AssertionError("Incomplete recipe chain");
        System.out.println("GN_RHINO_PASS recipes="+ids.size()+" removes="+result.getAsJsonArray("removed").size()+" eventAdapter=mock");
        var profile = new mcjty.lostcities.config.LostCityProfile("gn_azzz15flat_nature", Files.readString(Path.of(args[1])));
        if (!profile.getWorldStyle().equals("gnfrontier:ruined_city") || profile.CITY_MINRADIUS != 1500
                || profile.CITY_MAXRADIUS != 2000 || Math.abs(profile.CITY_CHANCE-.000125) > 1e-12
                || profile.BUILDING_MAXFLOORS != 31 || !profile.GENERATE_LOOT || !profile.GENERATE_SPAWNERS)
            throw new AssertionError("Profile ignored supplied values");
        System.out.println("GN_LOSTCITIES_PROFILE_PASS parser=installed-7.5.7 worldGenerated=false");
        SecureJar jar = SecureJar.from(Path.of(args[2]));
        if (!jar.getPackages().contains("local.gnfrontier") || !Files.isRegularFile(jar.getPath("META-INF/mods.toml"))) throw new AssertionError("Invalid loader-facing JAR structure");
        System.out.println("GN_SECUREJAR_PASS name=" + jar.name() + " packages=" + jar.getPackages().size());
        // GN-012, GN-120: Read NBT from the released loot definitions themselves.
        JsonArray nbtVariants = new JsonArray();
        for (String folder : java.util.List.of("src/main/resources/data", "../overlay/kubejs/data")) {
            try (var data = Files.walk(Path.of(folder))) {
                for (var file : data.filter(f -> f.toString().replace(java.io.File.separatorChar, '/').contains("/loot_tables/") && f.toString().endsWith(".json")).toList()) {
                    collectTags(JsonParser.parseString(Files.readString(file)), nbtVariants);
                }
            }
        }
        if (nbtVariants.isEmpty()) throw new AssertionError("No NBT item drops found");
        for (JsonElement element : nbtVariants) {
            var tag = net.minecraft.nbt.TagParser.parseTag(element.getAsString());
            if (tag.isEmpty()) throw new AssertionError("Empty loot variant NBT");
            if (tag.contains("GunId")) {
                if (tag.getBoolean("HasBulletInBarrel") || tag.getInt("GunCurrentAmmoCount") != 0) throw new AssertionError("Unplanned preloaded gun");
                if (!java.util.Set.of("SEMI", "AUTO").contains(tag.getString("GunFireMode"))) throw new AssertionError("Invalid gun fire mode");
            }
        }
        System.out.println("GN_LOOT_NBT_PASS variants=" + nbtVariants.size() + " parser=Minecraft-TagParser runtimeContainerTest=false");
    }

    private static void collectTags(JsonElement node, JsonArray tags) {
        if (node.isJsonArray()) node.getAsJsonArray().forEach(child -> collectTags(child, tags));
        if (!node.isJsonObject()) return;
        var obj = node.getAsJsonObject();
        if (obj.has("function") && obj.get("function").getAsString().equals("minecraft:set_nbt")) tags.add(obj.get("tag"));
        for (var e : obj.entrySet()) collectTags(e.getValue(), tags);
    }
}
