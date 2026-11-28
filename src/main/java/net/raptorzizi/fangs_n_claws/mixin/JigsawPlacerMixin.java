package net.raptorzizi.fangs_n_claws.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mixin(targets = "net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement$Placer")
public abstract class JigsawPlacerMixin {

    // Unique pools
    @Unique
    private static final Set<ResourceLocation> fnc$UNIQUE_POOLS = Set.of(
            ResourceLocation.fromNamespaceAndPath(FangsClawsMod.MOD_ID, "vampire_mansion/rooms"));

    @Shadow @Final private Registry<StructureTemplatePool> pools;
    @Shadow @Final private List<? super PoolElementStructurePiece> pieces;

    @WrapOperation(
            method = "tryPlacingChildren",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/structure/pools/StructureTemplatePool;getShuffledTemplates(Lnet/minecraft/util/RandomSource;)Ljava/util/List;")
    )
    private List<StructurePoolElement> fnc$skipPlacedPieces(StructureTemplatePool pool, RandomSource random,
                                                            Operation<List<StructurePoolElement>> original) {
        List<StructurePoolElement> templates = original.call(pool, random);
        ResourceLocation key = this.pools.getKey(pool);
        if (key == null || !fnc$UNIQUE_POOLS.contains(key)) return templates;

        Set<StructurePoolElement> placed = new HashSet<>();
        for (Object piece : this.pieces) {
            if (piece instanceof PoolElementStructurePiece poolPiece) placed.add(poolPiece.getElement());
        }
        templates.removeIf(placed::contains);
        return templates;
    }
}
