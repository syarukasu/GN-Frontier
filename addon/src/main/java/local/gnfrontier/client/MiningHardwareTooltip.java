package local.gnfrontier.client;

import java.math.BigDecimal;
import local.gnfrontier.Frontier;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.LiteralContents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

// GN-114: Localize Mining Farms hardware tooltips and display the speed multiplier as a decimal.
@Mod.EventBusSubscriber(modid = Frontier.ID, value = Dist.CLIENT)
public final class MiningHardwareTooltip {
    private MiningHardwareTooltip() {}

    @SubscribeEvent
    public static void localize(ItemTooltipEvent event) {
        var id = ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem());
        if (id == null || !id.getNamespace().equals("miningfarms")) return;

        var lines = event.getToolTip().listIterator();
        while (lines.hasNext()) {
            Component line = lines.next();
            if (!(line.getContents() instanceof LiteralContents label) || line.getSiblings().size() != 1) continue;
            String key = switch (label.text().stripTrailing()) {
                case "Speed" -> "speed";
                case "Yield" -> "yield";
                case "Power" -> "power";
                case "Cooling" -> "cooling";
                default -> "";
            };
            if (key.isEmpty()) continue;

            Component value = line.getSiblings().get(0);
            var number = value.getString();
            if (key.equals("speed") && number.matches("[+-]?[0-9]+(?:\\.[0-9]+)?%")) {
                // Mining Farms 1.0.2 renders this multiplier as a percentage.
                var multiplier = new BigDecimal(number.substring(0, number.length() - 1)).movePointLeft(2);
                value = Component.literal(multiplier.setScale(Math.max(2, multiplier.scale())).toPlainString())
                        .setStyle(value.getStyle());
            } else if (number.equals("none")) {
                value = Component.translatable("tooltip.gnfrontier.mining_hardware.none").setStyle(value.getStyle());
            }
            lines.set(Component.translatable("tooltip.gnfrontier.mining_hardware." + key, value)
                    .setStyle(line.getStyle()));
        }
    }
}
