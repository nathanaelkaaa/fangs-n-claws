package net.raptorzizi.fangs_n_claws.entity.minotaur;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.raptorzizi.fangs_n_claws.registries.MobEffectsRegistry;
import net.raptorzizi.fangs_n_claws.registries.SoundsRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;

public class MinotaurEntity extends Monster implements GeoEntity {

    // Melee
    private static final float MELEE_DAMAGE = 13.0F;
    private static final int ATTACK_ANIM_TICKS = 20;
    private static final int ATTACK_HIT_TICK = 15;
    private static final double ATTACK_REACH = 1.0;
    private static final int NOT_ATTACKING = -1;

    // Charge
    private static final double CHARGE_SPEED = 0.6;
    private static final double CHARGE_MIN_DISTANCE = 5.0;
    private static final double CHARGE_MAX_DISTANCE = 24.0;
    private static final int CHARGE_COOLDOWN = 160;

    private static final int CHARGE_WINDUP_TICKS = 40;
    // Charge steps
    private static final int CHARGE_STEP_INTERVAL = 5;
    private static final float WINDUP_STEP_VOLUME = 1.0F;
    private static final float RUN_STEP_VOLUME = 1.6F;
    private static final float WALK_STEP_VOLUME = 10.0F;
    private static final int CHARGE_MAX_TICKS = 50;
    private static final int CHARGES_PER_SEQUENCE = 4;
    private static final float CHARGE_TURN_SPEED = 2.5F;
    private static final double CHARGE_OVERSHOOT_DISTANCE = 4.0;
    private static final double CHARGE_HIT_INFLATE = 0.3;
    private static final float CHARGE_DAMAGE = 16.0F;
    private static final double CHARGE_KNOCKBACK = 2.4;
    private static final double CHARGE_LIFT = 0.7;

    private static final double WALL_PROGRESS_RATIO = 0.3;

    // Blocks broken impact
    private static final double WALL_BREAK_PROBE = 0.8;
    private static final float MAX_BREAKABLE_HARDNESS = 50.0F;
    private static final int MISSES_BEFORE_STUN = 3;

    // Charge outcome durations
    private static final int IMPACT_TICKS = 20;
    private static final int IMPACT_HIT_TICK = 9;
    private static final double IMPACT_REACH = 2.3;
    private static final int MISS_TICKS = 20;
    private static final int STUN_TICKS = 80;

    // Charge states
    private static final int STATE_NONE = 0;
    private static final int STATE_CHARGING = 1;
    private static final int STATE_IMPACT = 2;
    private static final int STATE_MISS = 3;
    private static final int STATE_STUN = 4;

    // Synched data
    private static final EntityDataAccessor<Integer> CHARGE_STATE =
            SynchedEntityData.defineId(MinotaurEntity.class, EntityDataSerializers.INT);

    // Animations
    private static final int MOVEMENT_TRANSITION = 4;
    private static final int ATTACK_TRANSITION = 3;
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation CHARGE_ANIM = RawAnimation.begin().thenLoop("attack_charge");
    private static final RawAnimation IMPACT_ANIM =
            RawAnimation.begin().then("attack_charge_impact", Animation.LoopType.HOLD_ON_LAST_FRAME);
    private static final RawAnimation MISS_ANIM =
            RawAnimation.begin().then("attack_charge_miss", Animation.LoopType.HOLD_ON_LAST_FRAME);
    private static final RawAnimation STUN_ANIM =
            RawAnimation.begin().then("attack_charge_stun", Animation.LoopType.HOLD_ON_LAST_FRAME);
    private static final RawAnimation ATTACK_ANIM =
            RawAnimation.begin().then("attack", Animation.LoopType.PLAY_ONCE);

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    private int attackTick = NOT_ATTACKING;
    private int chargeCooldown = CHARGE_COOLDOWN / 2;
    private int chargeMisses;
    private int stunTicks;

