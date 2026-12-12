package net.raptorzizi.fangs_n_claws.entity.purple_worm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.raptorzizi.fangs_n_claws.registries.MobEffectsRegistry;
import net.raptorzizi.fangs_n_claws.registries.SoundsRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.raptorzizi.fangs_n_claws.entity.tame.MonsterFollowOwnerGoal;
import net.raptorzizi.fangs_n_claws.entity.tame.MonsterOwnerHurtByTargetGoal;
import net.raptorzizi.fangs_n_claws.entity.tame.MonsterOwnerHurtTargetGoal;
import net.raptorzizi.fangs_n_claws.entity.tame.MonsterSitGoal;
import net.raptorzizi.fangs_n_claws.entity.tame.TamedRules;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.EnumSet;

public class PurpleHeraldEntity extends PurpleFamiliarEntity {

    // Melee
    private static final int ATTACK_ANIM_TICKS = 20;
    private static final int ATTACK_HIT_TICK = 15;
    private static final double ATTACK_REACH = 1.44;
    private static final int NOT_ATTACKING = -1;

    // Charge
    private static final double CHARGE_SPEED = 0.55;
    // No Owner charge
    private static final double NO_OWNER_CHARGE_MIN_DISTANCE = 4.0;
    private static final double NO_OWNER_CHARGE_MAX_DISTANCE = 20.0;
    private static final int CHARGE_RAMP_TICKS = 40;
    private static final double CHARGE_START_RATIO = 0.2;
    private static final int CHARGE_MAX_TICKS = 120;
    private static final int CHARGE_STUCK_TICKS = 15;
    private static final float CHARGE_DAMAGE_FACTOR = 1.5F;
    private static final double CHARGE_KNOCKBACK = 1.6;
    private static final double CHARGE_LIFT = 1.1;
    private static final int CHARGE_STUN_TICKS = 60;
    private static final double CHARGE_HIT_INFLATE = 0.4;
    private static final double OBSTACLE_PROBE = 0.6;

    private static final int CHARGE_STEPS_PER_SECOND = 3;
    private static final float CHARGE_STEP_VOLUME = 1.4F;
    private static final float MAX_BREAKABLE_HARDNESS = 50.0F;

    // Synched data
    private static final EntityDataAccessor<Boolean> CHARGING =
            SynchedEntityData.defineId(PurpleHeraldEntity.class, EntityDataSerializers.BOOLEAN);

    // Animations
    private static final int MOVEMENT_TRANSITION = 6;
    private static final int ATTACK_TRANSITION = 3;
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation SIT_ANIM = RawAnimation.begin().thenLoop("sit");
    private static final RawAnimation CHARGE_ANIM = RawAnimation.begin().thenLoop("attack_charge");
    private static final RawAnimation ATTACK_RIGHT_ANIM =
            RawAnimation.begin().then("attack_right", Animation.LoopType.PLAY_ONCE);
    private static final RawAnimation ATTACK_LEFT_ANIM =
            RawAnimation.begin().then("attack_left", Animation.LoopType.PLAY_ONCE);

    private int attackTick = NOT_ATTACKING;
    @Nullable
    private LivingEntity chargeTarget;

