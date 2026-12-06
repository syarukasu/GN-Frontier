package local.gnfrontier.mixin;

import local.gnfrontier.Infrastructure;
import mcjty.lostcities.worldgen.LostCityTerrainFeature;
import mcjty.lostcities.worldgen.lost.BuildingInfo;
import mcjty.lostcities.worldgen.lost.cityassets.BuildingPart;
import mcjty.lostcities.worldgen.lost.cityassets.CompiledPalette;
import mcjty.lostcities.worldgen.lost.cityassets.IBuildingPart;
import mcjty.lostcities.worldgen.lost.cityassets.Palette;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = LostCityTerrainFeature.class, remap = false)
public abstract class PartThreeCityLootMixin {
    private static final String GN_WORLD_STYLE = "gnfrontier:ruined_city";

    // GN-033: Replace only the three equipment materials in the original watch tower part.
    @Redirect(method = "generatePart", at = @At(value = "INVOKE", target =
            "Lmcjty/lostcities/worldgen/lost/cityassets/CompiledPalette;get(C)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState gnfrontier$watchTowerTerminals(CompiledPalette palette, char symbol,
                                                     BuildingInfo info, IBuildingPart part) {
        BlockState state = palette.get(symbol);
        if (state != null && (state.is(Blocks.QUARTZ_BLOCK) || state.is(Blocks.WHITE_CONCRETE) || state.is(Blocks.SMOOTH_QUARTZ))
                && GN_WORLD_STYLE.equals(info.profile.getWorldStyle())
                && part instanceof BuildingPart asset && "lostcities:watch_tower1_0_0_0".equals(asset.getId().toString())) {
            return Infrastructure.ABANDONED_TERMINAL.get().defaultBlockState();
        }
        return state;
    }

    // GN-115: Populate empty spawners in the hospital part containing Lab Room 4A.
    @Redirect(method = "generatePart", at = @At(value = "INVOKE", target =
            "Lmcjty/lostcities/worldgen/lost/cityassets/CompiledPalette;getInfo(Ljava/lang/Character;)Lmcjty/lostcities/worldgen/lost/cityassets/Palette$Info;"))
    private Palette.Info gnfrontier$hospitalSpecimens(CompiledPalette palette, Character symbol,
                                                     BuildingInfo info, IBuildingPart part) {
        Palette.Info entry = palette.getInfo(symbol);
        if (symbol == null || symbol != '串' || entry == null || entry.tag() == null
                || (entry.mobId() != null && !entry.mobId().isEmpty())
                || !info.profile.GENERATE_SPAWNERS || info.noLoot || !GN_WORLD_STYLE.equals(info.profile.getWorldStyle())
                || !(part instanceof BuildingPart asset) || !"lostcities:gianthospital_2_1_3".equals(asset.getId().toString())) return entry;

        var original = entry.tag();
        if (!original.contains("SpawnData", Tag.TAG_COMPOUND) || !original.getCompound("SpawnData").contains("entity", Tag.TAG_COMPOUND)
                || original.getCompound("SpawnData").getCompound("entity").contains("id")
                || !"minecraft:mob_spawner".equals(original.getString("id"))) return entry;

        var tag = original.copy();
        tag.getCompound("SpawnData").getCompound("entity").putString("id", "minecraft:blaze");
        tag.putShort("SpawnCount", (short) 1);
        return new Palette.Info(entry.mobId(), entry.loot(), entry.isTorch(), tag);
    }
}
