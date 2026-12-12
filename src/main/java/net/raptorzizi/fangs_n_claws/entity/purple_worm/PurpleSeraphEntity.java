package net.raptorzizi.fangs_n_claws.entity.purple_worm;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.entity.projectile.AcidSplitProjectile;
import net.raptorzizi.fangs_n_claws.entity.tame.MonsterOwnerHurtByTargetGoal;
import net.raptorzizi.fangs_n_claws.entity.tame.MonsterOwnerHurtTargetGoal;
import net.raptorzizi.fangs_n_claws.entity.tame.MonsterSitGoal;
import net.raptorzizi.fangs_n_claws.entity.tame.TamedRules;
import net.raptorzizi.fangs_n_claws.registries.MobEffectsRegistry;
import net.raptorzizi.fangs_n_claws.registries.ParticlesRegistry;
import net.raptorzizi.fangs_n_claws.registries.SoundsRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.EnumSet;

public class PurpleSeraphEntity extends PurpleFamiliarEntity implements RangedAttackMob {

    // Flight
    private static final int MAX_TURN = 20;
    private static final double TARGET_HOVER_OFFSET = 2.0;
    private static final float BANK_PER_DEGREE = 4.0F;
    private static final float BANK_SPEED = 2.0F;
    private static final float MAX_BANK = 30.0F;

    private static final int FLY_SOUND_INTERVAL = 50;

    // Spit
    private static final int SPIT_INTERVAL = 40;
    private static final float SPIT_RANGE = 16.0F;
    private static final float SPIT_VELOCITY = 2.2F;
    private static final float SPIT_SCALE = 0.35F;
    private static final float SPIT_DAMAGE = 8.0F;
    private static final int SPIT_ANIM_TICKS = 20;
    private static final int SPIT_RELEASE_TICK = 15;
    private static final int NOT_SPITTING = -1;

    // Beam
    public static final double HEAD_HEIGHT = 0.75;
    public static final double HEAD_FORWARD = 1.6;
    // Jet start : the mouth in the attack_beam_continuous pose
    private static final double JET_HEIGHT = 1.15;
    private static final double JET_FORWARD = 1.15;
    public static final double BEAM_RANGE = 20.0;
    private static final int BEAM_WINDUP_TICKS = 30;
    private static final int BEAM_DURATION_TICKS = 100;
    private static final int BEAM_DAMAGE_INTERVAL = 10;
    private static final float BEAM_DAMAGE = 5.0F;
    private static final int BEAM_ACID_TICKS = 60;
    private static final int JET_SOUND_INTERVAL = 8;
    // The 2.2 s loop is restarted every second so its layers overlap into a continuous jet (like the Hell Ogre breath)
    private static final int JET_LOOP_INTERVAL = 20;
    private static final float JET_LOOP_VOLUME = 2.0F;

    // Jet particles
    private static final int JET_DROPS = 3;
    private static final double JET_SPREAD = 0.09;
    private static final int JET_IMPACT_DROPS = 4;
    private static final int JET_SWIRLS = 2;
    private static final double JET_SWIRL_LENGTH = 0.6;
    // Negative : the swirl starts slightly inside the head
    private static final double JET_SWIRL_START = -0.35;
    private static final double SPLASH_SPEED = 0.18;

    public static final int BEAM_NONE = 0;
    public static final int BEAM_WINDUP = 1;
    public static final int BEAM_FIRING = 2;
    private static final int NO_TARGET = -1;

