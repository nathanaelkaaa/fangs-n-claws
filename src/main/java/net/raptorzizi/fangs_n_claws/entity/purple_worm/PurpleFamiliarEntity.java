package net.raptorzizi.fangs_n_claws.entity.purple_worm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.raptorzizi.fangs_n_claws.entity.tame.TamableCreature;
import net.raptorzizi.fangs_n_claws.entity.tame.TamedData;
import net.raptorzizi.fangs_n_claws.registries.SoundsRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Optional;
import java.util.UUID;

public abstract class PurpleFamiliarEntity extends PathfinderMob implements GeoEntity, TamableCreature {

    // Taming
    private static final int TAME_CHANCE = 3;
    private static final float SPIDER_EYE_HEAL = 20.0F;
    private static final float FERMENTED_SPIDER_EYE_HEAL = 40.0F;

    // Follow owner
    protected static final double FOLLOW_SPEED = 1.2;
    protected static final float FOLLOW_START = 6.0F;
    protected static final float FOLLOW_STOP = 2.5F;
    protected static final float FOLLOW_TELEPORT = 24.0F;

    // NoOwner special attack
    private static final int NO_OWNER_SPECIAL_COOLDOWN = 200;
    private static final int NO_OWNER_SPECIAL_JITTER = 40;
    private static final int NO_OWNER_SPECIAL_FIRST_DELAY = 60;

    // Step sound
    private static final float STEP_VOLUME = 0.15F;

    // Synched data
    private static final EntityDataAccessor<Boolean> TAMED =
            SynchedEntityData.defineId(PurpleFamiliarEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ORDERED_TO_SIT =
            SynchedEntityData.defineId(PurpleFamiliarEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> OWNER =
            SynchedEntityData.defineId(PurpleFamiliarEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    protected PurpleFamiliarEntity(EntityType<? extends PurpleFamiliarEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TAMED, false);
        builder.define(ORDERED_TO_SIT, false);
        builder.define(OWNER, Optional.empty());
    }

    // Taming

    @Override
    public boolean isTamed() { return this.entityData.get(TAMED); }

    @Override
    @Nullable
    public UUID getOwnerUUID() { return this.entityData.get(OWNER).orElse(null); }

    @Override
    public void setOwnerUUID(@Nullable UUID uuid) {
        this.entityData.set(OWNER, Optional.ofNullable(uuid));
        this.entityData.set(TAMED, uuid != null);
    }

    @Override
    public boolean isOrderedToSit() { return this.entityData.get(ORDERED_TO_SIT); }

    @Override
    public void setOrderedToSit(boolean sit) { this.entityData.set(ORDERED_TO_SIT, sit); }

    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new FamiliarBodyControl(this);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    // Horn order

    public abstract void onHornCommand(LivingEntity target);

    protected abstract boolean canStartSpecial(LivingEntity target);

    public boolean canHearHorn(Player player) {
        return isTamed() && isOwnedBy(player) && !isOrderedToSit() && this.isAlive();
    }

    // NoOwner special attack

    private int noOwnerSpecialCooldown = NO_OWNER_SPECIAL_FIRST_DELAY;

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && !isTamed()) tickNoOwnerSpecial();
    }

    private void tickNoOwnerSpecial() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            this.noOwnerSpecialCooldown = Math.max(this.noOwnerSpecialCooldown, NO_OWNER_SPECIAL_FIRST_DELAY);
            return;
        }
        if (this.noOwnerSpecialCooldown > 0) {
            this.noOwnerSpecialCooldown--;
            return;
        }
        if (!canStartSpecial(target)) return;
        onHornCommand(target);
        this.noOwnerSpecialCooldown = NO_OWNER_SPECIAL_COOLDOWN + this.random.nextInt(NO_OWNER_SPECIAL_JITTER * 2 + 1) - NO_OWNER_SPECIAL_JITTER;
    }

    // Interaction

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.GOAT_HORN)) return InteractionResult.PASS;

        if (!isTamed()) {
            if (!stack.is(Items.FERMENTED_SPIDER_EYE)) return super.mobInteract(player, hand);
            if (!this.level().isClientSide()) tryTame(player, stack);
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }

        if (!isOwnedBy(player)) return super.mobInteract(player, hand);

        float healed = healAmount(stack);
        if (healed > 0.0F && this.getHealth() < this.getMaxHealth()) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            this.heal(healed);
            spawnParticles(ParticleTypes.HEART);
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }

        if (!this.level().isClientSide()) {
            setOrderedToSit(!isOrderedToSit());
            this.jumping = false;
            this.getNavigation().stop();
            this.setTarget(null);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide());
    }

    private void tryTame(Player player, ItemStack stack) {
        if (!player.getAbilities().instabuild) stack.shrink(1);
        if (this.random.nextInt(TAME_CHANCE) != 0) {
            spawnParticles(ParticleTypes.SMOKE);
            return;
        }
        setOwnerUUID(player.getUUID());
        setOrderedToSit(true);
        this.getNavigation().stop();
        this.setTarget(null);
        this.setLastHurtByMob(null);
        spawnParticles(ParticleTypes.HEART);
    }

    private float healAmount(ItemStack stack) {
        if (stack.is(Items.SPIDER_EYE)) return SPIDER_EYE_HEAL;
        if (stack.is(Items.FERMENTED_SPIDER_EYE)) return FERMENTED_SPIDER_EYE_HEAL;
        return 0.0F;
    }

    private void spawnParticles(ParticleOptions particle) {
        if (!(this.level() instanceof ServerLevel server)) return;
        server.sendParticles(particle,
                this.getX(), this.getY() + this.getBbHeight() + 0.2, this.getZ(),
                7, this.getBbWidth() * 0.5, 0.3, this.getBbWidth() * 0.5, 0.02);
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
        this.playSound(SoundEvents.SPIDER_STEP, STEP_VOLUME, 1.0F);
    }

    // Save data

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        TamedData.save(tag, this);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        TamedData.load(tag, this);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }
}
