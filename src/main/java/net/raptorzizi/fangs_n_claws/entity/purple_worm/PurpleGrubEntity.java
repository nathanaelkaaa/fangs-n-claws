package net.raptorzizi.fangs_n_claws.entity.purple_worm;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.entity.projectile.AcidSplitProjectile;
import net.raptorzizi.fangs_n_claws.entity.tame.MonsterFollowOwnerGoal;
import net.raptorzizi.fangs_n_claws.entity.tame.MonsterOwnerHurtByTargetGoal;
import net.raptorzizi.fangs_n_claws.entity.tame.MonsterOwnerHurtTargetGoal;
import net.raptorzizi.fangs_n_claws.entity.tame.MonsterSitGoal;
import net.raptorzizi.fangs_n_claws.entity.tame.TamableCreature;
import net.raptorzizi.fangs_n_claws.entity.tame.TamedData;
import net.raptorzizi.fangs_n_claws.entity.tame.TamedRules;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;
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

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class PurpleGrubEntity extends Monster implements GeoEntity, RangedAttackMob, TamableCreature {

    // Step sound
    private static final float STEP_VOLUME = 0.15F;
    private static final float STEP_PITCH = 1.0F;

    // Spit sound
    private static final float SPIT_VOLUME = 1.0F;
    private static final float SPIT_PITCH_BASE = 0.95F;
    private static final float SPIT_PITCH_SPREAD = 0.1F;

    // Spit
    private static final int    SPIT_INTERVAL = 50;
    private static final float  SPIT_RANGE    = 16.0F;
    private static final float  SPIT_VELOCITY = 2.5F;
    private static final float  SPIT_SCALE    = 0.35F;
    private static final float  SPIT_DAMAGE   = 10.0F;
    private static final float  SPIT_SPREAD   = 0.0F;
    private static final double SPIT_GRAVITY  = 0.03;
    private static final double HEAD_HEIGHT  = 0.30;
    private static final double HEAD_FORWARD = 0.58;
    private static final int SPIT_ANIM_TICKS   = 25;
    private static final int SPIT_RELEASE_TICK = 16;
    private static final int NOT_SPITTING      = -1;

    // Bite
    private static final double BITE_DAMAGE    = 14.0;
    private static final int    BITE_ANIM_TICKS = 25;
    private static final int    BITE_HIT_TICK   = 18;
    private static final int    BITE_SOUND_TICK = 13;
    private static final double BITE_REACH      = 0.5;
    private static final double BITE_CHASE_SPEED = 1.2;
    private static final int    NOT_BITING      = -1;

    private static final float BURROW_HEALTH_RATIO = 0.25F;
    private static final float SPIDER_EYE_HEAL           = 20.0F;
    private static final float FERMENTED_SPIDER_EYE_HEAL = 40.0F;

    private static final double FOLLOW_SPEED      = 1.2;
    private static final float  FOLLOW_START      = 5.0F;
    private static final float  FOLLOW_STOP       = 2.0F;
    private static final float  FOLLOW_TELEPORT   = 20.0F;

    // Attack modes
    public static final int MODE_MELEE  = 0;
    public static final int MODE_RANGED = 1;

    // Levels
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 5;
    private static final int BASE_LEVEL = 3;
    private static final double STAT_PER_LEVEL = 0.1;
    private static final double ARMOR_PER_LEVEL = 1.0;
    public static final int XP_PER_LEVEL = 20;
    private static final long TICKS_PER_DAY = 24000L;
    private static final int LEVEL_CHECK_INTERVAL = 100;
    private static final int HIT_MEMORY_TICKS = 600;
    private static final ResourceLocation LEVEL_MODIFIER_ID = FangsClawsMod.id("purple_grub_level");

    // Synched data

    private static final EntityDataAccessor<Boolean> TAMED =
            SynchedEntityData.defineId(PurpleGrubEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ORDERED_TO_SIT =
            SynchedEntityData.defineId(PurpleGrubEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> OWNER =
            SynchedEntityData.defineId(PurpleGrubEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> ATTACK_MODE =
            SynchedEntityData.defineId(PurpleGrubEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GRUB_LEVEL =
            SynchedEntityData.defineId(PurpleGrubEntity.class, EntityDataSerializers.INT);

    // Animations

    private static final int MOVEMENT_TRANSITION = 8;
    private static final int ATTACK_TRANSITION   = 4;

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation SIT_ANIM  = RawAnimation.begin().thenLoop("sit");
    private static final RawAnimation SPIT_ANIM =
            RawAnimation.begin().then("attack_split", Animation.LoopType.PLAY_ONCE);
    private static final RawAnimation BITE_ANIM =
            RawAnimation.begin().then("attack_bite", Animation.LoopType.PLAY_ONCE);

    // Fields

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    private int spitTick = NOT_SPITTING;
    private int biteTick = NOT_BITING;

    @Nullable
    private LivingEntity spitTarget = null;

    private int experience;
    private int meleeKills;
    private int rangedKills;
    private boolean lastKillRanged;
    private long lastLevelUpDay = -1L;
    private final Map<UUID, HitRecord> recentHits = new HashMap<>();

    private record HitRecord(int tick, boolean ranged) {}

    // Setup

    public PurpleGrubEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        applyLevelStats();
        this.setHealth(this.getMaxHealth());
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return Monster.createMobAttributes()
                .add(Attributes.MAX_HEALTH,          100.0)
                .add(Attributes.ARMOR,                 8.0)
                .add(Attributes.MOVEMENT_SPEED,        0.22)
                .add(Attributes.ATTACK_DAMAGE,         BITE_DAMAGE)
                .add(Attributes.FOLLOW_RANGE,         24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE,  0.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TAMED,          false);
        builder.define(ORDERED_TO_SIT, false);
        builder.define(OWNER,          Optional.empty());
        builder.define(ATTACK_MODE,    MODE_RANGED);
        builder.define(GRUB_LEVEL,     MIN_LEVEL);
    }

    @Override
    public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty,
                                        @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData spawnData) {
        setGrubLevel(BASE_LEVEL);
        this.setHealth(this.getMaxHealth());
        return super.finalizeSpawn(level, difficulty, spawnType, spawnData);
    }

    // Taming

    @Override
    public boolean isTamed() { return this.entityData.get(TAMED); }

    @Override
    @Nullable
    public UUID getOwnerUUID() { return this.entityData.get(OWNER).orElse(null); }

    @Override
    public void setOwnerUUID(@Nullable UUID uuid) {
        if (uuid != null && !isTamed()) setAttackMode(MODE_MELEE);
        this.entityData.set(OWNER, Optional.ofNullable(uuid));
        this.entityData.set(TAMED, uuid != null);
    }

    @Override
    public boolean isOrderedToSit() { return this.entityData.get(ORDERED_TO_SIT); }

    @Override
    public void setOrderedToSit(boolean sit) { this.entityData.set(ORDERED_TO_SIT, sit); }

    // Attack mode

    public int getAttackMode() { return this.entityData.get(ATTACK_MODE); }

    public void setAttackMode(int mode) { this.entityData.set(ATTACK_MODE, mode); }

    public boolean isMeleeMode() { return getAttackMode() == MODE_MELEE; }

    // Levels

    public int getGrubLevel() { return this.entityData.get(GRUB_LEVEL); }

    private void setGrubLevel(int level) {
        this.entityData.set(GRUB_LEVEL, Math.clamp(level, MIN_LEVEL, MAX_LEVEL));
        applyLevelStats();
    }

    private void applyLevelStats() {
        int offset = getGrubLevel() - BASE_LEVEL;
        double ratio = offset * STAT_PER_LEVEL;
        setLevelModifier(Attributes.SCALE, ratio, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        setLevelModifier(Attributes.MAX_HEALTH, ratio, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        setLevelModifier(Attributes.ATTACK_DAMAGE, ratio, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        setLevelModifier(Attributes.ARMOR, offset * ARMOR_PER_LEVEL, AttributeModifier.Operation.ADD_VALUE);
        if (this.getHealth() > this.getMaxHealth()) this.setHealth(this.getMaxHealth());
    }

    private void setLevelModifier(Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = this.getAttribute(attribute);
        if (instance == null) return;
        instance.addOrReplacePermanentModifier(new AttributeModifier(LEVEL_MODIFIER_ID, amount, operation));
    }

    private float levelMultiplier() {
        return 1.0F + (float) ((getGrubLevel() - BASE_LEVEL) * STAT_PER_LEVEL);
    }

    // Progression

    public void recordHit(LivingEntity victim, boolean ranged) {
        this.recentHits.put(victim.getUUID(), new HitRecord(this.tickCount, ranged));
    }

    public void creditKill(LivingEntity victim, boolean killedByGrub, boolean killedWithRanged) {
        HitRecord hit = this.recentHits.remove(victim.getUUID());
        boolean recentHit = hit != null && this.tickCount - hit.tick() <= HIT_MEMORY_TICKS;
        boolean wasTarget = this.getTarget() == victim;
        if (!killedByGrub && !recentHit && !wasTarget) return;

        boolean ranged = killedByGrub ? killedWithRanged : recentHit ? hit.ranged() : !isMeleeMode();
        if (ranged) this.rangedKills++;
        else this.meleeKills++;
        this.lastKillRanged = ranged;

        int gained = Math.max(1, Math.round(victim.getMaxHealth() / 10.0F));
        if (!killedByGrub) gained = Math.max(1, gained / 2);
        this.experience = Math.min(XP_PER_LEVEL, this.experience + gained);
        tryLevelUp();
    }

    private void tryLevelUp() {
        if (!isTamed() || this.experience < XP_PER_LEVEL || isBurrowed()) return;
        long day = this.level().getDayTime() / TICKS_PER_DAY;
        if (day == this.lastLevelUpDay) return;

        if (getGrubLevel() >= MAX_LEVEL) {
            evolve();
            return;
        }
        float missingHealth = this.getMaxHealth() - this.getHealth();
        this.experience = 0;
        this.lastLevelUpDay = day;
        setGrubLevel(getGrubLevel() + 1);
        this.setHealth(this.getMaxHealth() - missingHealth);

        spawnParticles(ParticleTypes.HAPPY_VILLAGER, 15);
        this.playSound(SoundEvents.PLAYER_LEVELUP, 0.8F, 0.6F);
        notifyOwner(Component.translatable("entity.fangs_n_claws.purple_grub.level_up", getGrubLevel())
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    private void evolve() {
        boolean ranged = this.rangedKills != this.meleeKills ? this.rangedKills > this.meleeKills : this.lastKillRanged;
        EntityType<? extends PurpleFamiliarEntity> type = ranged
                ? EntityRegistry.PURPLE_SERAPH.get() : EntityRegistry.PURPLE_HERALD.get();
        if (!EventHooks.canLivingConvert(this, type, timer -> {})) return;

        UUID owner = getOwnerUUID();
        boolean sitting = isOrderedToSit();
        PurpleFamiliarEntity evolved = this.convertTo(type, false);
        if (evolved == null) return;
        evolved.setOwnerUUID(owner);
        evolved.setOrderedToSit(sitting);
        evolved.setPersistenceRequired();
        EventHooks.onLivingConvert(this, evolved);

        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.WITCH, evolved.getX(), evolved.getY() + evolved.getBbHeight() * 0.5,
                    evolved.getZ(), 40, evolved.getBbWidth() * 0.5, evolved.getBbHeight() * 0.5,
                    evolved.getBbWidth() * 0.5, 0.05);
        }
        evolved.playSound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED, 1.0F, 0.6F);
        notifyOwner(Component.translatable("entity.fangs_n_claws.purple_grub.evolved", evolved.getType().getDescription())
                .withStyle(ChatFormatting.LIGHT_PURPLE), false);
    }

    private void notifyOwner(Component message, boolean actionBar) {
        if (getOwner() instanceof Player player) player.displayClientMessage(message, actionBar);
    }

    // Burrowing

    public boolean isBurrowed() {
        return this.getHealth() < this.getMaxHealth() * BURROW_HEALTH_RATIO;
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return !isBurrowed() && super.canBeSeenAsEnemy();
    }

    @Override
    public boolean isPreventingPlayerRest(@NotNull Player player) {
        return TamedRules.preventsPlayerRest(this) && super.isPreventingPlayerRest(player);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return TamedRules.allowsDespawn(this) && super.removeWhenFarAway(distance);
    }

    // Interaction

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        if (!isTamed() || !isOwnedBy(player)) return super.mobInteract(player, hand);

        ItemStack stack = player.getItemInHand(hand);
        float healed = healAmount(stack);
        if (healed > 0.0F && this.getHealth() < this.getMaxHealth()) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            this.heal(healed);
            spawnParticles(ParticleTypes.HEART, 6);
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }

        if (!this.level().isClientSide()) {
            cycleCommand();
            this.jumping = false;
            this.getNavigation().stop();
            this.setTarget(null);
            player.displayClientMessage(statusMessage(), true);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide());
    }

    private void cycleCommand() {
        if (isOrderedToSit()) {
            setOrderedToSit(false);
            setAttackMode(MODE_MELEE);
        } else if (isMeleeMode()) {
            setAttackMode(MODE_RANGED);
        } else {
            setOrderedToSit(true);
        }
    }

    private Component statusMessage() {
        String command = isOrderedToSit() ? "sit" : isMeleeMode() ? "melee" : "ranged";
        return Component.translatable("entity.fangs_n_claws.purple_grub.status",
                Component.translatable("entity.fangs_n_claws.purple_grub.command." + command),
                getGrubLevel(), this.experience, XP_PER_LEVEL, this.meleeKills, this.rangedKills);
    }

    private float healAmount(ItemStack stack) {
        if (stack.is(Items.SPIDER_EYE))           return SPIDER_EYE_HEAL;
        if (stack.is(Items.FERMENTED_SPIDER_EYE)) return FERMENTED_SPIDER_EYE_HEAL;
        return 0.0F;
    }

    private void spawnParticles(ParticleOptions particle, int count) {
        if (!(this.level() instanceof ServerLevel server)) return;
        server.sendParticles(particle,
                this.getX(), this.getY() + this.getBbHeight() + 0.2, this.getZ(),
                count, this.getBbWidth() * 0.5, 0.3, this.getBbWidth() * 0.5, 0.02);
    }

    // Sound

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundsRegistry.PURPLE_GRUB_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(@NotNull DamageSource source) {
        return SoundsRegistry.PURPLE_GRUB_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundsRegistry.PURPLE_GRUB_DEATH.get();
    }

    @Override
    protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
        this.playSound(SoundEvents.SPIDER_STEP, STEP_VOLUME, STEP_PITCH);
    }

    // AI

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PurpleGrubBurrowGoal(this));
        this.goalSelector.addGoal(1, new MonsterSitGoal<>(this));
        this.goalSelector.addGoal(2, new BiteAttackGoal());
        this.goalSelector.addGoal(2, new SpitAttackGoal());
        this.goalSelector.addGoal(3, new MonsterFollowOwnerGoal<>(this, FOLLOW_SPEED,
                FOLLOW_START, FOLLOW_STOP, FOLLOW_TELEPORT));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new MonsterOwnerHurtByTargetGoal<>(this));
        this.targetSelector.addGoal(1, new MonsterOwnerHurtTargetGoal<>(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return !isTamed() && super.canUse();
            }
        });
    }

    @Override
    protected @NotNull AABB getAttackBoundingBox() {
        return super.getAttackBoundingBox().inflate(BITE_REACH, 0.0, BITE_REACH);
    }

    // Spit

    @Override
    public void performRangedAttack(@NotNull LivingEntity target, float velocityFactor) {
        if (this.spitTick != NOT_SPITTING || this.biteTick != NOT_BITING || isBurrowed()) return;

        this.triggerAnim("attack_controller", "spit");
        this.spitTarget = target;
        this.spitTick   = 0;
    }

    private void tickSpit() {
        if (this.spitTick == NOT_SPITTING) return;

        if (isBurrowed()) {
            this.spitTick   = NOT_SPITTING;
            this.spitTarget = null;
            return;
        }

        this.spitTick++;
        if (this.spitTick == SPIT_RELEASE_TICK) releaseSpit();
        if (this.spitTick >= SPIT_ANIM_TICKS) {
            this.spitTick   = NOT_SPITTING;
            this.spitTarget = null;
        }
    }

    private void releaseSpit() {
        if (this.spitTarget == null || !this.spitTarget.isAlive()) return;

        Vec3 muzzle = headPosition();
        Vec3 aim = aimAt(muzzle, this.spitTarget);

        AcidSplitProjectile spit = new AcidSplitProjectile(this.level(), this);
        spit.setScale(SPIT_SCALE);
        spit.setDamage(SPIT_DAMAGE * levelMultiplier());
        spit.setPos(muzzle.x, muzzle.y, muzzle.z);
        spit.shoot(aim.x, aim.y, aim.z, SPIT_VELOCITY, SPIT_SPREAD);
        this.level().addFreshEntity(spit);

        this.playSound(SoundsRegistry.PURPLE_GRUB_SPLIT.get(), SPIT_VOLUME,
                SPIT_PITCH_BASE + this.random.nextFloat() * SPIT_PITCH_SPREAD);
    }

    private Vec3 aimAt(Vec3 muzzle, LivingEntity target) {
        double dx = target.getX() - muzzle.x;
        double dy = target.getY(0.5) - muzzle.y;
        double dz = target.getZ() - muzzle.z;

        double flightTicks = Math.sqrt(dx * dx + dz * dz) / SPIT_VELOCITY;
        double drop = SPIT_GRAVITY * flightTicks * flightTicks / 2.0;
        return new Vec3(dx, dy + drop, dz);
    }

    private Vec3 headPosition() {
        Vec3 forward = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        return this.position()
                .add(0.0, HEAD_HEIGHT * this.getScale(), 0.0)
                .add(forward.scale(HEAD_FORWARD * this.getScale()));
    }

    // Bite

    private void startBite() {
        this.biteTick = 0;
        this.triggerAnim("attack_controller", "bite");
    }

    private void tickBite() {
        if (this.biteTick == NOT_BITING) return;
        if (isBurrowed()) {
            this.biteTick = NOT_BITING;
            return;
        }

        this.biteTick++;
        if (this.biteTick == BITE_SOUND_TICK) {
            this.playSound(SoundsRegistry.PURPLE_GRUB_BITE.get(), 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
        }
        LivingEntity target = this.getTarget();
        if (this.biteTick == BITE_HIT_TICK && target != null && target.isAlive()
                && this.isWithinMeleeAttackRange(target)) {
            this.doHurtTarget(target);
        }
        if (this.biteTick >= BITE_ANIM_TICKS) this.biteTick = NOT_BITING;
    }

    private class BiteAttackGoal extends MeleeAttackGoal {

        BiteAttackGoal() {
            super(PurpleGrubEntity.this, BITE_CHASE_SPEED, true);
        }

        @Override
        public boolean canUse() {
            return isMeleeMode() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return isMeleeMode() && super.canContinueToUse();
        }

        @Override
        protected void checkAndPerformAttack(@NotNull LivingEntity target) {
            if (biteTick != NOT_BITING || spitTick != NOT_SPITTING || !this.canPerformAttack(target)) return;
            this.resetAttackCooldown();
            startBite();
        }
    }

    private class SpitAttackGoal extends RangedAttackGoal {

        SpitAttackGoal() {
            super(PurpleGrubEntity.this, 1.0, SPIT_INTERVAL, SPIT_RANGE);
        }

        @Override
        public boolean canUse() {
            return !isMeleeMode() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !isMeleeMode() && super.canContinueToUse();
        }
    }

    // Tick

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) return;
        tickSpit();
        tickBite();
        if (this.tickCount % LEVEL_CHECK_INTERVAL == 0) {
            pruneHits();
            tryLevelUp();
        }
    }

    private void pruneHits() {
        Iterator<HitRecord> it = this.recentHits.values().iterator();
        while (it.hasNext()) {
            if (this.tickCount - it.next().tick() > HIT_MEMORY_TICKS) it.remove();
        }
    }

    // Save data

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        TamedData.save(tag, this);
        tag.putInt("AttackMode", getAttackMode());
        tag.putInt("GrubLevel", getGrubLevel());
        tag.putInt("GrubXp", this.experience);
        tag.putInt("MeleeKills", this.meleeKills);
        tag.putInt("RangedKills", this.rangedKills);
        tag.putBoolean("LastKillRanged", this.lastKillRanged);
        tag.putLong("LastLevelUpDay", this.lastLevelUpDay);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        setGrubLevel(tag.contains("GrubLevel") ? tag.getInt("GrubLevel") : BASE_LEVEL);
        super.readAdditionalSaveData(tag);
        TamedData.load(tag, this);
        if (tag.contains("AttackMode")) setAttackMode(tag.getInt("AttackMode"));
        else if (isTamed()) setAttackMode(MODE_MELEE);
        this.experience = tag.getInt("GrubXp");
        this.meleeKills = tag.getInt("MeleeKills");
        this.rangedKills = tag.getInt("RangedKills");
        this.lastKillRanged = tag.getBoolean("LastKillRanged");
        this.lastLevelUpDay = tag.contains("LastLevelUpDay") ? tag.getLong("LastLevelUpDay") : -1L;
    }

    // Animation

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, "movement", MOVEMENT_TRANSITION, state -> {
            if (this.isOrderedToSit() || this.isBurrowed()) return state.setAndContinue(SIT_ANIM);
            return state.isMoving() ? state.setAndContinue(WALK_ANIM)
                                    : state.setAndContinue(IDLE_ANIM);
        }));

        registrar.add(new AnimationController<>(this, "attack_controller", ATTACK_TRANSITION, state -> PlayState.STOP)
                .triggerableAnim("spit", SPIT_ANIM)
                .triggerableAnim("bite", BITE_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }
}