    public PurpleHeraldEntity(EntityType<? extends PurpleHeraldEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 120.0)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHARGING, false);
    }

    public boolean isCharging() {
        return this.entityData.get(CHARGING);
    }

    // AI

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MonsterSitGoal<>(this));
        this.goalSelector.addGoal(1, new ChargeGoal());
        this.goalSelector.addGoal(2, new ClawAttackGoal());
        this.goalSelector.addGoal(3, new MonsterFollowOwnerGoal<>(this, FOLLOW_SPEED,
                FOLLOW_START, FOLLOW_STOP, FOLLOW_TELEPORT));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        // No Owner
        this.targetSelector.addGoal(1, new MonsterOwnerHurtByTargetGoal<>(this));
        this.targetSelector.addGoal(1, new MonsterOwnerHurtTargetGoal<>(this));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    @Override
    protected @NotNull AABB getAttackBoundingBox() {
        return super.getAttackBoundingBox().inflate(ATTACK_REACH, 0.0, ATTACK_REACH);
    }

    // Melee

    private void startClawAttack() {
        this.attackTick = 0;
        this.triggerAnim("attack_controller", this.random.nextBoolean() ? "attack_right" : "attack_left");
    }

    private void tickClawAttack() {
        if (this.attackTick == NOT_ATTACKING) return;

        this.attackTick++;
        LivingEntity target = this.getTarget();
        if (this.attackTick == ATTACK_HIT_TICK && target != null && target.isAlive()
                && this.isWithinMeleeAttackRange(target)) {
            this.doHurtTarget(target);
        }
        if (this.attackTick >= ATTACK_ANIM_TICKS) this.attackTick = NOT_ATTACKING;
    }

    // Charge

    @Override
    protected boolean canStartSpecial(LivingEntity target) {
        double distanceSqr = this.distanceToSqr(target);
        return this.chargeTarget == null && this.onGround() && this.hasLineOfSight(target)
                && distanceSqr >= NO_OWNER_CHARGE_MIN_DISTANCE * NO_OWNER_CHARGE_MIN_DISTANCE
                && distanceSqr <= NO_OWNER_CHARGE_MAX_DISTANCE * NO_OWNER_CHARGE_MAX_DISTANCE;
    }

    @Override
    public void onHornCommand(LivingEntity target) {
        this.chargeTarget = target;
        this.setTarget(target);
    }

    private static double chargeRatio(int chargeTicks) {
        double progress = Math.min(1.0, chargeTicks / (double) CHARGE_RAMP_TICKS);
        return CHARGE_START_RATIO + (1.0 - CHARGE_START_RATIO) * progress;
    }

    private void tickCharge(LivingEntity target, int chargeTicks) {
        double ratio = chargeRatio(chargeTicks);
        Vec3 toTarget = target.position().subtract(this.position());
        Vec3 direction = new Vec3(toTarget.x, 0.0, toTarget.z).normalize();

        float yaw = (float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;

        breakObstacles(direction);
        spawnChargeParticles(direction, ratio);
        Vec3 motion = this.getDeltaMovement();
        double speed = CHARGE_SPEED * ratio;
        this.setDeltaMovement(direction.x * speed, motion.y, direction.z * speed);

        if (this.getBoundingBox().inflate(CHARGE_HIT_INFLATE).intersects(target.getBoundingBox())) {
            slam(target, direction, ratio);
        }
    }

    private void spawnChargeParticles(Vec3 direction, double ratio) {
        if (!(this.level() instanceof ServerLevel server) || !this.onGround()) return;

        BlockState ground = this.getBlockStateOn();
        double halfWidth = this.getBbWidth() * 0.5;
        if (!ground.isAir()) {
            int dust = 2 + (int) (ratio * 8);
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                    this.getX(), this.getY() + 0.1, this.getZ(), dust, halfWidth, 0.05, halfWidth, 0.15 * ratio);
        }

        Vec3 back = this.position().subtract(direction.scale(halfWidth + 0.3));
        server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, back.x, this.getY() + 0.3, back.z,
                1 + (int) (ratio * 2), halfWidth * 0.6, 0.2, halfWidth * 0.6, 0.005);

        if (ratio < 1.0) return;
        Vec3 front = this.position().add(direction.scale(halfWidth + 0.4));
        server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, front.x, this.getY() + this.getBbHeight() * 0.5, front.z,
                2, halfWidth * 0.8, this.getBbHeight() * 0.3, halfWidth * 0.8, 0.01);
        server.sendParticles(ParticleTypes.CRIT, front.x, this.getY() + this.getBbHeight() * 0.5, front.z,
                4, halfWidth * 0.8, this.getBbHeight() * 0.3, halfWidth * 0.8, 0.3);
    }

    private void slam(LivingEntity target, Vec3 direction, double speedRatio) {
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * CHARGE_DAMAGE_FACTOR;
        if (target.hurt(this.damageSources().mobAttack(this), damage)) {
            double resistance = Math.max(0.0, 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE))
                    * speedRatio;
            target.setDeltaMovement(target.getDeltaMovement().add(
                    direction.x * CHARGE_KNOCKBACK * resistance,
                    CHARGE_LIFT * resistance,
                    direction.z * CHARGE_KNOCKBACK * resistance));
            target.hurtMarked = true;
            // Full speed impact : the target is stunned
            if (speedRatio >= 1.0) {
                target.addEffect(new MobEffectInstance(MobEffectsRegistry.STUNNED, CHARGE_STUN_TICKS), this);
            }
        }
        this.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.5F, 0.7F);
        this.chargeTarget = null;
    }

    private static boolean isStepTick(int chargeTicks) {
        return chargeTicks * CHARGE_STEPS_PER_SECOND / 20 != (chargeTicks - 1) * CHARGE_STEPS_PER_SECOND / 20;
    }

    @Override
    protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (!isCharging()) super.playStepSound(pos, state);
    }

    private void breakObstacles(Vec3 direction) {
        if (!EventHooks.canEntityGrief(this.level(), this)) return;

        AABB probe = this.getBoundingBox().move(direction.scale(OBSTACLE_PROBE)).deflate(0.05);
        int stepLevel = Mth.floor(this.getY()) + 1;
        BlockPos min = BlockPos.containing(probe.minX, Math.max(probe.minY, stepLevel), probe.minZ);
        BlockPos max = BlockPos.containing(probe.maxX, probe.maxY, probe.maxZ);

        boolean broke = false;
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = this.level().getBlockState(pos);
            if (state.getCollisionShape(this.level(), pos).isEmpty() || !canBreak(state, pos)) continue;
            broke |= this.level().destroyBlock(pos, true, this);
        }
        if (broke) this.playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.0F, 0.8F);
    }

    private boolean canBreak(BlockState state, BlockPos pos) {
        float hardness = state.getDestroySpeed(this.level(), pos);
        return hardness >= 0.0F && hardness < MAX_BREAKABLE_HARDNESS
                && state.canEntityDestroy(this.level(), pos, this);
    }

    // Tick

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) tickClawAttack();
    }

    // Animation

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, "movement", MOVEMENT_TRANSITION, state -> {
            if (this.isCharging()) return state.setAndContinue(CHARGE_ANIM);
            if (this.isOrderedToSit()) return state.setAndContinue(SIT_ANIM);
            return state.isMoving() ? state.setAndContinue(WALK_ANIM) : state.setAndContinue(IDLE_ANIM);
        }));

        registrar.add(new AnimationController<>(this, "attack_controller", ATTACK_TRANSITION, state -> PlayState.STOP)
                .triggerableAnim("attack_right", ATTACK_RIGHT_ANIM)
                .triggerableAnim("attack_left", ATTACK_LEFT_ANIM));
    }

    // Goals

    private class ClawAttackGoal extends MeleeAttackGoal {

        ClawAttackGoal() {
            super(PurpleHeraldEntity.this, 1.2, true);
        }

        @Override
        protected void checkAndPerformAttack(@NotNull LivingEntity target) {
            if (attackTick != NOT_ATTACKING || !this.canPerformAttack(target)) return;
            this.resetAttackCooldown();
            startClawAttack();
        }
    }

    private class ChargeGoal extends Goal {

        private int chargeTicks;
        private int stuckTicks;

        ChargeGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return chargeTarget != null && chargeTarget.isAlive() && !isOrderedToSit();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse() && chargeTicks < CHARGE_MAX_TICKS && stuckTicks < CHARGE_STUCK_TICKS
                    && !TamedRules.isFriendlyFire(PurpleHeraldEntity.this, chargeTarget);
        }

        @Override
        public void start() {
            this.chargeTicks = 0;
            this.stuckTicks = 0;
            getNavigation().stop();
            entityData.set(CHARGING, true);
            playSound(SoundEvents.RAVAGER_ROAR, 1.2F, 1.3F);
        }

        @Override
        public void stop() {
            chargeTarget = null;
            entityData.set(CHARGING, false);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (chargeTarget == null) return;
            this.chargeTicks++;
            if (isStepTick(this.chargeTicks)) {
                playSound(SoundsRegistry.CHARGE_STEP.get(), CHARGE_STEP_VOLUME, 0.9F + random.nextFloat() * 0.2F);
            }
            this.stuckTicks = horizontalCollision ? this.stuckTicks + 1 : 0;
            tickCharge(chargeTarget, this.chargeTicks);
        }
    }
}
