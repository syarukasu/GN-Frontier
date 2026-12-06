package local.gnfrontier.mixin;

import java.util.Locale;
import net.minecraft.client.resources.language.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// GN-114: Translate the original Mining Farms screen labels.
@Pseudo
@Mixin(targets = "acessor.miningfarms.client.FarmScreen", remap = false)
public abstract class MiningFarmJapaneseMixin {
    @ModifyVariable(method = {
            "line(Lnet/minecraft/client/gui/GuiGraphics;ILjava/lang/String;Ljava/lang/String;III)V",
            "buffer(Lnet/minecraft/client/gui/GuiGraphics;ILjava/lang/String;III)V"
    }, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private String gnfrontier$label(String text) {
        return gnfrontier$translate(text);
    }

    @ModifyVariable(method = "line(Lnet/minecraft/client/gui/GuiGraphics;ILjava/lang/String;Ljava/lang/String;III)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private String gnfrontier$value(String text) {
        return gnfrontier$translate(text);
    }

    @Inject(method = "statusTag", at = @At("RETURN"), cancellable = true)
    private void gnfrontier$status(CallbackInfoReturnable<String> result) {
        result.setReturnValue(gnfrontier$translate(result.getReturnValue()));
    }

    @org.spongepowered.asm.mixin.Unique
    private static String gnfrontier$translate(String text) {
        String key = "screen.miningfarms.gnfrontier." + text.toLowerCase(Locale.ROOT);
        return I18n.exists(key) ? I18n.get(key) : text;
    }
}
