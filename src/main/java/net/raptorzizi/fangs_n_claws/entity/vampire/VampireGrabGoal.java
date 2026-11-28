package net.raptorzizi.fangs_n_claws.entity.vampire;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class VampireGrabGoal extends Goal {

    // Combat
    private static final double GRAB_START_RANGE = 2.0;
    private static final double CHASE_SPEED = 1.15;
    private static final int GRAB_COOLDOWN = 20;
    private static final float LOOK_SPEED = 30.0F;

    private final VampireEntity vampire;
    private int cooldown;

    public VampireGrabGoal(VampireEntity vampire) {
        this.vampire = vampire;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.vampire.getTarget();
        return target != null && target.isAlive() && !this.vampire.isExposedToSun(target);
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse() || this.vampire.isGrabbing();
    }

    @Override
    public void stop() {
        this.vampire.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.vampire.getTarget();
        if (target == null) return;

        this.vampire.getLookControl().setLookAt(target, LOOK_SPEED, LOOK_SPEED);
        if (this.vampire.isGrabbing()) {
            this.cooldown = GRAB_COOLDOWN;
            return;
        }
        if (this.cooldown > 0) this.cooldown--;

        if (this.vampire.distanceTo(target) > GRAB_START_RANGE || !this.vampire.hasLineOfSight(target)) {
            this.vampire.getNavigation().moveTo(target, CHASE_SPEED);
            return;
        }

        this.vampire.getNavigation().stop();
        if (this.cooldown <= 0) this.vampire.startGrab(target);
    }
}
