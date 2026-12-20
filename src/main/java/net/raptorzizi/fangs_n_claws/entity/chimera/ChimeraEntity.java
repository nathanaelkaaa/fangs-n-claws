package net.raptorzizi.fangs_n_claws.entity.chimera;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.entity.goal.BetterPathNavigation;
import net.raptorzizi.fangs_n_claws.entity.projectile.ChimeraFireballProjectile;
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

public class ChimeraEntity extends Monster implements GeoEntity {

    public static final float SCALE = 1.5F;

    public enum Attack {
        HORN("attack_horn", 10, 20),
        SNAKE_BITE("attack_snake_bite", 15, 20),
        FIRE_BALL("attack_fire_ball", 10, 15);

        private final String animation;
        private final int hitTick;
        private final int totalTicks;

        Attack(String animation, int hitTick, int totalTicks) {
            this.animation = animation;
            this.hitTick = hitTick;
            this.totalTicks = totalTicks;
        }
    }

    // Horn
    public static final double HORN_RANGE = 3.0;
    private static final double HORN_KNOCKBACK = 2.5;

    // Snake bite
    public static final double SNAKE_RANGE = 4.5;
    private static final float SNAKE_DAMAGE_FACTOR = 0.5F;
    protected static final int SNAKE_EFFECT_TICKS = 100;

    // Fire ball
    private static final float FIRE_BALL_DAMAGE = 8.0F;
    private static final float FIRE_BALL_SPEED = 1.3F;
    private static final float FIRE_BALL_INACCURACY = 1.0F;
    private static final double MOUTH_HEIGHT = 10.0 / 16.0 * SCALE;
    private static final double MOUTH_FORWARD = 16.0 / 16.0 * SCALE;

    private static final int ATTACK_TRANSITION_TICKS = 2;

    private static final double HIT_TOLERANCE = 0.7;
    private static final float ATTACK_TURN_SPEED = 30.0F;

    private static final double SLEEP_DETECTION_RANGE = 6.0;
    private static final int XP_REWARD = 20;

    private static final EntityDataAccessor<Boolean> NAPPING =
            SynchedEntityData.defineId(ChimeraEntity.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation SLEEP_ANIM = RawAnimation.begin().thenLoop("sleep");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    @Nullable private Attack currentAttack;
    @Nullable private LivingEntity attackTarget;
    private int attackTick;

    public ChimeraEntity(EntityType<? extends ChimeraEntity> type, Level level) {
        super(type, level);
        this.xpReward = XP_REWARD;
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 70.0)
                .add(Attributes.ARMOR, 5.0)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.FOLLOW_RANGE, 20.0)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        return new BetterPathNavigation(this, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(NAPPING, false);
    }

    // Variant

    public String textureBaseName() { return "chimera"; }

    protected boolean isSoul() { return false; }

    protected SoundEvent fireBallSound() { return SoundsRegistry.CHIMERA_FIRE_BALL.get(); }

    protected MobEffectInstance snakeBiteEffect() {
        return new MobEffectInstance(MobEffects.POISON, SNAKE_EFFECT_TICKS, 1);
    }

    // State

    public boolean isNapping()              { return this.entityData.get(NAPPING); }
    public void setNapping(boolean napping) { this.entityData.set(NAPPING, napping); }

    public boolean isAttacking() { return this.currentAttack != null; }

