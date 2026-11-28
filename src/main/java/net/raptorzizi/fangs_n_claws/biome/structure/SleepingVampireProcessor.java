package net.raptorzizi.fangs_n_claws.biome.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.raptorzizi.fangs_n_claws.block.coffin.CoffinBlock;
import net.raptorzizi.fangs_n_claws.entity.vampire.VampireEntity;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;
import net.raptorzizi.fangs_n_claws.registries.StructureProcessorRegistry;

import java.util.List;

public class SleepingVampireProcessor extends StructureProcessor {

    public static final MapCodec<SleepingVampireProcessor> CODEC = Codec.floatRange(0.0F, 1.0F)
            .fieldOf("chance").xmap(SleepingVampireProcessor::new, processor -> processor.chance);

    private static final double SLEEP_HEIGHT = 0.6875;

    private final float chance;

    public SleepingVampireProcessor(float chance) {
        this.chance = chance;
    }

    @Override
    public List<StructureTemplate.StructureBlockInfo> finalizeProcessing(
            ServerLevelAccessor level, BlockPos offset, BlockPos pos,
            List<StructureTemplate.StructureBlockInfo> originalBlockInfos,
            List<StructureTemplate.StructureBlockInfo> processedBlockInfos,
            StructurePlaceSettings settings) {
        BoundingBox writable = settings.getBoundingBox();
        for (int i = 0; i < processedBlockInfos.size(); i++) {
            StructureTemplate.StructureBlockInfo info = processedBlockInfos.get(i);
            BlockState state = info.state();
            if (!(state.getBlock() instanceof CoffinBlock) || state.getValue(BedBlock.PART) != BedPart.HEAD) continue;
            if (writable != null && !writable.isInside(info.pos())) continue;
            if (settings.getRandom(info.pos()).nextFloat() >= this.chance) continue;

            processedBlockInfos.set(i, new StructureTemplate.StructureBlockInfo(
                    info.pos(), state.setValue(BedBlock.OCCUPIED, true), info.nbt()));
            spawnSleeper(level, info.pos());
        }
        return processedBlockInfos;
    }

    private static void spawnSleeper(ServerLevelAccessor level, BlockPos coffin) {
        VampireEntity vampire = EntityRegistry.VAMPIRE.get().create(level.getLevel());
        if (vampire == null) return;
        vampire.moveTo(coffin.getX() + 0.5, coffin.getY() + SLEEP_HEIGHT, coffin.getZ() + 0.5, 0.0F, 0.0F);
        vampire.finalizeSpawn(level, level.getCurrentDifficultyAt(coffin), MobSpawnType.STRUCTURE, null);
        vampire.setPersistenceRequired();
        vampire.setSleepingPos(coffin);
        vampire.setPose(Pose.SLEEPING);
        level.addFreshEntityWithPassengers(vampire);
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorRegistry.SLEEPING_VAMPIRE.get();
    }
}
