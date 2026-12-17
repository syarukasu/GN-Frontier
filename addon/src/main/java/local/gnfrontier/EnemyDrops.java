package local.gnfrontier;
import java.util.Collection;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.registries.ForgeRegistries;
// GN-016: Only supplement drops for enemies without a managed inventory.
public final class EnemyDrops {
    private static final ResourceLocation CASH = new ResourceLocation("survival_instinct:money");

    // GN-016, GN-030, GN-125: Bandit cash is visible on the ground. Split an existing $10 unit
    // into wallet bills without rerolling the loot chance or paying the same stack from the body.
    static void releaseBanditCash(ServerLevel level, Mob mob, List<ItemStack> carried, Collection<ItemEntity> drops) {
        if (!FactionHostility.BANDIT.equals(ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()))) return;
        var table = level.getServer().getLootData().getLootTable(Frontier.id("entities/bandit_cash"));
        var params = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
        for (int i = NpcInventory.EQUIPMENT.length; i < carried.size(); i++) {
            ItemStack stack = carried.get(i);
            if (stack.isEmpty() || stack.hasTag() || !CASH.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()))) continue;
            while (!stack.isEmpty()) {
                var bills = table.getRandomItems(params);
                if (bills.isEmpty()) break; // Keep the original in storage when the optional table is absent.
                for (var bill : bills) drops.add(new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), bill));
                stack.shrink(1);
            }
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST) public void drops(LivingDropsEvent e) {
        if(e.isCanceled() || !(e.getEntity().level() instanceof ServerLevel l) || !WorldState.get(l).enabled)return;
        if(NpcEquipment.managed(e.getEntity()))return;
        var id=ForgeRegistries.ENTITY_TYPES.getKey(e.getEntity().getType());if(id==null)return;
        // ChaosZ Bandits spawns vanilla Pillagers; it registers no custom entity namespace.
        boolean soldier=id.getNamespace().equals("simpleenemymod") || e.getEntity() instanceof Pillager;
        if(!soldier && !(e.getEntity() instanceof Zombie))return;
        var params=new LootParams.Builder(l).withParameter(LootContextParams.THIS_ENTITY,e.getEntity())
            .withParameter(LootContextParams.ORIGIN,e.getEntity().position()).withParameter(LootContextParams.DAMAGE_SOURCE,e.getSource())
            .withOptionalParameter(LootContextParams.KILLER_ENTITY,e.getSource().getEntity())
            .withOptionalParameter(LootContextParams.DIRECT_KILLER_ENTITY,e.getSource().getDirectEntity()).create(LootContextParamSets.ENTITY);
        var table=l.getServer().getLootData().getLootTable(Frontier.id("entities/"+(soldier?"soldier":"zombie")));
        for(var stack:table.getRandomItems(params))e.getDrops().add(new ItemEntity(l,e.getEntity().getX(),e.getEntity().getY(),e.getEntity().getZ(),stack));
    }
}
