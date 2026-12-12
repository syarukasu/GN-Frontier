package local.gnfrontier.mixin;

import local.gnfrontier.CityContents;
import local.gnfrontier.PrototypeConfig;
import local.gnfrontier.WorldState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// GN-123: A quota belongs to the generated block, independent of nearby mobs or other spawners.
@Mixin(value = BaseSpawner.class, remap = false)
public abstract class MallSpawnerMixin {
    @Shadow private SpawnData f_45444_; // nextSpawnData

    @Unique
    private BlockEntity gnfrontier$mallSpawner() {
        if (f_45444_ == null || !CityContents.BANDIT_ID.equals(f_45444_.getEntityToSpawn().getString("id"))) return null;
        var block = ((BaseSpawner) (Object) this).getSpawnerBlockEntity();
        return block != null && block.getPersistentData().getBoolean(CityContents.INFANTRY) ? block : null;
    }

    @Inject(method = "m_151311_", at = @At("HEAD"), cancellable = true)
    private void gnfrontier$rest(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        var block = gnfrontier$mallSpawner();
        if (block != null && (!WorldState.get(level).enabled
                || level.getGameTime() < block.getPersistentData().getLong("gnfrontier_mall_ready"))) ci.cancel();
    }

    // Vanilla emits the spawner event only after successfully adding the mob to the level.
    @Inject(method = "m_151311_", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/server/level/ServerLevel;m_46796_(ILnet/minecraft/core/BlockPos;I)V"))
    private void gnfrontier$countSpawn(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        var block = gnfrontier$mallSpawner();
        if (block == null) return;
        var data = block.getPersistentData();
        int count = data.getInt("gnfrontier_mall_count") + 1;
        if (count >= PrototypeConfig.MALL_INFANTRY_LIMIT.get()) {
            count = 0;
            data.putLong("gnfrontier_mall_ready", level.getGameTime() + PrototypeConfig.MALL_INFANTRY_COOLDOWN.get());
        }
        data.putInt("gnfrontier_mall_count", count);
        block.setChanged();
    }
}
