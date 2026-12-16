package local.gnfrontier;

import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.api.item.gun.FireMode;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Source-video goods retain their native gun/melee identifiers throughout a transaction. */
@Mod.EventBusSubscriber(modid = Frontier.ID)
public final class MarketGoods {
    private static final String FRENCH_NAIL = "gwg:french_nail";
    private static final ResourceLocation MELEE = new ResourceLocation("lrtactical", "melee");
    private static final AttributeModifier FRENCH_NAIL_DAMAGE = new AttributeModifier(
            UUID.fromString("8918d65e-364d-45fe-92c0-599aa71f894a"), "GN Frontier French nail damage",
            10.0, AttributeModifier.Operation.ADDITION);

    private MarketGoods(){}
    public static ItemStack stack(String offer,String item){
        // GN-032, GN-099: Use the same item identity as existing residential salvage.
        if (offer.equals("ammo_medium")) {
            ItemStack stack = new ItemStack(TradeService.item(item));
            stack.getOrCreateTag().putString("AmmoId", "hamster:medium_ammo");
            return stack;
        }
        if(offer.equals("market_milk")){
            var stack=new ItemStack(TradeService.item(item));stack.getOrCreateTag().putString("ConsumableId","lrtactical:condensed_milk");return stack;
        }
        if(offer.equals("market_makarov"))return GunItemBuilder.create().setId(new ResourceLocation("hamster:makarov"))
                .setCount(1).setAmmoCount(0).setFireMode(FireMode.SEMI).build();
        if(offer.equals("market_dagger")||offer.equals("market_french_nail")){
            var stack=new ItemStack(TradeService.item(item));
            stack.getOrCreateTag().putString("MeleeWeaponId",offer.equals("market_dagger")?"lrtactical:dagger":FRENCH_NAIL);
            return stack;
        }
        return VehicleMarket.stack(offer,item);
    }

    // GN-124 (Part 5 0:34): Raise the original weapon's 8-point modifier to 18 without changing its combat data.
    @SubscribeEvent
    public static void frenchNailDamage(ItemAttributeModifierEvent event) {
        if (event.getSlotType() != EquipmentSlot.MAINHAND) return;
        ItemStack stack = event.getItemStack();
        var tag = stack.getTag();
        if (tag != null && FRENCH_NAIL.equals(tag.getString("MeleeWeaponId"))
                && MELEE.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()))) {
            event.addModifier(Attributes.ATTACK_DAMAGE, FRENCH_NAIL_DAMAGE);
        }
    }
}
