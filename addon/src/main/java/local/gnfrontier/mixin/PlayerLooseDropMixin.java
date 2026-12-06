package local.gnfrontier.mixin;

import local.gnfrontier.DeathRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class PlayerLooseDropMixin {
    // GN-025: Capture both hotbar tosses and drops from inventory screens.
    @Inject(method = "m_7197_", at = @At("RETURN"), remap = false)
    private void gnfrontier$recordLooseDrop(ItemStack stack, boolean randomMotion, boolean recordStats,
                                            CallbackInfoReturnable<ItemEntity> callback) {
        DeathRules.markLooseDrop((ServerPlayer) (Object) this, callback.getReturnValue());
    }
}
