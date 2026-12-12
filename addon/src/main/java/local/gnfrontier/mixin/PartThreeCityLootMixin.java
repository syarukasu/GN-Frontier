package local.gnfrontier.mixin;

import local.gnfrontier.CityContents;
import local.gnfrontier.FactionHostility;
import local.gnfrontier.Infrastructure;
import mcjty.lostcities.worldgen.LostCityTerrainFeature;
import mcjty.lostcities.worldgen.lost.BuildingInfo;
import mcjty.lostcities.worldgen.lost.cityassets.BuildingPart;
import mcjty.lostcities.worldgen.lost.cityassets.CompiledPalette;
import mcjty.lostcities.worldgen.lost.cityassets.IBuildingPart;
import mcjty.lostcities.worldgen.lost.cityassets.Palette;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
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

    // GN-115, GN-119, GN-123: Redirect unassigned containers and spawners only during generation.
    @Redirect(method = "generatePart", at = @At(value = "INVOKE", target =
            "Lmcjty/lostcities/worldgen/lost/cityassets/CompiledPalette;getInfo(Ljava/lang/Character;)Lmcjty/lostcities/worldgen/lost/cityassets/Palette$Info;"))
    private Palette.Info gnfrontier$cityContents(CompiledPalette palette, Character symbol,
                                                 BuildingInfo info, IBuildingPart part) {
        Palette.Info entry = palette.getInfo(symbol);
        if (entry == null || entry.tag() == null || symbol == null || info.noLoot
                || !GN_WORLD_STYLE.equals(info.profile.getWorldStyle())) return entry;
        return CityContents.assign(entry, symbol, part.getName(), info.profile.GENERATE_LOOT,
                info.profile.GENERATE_SPAWNERS, symbol == 'ђ' && ForgeRegistries.ENTITY_TYPES.containsKey(FactionHostility.BANDIT));
    }
}
