package net.raptorzizi.fangs_n_claws.entity.vampire;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RestrictSunGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.effect.VampirismEvents;
import net.raptorzizi.fangs_n_claws.entity.silver_skeleton.SilverSkeletonEntity;
import net.raptorzizi.fangs_n_claws.entity.werewolf.WerewolfEntity;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;
import net.raptorzizi.fangs_n_claws.registries.MobEffectsRegistry;
import net.raptorzizi.fangs_n_claws.registries.ParticlesRegistry;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Set;

public class VampireEntity extends Monster implements GeoEntity {

    // Grab timing (ticks)
    private static final int LUNGE_TICKS = 9;
    private static final int HOLD_TICKS = 40;
    private static final int DRAIN_INTERVAL = 10;
    private static final int RECOVER_TICKS = 5;
    private static final int MISS_RECOVER_TICKS = 15;
    private static final double GRAB_REACH = 2.2;
    private static final double RELEASE_DISTANCE = 4.0;
    private static final double HOLD_DRIFT_SQR = 0.04;

    // Silver skeleton avoidance
    private static final float AVOID_DISTANCE = 25.0F;
    private static final double AVOID_WALK_SPEED = 1.2;
    private static final double AVOID_SPRINT_SPEED = 1.5;

    // Vampirism
    private static final int SPAWN_MAX_BLOCK_LIGHT = 8;
    private static final float VAMPIRISM_CHANCE = 0.15F;
    private static final int VAMPIRISM_TICKS = 12000;

    // Damage (like the werewolf)
    private static final float NON_SILVER_DAMAGE_FACTOR = 0.5F;
    private static final float BAT_FORM_HEALTH_RATIO = 0.25F;
    private static final int DECOY_BATS = 2;

    // Grab hold
    private static final ResourceLocation GRAB_MODIFIER_ID = FangsClawsMod.id("vampire_grab");
    private static final Set<RelativeMovement> KEEP_ROTATION = Set.of(RelativeMovement.X_ROT, RelativeMovement.Y_ROT);

    // Animations
    static final String ATTACK_CONTROLLER = "attack";
    private static final RawAnimation ATTACK_START = RawAnimation.begin().thenPlayAndHold("attack_start");
    private static final RawAnimation ATTACK_END = RawAnimation.begin().thenPlay("attack_end");
    private static final RawAnimation ATTACK_END_MISS = RawAnimation.begin().thenPlay("attack_end_miss");

    private enum GrabPhase { NONE, LUNGE, HOLD, RECOVER }

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    // Bat form: only once per vampire
    private static final String BAT_FORM_USED_TAG = "BatFormUsed";
    private boolean batFormUsed;

    // Disturbed sleep: stays awake for a while before going back to a coffin
    private static final int RESTLESS_TICKS = 400;
    private int restlessTicks;

    private GrabPhase phase = GrabPhase.NONE;
    private int phaseTicks;
    private int recoverTicks;
    @Nullable private LivingEntity grabTarget;
    @Nullable private Vec3 holdPos;

