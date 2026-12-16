package local.gnfrontier.client;

import com.google.gson.*;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import java.nio.file.*;
import java.util.*;
import local.gnfrontier.AtmosphereOverrides;
import local.gnfrontier.Frontier;
import net.minecraft.client.*;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.glfw.GLFW;

/** Migrate only untouched V assignments, once per installation. Custom assignments stay intact. */
@Mod.EventBusSubscriber(modid=Frontier.ID,value=Dist.CLIENT)
public final class FrontierKeyBindings {
    private static final String MAP_KEY="gui.xaero_open_map", PDA_KEY="key.campchat.open_chat";
    private record Binding(int code,KeyModifier modifier){}
    private static final Map<String,Binding> REPLACEMENTS=Map.of(
            "key.tacz.melee.desc",new Binding(GLFW.GLFW_KEY_V,KeyModifier.CONTROL),
            "key.tacz.zoom.desc",new Binding(GLFW.GLFW_KEY_V,KeyModifier.ALT),
            "key.superbwarfare.melee",new Binding(GLFW.GLFW_KEY_V,KeyModifier.CONTROL),
            "tfmg.keyinfo.transmission_shift_up",new Binding(GLFW.GLFW_KEY_F10,KeyModifier.NONE),
            "key.ad_astra.toggle_suit_flight",new Binding(GLFW.GLFW_KEY_F10,KeyModifier.CONTROL),
            "key.hbm_m.power_armor_dash",new Binding(GLFW.GLFW_KEY_F10,KeyModifier.ALT),
            "key.anomalyzone.toggle_detector_mode",new Binding(GLFW.GLFW_KEY_F10,KeyModifier.SHIFT));
    @SubscribeEvent public static void login(ClientPlayerNetworkEvent.LoggingIn e){Minecraft.getInstance().execute(FrontierKeyBindings::migrate);}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        AtmosphereOverrides.resetClient();
        PdaScreen.reset();
    }

    private static void migrate() {
        Path config = FMLPaths.CONFIGDIR.get();
        Path marker = config.resolve("gnfrontier-keybinds-v2.json");
        if (!Files.exists(marker)) {
            var changes = new JsonObject();
            if (!Files.exists(config.resolve("gnfrontier-keybinds-v1.json"))) migrateOriginalBindings(changes);
            migrateKick(changes);
            if (changes.size() > 0) {
                KeyMapping.resetMapping();
                Minecraft.getInstance().options.save();
            }
            try { Files.writeString(marker, new GsonBuilder().setPrettyPrinting().create().toJson(changes) + "\n"); }
            catch (java.io.IOException error) { LogUtils.getLogger().warn("GN Frontier: could not record key migration", error); }
        }
        bindPdaToMapKey();
    }

    private static void migrateOriginalBindings(JsonObject changes) {
        for(KeyMapping key:Minecraft.getInstance().options.keyMappings){
            Binding replacement=REPLACEMENTS.get(key.getName());
            if(replacement==null||key.getKey().getValue()!=GLFW.GLFW_KEY_V||key.getKeyModifier()!=KeyModifier.NONE)continue;
            key.setKeyModifierAndCode(replacement.modifier,InputConstants.Type.KEYSYM.getOrCreate(replacement.code));
            changes.addProperty(key.getName(),key.saveString());
        }
    }

    // GN-027, GN-036, GN-106: Keep a player's old binding and separate untouched Kick! / depth hold defaults.
    private static void migrateKick(JsonObject changes) {
        KeyMapping kick = binding("key.melee_attack.kick"), depth = binding("key.deepdiving.depth_hold");
        if (kick == null || !kick.isDefault()) return;
        Path file = FMLPaths.GAMEDIR.get().resolve("options.txt");
        if (Files.isRegularFile(file)) {
            String old = "key_key.gnfrontier.kick:";
            try {
                var lines = Files.readAllLines(file);
                if (lines.stream().noneMatch(line -> line.startsWith("key_" + kick.getName() + ":"))) {
                    for (String line : lines) {
                        if (!line.startsWith(old)) continue;
                        var key = line.substring(old.length()).split(":", 2);
                        var modifier = key.length == 2 ? KeyModifier.valueFromString(key[1]) : KeyModifier.NONE;
                        kick.setKeyModifierAndCode(modifier, InputConstants.getKey(key[0]));
                        if (!kick.isDefault()) changes.addProperty(kick.getName(), kick.saveString());
                        break;
                    }
                }
            } catch (java.io.IOException | IllegalArgumentException error) {
                LogUtils.getLogger().warn("GN Frontier: could not read the old kick key", error);
            }
        }
        if (depth == null || !depth.isDefault() || !kick.isDefault() || !kick.getKey().equals(depth.getKey())) return;
        var period = InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_PERIOD);
        for (var other : Minecraft.getInstance().options.keyMappings)
            if (other.getKey().equals(period) && other.getKeyModifier() == KeyModifier.NONE) return;
        depth.setKeyModifierAndCode(KeyModifier.NONE, period);
        changes.addProperty(depth.getName(), depth.saveString());
    }

    // GN-107: Use the map key to open the PDA with its integrated map.
    private static void bindPdaToMapKey() {
        var options = Minecraft.getInstance().options;
        KeyMapping map = binding(MAP_KEY), pda = binding(PDA_KEY);
        if (pda == null) return;
        boolean oldPdaDefault = usesOldPdaDefault(pda);
        boolean mapAssigned = map != null && !map.isUnbound();
        if (!oldPdaDefault && !mapAssigned) return;
        if (oldPdaDefault || mapAssigned && pda.isDefault()) {
            var key = mapAssigned ? map.getKey() : InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_M);
            pda.setKeyModifierAndCode(mapAssigned ? map.getKeyModifier() : KeyModifier.NONE, key);
        }
        if (mapAssigned) map.setKeyModifierAndCode(KeyModifier.NONE, InputConstants.UNKNOWN);
        KeyMapping.resetMapping();
        options.save();
    }

    // GN-060, GN-107: Preview the same binding that will open the PDA on login.
    public static Component pdaGuideKey() {
        KeyMapping pda = binding(PDA_KEY), map = binding(MAP_KEY);
        if (pda == null || pda.isUnbound()) return Component.translatable("gui.gnfrontier.guide.pda_key_unbound");
        if (map != null && !map.isUnbound() && (pda.isDefault() || usesOldPdaDefault(pda)))
            return Component.translatable("gui.gnfrontier.guide.pda_key",map.getTranslatedKeyMessage());
        var label = usesOldPdaDefault(pda) ? InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_M).getDisplayName() : pda.getTranslatedKeyMessage();
        return Component.translatable("gui.gnfrontier.guide.pda_key",label);
    }

    private static KeyMapping binding(String name) {
        for (KeyMapping mapping : Minecraft.getInstance().options.keyMappings)
            if (mapping.getName().equals(name)) return mapping;
        return null;
    }

    private static boolean usesOldPdaDefault(KeyMapping pda) {
        return pda.getKey().getValue() == GLFW.GLFW_KEY_INSERT && pda.getKeyModifier() == KeyModifier.NONE;
    }
}
