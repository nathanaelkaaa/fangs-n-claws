package net.raptorzizi.fangs_n_claws.biome;

import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;


public final class EndVermicitePlacement {

    public static final int MIN_Y = 0;
    public static final int MAX_Y = 48;

    private static final long MAIN_ISLAND_SECTIONS_SQR = 4096L;
    private static final double HIGHLANDS_EROSION = 0.25;

    // Rarity grid
    private static final int CELL_SIZE = 512;
    private static final int CELL_CHANCE = 4;
    private static final int MIN_RADIUS = 96;
    private static final int MAX_RADIUS = 176;
    private static final long SALT = 0x5EED_7E2DL;

    private record Region(int centerX, int centerZ, long radiusSqr) { }

    private EndVermicitePlacement() { }

    public static boolean matches(int blockX, int blockY, int blockZ, Climate.Sampler sampler,
                                  Map<Long, Optional<Region>> cache) {
        if (blockY < MIN_Y || blockY > MAX_Y) return false;
        long sectionX = SectionPos.blockToSectionCoord(blockX);
        long sectionZ = SectionPos.blockToSectionCoord(blockZ);
        if (sectionX * sectionX + sectionZ * sectionZ <= MAIN_ISLAND_SECTIONS_SQR) return false;

        Region region = region(Math.floorDiv(blockX, CELL_SIZE), Math.floorDiv(blockZ, CELL_SIZE), sampler, cache);
        if (region == null) return false;
        long dx = blockX - region.centerX();
        long dz = blockZ - region.centerZ();
        if (dx * dx + dz * dz > region.radiusSqr()) return false;

        int sampleX = (SectionPos.blockToSectionCoord(blockX) * 2 + 1) * 8;
        int sampleZ = (SectionPos.blockToSectionCoord(blockZ) * 2 + 1) * 8;
        return sampler.erosion().compute(new DensityFunction.SinglePointContext(sampleX, blockY, sampleZ)) > HIGHLANDS_EROSION;
    }

    @Nullable
    private static Region region(int cellX, int cellZ, Climate.Sampler sampler, Map<Long, Optional<Region>> cache) {
        long key = ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
        return cache.computeIfAbsent(key, k -> Optional.ofNullable(createRegion(cellX, cellZ, sampler))).orElse(null);
    }

    @Nullable
    private static Region createRegion(int cellX, int cellZ, Climate.Sampler sampler) {
        int originX = cellX * CELL_SIZE;
        int originZ = cellZ * CELL_SIZE;
        double noise = sampler.erosion().compute(new DensityFunction.SinglePointContext(
                originX + CELL_SIZE / 2, 0, originZ + CELL_SIZE / 2));
        long seed = SALT ^ (cellX * 341873128712L) ^ (cellZ * 132897987541L) ^ Double.doubleToLongBits(noise);
        RandomSource random = RandomSource.create(seed);
        if (random.nextInt(CELL_CHANCE) != 0) return null;

        int span = CELL_SIZE - 2 * MAX_RADIUS;
        int radius = MIN_RADIUS + random.nextInt(MAX_RADIUS - MIN_RADIUS + 1);
        return new Region(originX + MAX_RADIUS + random.nextInt(span + 1),
                originZ + MAX_RADIUS + random.nextInt(span + 1), (long) radius * radius);
    }
}
