package local.gnfrontier;

import net.minecraftforge.common.ForgeConfigSpec;

public final class PrototypeConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue DELETE_ON_DEATH, GAS, DAY_ZOMBIES, BREAK_BLOCKS, HYPOXIA, RAIDS;
    public static final ForgeConfigSpec.IntValue GAS_BELOW_Y;
    public static final ForgeConfigSpec.IntValue RAID_INTERVAL, RAID_CAP, FILTER_TICKS;
    public static final ForgeConfigSpec.IntValue MALL_INFANTRY_LIMIT, MALL_INFANTRY_COOLDOWN;
    public static final ForgeConfigSpec.IntValue STREET_VEHICLE_PERCENT;
    public static final ForgeConfigSpec.IntValue RESPAWN_GRACE, SHELTER_RADIUS, SHELTER_HEIGHT, BED_ATTACK_RANGE, BED_BREAK_TICKS;
    public static final ForgeConfigSpec.BooleanValue ROD_ZOMBIES;
    public static final ForgeConfigSpec.BooleanValue HUMAN_BED_ATTACKS, BED_APPROACH_BREAKING;
    public static final ForgeConfigSpec.IntValue ROD_RANGE, ROD_COOLDOWN, ROD_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ROD_PULL;
    public static final ForgeConfigSpec.IntValue ROTOR_BASE_RADIUS;
    public static final ForgeConfigSpec.IntValue CORPSE_SEARCH_TICKS,CORPSE_EMPTY_SEARCH_TICKS;
    public static final ForgeConfigSpec.BooleanValue NIGHT_ZOMBIES;
    public static final ForgeConfigSpec.DoubleValue NIGHT_ZOMBIE_HEALTH,NIGHT_ZOMBIE_DAMAGE,NIGHT_ZOMBIE_SPEED;
    public static final ForgeConfigSpec.BooleanValue WEAPON_REPAIR;
    public static final ForgeConfigSpec.IntValue WEAPON_REPAIR_PERCENT;
    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Prototype balance, NOT original-series settings. Applies only to activated GN worlds.").push("rules");
        DELETE_ON_DEATH = b.comment("GN worlds only: carried inventory, crafting/cursor, Curios including cosmetics and entity item-handler. New-world default; enabled-world death is destructive.")
                .define("deleteInventoryOnDeath", true);
        GAS = b.define("lowAltitudeGas", true);
        GAS_BELOW_Y = b.defineInRange("gasBelowY", 40, -64, 320);
        DAY_ZOMBIES = b.define("dayZombies", true);
        BREAK_BLOCKS = b.comment("Allow only pickaxe zombies and tagged weak blocks; always obeys safe-area and Forge protection events.").define("pickaxeZombieBreaking", true);
        // GN-036: This setting controls the standalone fallback.
        HYPOXIA=b.comment("GN Frontier fallback hypoxia when Create: Deep Diving is absent.").define("underwaterHypoxia",true);
        RAIDS=b.define("factionReinforcements",true);
        RAID_INTERVAL=b.defineInRange("raidIntervalTicks",12000,1200,1200000);
        RAID_CAP=b.defineInRange("nearbyRaidEntityCap",16,1,64);
        // GN-123: The footage shows exhaustion and recovery, but neither value is visible.
        MALL_INFANTRY_LIMIT=b.comment("Successful spawns per marked mall spawner before it rests.")
                .defineInRange("mallInfantryLimit",6,1,256);
        MALL_INFANTRY_COOLDOWN=b.comment("World ticks of rest before normal spawn delays resume.")
                .defineInRange("mallInfantryCooldownTicks",24000,1,2400000);
        ROTOR_BASE_RADIUS=b.comment("NPC helicopters require a tagged military site within this horizontal distance; original distance unknown.").defineInRange("rotorBaseRadius",96,16,256);
        FILTER_TICKS=b.defineInRange("filterProtectionTicks",12000,200,1200000);
        STREET_VEHICLE_PERCENT=b.comment("One real-model car at most per eligible NEW street chunk, before clearance checks.").defineInRange("streetVehiclePercent",65,0,100);
        b.pop();
        b.comment("Fresh Overworld zombies born at time 13000-22999. Values are provisional video-reproduction balance.",
                  "Base attack 8 becomes 12 damage (six hearts) on Hard against an unarmored player before other effects.",
                  "Existing stronger attributes and unrelated speed modifiers are retained; old unmarked saves are not reclassified.").push("nightZombies");
        NIGHT_ZOMBIES=b.define("enabled",true);
        NIGHT_ZOMBIE_HEALTH=b.defineInRange("minimumMaxHealth",30.0,1.0,1024.0);
        NIGHT_ZOMBIE_DAMAGE=b.defineInRange("minimumAttackDamage",8.0,0.0,2048.0);
        NIGHT_ZOMBIE_SPEED=b.defineInRange("movementSpeedMultiplier",1.35,1.0,3.0);
        b.pop();
        b.comment("Independent reproduction settings; 10-second grace and bed AI timings are provisional.").push("respawn");
        RESPAWN_GRACE=b.defineInRange("graceTicks",200,0,12000);
        SHELTER_RADIUS=b.comment("Horizontal radius around the initial spawn or a registered, intact bed.").defineInRange("shelterRadius",5,0,32);
        SHELTER_HEIGHT=b.comment("Vertical half-height; the original protection shape is not confirmed.").defineInRange("shelterHalfHeight",5,0,32);
        BED_ATTACK_RANGE=b.defineInRange("pickaxeZombieBedSearchRadius",24,1,64);
        BED_BREAK_TICKS=b.defineInRange("pickaxeZombieBedBreakTicks",100,20,1200);
        HUMAN_BED_ATTACKS=b.comment("Armed factions and marked ChaosZ bandits approach registered beds and break them by hand. Uses the existing bed search radius and break duration.").define("humanBedAttacks",true);
        BED_APPROACH_BREAKING=b.comment("Allow only the selected route to a registered bed. Unbreakable blocks, fluids and other beds remain excluded; Forge vetoes and mobGriefing still apply.").define("bedApproachBlockBreaking",true);
        b.pop();
        // GN-026: These settings are not read when Enhanced AI is installed.
        b.comment("Fallback for installations without Enhanced AI. In the pack configure Fisher mobs in enhancedai/common.toml.").push("rodZombie");
        ROD_ZOMBIES=b.define("enabled",true);
        ROD_RANGE=b.defineInRange("range",16,4,32);
        ROD_COOLDOWN=b.defineInRange("cooldownTicks",100,40,1200);
        ROD_CHANCE=b.defineInRange("spawnOneIn",16,1,256);
        ROD_PULL=b.defineInRange("pullStrength",.9,.1,2.0);
        b.pop();
        b.comment("Corpse searching, measured in server ticks. Reproduction balance, not original Tarkov timing.").push("corpseSearch");
        CORPSE_SEARCH_TICKS=b.defineInRange("itemTicks",30,1,1200);
        CORPSE_EMPTY_SEARCH_TICKS=b.defineInRange("emptySlotTicks",2,1,200);
        b.pop();
        b.comment("Pack-owned TaCZ repair-kit behavior. Amount and interaction are provisional, not confirmed source-video settings.",
                  "One kit restores this percentage of maximum Gun Durability wear; unrelated gun NBT is retained.").push("weaponRepairKit");
        WEAPON_REPAIR=b.define("enabled",true);
        WEAPON_REPAIR_PERCENT=b.defineInRange("restorePercent",25,1,100);
        b.pop(); SPEC = b.build();
    }
}
