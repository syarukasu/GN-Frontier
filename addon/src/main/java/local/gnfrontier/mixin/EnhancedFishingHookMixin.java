package local.gnfrontier.mixin;

import local.gnfrontier.DeathRules;
import local.gnfrontier.EnhancedAiCompat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// GN-026, GN-071: Respect spawn protection during fishing-rod attacks.
@Pseudo
@Mixin(targets="insane96mcp.enhancedai.modules.mobs.fisher.FishingHook",remap=false)
public abstract class EnhancedFishingHookMixin {
    @Shadow private Entity hookedIn;

    // GN-025, GN-026 (Part 3 2:08): Enhanced AI creates hand drops without calling ServerPlayer.drop.
    @ModifyArg(method = "retrieve", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;m_7967_(Lnet/minecraft/world/entity/Entity;)Z"),
            index = 0, require = 1)
    private Entity gn$trackLostStack(Entity entity) {
        if (hookedIn instanceof ServerPlayer player && entity instanceof ItemEntity drop)
            DeathRules.markLooseDrop(player, drop);
        return entity;
    }

    @Inject(method="retrieve",at=@At("HEAD"),cancellable=true)
    private void gn$protectedRetrieve(boolean inventoryHook,CallbackInfo callback){
        // Recheck at retrieval: protection may begin after the projectile was cast.
        if(EnhancedAiCompat.protectedTarget(hookedIn)){
            ((Entity)(Object)this).discard();
            callback.cancel();
        }
    }
}
