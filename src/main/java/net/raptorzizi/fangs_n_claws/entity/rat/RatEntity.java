package net.raptorzizi.fangs_n_claws.entity.rat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.raptorzizi.fangs_n_claws.registries.MobEffectsRegistry;
import net.raptorzizi.fangs_n_claws.registries.ParticlesRegistry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.raptorzizi.fangs_n_claws.entity.tame.TamableCreature;
import net.raptorzizi.fangs_n_claws.entity.tame.TamedRules;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;
import net.raptorzizi.fangs_n_claws.registries.SoundsRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;
import java.util.UUID;

public class RatEntity extends TamableAnimal implements NeutralMob, GeoEntity, TamableCreature {

    // Variants
    public static final int VARIANT_GRAY = 0;
    public static final int VARIANT_BROWN = 1;
    public static final int VARIANT_BLACK = 2;
    public static final int VARIANT_LIGHT_GRAY = 3;
    public static final int VARIANT_ALBINO = 4;
    private static final int COMMON_VARIANTS = 4;
    private static final float ALBINO_CHANCE = 0.02F;
    private static final String[] VARIANT_NAMES = {"gray", "brown", "black", "light_gray", "albinos"};

    // Taming
    private static final int TAME_CHANCE = 3;
    private static final float CHEESE_HEAL = 4.0F;

