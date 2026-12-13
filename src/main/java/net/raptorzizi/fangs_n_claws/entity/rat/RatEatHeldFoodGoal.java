package net.raptorzizi.fangs_n_claws.entity.rat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class RatEatHeldFoodGoal extends Goal {

    private static final int HIDE_RANGE = 12;
    private static final int HIDE_HEIGHT = 4;
    private static final int HIDE_TRIES = 12;
    private static final int MAX_WALK_TICKS = 200;
    private static final int EAT_TICKS = 60;
    private static final int NIBBLE_INTERVAL = 10;
    private static final double SPEED = 1.0;
    private static final float DEFAULT_HEAL = 2.0F;

    private final RatEntity rat;
    private boolean eating;
    private boolean done;
    private int ticks;

    public RatEatHeldFoodGoal(RatEntity rat) {
        this.rat = rat;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean holdsFood() {
        return RatRaidChestGoal.isFood(this.rat.getMainHandItem());
    }

    @Override
    public boolean canUse() {
        return holdsFood() && !this.rat.isTame() && !this.rat.isBaby() && this.rat.getTarget() == null && !this.rat.isOnHead() && !this.rat.isOrderedToSit();
    }

    @Override
    public boolean canContinueToUse() {
        return !this.done && holdsFood() && this.rat.getTarget() == null && !this.rat.isOnHead();
    }

    @Override
    public void start() {
        this.eating = false;
        this.done = false;
        this.ticks = 0;
        Vec3 hideout = findDarkSpot();
        if (hideout != null) this.rat.getNavigation().moveTo(hideout.x, hideout.y, hideout.z, SPEED);
    }

    @Override
    public void stop() {
        this.rat.setEating(false);
        this.rat.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Nullable
    private Vec3 findDarkSpot() {
        Vec3 best = null;
        int bestLight = Integer.MAX_VALUE;
        for (int i = 0; i < HIDE_TRIES; i++) {
            Vec3 candidate = DefaultRandomPos.getPos(this.rat, HIDE_RANGE, HIDE_HEIGHT);
            if (candidate == null) continue;
            int light = this.rat.level().getMaxLocalRawBrightness(BlockPos.containing(candidate));
            if (light < bestLight) {
                bestLight = light;
                best = candidate;
            }
        }
        return best;
    }

    @Override
    public void tick() {
        this.ticks++;
        if (!this.eating) {
            if (this.rat.getNavigation().isDone() || this.ticks >= MAX_WALK_TICKS) {
                this.rat.getNavigation().stop();
                this.rat.setEating(true);
                this.eating = true;
                this.ticks = 0;
            }
            return;
        }

        if (this.ticks % NIBBLE_INTERVAL == 0) this.rat.nibbleHeldItem();
        if (this.ticks >= EAT_TICKS) finish();
    }

    private void finish() {
        ItemStack food = this.rat.getMainHandItem();
        FoodProperties properties = food.get(DataComponents.FOOD);
        this.rat.heal(properties != null ? properties.nutrition() : DEFAULT_HEAL);
        if (food.is(Items.POISONOUS_POTATO)) this.rat.infectWithRabies();
        this.rat.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.rat.setEating(false);
        this.done = true;
    }
}
