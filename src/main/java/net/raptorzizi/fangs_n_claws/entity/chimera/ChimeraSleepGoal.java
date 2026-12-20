package net.raptorzizi.fangs_n_claws.entity.chimera;

import java.util.EnumSet;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;

public class ChimeraSleepGoal extends Goal {

    private static final int MIN_IDLE_CHECKS = 100;
    private static final int SLEEP_CHANCE = 75;
    private static final int MIN_SLEEP_TICKS = 1200;
    private static final int MAX_SLEEP_TICKS = 3600;

    private final ChimeraEntity chimera;
    private int idleChecks;
    private int sleepTicks;

    public ChimeraSleepGoal(ChimeraEntity chimera) {
        this.chimera = chimera;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (this.chimera.getTarget() != null || this.chimera.isAttacking()
                || !this.chimera.onGround() || !this.chimera.getNavigation().isDone()) {
            this.idleChecks = 0;
            return false;
        }
        return ++this.idleChecks >= MIN_IDLE_CHECKS && this.chimera.getRandom().nextInt(SLEEP_CHANCE) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return this.sleepTicks > 0 && this.chimera.getTarget() == null && !this.chimera.isInLiquid();
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void start() {
        this.sleepTicks = Mth.nextInt(this.chimera.getRandom(), MIN_SLEEP_TICKS, MAX_SLEEP_TICKS);
        this.chimera.getNavigation().stop();
        this.chimera.setNapping(true);
    }

    @Override
    public void tick() { this.sleepTicks--; }

    @Override
    public void stop() {
        this.chimera.setNapping(false);
        this.idleChecks = 0;
    }
}
