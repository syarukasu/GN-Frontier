package local.gnfrontier.mixin;

import local.gnfrontier.Gameplay;
import local.gnfrontier.Hypoxia;
import local.gnfrontier.WorldState;
import me.pirot.melee_attack.Config;
import me.pirot.melee_attack.KickType;
import me.pirot.melee_attack.server.ServerKickHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.ForgeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// GN-022, GN-027, GN-036, GN-106: Keep shelter and player restrictions at Kick!'s block boundary.
@Mixin(value = ServerKickHandler.class, remap = false)
public abstract class KickProtectionMixin {
    @Inject(method = "handleBlockKick", at = @At("HEAD"), cancellable = true, require = 1)
    private static void gn$protect(ServerPlayer player, ServerLevel level, BlockPos pos, Direction face,
                                   KickType type, CallbackInfo ci) {
        if (!player.mayBuild() || player.isSpectator() || !level.mayInteract(player, pos)
                || Hypoxia.down(player) || !WorldState.get(level).enabled || Gameplay.protectedAt(level, pos)) {
            ci.cancel();
            return;
        }
        // Kick! destroys blocks directly. Give Forge protection handlers their normal veto.
        var state = level.getBlockState(pos);
        boolean breaks = Config.kickBreaksGlass && (state.is(Blocks.GLASS) || state.is(Blocks.GLASS_PANE))
                || Config.kickBreaksWoodenDoors && (state.is(BlockTags.WOODEN_TRAPDOORS) || state.is(BlockTags.WOODEN_DOORS));
        if (breaks && ForgeHooks.onBlockBreakEvent(level, player.gameMode.getGameModeForPlayer(), player, pos) == -1)
            ci.cancel();
    }
}
