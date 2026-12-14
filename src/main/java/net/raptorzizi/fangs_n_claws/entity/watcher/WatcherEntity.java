package net.raptorzizi.fangs_n_claws.entity.watcher;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.registries.ParticlesRegistry;
import net.raptorzizi.fangs_n_claws.registries.SoundsRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.UUID;

public class WatcherEntity extends Monster implements GeoEntity {

    public static final int MAX_CONTROLLED = 4;
    private static final double CONTROL_RANGE = 32.0;
    private static final double RELEASE_RANGE = 64.0;
    private static final int ENRAGE_INTERVAL = 80;

    private static final int GAZE_INTERVAL = 1200;

    public static final double ABILITY_RANGE = 8.0;

    private static final double STARE_DISTANCE = 5.0;
    private static final double HOVER_HEIGHT = 2.0;
    private static final double GROUND_SCAN_DIST = 12;
    private static final double ROAM_RANGE = 10.0;
    private static final double FLY_SPEED = 0.12;
    private static final double CHASE_SPEED = 0.2;
    private static final double ARRIVE_THRESHOLD = 1.5;
    private static final int ROAM_COOLDOWN = 80;
    private static final float TURN_SPEED = 15.0F;

    public static final float SCALE = 2.0F;
    public static final float MODEL_EYE_HEIGHT = 0.47F;
    public static final float EYE_HEIGHT = MODEL_EYE_HEIGHT * SCALE;

    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Integer>[] LINKS = new EntityDataAccessor[MAX_CONTROLLED];
    static {
        for (int i = 0; i < MAX_CONTROLLED; i++)
            LINKS[i] = SynchedEntityData.defineId(WatcherEntity.class, EntityDataSerializers.INT);
    }

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final UUID[] controlled = new UUID[MAX_CONTROLLED];
    @Nullable private UUID gazedPlayer;
    private int nextGazeTick;
    @Nullable private Vec3 flyTarget;
    private int roamCooldown;
    public float appearanceAlpha = 1.0F;