    public VampireEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
    }

    // AI

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new RestrictSunGoal(this));
        this.goalSelector.addGoal(1, new VampireFleeSunGoal(this));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, SilverSkeletonEntity.class, AVOID_DISTANCE,
                AVOID_WALK_SPEED, AVOID_SPRINT_SPEED) {
            @Override public boolean canUse() { return !VampireEntity.this.isGrabbing() && super.canUse(); }
        });
        this.goalSelector.addGoal(2, new VampireGrabGoal(this));
        this.goalSelector.addGoal(4, new VampireSleepInCoffinGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                player -> !player.hasEffect(MobEffectsRegistry.ETERNAL_VAMPIRISM)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, false, false,
                entity -> entity.getType().is(EntityTypeTags.ILLAGER)));
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, WerewolfEntity.class, false));
    }

    // Sun

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.isSleeping();
    }

    public boolean isExposedToSun(LivingEntity entity) {
        Level level = this.level();
        return level.isDay() && level.canSeeSky(BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ()));
    }

    public static boolean checkVampireSpawnRules(EntityType<? extends VampireEntity> type, ServerLevelAccessor level,
                                                 MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getBrightness(LightLayer.BLOCK, pos) > SPAWN_MAX_BLOCK_LIGHT) return false;
        if (level.getLevel().isDay() && level.canSeeSky(pos.above())) return false;
        return checkAnyLightMonsterSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnReason) {
        return true;
    }

    // Grab

    public boolean isGrabbing() {
        return this.phase != GrabPhase.NONE;
    }

    public void startGrab(LivingEntity target) {
        if (this.isGrabbing()) return;
        this.grabTarget = target;
        this.setPhase(GrabPhase.LUNGE);
        this.triggerAnim(ATTACK_CONTROLLER, "attack_start");
    }

    public static void convertToVampire(Mob host) {
        VampireEntity vampire = VampireBatEntity.convert(host, EntityRegistry.VAMPIRE.get(),
                SoundEvents.ZOMBIE_VILLAGER_CONVERTED);
        if (vampire != null) vampire.setPersistenceRequired();
    }

    private static boolean isVampirismHost(LivingEntity target) {
        return target instanceof Player || isConvertible(target);
    }

    public static boolean isConvertible(LivingEntity entity) {
        return entity instanceof AbstractVillager || entity.getType().is(EntityTypeTags.ILLAGER) && entity instanceof Mob;
    }

    private void setPhase(GrabPhase phase) {
        this.phase = phase;
        this.phaseTicks = 0;
    }

    private void tickGrab() {
        this.phaseTicks++;
        this.getNavigation().stop();
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);

        switch (this.phase) {
            case LUNGE -> {
                if (this.phaseTicks < LUNGE_TICKS) return;
                LivingEntity target = this.grabTarget;
                if (target != null && target.isAlive() && this.distanceTo(target) <= GRAB_REACH && this.hasLineOfSight(target)) {
                    this.seize(target);
                } else {
                    this.recover(true);
                }
            }
            case HOLD -> {
                LivingEntity target = this.grabTarget;
                if (target == null || !target.isAlive() || target.isRemoved()
                        || this.distanceTo(target) > RELEASE_DISTANCE) {
                    this.recover(false);
                    return;
                }
                this.pin(target);
                if (this.phaseTicks % DRAIN_INTERVAL == 0) this.drain(target);
                if (this.phaseTicks >= HOLD_TICKS) this.recover(false);
            }
            case RECOVER -> {
                if (this.phaseTicks >= this.recoverTicks) {
                    this.grabTarget = null;
                    this.setPhase(GrabPhase.NONE);
                }
            }
            default -> { }
        }
    }

    private void seize(LivingEntity target) {
        if (isVampirismHost(target) && !target.hasEffect(MobEffectsRegistry.ETERNAL_VAMPIRISM)
                && this.random.nextFloat() < VAMPIRISM_CHANCE) {
            target.addEffect(new MobEffectInstance(MobEffectsRegistry.VAMPIRISM, VAMPIRISM_TICKS), this);
        }
        this.holdPos = target.position();
        setHoldModifiers(target, true);
        this.setPhase(GrabPhase.HOLD);
    }

    private void recover(boolean missed) {
        this.release();
        this.setPhase(GrabPhase.RECOVER);
        this.recoverTicks = missed ? MISS_RECOVER_TICKS : RECOVER_TICKS;
        this.triggerAnim(ATTACK_CONTROLLER, missed ? "attack_end_miss" : "attack_end");
    }

    private void release() {
        if (this.grabTarget != null && this.holdPos != null) setHoldModifiers(this.grabTarget, false);
        this.holdPos = null;
    }

    private void pin(LivingEntity target) {
        Vec3 hold = this.holdPos;
        if (hold == null) return;
        target.setDeltaMovement(Vec3.ZERO);
        target.hurtMarked = true;
        if (target.position().distanceToSqr(hold) <= HOLD_DRIFT_SQR) return;
        if (target instanceof ServerPlayer player) {
            player.teleportTo(player.serverLevel(), hold.x, hold.y, hold.z, KEEP_ROTATION, 0.0F, 0.0F);
        } else {
            target.teleportTo(hold.x, hold.y, hold.z);
        }
    }

    private void drain(LivingEntity target) {
        float amount = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float before = target.getHealth();
        if (!target.hurt(this.damageSources().mobAttack(this), amount)) return;
        this.heal(Math.max(0.0F, before - target.getHealth()));
        this.playSound(SoundEvents.GENERIC_DRINK, 1.0F, 0.6F + this.random.nextFloat() * 0.2F);
        this.pin(target);
    }

    private static void setHoldModifiers(LivingEntity target, boolean apply) {
        holdModifier(target.getAttribute(Attributes.MOVEMENT_SPEED), apply);
        holdModifier(target.getAttribute(Attributes.JUMP_STRENGTH), apply);
    }

    private static void holdModifier(@Nullable AttributeInstance attribute, boolean apply) {
        if (attribute == null) return;
        attribute.removeModifier(GRAB_MODIFIER_ID);
        if (apply) {
            attribute.addTransientModifier(new AttributeModifier(GRAB_MODIFIER_ID, -1.0,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    // Tick

    @Override
    public void tick() {
        if (!this.level().isClientSide) {
            if (this.isSleeping() && !this.level().isDay()) this.stopSleeping();
            if (this.restlessTicks > 0) this.restlessTicks--;
            if (this.isAlive() && !this.isSleeping() && this.isSunBurnTick()) this.igniteForSeconds(8);
        }
        super.tick();
        if (!this.level().isClientSide && this.isGrabbing()) this.tickGrab();
    }

    // Combat

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (VampirismEvents.isSilverHit(source)) {
            amount *= VampirismEvents.SILVER_DAMAGE_FACTOR;
        } else if (!VampirismEvents.isBaneProjectileHit(source) && (source.getDirectEntity() != null || source.getEntity() != null)) {
            amount *= NON_SILVER_DAMAGE_FACTOR;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide && this.isAlive() && !this.batFormUsed
                && this.getHealth() <= this.getMaxHealth() * BAT_FORM_HEALTH_RATIO) {
            this.scatterIntoBats();
        }
        return hurt;
    }

    @Override
    public void stopSleeping() {
        super.stopSleeping();
        if (!this.level().isClientSide && this.level().isDay()) this.restlessTicks = RESTLESS_TICKS;
    }

    public boolean isRestless() {
        return this.restlessTicks > 0 || this.getLastHurtByMob() != null;
    }

    public void markBatFormUsed() {
        this.batFormUsed = true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean(BAT_FORM_USED_TAG, this.batFormUsed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.batFormUsed = tag.getBoolean(BAT_FORM_USED_TAG);
    }

    private void scatterIntoBats() {
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticlesRegistry.BLACK_FOG.get(), this.getX(), this.getY(0.5), this.getZ(),
                    16, 0.4, 0.6, 0.4, 0.2);
            level.sendParticles(ParticlesRegistry.BLACK_FOG.get(), this.getX(), this.getY(0.5), this.getZ(),
                    12, 1.5, 0.8, 1.5, 0.05);
            for (int i = 0; i < DECOY_BATS; i++) {
                Bat bat = EntityType.BAT.create(level);
                if (bat == null) continue;
                bat.moveTo(this.getX(), this.getY(0.5), this.getZ(), this.random.nextFloat() * 360.0F, 0.0F);
                bat.setResting(false);
                bat.setDeltaMovement((this.random.nextDouble() - 0.5) * 0.6, 0.3, (this.random.nextDouble() - 0.5) * 0.6);
                level.addFreshEntity(bat);
            }
        }
        VampireBatEntity.transform(this, EntityRegistry.VAMPIRE_BAT.get());
    }

    @Override
    public void die(DamageSource source) {
        this.release();
        super.die(source);
    }

    @Override
    public void remove(RemovalReason reason) {
        this.release();
        super.remove(reason);
    }

    // Sound

    @Override protected SoundEvent getAmbientSound()                 { return SoundEvents.VINDICATOR_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.VINDICATOR_HURT; }
    @Override protected SoundEvent getDeathSound()                   { return SoundEvents.VINDICATOR_DEATH; }

    // Animation

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, ATTACK_CONTROLLER, 2, state -> PlayState.STOP)
                .triggerableAnim("attack_start", ATTACK_START)
                .triggerableAnim("attack_end", ATTACK_END)
                .triggerableAnim("attack_end_miss", ATTACK_END_MISS));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }
}