    public MinotaurEntity(EntityType<? extends MinotaurEntity> type, Level level) {
        super(type, level);
        this.xpReward = 30;
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_AXE));
        this.setLeftHanded(true);
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 150.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, MELEE_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHARGE_STATE, STATE_NONE);
    }

    private int getChargeState() {
        return this.entityData.get(CHARGE_STATE);
    }

    private void setChargeState(int state) {
        this.entityData.set(CHARGE_STATE, state);
    }

    public boolean isInChargeSequence() {
        return getChargeState() != STATE_NONE;
    }

    // Spawn

    @Override
    public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty,
                                        @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData spawnData) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, spawnData);
        this.setLeftHanded(true);
        return result;
    }

    @Override
    protected void populateDefaultEquipmentSlots(@NotNull RandomSource random, @NotNull DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_AXE));
    }

    // AI

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ChargeGoal());
        this.goalSelector.addGoal(2, new AxeAttackGoal());
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected @NotNull AABB getAttackBoundingBox() {
        return super.getAttackBoundingBox().inflate(ATTACK_REACH, 0.0, ATTACK_REACH);
    }

    // Melee

    private void startAxeAttack() {
        this.attackTick = 0;
        this.triggerAnim("attack_controller", "attack");
    }

    private void tickAxeAttack() {
        if (this.attackTick == NOT_ATTACKING) return;

        this.attackTick++;
        LivingEntity target = this.getTarget();
        if (this.attackTick == ATTACK_HIT_TICK && target != null && target.isAlive()
                && this.isWithinMeleeAttackRange(target)) {
            target.hurt(this.damageSources().mobAttack(this), MELEE_DAMAGE);
            this.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1.0F, 0.8F);
        }
        if (this.attackTick >= ATTACK_ANIM_TICKS) this.attackTick = NOT_ATTACKING;
    }

    // Charge

    private boolean canStartCharge(LivingEntity target) {
        double distanceSqr = this.distanceToSqr(target);
        return this.chargeCooldown <= 0 && this.attackTick == NOT_ATTACKING && this.onGround()
                && !this.hasEffect(MobEffectsRegistry.STUNNED) && this.hasLineOfSight(target)
                && distanceSqr >= CHARGE_MIN_DISTANCE * CHARGE_MIN_DISTANCE
                && distanceSqr <= CHARGE_MAX_DISTANCE * CHARGE_MAX_DISTANCE;
    }

    private void faceDirection(float yaw) {
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    private static float yawOf(Vec3 direction) {
        return (float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90.0F;
    }

    private static Vec3 horizontal(Vec3 vector) {
        Vec3 flat = new Vec3(vector.x, 0.0, vector.z);
        return flat.lengthSqr() < 1.0E-6 ? Vec3.ZERO : flat.normalize();
    }

    private void stopMoving() {
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(0.0, motion.y, 0.0);
    }

    private void impact(LivingEntity target, Vec3 direction) {
        if (target.isAlive() && getBoundingBox().inflate(IMPACT_REACH).intersects(target.getBoundingBox())
                && target.hurt(this.damageSources().mobAttack(this), CHARGE_DAMAGE)) {
            double resistance = Math.max(0.0, 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            target.setDeltaMovement(target.getDeltaMovement().add(
                    direction.x * CHARGE_KNOCKBACK * resistance,
                    CHARGE_LIFT * resistance,
                    direction.z * CHARGE_KNOCKBACK * resistance));
            target.hurtMarked = true;
        }
        this.playSound(SoundsRegistry.HEAVY_IMPACT.get(), 1.5F, 1.0F);
        this.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.5F, 0.7F);
        this.chargeMisses = 0;
    }

    private void hitWall(Vec3 direction) {
        this.playSound(SoundsRegistry.MINOTAUR_WALL_IMPACT.get(), 2.0F, 1.0F);
        if (!(this.level() instanceof ServerLevel server)) return;

        // Debris from the wall
        Vec3 front = this.position().add(direction.scale(this.getBbWidth() * 0.5 + 0.3));
        BlockState wall = this.level().getBlockState(BlockPos.containing(front.add(0.0, 0.5, 0.0)));
        if (!wall.isAir()) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, wall),
                    front.x, this.getY() + this.getBbHeight() * 0.5, front.z, 30, 0.4, 0.6, 0.4, 0.15);
        }
        server.sendParticles(ParticleTypes.CRIT, front.x, this.getY() + this.getBbHeight() * 0.7, front.z,
                12, 0.4, 0.4, 0.4, 0.3);
        breakWall(direction);
    }

    private void breakWall(Vec3 direction) {
        if (!EventHooks.canEntityGrief(this.level(), this)) return;

        AABB probe = this.getBoundingBox().move(direction.scale(WALL_BREAK_PROBE)).deflate(0.05);
        int feetLevel = Mth.floor(this.getY() + 0.05);
        BlockPos min = BlockPos.containing(probe.minX, Math.max(probe.minY, feetLevel), probe.minZ);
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

    private void startStun() {
        this.chargeMisses = 0;
        this.stunTicks = STUN_TICKS;
        this.setChargeState(STATE_STUN);
        this.addEffect(new MobEffectInstance(MobEffectsRegistry.STUNNED, STUN_TICKS), this);
        this.playSound(SoundEvents.RAVAGER_STUNNED, 1.5F, 0.9F);
    }

    private void tickStun() {
        if (getChargeState() != STATE_STUN) return;
        stopMoving();
        if (--this.stunTicks <= 0) {
            this.setChargeState(STATE_NONE);
            this.chargeCooldown = CHARGE_COOLDOWN;
        }
    }

    private void spawnChargeParticles(Vec3 direction, double ratio) {
        if (!(this.level() instanceof ServerLevel server) || !this.onGround()) return;

        BlockState ground = this.getBlockStateOn();
        double halfWidth = this.getBbWidth() * 0.5;
        if (!ground.isAir()) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                    this.getX(), this.getY() + 0.1, this.getZ(), 2 + (int) (ratio * 6),
                    halfWidth, 0.05, halfWidth, 0.15 * ratio);
        }
        Vec3 back = this.position().subtract(direction.scale(halfWidth + 0.3));
        server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, back.x, this.getY() + 0.3, back.z,
                1 + (int) (ratio * 2), halfWidth * 0.6, 0.2, halfWidth * 0.6, 0.005);
    }

    // Tick

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) return;

        if (this.chargeCooldown > 0 && !isInChargeSequence()) this.chargeCooldown--;
        tickAxeAttack();
        tickStun();
    }

    // Sounds

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundsRegistry.MINOTAUR_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(@NotNull DamageSource source) {
        return SoundsRegistry.MINOTAUR_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundsRegistry.MINOTAUR_DEATH.get();
    }

    @Override
    protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
        if (isInChargeSequence()) return;
        this.playSound(SoundEvents.WARDEN_STEP, WALK_STEP_VOLUME, 0.9F + this.random.nextFloat() * 0.2F);
    }

    private void playChargeStep(float volume) {
        this.playSound(SoundsRegistry.CHARGE_STEP.get(), volume, 0.9F + this.random.nextFloat() * 0.2F);
    }

    // Save

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ChargeCooldown", this.chargeCooldown);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.chargeCooldown = tag.getInt("ChargeCooldown");
    }

    // Animation

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, "movement", MOVEMENT_TRANSITION, state -> {
            switch (getChargeState()) {
                case STATE_CHARGING: return state.setAndContinue(CHARGE_ANIM);
                case STATE_IMPACT: return state.setAndContinue(IMPACT_ANIM);
                case STATE_MISS: return state.setAndContinue(MISS_ANIM);
                case STATE_STUN: return state.setAndContinue(STUN_ANIM);
                default: return state.setAndContinue(state.isMoving() ? WALK_ANIM : IDLE_ANIM);
            }
        }));

        registrar.add(new AnimationController<>(this, "attack_controller", ATTACK_TRANSITION, state -> PlayState.STOP)
                .triggerableAnim("attack", ATTACK_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    // Goals

    private class AxeAttackGoal extends MeleeAttackGoal {

        AxeAttackGoal() {
            super(MinotaurEntity.this, 1.1, true);
        }

        @Override
        public boolean canUse() {
            return !isInChargeSequence() && super.canUse();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        protected void checkAndPerformAttack(@NotNull LivingEntity target) {
            if (attackTick != NOT_ATTACKING || !isWithinMeleeAttackRange(target) || !hasLineOfSight(target)) return;
            startAxeAttack();
        }
    }

    private class ChargeGoal extends Goal {

        private enum Phase { WINDUP, RUN, IMPACT, MISS }

        private Phase phase = Phase.WINDUP;
        private int phaseTicks;
        private int charges;
        private Vec3 direction = Vec3.ZERO;
        private Vec3 lastPosition = Vec3.ZERO;
        private double lastSpeed;
        private boolean finished;
        private int chargeAnimTicks;

        ChargeGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = getTarget();
            return target != null && target.isAlive() && !isInChargeSequence() && canStartCharge(target);
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = getTarget();
            return !this.finished && target != null && target.isAlive()
                    && getChargeState() != STATE_STUN;
        }

        @Override
        public void start() {
            this.finished = false;
            this.charges = 0;
            getNavigation().stop();
            playSound(SoundEvents.RAVAGER_ROAR, 1.5F, 1.1F);
            beginWindup();
        }

        @Override
        public void stop() {
            if (getChargeState() != STATE_STUN) setChargeState(STATE_NONE);
            chargeCooldown = CHARGE_COOLDOWN;
            stopMoving();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        private void beginWindup() {
            this.phase = Phase.WINDUP;
            this.phaseTicks = 0;
            this.chargeAnimTicks = 0;
            setChargeState(STATE_CHARGING);
        }

        private void beginRun(LivingEntity target) {
            this.phase = Phase.RUN;
            this.phaseTicks = 0;
            this.charges++;
            this.direction = horizontal(target.position().subtract(position()));
            this.lastPosition = position();
            this.lastSpeed = 0.0;
            setChargeState(STATE_CHARGING);
        }

        private void beginPause(Phase pause, int state) {
            this.phase = pause;
            this.phaseTicks = 0;
            stopMoving();
            setChargeState(state);
        }

        private void nextCharge() {
            if (this.charges >= CHARGES_PER_SEQUENCE) this.finished = true;
            else beginWindup();
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target == null) return;
            this.phaseTicks++;
            if (this.phase == Phase.WINDUP || this.phase == Phase.RUN) {
                if (++this.chargeAnimTicks % CHARGE_STEP_INTERVAL == 0) {
                    playChargeStep(this.phase == Phase.RUN ? RUN_STEP_VOLUME : WINDUP_STEP_VOLUME);
                }
            }

            switch (this.phase) {
                case WINDUP -> tickWindup(target);
                case RUN -> tickRun(target);
                case IMPACT -> {
                    stopMoving();
                    // Damage lands with the head swing of the animation
                    if (this.phaseTicks == IMPACT_HIT_TICK) impact(target, this.direction);
                    if (this.phaseTicks >= IMPACT_TICKS) this.finished = true;
                }
                case MISS -> {
                    stopMoving();
                    if (this.phaseTicks >= MISS_TICKS) nextCharge();
                }
            }
        }

        private void tickWindup(LivingEntity target) {
            stopMoving();
            Vec3 toTarget = horizontal(target.position().subtract(position()));
            if (toTarget != Vec3.ZERO) faceDirection(yawOf(toTarget));

            double progress = this.phaseTicks / (double) CHARGE_WINDUP_TICKS;
            spawnChargeParticles(toTarget, 0.3 + 0.7 * progress);
            if (this.phaseTicks >= CHARGE_WINDUP_TICKS) beginRun(target);
        }

        private void tickRun(LivingEntity target) {
            Vec3 moved = position().subtract(this.lastPosition);
            double progress = moved.x * this.direction.x + moved.z * this.direction.z;
            if (this.phaseTicks > 2 && horizontalCollision && progress < this.lastSpeed * WALL_PROGRESS_RATIO) {
                hitWall(this.direction);
                if (++chargeMisses >= MISSES_BEFORE_STUN) {
                    startStun();
                    this.finished = true;
                } else {
                    beginPause(Phase.MISS, STATE_MISS);
                }
                return;
            }

            Vec3 toTarget = target.position().subtract(position());
            Vec3 flatToTarget = horizontal(toTarget);
            boolean ahead = flatToTarget.dot(this.direction) > 0.0;
            if (ahead && flatToTarget != Vec3.ZERO) {
                float current = yawOf(this.direction);
                float wanted = yawOf(flatToTarget);
                float yaw = Mth.approachDegrees(current, wanted, CHARGE_TURN_SPEED);
                float radians = yaw * Mth.DEG_TO_RAD;
                this.direction = new Vec3(-Mth.sin(radians), 0.0, Mth.cos(radians));
            }
            faceDirection(yawOf(this.direction));

            if (getBoundingBox().inflate(CHARGE_HIT_INFLATE).intersects(target.getBoundingBox())) {
                beginPause(Phase.IMPACT, STATE_IMPACT);
                return;
            }

            boolean overshot = !ahead && toTarget.horizontalDistance() > CHARGE_OVERSHOOT_DISTANCE;
            if (overshot || this.phaseTicks >= CHARGE_MAX_TICKS) {
                stopMoving();
                nextCharge();
                return;
            }

            Vec3 motion = getDeltaMovement();
            setDeltaMovement(this.direction.x * CHARGE_SPEED, motion.y, this.direction.z * CHARGE_SPEED);
            spawnChargeParticles(this.direction, 1.0);
            this.lastPosition = position();
            this.lastSpeed = CHARGE_SPEED;
        }
    }
}
