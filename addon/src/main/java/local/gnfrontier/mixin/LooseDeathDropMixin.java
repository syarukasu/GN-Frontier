package local.gnfrontier.mixin;

import java.util.Objects;
import local.gnfrontier.DeathRules;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class LooseDeathDropMixin {
    // GN-025: Preserve ownership when adjacent ground stacks have different origins.
    @Inject(method = "m_32015_", at = @At("HEAD"), cancellable = true, remap = false)
    private void gnfrontier$keepDifferentOwnersSeparate(ItemEntity other, CallbackInfo callback) {
        ItemEntity item = (ItemEntity) (Object) this;
        if (!Objects.equals(DeathRules.looseDropOwner(item), DeathRules.looseDropOwner(other))) {
            callback.cancel();
        }
    }
}
