package local.gnfrontier;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import local.gnfrontier.core.Economy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

// GN-030: Use the equipped Jack's Economy wallet as part of a PDA purchase.
public final class PdaWallet {
    record Equipped(IDynamicStackHandler slots, ItemStack stack, BigDecimal balance) {
        long wholeDollars() {
            return balance.min(BigDecimal.valueOf(Economy.MAX_MONEY)).setScale(0, RoundingMode.DOWN).longValueExact();
        }

        ItemStack afterDebit(long dollars) {
            ItemStack result = stack.copy();
            // GN-030: Jack's Economy takes the wallet stack as the first argument of its static setter.
            invoke(Api.SET, null, result, balance.subtract(BigDecimal.valueOf(dollars)));
            return result;
        }

        void commitDebit(ItemStack updated) {
            try {
                slots.setStackInSlot(0, updated);
            } catch (RuntimeException failure) {
                slots.setStackInSlot(0, stack);
                throw failure;
            }
        }
    }

    private PdaWallet() {}

    static Equipped equipped(ServerPlayer player) {
        if (!ModList.get().isLoaded("jackseconomy")) return null;
        var curios = CuriosApi.getCuriosInventory(player).resolve().orElse(null);
        if (curios == null) return null;
        var wallet = curios.getCurios().get("wallet");
        if (wallet == null || wallet.getStacks().getSlots() == 0) return null;
        IDynamicStackHandler slots = wallet.getStacks();
        ItemStack stack = slots.getStackInSlot(0);
        if (stack.isEmpty() || !Api.TYPE.isInstance(stack.getItem())) return null;
        if ((boolean) invoke(Api.DISABLED, stack.getItem())) return null;
        BigDecimal balance = ((BigDecimal) invoke(Api.GET, null, stack)).max(BigDecimal.ZERO);
        return new Equipped(slots, stack, balance);
    }

    private static Object invoke(Method method, Object target, Object... arguments) {
        try {
            return method.invoke(target, arguments);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Jack's Economy wallet API changed", failure);
        }
    }

    private static final class Api {
        static final Class<?> TYPE;
        static final Method GET, SET, DISABLED;
        static {
            try {
                TYPE = Class.forName("me.khajiitos.jackseconomy.item.WalletItem");
                GET = TYPE.getMethod("getBalance", ItemStack.class);
                SET = TYPE.getMethod("setBalance", ItemStack.class, BigDecimal.class);
                DISABLED = TYPE.getMethod("isDisabled");
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Jack's Economy wallet API missing", failure);
            }
        }
    }
}
