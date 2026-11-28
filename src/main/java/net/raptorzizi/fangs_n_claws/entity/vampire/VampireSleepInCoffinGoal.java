package net.raptorzizi.fangs_n_claws.entity.vampire;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.raptorzizi.fangs_n_claws.block.coffin.CoffinBlock;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class VampireSleepInCoffinGoal extends Goal {

    // Coffin search
    private static final int SEARCH_RADIUS = 16;
    private static final int SEARCH_HEIGHT = 4;
    private static final int SEARCH_INTERVAL = 60;
    private static final double LIE_DOWN_DISTANCE = 1.5;
    private static final double WALK_SPEED = 1.0;
    private static final int REPATH_INTERVAL = 20;
    private static final int GIVE_UP_TICKS = 600;

    private final VampireEntity vampire;
    @Nullable
    private BlockPos coffin;
    private int searchCooldown;
    private int ticks;

    public VampireSleepInCoffinGoal(VampireEntity vampire) {
        this.vampire = vampire;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    private boolean wantsToSleep() {
        return this.vampire.level().isDay() && this.vampire.getTarget() == null && !this.vampire.isRestless()
                && !this.vampire.isGrabbing() && !this.vampire.isSleeping() && !this.vampire.isPassenger();
    }

    @Override
    public boolean canUse() {
        if (!this.wantsToSleep()) return false;
        if (this.searchCooldown-- > 0) return false;
        this.searchCooldown = SEARCH_INTERVAL + this.vampire.getRandom().nextInt(SEARCH_INTERVAL);
        this.coffin = this.findFreeCoffin();
        return this.coffin != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.coffin != null && this.wantsToSleep() && this.ticks < GIVE_UP_TICKS
                && isFreeCoffinHead(this.vampire.level(), this.coffin);
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.moveToCoffin();
    }

    @Override
    public void stop() {
        this.coffin = null;
        if (!this.vampire.isSleeping()) this.vampire.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.coffin == null) return;
        this.ticks++;
        if (this.vampire.position().closerThan(this.coffin.getBottomCenter(), LIE_DOWN_DISTANCE)) {
            this.vampire.getNavigation().stop();
            this.vampire.startSleeping(this.coffin);
            return;
        }
        if (this.ticks % REPATH_INTERVAL == 0 || this.vampire.getNavigation().isDone()) this.moveToCoffin();
    }

    private void moveToCoffin() {
        BlockPos pos = this.coffin;
        this.vampire.getNavigation().moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, WALK_SPEED);
    }

    @Nullable
    private BlockPos findFreeCoffin() {
        Level level = this.vampire.level();
        BlockPos origin = this.vampire.blockPosition();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-SEARCH_RADIUS, -SEARCH_HEIGHT, -SEARCH_RADIUS),
                origin.offset(SEARCH_RADIUS, SEARCH_HEIGHT, SEARCH_RADIUS))) {
            if (!isFreeCoffinHead(level, pos)) continue;
            double distance = pos.distSqr(origin);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = pos.immutable();
            }
        }
        return best;
    }

    private static boolean isFreeCoffinHead(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof CoffinBlock && state.getValue(BedBlock.PART) == BedPart.HEAD
                && !state.getValue(BedBlock.OCCUPIED);
    }
}