    // Synched data
    private static final EntityDataAccessor<Integer> BEAM_STATE =
            SynchedEntityData.defineId(PurpleSeraphEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BEAM_TARGET =
            SynchedEntityData.defineId(PurpleSeraphEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FLYING =
            SynchedEntityData.defineId(PurpleSeraphEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> FLY_ANGLE =
            SynchedEntityData.defineId(PurpleSeraphEntity.class, EntityDataSerializers.FLOAT);

    // Animations
    private static final int MOVEMENT_TRANSITION = 8;
    private static final int ATTACK_TRANSITION = 4;
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation IDLE_FLY_ANIM = RawAnimation.begin().thenLoop("idle_fly");
    private static final RawAnimation FLY_ANIM = RawAnimation.begin().thenLoop("fly");
    private static final RawAnimation SIT_ANIM = RawAnimation.begin().thenLoop("sit");
    private static final RawAnimation SPIT_ANIM =
            RawAnimation.begin().then("attack_split", Animation.LoopType.PLAY_ONCE);
    private static final RawAnimation BEAM_START_ANIM =
            RawAnimation.begin().then("attack_beam", Animation.LoopType.HOLD_ON_LAST_FRAME);
    private static final RawAnimation BEAM_LOOP_ANIM = RawAnimation.begin().thenLoop("attack_beam_continuous");

    private int spitTick = NOT_SPITTING;
    @Nullable
    private LivingEntity spitTarget;
    @Nullable
    private LivingEntity beamTarget;

    private boolean landNavigator = true;
    private int timeFlying;
    private float prevFlyAngle;

    public PurpleSeraphEntity(EntityType<? extends PurpleSeraphEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 80.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FLYING_SPEED, 0.6)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BEAM_STATE, BEAM_NONE);
        builder.define(BEAM_TARGET, NO_TARGET);
        builder.define(FLYING, false);
        builder.define(FLY_ANGLE, 0.0F);
    }

    public int getBeamState() {
        return this.entityData.get(BEAM_STATE);
    }

    @Nullable
    public Entity getBeamTarget() {
        int id = this.entityData.get(BEAM_TARGET);
        return id == NO_TARGET ? null : this.level().getEntity(id);
    }

    public boolean isBeaming() {
        return getBeamState() != BEAM_NONE;
    }

    // Flight

    public boolean isFlying() {
        return this.entityData.get(FLYING);
    }

    public void setFlying(boolean flying) {
        this.entityData.set(FLYING, flying);
    }

    public int getTimeFlying() {
        return this.timeFlying;
    }

    public float getFlyAngle(float partialTick) {
        return Mth.lerp(partialTick, this.prevFlyAngle, this.entityData.get(FLY_ANGLE));
    }

    private void switchNavigator(boolean onLand) {
        if (onLand) {
            this.moveControl = new MoveControl(this);
            this.navigation = new GroundPathNavigation(this, this.level());
        } else {
            this.moveControl = new PurpleSeraphFlight.InsectMoveControl(this);
            this.navigation = new PurpleSeraphFlight.DirectNavigation(this, this.level(), TARGET_HOVER_OFFSET);
        }
        this.landNavigator = onLand;
    }

    private void tickFlight() {
        if (isFlying() == this.landNavigator) switchNavigator(!isFlying());

        LivingEntity target = this.getTarget();
        if ((target != null && target.isAlive() || isBeaming()) && !isOrderedToSit()) setFlying(true);
        if (isOrderedToSit() || this.isPassenger()) setFlying(false);

        if (isFlying()) {
            if (this.timeFlying % FLY_SOUND_INTERVAL == 0) {
                this.playSound(SoundsRegistry.PURPLE_SERAPH_FLY.get(), this.getSoundVolume(), this.getVoicePitch());
            }
            this.timeFlying++;
            this.setNoGravity(true);
        } else {
            this.timeFlying = 0;
            this.setNoGravity(false);
        }
    }

    private void tickBanking() {
        float turn = Mth.wrapDegrees(this.yRotO - this.getYRot());
        float wanted = isFlying() ? Mth.clamp(turn * BANK_PER_DEGREE, -MAX_BANK, MAX_BANK) : 0.0F;
        float angle = Mth.approach(this.entityData.get(FLY_ANGLE), wanted, BANK_SPEED);
        this.entityData.set(FLY_ANGLE, angle);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, @NotNull DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, @NotNull BlockState state, @NotNull BlockPos pos) {
    }

    // AI

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MonsterSitGoal<>(this));
        this.goalSelector.addGoal(1, new BeamGoal());
        this.goalSelector.addGoal(2, new PurpleSeraphFlight.CombatGoal(this, SPIT_INTERVAL, SPIT_RANGE));
        this.goalSelector.addGoal(3, new PurpleSeraphFlight.FollowOwnerGoal(this,
                FOLLOW_START, FOLLOW_STOP, FOLLOW_TELEPORT));
        this.goalSelector.addGoal(4, new PurpleSeraphFlight.WanderGoal(this));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new MonsterOwnerHurtByTargetGoal<>(this));
        this.targetSelector.addGoal(1, new MonsterOwnerHurtTargetGoal<>(this));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    // Spit

    @Override
    public void performRangedAttack(@NotNull LivingEntity target, float velocityFactor) {
        if (this.spitTick != NOT_SPITTING || getBeamState() != BEAM_NONE) return;
        this.triggerAnim("attack_controller", "spit");
        this.spitTarget = target;
        this.spitTick = 0;
    }

    private void tickSpit() {
        if (this.spitTick == NOT_SPITTING) return;

        this.spitTick++;
        if (this.spitTick == SPIT_RELEASE_TICK) releaseSpit();
        if (this.spitTick >= SPIT_ANIM_TICKS) {
            this.spitTick = NOT_SPITTING;
            this.spitTarget = null;
        }
    }

    private void releaseSpit() {
        if (this.spitTarget == null || !this.spitTarget.isAlive()) return;

        Vec3 muzzle = headPosition(1.0F);
        Vec3 aim = this.spitTarget.getBoundingBox().getCenter().subtract(muzzle);

        AcidSplitProjectile spit = new AcidSplitProjectile(this.level(), this);
        spit.setScale(SPIT_SCALE);
        spit.setDamage(SPIT_DAMAGE);
        spit.setPos(muzzle.x, muzzle.y, muzzle.z);
        spit.shoot(aim.x, aim.y, aim.z, SPIT_VELOCITY, 0.0F);
        this.level().addFreshEntity(spit);

        this.playSound(SoundsRegistry.PURPLE_GRUB_SPLIT.get(), 1.0F, 1.1F + this.random.nextFloat() * 0.1F);
    }

    // Beam

    @Override
    protected boolean canStartSpecial(LivingEntity target) {
        return getBeamState() == BEAM_NONE && this.beamTarget == null && this.spitTick == NOT_SPITTING
                && this.hasLineOfSight(target) && this.distanceToSqr(target) <= BEAM_RANGE * BEAM_RANGE;
    }

    @Override
    public void onHornCommand(LivingEntity target) {
        if (getBeamState() != BEAM_NONE) return;
        this.beamTarget = target;
        this.setTarget(target);
    }

    /**
     * Depart du jet, calcule comme le souffle du Hell Ogre : hauteur fixe au-dessus du centre,
     * puis avance dans la direction ou regarde la tete. Toujours centre, identique client et serveur.
     */
    public Vec3 jetOrigin(float partialTick) {
        float headYaw = Mth.rotLerp(partialTick, this.yHeadRotO, this.yHeadRot);
        float pitch = Mth.lerp(partialTick, this.xRotO, this.getXRot());
        Vec3 look = this.calculateViewVector(pitch, headYaw);
        return this.getPosition(partialTick).add(0.0, JET_HEIGHT, 0.0).add(look.scale(JET_FORWARD));
    }

    public Vec3 headPosition(float partialTick) {
        float bodyYaw = Mth.rotLerp(partialTick, this.yBodyRotO, this.yBodyRot);
        Vec3 forward = Vec3.directionFromRotation(0.0F, bodyYaw);
        return this.getPosition(partialTick).add(0.0, HEAD_HEIGHT, 0.0).add(forward.scale(HEAD_FORWARD));
    }

    public static Vec3 beamEnd(Level level, Entity source, Vec3 origin, Vec3 targetCenter) {
        HitResult hit = level.clip(new ClipContext(origin, targetCenter,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, source));
        return hit.getType() == HitResult.Type.MISS ? targetCenter : hit.getLocation();
    }

    private void faceTarget(LivingEntity target) {
        Vec3 delta = target.position().subtract(this.position());
        float yaw = (float) (Mth.atan2(delta.z, delta.x) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, MAX_TURN));
        this.yBodyRot = this.getYRot();
        this.getLookControl().setLookAt(target, MAX_TURN, MAX_TURN);
    }

    private void fireBeam(LivingEntity target, int beamTicks) {
        Vec3 origin = jetOrigin(1.0F);
        Vec3 center = target.getBoundingBox().getCenter();
        Vec3 end = beamEnd(this.level(), this, origin, center);
        boolean reaches = end.distanceToSqr(center) < 1.0E-4;

        if (beamTicks % JET_SOUND_INTERVAL == 0) {
            this.level().playSound(null, end.x, end.y, end.z, SoundsRegistry.PURPLE_WORM_ACID_SPLASH.get(),
                    SoundSource.HOSTILE, 0.6F, 1.3F + this.random.nextFloat() * 0.2F);
        } else if (beamTicks % JET_SOUND_INTERVAL == JET_SOUND_INTERVAL / 2) {
            this.level().playSound(null, end.x, end.y, end.z, SoundEvents.GENERIC_EXTINGUISH_FIRE,
                    SoundSource.HOSTILE, 0.4F, 1.6F + this.random.nextFloat() * 0.3F);
        }
        if (!reaches || beamTicks % BEAM_DAMAGE_INTERVAL != 0) return;

        if (target.hurt(this.damageSources().mobAttack(this), BEAM_DAMAGE)) {
            target.addEffect(new MobEffectInstance(MobEffectsRegistry.ACID, BEAM_ACID_TICKS), this);
        }
    }

    // Tick

    @Override
    public void tick() {
        this.prevFlyAngle = this.entityData.get(FLY_ANGLE);
        super.tick();
        if (this.level().isClientSide()) {
            tickJetParticles();
            return;
        }
        tickFlight();
        tickBanking();
        tickSpit();
    }

    private void tickJetParticles() {
        Entity target = getBeamState() == BEAM_FIRING ? getBeamTarget() : null;
        if (target == null) return;

        Vec3 origin = jetOrigin(1.0F);
        Vec3 end = beamEnd(this.level(), this, origin, target.getBoundingBox().getCenter());
        Vec3 delta = end.subtract(origin);
        if (delta.lengthSqr() < 1.0E-4) return;
        Vec3 direction = delta.normalize();

        // Swirling acid mist around the base of the jet, hiding where it starts
        for (int i = 0; i < JET_SWIRLS; i++) {
            Vec3 base = origin.add(direction.scale(JET_SWIRL_START + this.random.nextDouble() * JET_SWIRL_LENGTH));
            this.level().addParticle(ParticlesRegistry.ACID_SWIRL.get(), true, base.x, base.y, base.z,
                    direction.x, direction.y, direction.z);
        }

        for (int i = 0; i < JET_DROPS; i++) {
            Vec3 start = origin.add(direction.scale(this.random.nextDouble()))
                    .add(this.random.nextGaussian() * JET_SPREAD, this.random.nextGaussian() * JET_SPREAD,
                            this.random.nextGaussian() * JET_SPREAD);
            Vec3 travel = end.subtract(start);
            this.level().addParticle(ParticlesRegistry.ACID_JET.get(), true, start.x, start.y, start.z,
                    travel.x, travel.y, travel.z);
        }
        for (int i = 0; i < JET_IMPACT_DROPS; i++) {
            this.level().addParticle(ParticlesRegistry.ACID_TRAIL.get(), end.x, end.y, end.z,
                    -direction.x * SPLASH_SPEED * 0.5 + this.random.nextGaussian() * SPLASH_SPEED,
                    Math.abs(this.random.nextGaussian()) * SPLASH_SPEED,
                    -direction.z * SPLASH_SPEED * 0.5 + this.random.nextGaussian() * SPLASH_SPEED);
        }
        if (this.tickCount % 3 == 0) {
            this.level().addParticle(ParticlesRegistry.ACID_BUBBLE.get(), end.x, end.y, end.z,
                    this.random.nextGaussian() * 0.03, 0.04, this.random.nextGaussian() * 0.03);
        }
    }

    // Save data

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Flying", isFlying());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setFlying(tag.getBoolean("Flying"));
    }

    // Animation

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, "movement", MOVEMENT_TRANSITION, state -> {
            if (this.isOrderedToSit() && this.onGround()) return state.setAndContinue(SIT_ANIM);
            // TEST : idle_fly also used while moving, to compare with fly
            if (isFlying()) return state.setAndContinue(IDLE_FLY_ANIM);
            return state.setAndContinue(state.isMoving() ? WALK_ANIM : IDLE_ANIM);
        }));

        registrar.add(new AnimationController<>(this, "attack_controller", ATTACK_TRANSITION, state -> PlayState.STOP)
                .triggerableAnim("spit", SPIT_ANIM));

        registrar.add(new AnimationController<>(this, "beam_controller", ATTACK_TRANSITION, state -> switch (getBeamState()) {
            case BEAM_WINDUP -> state.setAndContinue(BEAM_START_ANIM);
            case BEAM_FIRING -> state.setAndContinue(BEAM_LOOP_ANIM);
            default -> PlayState.STOP;
        }));
    }

    // Controls & goals

    private class BeamGoal extends Goal {

        private int beamTicks;

        BeamGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return beamTarget != null && beamTarget.isAlive() && !isOrderedToSit();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse() && this.beamTicks < BEAM_WINDUP_TICKS + BEAM_DURATION_TICKS
                    && distanceToSqr(beamTarget) <= BEAM_RANGE * BEAM_RANGE
                    && !TamedRules.isFriendlyFire(PurpleSeraphEntity.this, beamTarget);
        }

        @Override
        public void start() {
            this.beamTicks = 0;
            setFlying(true);
            getNavigation().stop();
            spitTick = NOT_SPITTING;
            entityData.set(BEAM_TARGET, beamTarget.getId());
            entityData.set(BEAM_STATE, BEAM_WINDUP);
            playSound(SoundEvents.BREWING_STAND_BREW, 1.2F, 0.8F);
        }

        @Override
        public void stop() {
            beamTarget = null;
            entityData.set(BEAM_STATE, BEAM_NONE);
            entityData.set(BEAM_TARGET, NO_TARGET);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (beamTarget == null) return;
            this.beamTicks++;
            getNavigation().stop();
            setDeltaMovement(getDeltaMovement().scale(0.5));
            faceTarget(beamTarget);

            if (this.beamTicks == BEAM_WINDUP_TICKS) {
                entityData.set(BEAM_STATE, BEAM_FIRING);
                playSound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.2F, 1.4F);
            }
            if (this.beamTicks >= BEAM_WINDUP_TICKS) {
                int firingTicks = this.beamTicks - BEAM_WINDUP_TICKS;
                if (firingTicks % JET_LOOP_INTERVAL == 0) {
                    playSound(SoundsRegistry.PURPLE_SERAPH_ACID_BEAM.get(), JET_LOOP_VOLUME, 1.0F);
                }
                fireBeam(beamTarget, firingTicks);
            }
        }
    }
}