    // AI

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ChimeraAttackGoal(this));
        this.goalSelector.addGoal(4, new ChimeraSleepGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return super.canUse() && (!isNapping() || wakesUpFor(this.target));
            }
        });
    }

    private boolean wakesUpFor(@Nullable LivingEntity intruder) {
        return intruder != null && !intruder.isCrouching()
                && this.distanceToSqr(intruder) <= SLEEP_DETECTION_RANGE * SLEEP_DETECTION_RANGE;
    }

    // Attacks

    public void startAttack(Attack attack, LivingEntity target) {
        this.currentAttack = attack;
        this.attackTarget = target;
        this.attackTick = -ATTACK_TRANSITION_TICKS - 1;
        this.getNavigation().stop();
        this.triggerAnim("attack_controller", attack.animation);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.currentAttack == null) return;

        LivingEntity target = this.attackTarget;
        boolean valid = target != null && target.isAlive();
        this.attackTick++;
        if (this.attackTick == 0 && this.currentAttack == Attack.HORN) {
            this.playSound(SoundsRegistry.CHIMERA_HORN.get(), 1.2F, 0.97F + this.random.nextFloat() * 0.06F);
        }
        if (valid && this.attackTick <= this.currentAttack.hitTick) {
            this.lookAt(target, ATTACK_TURN_SPEED, ATTACK_TURN_SPEED);
            this.yBodyRot = this.getYRot();
        }
        if (valid && this.attackTick == this.currentAttack.hitTick) {
            switch (this.currentAttack) {
                case HORN -> hitWithHorns(target);
                case SNAKE_BITE -> biteWithTail(target);
                case FIRE_BALL -> shootFireBall(target);
            }
        }
        if (this.attackTick >= this.currentAttack.totalTicks) {
            this.currentAttack = null;
            this.attackTarget = null;
        }
    }

    private boolean canReach(LivingEntity target, double range) {
        return this.distanceTo(target) <= range + HIT_TOLERANCE && this.hasLineOfSight(target);
    }

    private void hitWithHorns(LivingEntity target) {
        if (!canReach(target, HORN_RANGE)) return;
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (!target.hurt(this.damageSources().mobAttack(this), damage)) return;
        target.knockback(HORN_KNOCKBACK, this.getX() - target.getX(), this.getZ() - target.getZ());
        target.hurtMarked = true;
    }

    private void biteWithTail(LivingEntity target) {
        this.playSound(SoundsRegistry.CHIMERA_SNAKE_BITE.get(), 1.2F, getVoicePitch());
        if (!canReach(target, SNAKE_RANGE)) return;
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * SNAKE_DAMAGE_FACTOR;
        if (target.hurt(this.damageSources().mobAttack(this), damage)) {
            target.addEffect(snakeBiteEffect(), this);
        }
    }

    private void shootFireBall(LivingEntity target) {
        Vec3 forward = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        Vec3 mouth = this.position().add(forward.scale(MOUTH_FORWARD)).add(0.0, MOUTH_HEIGHT, 0.0);
        Vec3 aim = target.getBoundingBox().getCenter().subtract(mouth);

        ChimeraFireballProjectile ball = new ChimeraFireballProjectile(this.level(), this, isSoul(), FIRE_BALL_DAMAGE);
        ball.setPos(mouth.x, mouth.y - ball.getBbHeight() / 2.0, mouth.z);
        ball.shoot(aim.x, aim.y, aim.z, FIRE_BALL_SPEED, FIRE_BALL_INACCURACY);
        this.level().addFreshEntity(ball);
        this.playSound(fireBallSound(), 1.5F, 0.95F + this.random.nextFloat() * 0.1F);
    }

    // Sounds

    @Override
    protected SoundEvent getAmbientSound() {
        return isNapping() ? SoundsRegistry.CHIMERA_SLEEP.get() : SoundsRegistry.CHIMERA_AMBIENT.get();
    }

    @Override protected SoundEvent getHurtSound(@NotNull DamageSource source) { return SoundsRegistry.CHIMERA_HURT.get(); }
    @Override protected SoundEvent getDeathSound()                            { return SoundsRegistry.CHIMERA_DEATH.get(); }

    @Override
    protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
        this.playSound(SoundEvents.WARDEN_STEP, 0.5F, 1.1F + this.random.nextFloat() * 0.2F);
    }

    // GeckoLib

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, "movement", 5, state -> {
            if (isNapping()) return state.setAndContinue(SLEEP_ANIM);
            return state.setAndContinue(state.isMoving() ? WALK_ANIM : IDLE_ANIM);
        }));

        AnimationController<ChimeraEntity> attacks =
                new AnimationController<>(this, "attack_controller", ATTACK_TRANSITION_TICKS, state -> PlayState.STOP);
        for (Attack attack : Attack.values()) {
            attacks.triggerableAnim(attack.animation,
                    RawAnimation.begin().then(attack.animation, Animation.LoopType.PLAY_ONCE));
        }
        registrar.add(attacks);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return this.geoCache; }
}
