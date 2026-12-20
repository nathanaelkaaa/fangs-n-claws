package net.raptorzizi.fangs_n_claws.entity.chimera;

import java.util.EnumSet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.raptorzizi.fangs_n_claws.entity.chimera.ChimeraEntity.Attack;
import org.jetbrains.annotations.Nullable;

public class ChimeraAttackGoal extends Goal {

    private static final double CHASE_SPEED = 1.5;
    private static final double STOP_DISTANCE = 2.2;
    private static final int REPATH_INTERVAL = 5;

    private static final int MELEE_COOLDOWN = 8;
    private static final int FIRE_BALL_COOLDOWN = 60;
    private static final int FIRE_BALL_COOLDOWN_SPREAD = 40;
    private static final double FIRE_BALL_RANGE = 24.0;

    private final ChimeraEntity chimera;
    private int meleeCooldown;
    private int fireBallCooldown;
    private int repathTicks;

    public ChimeraAttackGoal(ChimeraEntity chimera) {
        this.chimera = chimera;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.chimera.getTarget();
        return target != null && target.isAlive()
                && !(target instanceof Player player && (player.isCreative() || player.isSpectator()));
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void start() {
        this.chimera.setAggressive(true);
        this.repathTicks = 0;
    }

    @Override
    public void stop() {
        this.chimera.setAggressive(false);
        this.chimera.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = this.chimera.getTarget();
        if (target == null) return;
        if (this.fireBallCooldown > 0) this.fireBallCooldown--;
        if (this.chimera.isAttacking()) return;
        if (this.meleeCooldown > 0) this.meleeCooldown--;

        this.chimera.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double distance = this.chimera.distanceTo(target);
        boolean visible = this.chimera.hasLineOfSight(target);

        Attack attack = visible ? chooseAttack(distance) : null;
        if (attack != null) {
            this.chimera.startAttack(attack, target);
            return;
        }
        chase(target, distance, visible);
    }

    @Nullable
    private Attack chooseAttack(double distance) {
        if (distance > ChimeraEntity.SNAKE_RANGE) {
            if (this.fireBallCooldown > 0 || distance > FIRE_BALL_RANGE) return null;
            this.fireBallCooldown = FIRE_BALL_COOLDOWN
                    + this.chimera.getRandom().nextInt(FIRE_BALL_COOLDOWN_SPREAD + 1);
            return Attack.FIRE_BALL;
        }
        if (this.meleeCooldown > 0) return null;
        this.meleeCooldown = MELEE_COOLDOWN;
        return distance <= ChimeraEntity.HORN_RANGE && this.chimera.getRandom().nextBoolean()
                ? Attack.HORN : Attack.SNAKE_BITE;
    }

    private void chase(LivingEntity target, double distance, boolean visible) {
        if (visible && distance <= STOP_DISTANCE) {
            this.chimera.getNavigation().stop();
            return;
        }
        if (--this.repathTicks > 0) return;
        this.repathTicks = REPATH_INTERVAL;
        this.chimera.getNavigation().moveTo(target, CHASE_SPEED);
    }
}
