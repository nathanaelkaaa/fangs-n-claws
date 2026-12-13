package net.raptorzizi.fangs_n_claws.entity.rat;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.block.cheese.CheeseBlock;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class RatEatCheeseBlockGoal extends Goal {

    private static final int SEARCH_RADIUS = 10;
    private static final int SEARCH_HEIGHT = 3;
    private static final int SCAN_INTERVAL = 40;
    private static final double REACH = 1.4;
    private static final int BITE_INTERVAL = 20;
    private static final int MIN_BITES = 1;
    private static final int MAX_BITES = 3;
    private static final int FULL_COOLDOWN = 1200;
    private static final int NIBBLE_INTERVAL = 10;
    private static final int GIVE_UP_TICKS = 400;
    private static final int REPATH_INTERVAL = 20;
    private static final double SPEED = 1.0;

    private final RatEntity rat;
    private int scanCooldown;
    @Nullable
    private BlockPos cheese;
    private int ticks;
    private int biteTicks;
    private int bitesLeft;

    public RatEatCheeseBlockGoal(RatEntity rat) {
        this.rat = rat;
        this.scanCooldown = rat.getRandom().nextInt(SCAN_INTERVAL);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean isCheese(BlockPos pos) {
        return this.rat.level().getBlockState(pos).getBlock() instanceof CheeseBlock;
    }

    @Nullable
    private BlockPos findCheese() {
        BlockPos origin = this.rat.blockPosition();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-SEARCH_RADIUS, -SEARCH_HEIGHT, -SEARCH_RADIUS),
                origin.offset(SEARCH_RADIUS, SEARCH_HEIGHT, SEARCH_RADIUS))) {
            if (!isCheese(pos)) continue;
            double distance = pos.distSqr(origin);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = pos.immutable();
            }
        }
        return best;
    }

    @Override
    public boolean canUse() {
        if (--this.scanCooldown > 0) return false;
        this.scanCooldown = SCAN_INTERVAL + this.rat.getRandom().nextInt(SCAN_INTERVAL);
        if (this.rat.isBaby() || this.rat.isOrderedToSit() || this.rat.isOnHead() || this.rat.getTarget() != null) return false;
        this.cheese = findCheese();
        return this.cheese != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.cheese != null && isCheese(this.cheese) && this.rat.getTarget() == null
                && this.ticks < GIVE_UP_TICKS;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.biteTicks = 0;
        this.bitesLeft = MIN_BITES + this.rat.getRandom().nextInt(MAX_BITES - MIN_BITES + 1);
        moveToCheese();
    }

    @Override
    public void stop() {
        this.cheese = null;
        this.rat.setEating(false);
        this.rat.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private void feed() {
        if (this.rat.isBaby()) {
            this.rat.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-this.rat.getAge()), true);
        } else if (this.rat.canFallInLove()) {
            this.rat.setInLove(null);
        }
    }

    private void moveToCheese() {
        if (this.cheese == null) return;
        this.rat.getNavigation().moveTo(this.cheese.getX() + 0.5, this.cheese.getY(), this.cheese.getZ() + 0.5, SPEED);
    }

    private boolean isNextToCheese() {
        if (this.cheese == null) return false;
        Vec3 center = Vec3.atBottomCenterOf(this.cheese);
        Vec3 position = this.rat.position();
        double dx = position.x - center.x;
        double dz = position.z - center.z;
        return dx * dx + dz * dz <= REACH * REACH && Math.abs(position.y - center.y) < 1.0;
    }

    @Override
    public void tick() {
        if (this.cheese == null) return;
        Vec3 center = Vec3.atCenterOf(this.cheese);
        this.rat.getLookControl().setLookAt(center.x, center.y, center.z);

        if (!isNextToCheese()) {
            this.rat.setEating(false);
            if (++this.ticks % REPATH_INTERVAL == 0) moveToCheese();
            return;
        }

        this.rat.getNavigation().stop();
        this.rat.setEating(true);
        this.ticks = 0;
        this.biteTicks++;
        if (this.biteTicks % NIBBLE_INTERVAL == 0) {
            this.rat.playSound(SoundEvents.GENERIC_EAT, 0.4F, 1.4F);
        }
        if (this.biteTicks >= BITE_INTERVAL) {
            this.biteTicks = 0;
            BlockState state = this.rat.level().getBlockState(this.cheese);
            feed();
            boolean gone = CheeseBlock.bite(this.rat.level(), this.cheese, state);
            this.rat.heal(1.0F);
            if (gone || --this.bitesLeft <= 0) {
                this.cheese = null;
                this.scanCooldown = FULL_COOLDOWN;
            }
        }
    }
}
