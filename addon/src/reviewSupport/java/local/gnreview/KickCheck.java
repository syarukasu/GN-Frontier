package local.gnreview;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import me.pirot.melee_attack.client.KickClientHandler;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

// GN-027, GN-106: Use the installed mod's input, packet and animation in both review clients.
public final class KickCheck {
    static final String KEY = "key.melee_attack.kick";
    private final KeyMapping key;
    private final Path output;
    private int ticks;

    private KickCheck(KeyMapping key, Path output) {
        this.key = key;
        this.output = output;
    }

    static void start(Path output) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || KickClientHandler.isCooldownActive())
            throw new IllegalStateException("Wait for an active HUD and a ready kick");
        if (Files.exists(output)) throw new IllegalStateException("Fresh image required");
        var key = Arrays.stream(mc.options.keyMappings).filter(k -> KEY.equals(k.getName())).findFirst().orElseThrow();
        if (key.isUnbound()) throw new IllegalStateException("Kick! has no binding");
        MinecraftForge.EVENT_BUS.register(new KickCheck(key, output));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (++ticks == 1) {
            KeyMapping.set(key.getKey(), true);
            KeyMapping.click(key.getKey());
        } else if (ticks == 3) {
            KeyMapping.set(key.getKey(), false);
        } else if (ticks > 60) {
            MinecraftForge.EVENT_BUS.unregister(this);
            throw new AssertionError("Kick! did not render a normal kick");
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void render(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ticks < 3 || !KickClientHandler.isKicking()
                || KickClientHandler.getKickProgress(event.renderTickTime) < .4f) return;
        MinecraftForge.EVENT_BUS.unregister(this);
        try (var image = Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget())) {
            image.writeToFile(output);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }
}