    public WatcherEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.FLYING_SPEED, FLY_SPEED)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        for (EntityDataAccessor<Integer> link : LINKS) builder.define(link, -1);
    }

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    protected @NotNull BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                WatcherEntity.this.yBodyRot = WatcherEntity.this.yHeadRot;
            }
        };
    }

    @Override
    public int getMaxHeadXRot() {
        return 90;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    // Enderman control
    public int getLinkedId(int slot) {
        return this.entityData.get(LINKS[slot]);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) this.level();
        LivingEntity target = validTarget(this.getTarget());

        updateControlled(level, target);
        if (target == null) {
            this.gazedPlayer = null;
            return;
        }
        if (this.distanceTo(target) > ABILITY_RANGE || !this.hasLineOfSight(target)) return;

        if (target instanceof Player player
                && (!player.getUUID().equals(this.gazedPlayer) || this.tickCount >= this.nextGazeTick)) {
            this.gazedPlayer = player.getUUID();
            this.nextGazeTick = this.tickCount + GAZE_INTERVAL;
            gaze(level, player);
        }

        if (this.tickCount % ENRAGE_INTERVAL == 0) {
            int slot = freeSlot();
            if (slot >= 0) {
                EnderMan enderman = findEnderman(level, target);
                if (enderman != null) {
                    this.controlled[slot] = enderman.getUUID();
                    enrage(enderman, target);
                    enderman.setBeingStaredAt();
                    this.playSound(SoundsRegistry.WATCHER_LINK.get(), 1.0F, 1.0F);
                }
            }
        }
    }

    @Nullable
    private static LivingEntity validTarget(@Nullable LivingEntity target) {
        if (target == null || !target.isAlive()) return null;
        if (target instanceof Player player && (player.isSpectator() || player.isCreative())) return null;
        return target;
    }

    private void updateControlled(ServerLevel level, @Nullable LivingEntity target) {
        for (int i = 0; i < MAX_CONTROLLED; i++) {
            UUID uuid = this.controlled[i];
            Entity entity = uuid == null ? null : level.getEntity(uuid);
            if (uuid != null && (!(entity instanceof EnderMan enderman) || !enderman.isAlive()
                    || enderman.distanceToSqr(this) > RELEASE_RANGE * RELEASE_RANGE
                    || enderman == target
                    || (target == null && enderman.getTarget() == null))) {
                this.controlled[i] = null;
                entity = null;
            }
            if (entity instanceof EnderMan enderman && target != null && enderman.getTarget() != target)
                enrage(enderman, target);
            int id = entity == null ? -1 : entity.getId();
            if (this.entityData.get(LINKS[i]) != id) this.entityData.set(LINKS[i], id);
        }
    }

    private static void enrage(EnderMan enderman, LivingEntity target) {
        enderman.setPersistentAngerTarget(target.getUUID());
        enderman.startPersistentAngerTimer();
        enderman.setTarget(target);
    }

    private int freeSlot() {
        for (int i = 0; i < MAX_CONTROLLED; i++) if (this.controlled[i] == null) return i;
        return -1;
    }

    private boolean isControlled(UUID uuid) {
        for (UUID c : this.controlled) if (uuid.equals(c)) return true;
        return false;
    }

    @Nullable
    private EnderMan findEnderman(ServerLevel level, LivingEntity target) {
        return level.getEntitiesOfClass(EnderMan.class, this.getBoundingBox().inflate(CONTROL_RANGE),
                        e -> e.isAlive() && e != target && !isControlled(e.getUUID()))
                .stream()
                .min((a, b) -> Double.compare(a.distanceToSqr(this), b.distanceToSqr(this)))
                .orElse(null);
    }

    private void gaze(ServerLevel level, Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        level.sendParticles(serverPlayer, ParticlesRegistry.WATCHER_APPEARANCE.get(), true,
                player.getX(), player.getY(), player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        serverPlayer.playNotifySound(SoundsRegistry.WATCHER_STARE.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
    }

    // Flying

    @Override
    public boolean causeFallDamage(float distance, float multiplier, @NotNull DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, @NotNull BlockState state, @NotNull BlockPos pos) {
    }

    // Sounds

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundsRegistry.WATCHER_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(@NotNull DamageSource source) {
        return SoundsRegistry.WATCHER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundsRegistry.WATCHER_DEATH.get();
    }

    // NBT

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        ListTag list = new ListTag();
        for (UUID uuid : this.controlled) if (uuid != null) list.add(NbtUtils.createUUID(uuid));
        tag.put("Controlled", list);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        ListTag list = tag.getList("Controlled", Tag.TAG_INT_ARRAY);
        for (int i = 0; i < list.size() && i < MAX_CONTROLLED; i++)
            this.controlled[i] = NbtUtils.loadUUID(list.get(i));
    }

    // GeckoLib

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
        if (!this.level().isClientSide) tickMovement();
    }

    private void tickMovement() {
        LivingEntity target = this.getTarget();
        double groundY = findGroundY();
        double bob = Mth.sin(this.tickCount * 0.08F) * 0.4;

        if (target != null && target.isAlive()) {
            Vec3 eye = target.getEyePosition();
            Vec3 away = this.position().subtract(eye);
            Vec3 flat = new Vec3(away.x, 0.0, away.z);
            Vec3 offset = flat.lengthSqr() < 0.01 ? new Vec3(STARE_DISTANCE, 0.0, 0.0) : flat.normalize().scale(STARE_DISTANCE);
            this.flyTarget = eye.add(offset).add(0.0, 0.5 + bob, 0.0);
            faceToward(eye);
            if (this.hurtTime == 0) steerToward(this.flyTarget, CHASE_SPEED, 0.18);
            return;
        }

        if (--this.roamCooldown <= 0 || this.flyTarget == null
                || this.position().distanceTo(this.flyTarget) < ARRIVE_THRESHOLD) {
            this.flyTarget = pickRoamTarget(groundY);
            this.roamCooldown = ROAM_COOLDOWN;
        }
        if (this.flyTarget != null) {
            faceToward(this.flyTarget.add(0.0, EYE_HEIGHT, 0.0));
            steerToward(this.flyTarget, FLY_SPEED, 0.10);
        }
        if (!Double.isNaN(groundY)) {
            double dy = groundY + HOVER_HEIGHT + bob - this.getY();
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, dy * 0.06, 0.0));
        }
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, 0.12, 0.0));
            this.flyTarget = null;
        }
    }

    private double findGroundY() {
        BlockPos pos = this.blockPosition();
        for (int dy = 0; dy <= GROUND_SCAN_DIST; dy++) {
            BlockPos check = pos.below(dy);
            if (!this.level().getBlockState(check).isAir()) return check.getY() + 1.0;
        }
        return Double.NaN;
    }

    @Nullable
    private Vec3 pickRoamTarget(double groundY) {
        double baseY = Double.isNaN(groundY) ? this.getY() : groundY + HOVER_HEIGHT;
        double tx = this.getX() + (this.random.nextDouble() * 2.0 - 1.0) * ROAM_RANGE;
        double tz = this.getZ() + (this.random.nextDouble() * 2.0 - 1.0) * ROAM_RANGE;
        double ty = Mth.clamp(baseY + (this.random.nextDouble() * 2.0 - 1.0),
                this.level().getMinBuildHeight() + 2.0, this.level().getMaxBuildHeight() - 2.0);
        BlockPos pos = BlockPos.containing(tx, ty, tz);
        if (this.level().getBlockState(pos).blocksMotion() || !hasGroundBelow(pos)) return null;
        return new Vec3(tx, ty, tz);
    }

    private boolean hasGroundBelow(BlockPos pos) {
        BlockPos.MutableBlockPos cursor = pos.mutable();
        for (int i = 0; i < GROUND_SCAN_DIST; i++) {
            cursor.move(0, -1, 0);
            if (!this.level().getBlockState(cursor).isAir()) return true;
        }
        return false;
    }

    private void steerToward(Vec3 target, double speed, double lerpFactor) {
        Vec3 diff = target.subtract(this.position());
        if (diff.length() > 0.2)
            this.setDeltaMovement(this.getDeltaMovement().lerp(diff.normalize().scale(speed), lerpFactor));
    }

    private void faceToward(Vec3 target) {
        double dx = target.x - this.getX();
        double dy = target.y - (this.getY() + EYE_HEIGHT);
        double dz = target.z - this.getZ();
        double hDist = Math.sqrt(dx * dx + dz * dz);
        if (hDist * hDist + dy * dy < 0.01) return;
        float yaw = Mth.approachDegrees(this.getYHeadRot(), (float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG), TURN_SPEED);
        float pitch = (float) (-Mth.atan2(dy, hDist) * Mth.RAD_TO_DEG);
        this.setYRot(yaw);
        this.setYHeadRot(yaw);
        this.yBodyRot = yaw;
        this.setXRot(pitch);
    }
}