    // Anger, like the wolf
    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);

    // Synched data
    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(RatEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> EATING =
            SynchedEntityData.defineId(RatEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> JOB =
            SynchedEntityData.defineId(RatEntity.class, EntityDataSerializers.INT);
    private static final int NO_JOB = -1;
    private static final float RABIES_SPAWN_CHANCE = 0.03F;
    private static final int RABIES_SKULL_CHANCE = 40;
    private static final EntityDataAccessor<Boolean> RABID =
            SynchedEntityData.defineId(RatEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CURE_TICKS =
            SynchedEntityData.defineId(RatEntity.class, EntityDataSerializers.INT);
    private static final int CURE_DURATION = 100;
    private static final EntityDataAccessor<Integer> COLLAR_COLOR =
            SynchedEntityData.defineId(RatEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> CARRIED =
            SynchedEntityData.defineId(RatEntity.class, EntityDataSerializers.ITEM_STACK);

    private static final int HARVEST_SLOTS = 9;
    private static final int HOME_RADIUS = 16;
    private final SimpleContainer harvest = new SimpleContainer(HARVEST_SLOTS);
    @Nullable
    private BlockPos workstation;

    // Animations
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation SIT_ANIM = RawAnimation.begin().thenLoop("sit");
    private static final RawAnimation EAT_ANIM = RawAnimation.begin().thenLoop("eat");
    private static final RawAnimation ON_HEAD_ANIM = RawAnimation.begin().thenLoop("on_head");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    private int remainingPersistentAngerTime;
    @Nullable
    private UUID persistentAngerTarget;
    private boolean headDismountArmed;
    private boolean sittingBeforeHead;

    public RatEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        this.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.SAFE_FALL_DISTANCE, 15.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, VARIANT_GRAY);
        builder.define(EATING, false);
        builder.define(CARRIED, ItemStack.EMPTY);
        builder.define(COLLAR_COLOR, DyeColor.RED.getId());
        builder.define(CURE_TICKS, 0);
        builder.define(RABID, false);
        builder.define(JOB, NO_JOB);
    }

    // Variant

    public int getVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int variant) {
        this.entityData.set(VARIANT, Math.floorMod(variant, VARIANT_NAMES.length));
    }

    public String variantName() {
        return VARIANT_NAMES[getVariant()];
    }

    private static int randomVariant(RandomSource random) {
        return random.nextFloat() < ALBINO_CHANCE ? VARIANT_ALBINO : random.nextInt(COMMON_VARIANTS);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty,
                                        @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData spawnData) {
        this.setVariant(randomVariant(level.getRandom()));
        if (level.getRandom().nextFloat() < RABIES_SPAWN_CHANCE) this.infectWithRabies();
        return super.finalizeSpawn(level, difficulty, spawnType, spawnData);
    }

    // Rabies

    public static boolean hasRabies(@Nullable Entity entity) {
        return entity instanceof LivingEntity living && living.hasEffect(MobEffectsRegistry.RABIES);
    }

    public boolean isRabid() {
        return this.level().isClientSide ? this.entityData.get(RABID) : this.hasEffect(MobEffectsRegistry.RABIES);
    }

    public void infectWithRabies() {
        if (this.level().isClientSide || this.isRabid()) return;
        this.addEffect(rabiesInstance());
    }

    private static MobEffectInstance rabiesInstance() {
        return new MobEffectInstance(MobEffectsRegistry.RABIES, MobEffectInstance.INFINITE_DURATION, 0, false, false, true);
    }

    private void spawnRabiesParticles() {
        if (!this.isRabid() || this.isInvisible() || this.random.nextInt(RABIES_SKULL_CHANCE) != 0) return;
        this.level().addParticle(ParticlesRegistry.RABIES_SKULL.get(),
                this.getRandomX(0.6), this.getY() + this.getBbHeight() + 0.2, this.getRandomZ(0.6), 0.0, 0.0, 0.0);
    }

    // Cure

    public boolean isCuring() {
        return this.entityData.get(CURE_TICKS) > 0;
    }

    private void startCuring() {
        this.entityData.set(CURE_TICKS, CURE_DURATION);
        this.setTarget(null);
        this.navigation.stop();
        this.playSound(SoundEvents.ZOMBIE_VILLAGER_CURE, 0.5F, 1.8F);
    }

    private void tickCuring() {
        int ticks = this.entityData.get(CURE_TICKS);
        if (ticks <= 0 || this.level().isClientSide) return;
        this.navigation.stop();
        if (this.getTarget() != null) this.setTarget(null);
        this.stopBeingAngry();
        if (--ticks > 0) {
            this.entityData.set(CURE_TICKS, ticks);
            return;
        }
        this.entityData.set(CURE_TICKS, 0);
        this.removeEffect(MobEffectsRegistry.RABIES);
        this.entityData.set(RABID, false);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + this.getBbHeight() + 0.2,
                    this.getZ(), 4, 0.25, 0.1, 0.25, 0.0);
        }
        this.playSound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED, 0.5F, 1.8F);
    }

    private boolean isRabiesVictim(LivingEntity entity) {
        return this.isRabid() && entity != this && !hasRabies(entity) && !(entity instanceof ArmorStand);
    }

    private void tickRabies() {
        if (this.level().isClientSide) {
            spawnRabiesParticles();
            return;
        }
        this.entityData.set(RABID, this.isRabid());
        if (!this.isRabid()) return;
        MobEffectInstance rabies = this.getEffect(MobEffectsRegistry.RABIES);
        if (rabies != null && rabies.isVisible()) {
            this.removeEffect(MobEffectsRegistry.RABIES);
            this.addEffect(rabiesInstance());
        }
        if (this.isOrderedToSit()) this.setOrderedToSit(false);
        if (this.isOnHead()) this.stopRiding();
    }

    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && this.isRabid() && target instanceof RatEntity rat && !rat.isRabid()) {
            rat.infectWithRabies();
            this.setTarget(null);
        }
        return hit;
    }

    // Eating

    public DyeColor getCollarColor() {
        return DyeColor.byId(this.entityData.get(COLLAR_COLOR));
    }

    public void setCollarColor(DyeColor color) {
        this.entityData.set(COLLAR_COLOR, color.getId());
    }

    public SimpleContainer getHarvest() {
        return this.harvest;
    }

    public ItemStack storeHarvest(ItemStack stack) {
        ItemStack rest = this.harvest.addItem(stack);
        updateCarried();
        return rest;
    }

    public void updateCarried() {
        ItemStack shown = ItemStack.EMPTY;
        for (int slot = 0; slot < this.harvest.getContainerSize(); slot++) {
            ItemStack stack = this.harvest.getItem(slot);
            if (!stack.isEmpty()) {
                shown = stack.copyWithCount(1);
                break;
            }
        }
        this.entityData.set(CARRIED, shown);
    }

    public ItemStack getMouthItem() {
        ItemStack held = this.getMainHandItem();
        return held.isEmpty() ? this.entityData.get(CARRIED) : held;
    }

    private void setHomeHere() {
        if (this.workstation != null && !this.workstation.closerToCenterThan(this.position(), HOME_RADIUS)) {
            this.setWorkstation(null);
        }
        this.restrictTo(this.workstation != null ? this.workstation : this.blockPosition(), HOME_RADIUS);
    }

    // Farmer job

    @Nullable
    public RatWork.Job getJob() {
        int job = this.entityData.get(JOB);
        return job >= 0 && job < RatWork.Job.values().length ? RatWork.Job.values()[job] : null;
    }

    @Nullable
    public BlockPos getWorkstation() {
        return this.workstation;
    }

    public void setWorkstation(@Nullable BlockPos pos) {
        this.workstation = pos;
        RatWork.Job job = pos != null ? RatWork.jobOf(this.level().getBlockState(pos)) : null;
        this.entityData.set(JOB, job != null ? job.ordinal() : NO_JOB);
        if (pos != null) this.restrictTo(pos, HOME_RADIUS);
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        for (ItemStack stack : this.harvest.removeAllItems()) this.spawnAtLocation(stack);
        updateCarried();
    }

    public boolean isEating() {
        return this.entityData.get(EATING);
    }

    public void setEating(boolean eating) {
        this.entityData.set(EATING, eating);
    }

    public void nibbleHeldItem() {
        ItemStack held = this.getMainHandItem();
        if (held.isEmpty() || !(this.level() instanceof ServerLevel server)) return;
        server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, held),
                this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 4, 0.1, 0.05, 0.1, 0.05);
        this.playSound(SoundEvents.GENERIC_EAT, 0.6F, 1.3F + this.random.nextFloat() * 0.3F);
    }

    // Taming

    @Override
    public boolean isTamed() {
        return this.isTame();
    }

    @Override
    public boolean isFood(@NotNull ItemStack stack) {
        return stack.is(ItemsRegistry.CHEESE.get());
    }

    public static boolean isCheese(ItemStack stack) {
        return stack.is(ItemsRegistry.CHEESE.get()) || stack.is(ItemsRegistry.CHEESE_BLOCK.get());
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Level level = this.level();

        if (this.isRabid()) {
            if (!stack.is(Items.GOLDEN_APPLE) && !stack.is(Items.ENCHANTED_GOLDEN_APPLE) || this.isCuring()) {
                return InteractionResult.PASS;
            }
            if (!player.getAbilities().instabuild) stack.shrink(1);
            if (!level.isClientSide) this.startCuring();
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.POISONOUS_POTATO) && !this.isBaby()) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            this.playSound(SoundEvents.GENERIC_EAT, 0.6F, 1.3F);
            this.infectWithRabies();
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (this.isTame()) {
            if (!this.isOwnedBy(player)) return InteractionResult.PASS;
            return interactTamed(player, stack, level);
        }

        if (!stack.is(ItemsRegistry.CHEESE.get()) || this.isAngry()) return super.mobInteract(player, hand);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        if (!level.isClientSide) {
            if (this.random.nextInt(TAME_CHANCE) == 0) {
                this.tame(player);
                this.navigation.stop();
                this.setTarget(null);
                this.setOrderedToSit(true);
                level.broadcastEntityEvent(this, (byte) 7);
            } else {
                level.broadcastEntityEvent(this, (byte) 6);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private InteractionResult interactTamed(Player player, ItemStack stack, Level level) {
        if (stack.getItem() instanceof DyeItem dye && dye.getDyeColor() != this.getCollarColor()) {
            if (!level.isClientSide) {
                this.setCollarColor(dye.getDyeColor());
                if (!player.getAbilities().instabuild) stack.shrink(1);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(ItemsRegistry.CHEESE.get()) && this.getHealth() < this.getMaxHealth()) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            this.heal(CHEESE_HEAL);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (player.isShiftKeyDown() && !this.isBaby()) {
            if (!level.isClientSide && !this.isPassenger() && player.getPassengers().isEmpty()) {
                climbOnHead(player);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (this.isFood(stack) && !this.isPassenger()) {
            if (this.isBaby()) {
                if (!player.getAbilities().instabuild) stack.shrink(1);
                this.ageUp(getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (this.canFallInLove()) {
                if (!player.getAbilities().instabuild) stack.shrink(1);
                if (!level.isClientSide) this.setInLove(player);
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        if (!level.isClientSide && !this.isPassenger()) {
            this.setOrderedToSit(!this.isOrderedToSit());
            if (!this.isOrderedToSit()) setHomeHere();
            this.jumping = false;
            this.navigation.stop();
            this.setTarget(null);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void climbOnHead(Player player) {
        this.sittingBeforeHead = this.isOrderedToSit();
        this.headDismountArmed = false;
        this.navigation.stop();
        this.setTarget(null);
        this.startRiding(player, true);
        syncPassengersToRider(player);
        this.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.6F, 1.5F);
    }

    private static void syncPassengersToRider(Entity vehicle) {
        if (vehicle instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetPassengersPacket(serverPlayer));
        }
    }

    @Override
    public void stopRiding() {
        Entity vehicle = this.getVehicle();
        super.stopRiding();
        if (vehicle != null && !this.level().isClientSide) syncPassengersToRider(vehicle);
    }

    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                if (!RatEntity.this.isInSittingPose()) super.clientTick();
            }
        };
    }

    public boolean isOnHead() {
        return this.getVehicle() instanceof Player;
    }

    private void tickOnHead() {
        if (!(this.getVehicle() instanceof Player player)) return;

        float yaw = player.getYHeadRot();
        this.setYRot(yaw);
        this.yRotO = yaw;
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
        if (this.level().isClientSide) return;

        if (!player.isShiftKeyDown()) {
            this.headDismountArmed = true;
        } else if (this.headDismountArmed || !this.isOwnedBy(player)) {
            this.stopRiding();
            this.setOrderedToSit(this.sittingBeforeHead);
            setHomeHere();
        }
    }

    @Override
    public boolean isInvulnerableTo(@NotNull DamageSource source) {
        if (this.isPassenger() && source.is(DamageTypes.IN_WALL)) return true;
        return super.isInvulnerableTo(source);
    }

    // Anger

    @Override
    public int getRemainingPersistentAngerTime() {
        return this.remainingPersistentAngerTime;
    }

    @Override
    public void setRemainingPersistentAngerTime(int time) {
        this.remainingPersistentAngerTime = time;
    }

    @Nullable
    @Override
    public UUID getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }

    @Override
    public void setPersistentAngerTarget(@Nullable UUID target) {
        this.persistentAngerTarget = target;
    }

    @Override
    public void startPersistentAngerTimer() {
        this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (this.isBaby() || this.isCuring() || (this.isRabid() && hasRabies(target))) target = null;
        super.setTarget(target);
        if (target != null && !this.isTame() && !target.getUUID().equals(this.persistentAngerTarget)
                && !this.level().isClientSide) {
            this.setPersistentAngerTarget(target.getUUID());
            this.startPersistentAngerTimer();
        }
    }

    // AI

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new OnHeadGoal());
        this.goalSelector.addGoal(0, new CuringGoal());
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.3F));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(4, new RatEatCheeseBlockGoal(this));
        this.goalSelector.addGoal(5, new RatEatHeldFoodGoal(this));
        this.goalSelector.addGoal(6, new RatFarmGoal(this));
        this.goalSelector.addGoal(6, new RatCookGoal(this));
        this.goalSelector.addGoal(7, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(9, new RatRaidChestGoal(this));
        this.goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(11, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                this::isRabiesVictim));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                this::isAngryAt));
        this.targetSelector.addGoal(5, new ResetUniversalAngerTargetGoal<>(this, false));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.updatePersistentAnger((ServerLevel) this.level(), true);
    }

    @Override
    public void tick() {
        super.tick();
        tickCuring();
        tickRabies();
        tickOnHead();
    }

    // Breeding

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(@NotNull ServerLevel level, @NotNull AgeableMob other) {
        RatEntity baby = EntityRegistry.RAT.get().create(level);
        if (baby == null) return null;
        int parentVariant = this.random.nextBoolean() || !(other instanceof RatEntity rat)
                ? this.getVariant() : rat.getVariant();
        baby.setVariant(this.random.nextFloat() < ALBINO_CHANCE ? VARIANT_ALBINO : parentVariant);
        UUID owner = this.getOwnerUUID();
        if (owner != null && this.isTame()) {
            baby.setOwnerUUID(owner);
            baby.setTame(true, true);
        }
        return baby;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return TamedRules.allowsDespawn(this);
    }

    // Sounds

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundsRegistry.RAT_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(@NotNull DamageSource source) {
        return SoundsRegistry.RAT_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundsRegistry.RAT_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return 0.5F;
    }

    // Save

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", getVariant());
        tag.put("Harvest", this.harvest.createTag(this.registryAccess()));
        if (this.hasRestriction()) tag.put("Home", NbtUtils.writeBlockPos(this.getRestrictCenter()));
        if (this.workstation != null) tag.put("Workstation", NbtUtils.writeBlockPos(this.workstation));
        tag.putInt("Job", this.entityData.get(JOB));
        tag.putByte("CollarColor", (byte) this.getCollarColor().getId());
        tag.putInt("CureTicks", this.entityData.get(CURE_TICKS));
        this.addPersistentAngerSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setVariant(tag.getInt("Variant"));
        this.harvest.fromTag(tag.getList("Harvest", Tag.TAG_COMPOUND), this.registryAccess());
        updateCarried();
        NbtUtils.readBlockPos(tag, "Home").ifPresent(home -> this.restrictTo(home, HOME_RADIUS));
        this.workstation = NbtUtils.readBlockPos(tag, "Workstation").orElse(null);
        this.entityData.set(JOB, this.workstation != null && tag.contains("Job") ? tag.getInt("Job") : NO_JOB);
        this.entityData.set(CURE_TICKS, tag.getInt("CureTicks"));
        if (tag.contains("CollarColor")) this.setCollarColor(DyeColor.byId(tag.getInt("CollarColor")));
        this.readPersistentAngerSaveData(this.level(), tag);
    }

    // Animation

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, "movement", 4, state -> {
            boolean baby = this.isBaby();
            if (this.isOnHead()) return state.setAndContinue(baby ? SIT_ANIM : ON_HEAD_ANIM);
            if (this.isEating()) return state.setAndContinue(baby ? IDLE_ANIM : EAT_ANIM);
            if (this.isInSittingPose()) return state.setAndContinue(SIT_ANIM);
            return state.setAndContinue(state.isMoving() ? WALK_ANIM : IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    // Goals

    private class CuringGoal extends Goal {

        CuringGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return isCuring();
        }

        @Override
        public void start() {
            getNavigation().stop();
            setEating(false);
        }
    }

    private class OnHeadGoal extends Goal {

        OnHeadGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return isOnHead();
        }

        @Override
        public void start() {
            getNavigation().stop();
            setEating(false);
        }
    }
}
