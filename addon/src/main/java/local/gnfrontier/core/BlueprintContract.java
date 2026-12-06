package local.gnfrontier.core;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

// GN-063: Part 3's "King of the Land" contract rewards the AKS-74U blueprint.
public final class BlueprintContract {
    public static final String ID = "land_king";
    public static final String TARGET = "superbwarfare:m_1a_2";
    public static final int REQUIRED = 3;
    public static final long REWARD = 3000;
    private final Set<UUID> targets = new HashSet<>();
    private boolean accepted, claimed;

    public boolean accepted() { return accepted; }
    public boolean claimed() { return claimed; }
    public int progress() { return targets.size(); }
    public boolean ready() { return accepted && !claimed && progress() == REQUIRED; }
    public static String token(long day) { return ID + "@" + day; }
    public static boolean identifies(String token) { return token.startsWith(ID + "@"); }

    public void verify(long day, String token) {
        if (!token(day).equals(token)) throw error("stale");
        if (claimed) throw error("completed");
    }

    public void accept() { accepted = true; }
    public boolean credit(UUID vehicle) { return accepted && !claimed && progress() < REQUIRED && targets.add(vehicle); }

    public Economy.State reward(Economy.State existing) {
        if (!accepted) throw error("accept_first");
        if (claimed) throw error("completed");
        if (!ready()) throw new IllegalArgumentException("message.gnfrontier.blueprint.incomplete");
        if (existing.balance > Economy.MAX_MONEY - REWARD) throw error("balance_limit");
        Economy.State result = existing.copy();
        result.balance += REWARD;
        return result;
    }

    public void markClaimed() { claimed = true; }

    CompoundTag save() {
        CompoundTag n = new CompoundTag();
        n.putBoolean("accepted", accepted);
        n.putBoolean("claimed", claimed);
        ListTag ids = new ListTag();
        targets.stream().sorted().map(UUID::toString).map(StringTag::valueOf).forEach(ids::add);
        n.put("targets", ids);
        return n;
    }

    static BlueprintContract load(CompoundTag n) {
        BlueprintContract contract = new BlueprintContract();
        contract.accepted = n.getBoolean("accepted");
        contract.claimed = n.getBoolean("claimed");
        for (Tag id : n.getList("targets", Tag.TAG_STRING)) contract.targets.add(UUID.fromString(id.getAsString()));
        if (contract.progress() > REQUIRED || (!contract.accepted && contract.progress() > 0)
                || (contract.claimed && (!contract.accepted || contract.progress() != REQUIRED))) {
            throw new IllegalArgumentException("Invalid blueprint contract");
        }
        return contract;
    }

    private static IllegalArgumentException error(String reason) {
        return new IllegalArgumentException("message.gnfrontier.quest." + reason);
    }
}
