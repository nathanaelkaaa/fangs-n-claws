package net.raptorzizi.fangs_n_claws.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.raptorzizi.fangs_n_claws.biome.EndVermicitePlacement;
import net.raptorzizi.fangs_n_claws.biome.FncBiomes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@Mixin(TheEndBiomeSource.class)
public abstract class TheEndBiomeSourceMixin {

    @Unique
    private final Map<Long, Optional<?>> fnc$regions = new ConcurrentHashMap<>();

    @Unique
    private Holder<Biome> fnc$cave;

    @Unique
    private boolean fnc$caveSearched;

    @Inject(method = "collectPossibleBiomes", at = @At("RETURN"), cancellable = true)
    private void fnc$declareVermiciteCave(CallbackInfoReturnable<Stream<Holder<Biome>>> callback) {
        Holder<Biome> cave = FncBiomes.endVermiciteCave();
        if (cave != null) callback.setReturnValue(Stream.concat(callback.getReturnValue(), Stream.of(cave)));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)"
            + "Lnet/minecraft/core/Holder;",
            at = @At("HEAD"), cancellable = true)
    private void fnc$vermiciteCave(int x, int y, int z, Climate.Sampler sampler,
                                   CallbackInfoReturnable<Holder<Biome>> callback) {
        Holder<Biome> cave = this.fnc$cave();
        if (cave == null) return;
        if (EndVermicitePlacement.matches(QuartPos.toBlock(x), QuartPos.toBlock(y), QuartPos.toBlock(z),
                sampler, (Map) this.fnc$regions)) {
            callback.setReturnValue(cave);
        }
    }

    @Unique
    private Holder<Biome> fnc$cave() {
        if (!this.fnc$caveSearched) {
            this.fnc$caveSearched = true;
            for (Holder<Biome> biome : ((BiomeSource) (Object) this).possibleBiomes()) {
                if (biome.is(FncBiomes.END_VERMICITE_CAVE)) {
                    this.fnc$cave = biome;
                    break;
                }
            }
        }
        return this.fnc$cave;
    }
}
