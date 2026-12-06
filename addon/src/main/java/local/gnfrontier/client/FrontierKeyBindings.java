package local.gnfrontier.client;

import com.google.gson.*;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import java.nio.file.*;
import java.util.*;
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
    private static void migrate(){
        bindPdaToMapKey();
        Path marker=FMLPaths.CONFIGDIR.get().resolve("gnfrontier-keybinds-v1.json");if(Files.exists(marker))return;
        var mc=Minecraft.getInstance();var changes=new JsonObject();
        for(KeyMapping key:mc.options.keyMappings){
            Binding replacement=REPLACEMENTS.get(key.getName());
            if(replacement==null||key.getKey().getValue()!=GLFW.GLFW_KEY_V||key.getKeyModifier()!=KeyModifier.NONE)continue;
            key.setKeyModifierAndCode(replacement.modifier,InputConstants.Type.KEYSYM.getOrCreate(replacement.code));
            changes.addProperty(key.getName(),key.saveString());
        }
        KeyMapping.resetMapping();if(changes.size()>0)mc.options.save();
        try{Files.writeString(marker,new GsonBuilder().setPrettyPrinting().create().toJson(changes)+"\n");}
        catch(java.io.IOException error){LogUtils.getLogger().warn("GN Frontier: could not record key migration",error);}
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
