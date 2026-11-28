package net.raptorzizi.fangs_n_claws.entity.vampire;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class VampireFleeSunGoal extends FleeSunGoal {

    // Shelter search
    private static final int SEARCH_TRIES = 20;
    private static final int SEARCH_RADIUS = 12;
    private static final int SEARCH_HEIGHT = 4;
    private static final double FLEE_SPEED = 1.2;

    private final VampireEntity vampire;

    public VampireFleeSunGoal(VampireEntity vampire) {
        super(vampire, FLEE_SPEED);
        this.vampire = vampire;
    }

    @Override
    public boolean canUse() {
        if (this.vampire.isGrabbing() || !this.vampire.isExposedToSun(this.vampire)) return false;
        return this.setWantedPos();
    }

    @Nullable
    @Override
    protected Vec3 getHidePos() {
        Level level = this.vampire.level();
        RandomSource random = this.vampire.getRandom();
        BlockPos origin = this.vampire.blockPosition();
        for (int i = 0; i < SEARCH_TRIES; i++) {
            BlockPos pos = origin.offset(
                    random.nextInt(SEARCH_RADIUS * 2) - SEARCH_RADIUS,
                    random.nextInt(SEARCH_HEIGHT * 2) - SEARCH_HEIGHT,
                    random.nextInt(SEARCH_RADIUS * 2) - SEARCH_RADIUS);
            if (!level.canSeeSky(pos.above()) && isStandable(level, pos)) return Vec3.atBottomCenterOf(pos);
        }
        return null;
    }

    private static boolean isStandable(Level level, BlockPos pos) {
        BlockPos floor = pos.below();
        return level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)
                && level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above());
    }
}
