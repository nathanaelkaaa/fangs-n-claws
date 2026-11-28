package net.raptorzizi.fangs_n_claws.entity.grappling_claw;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.advancement.FncAdvancements;
import net.raptorzizi.fangs_n_claws.registries.EnchantmentsRegistry;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;
import net.raptorzizi.fangs_n_claws.registries.SoundsRegistry;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Map;
import java.util.WeakHashMap;

public class GrapplingClawEntity extends ThrowableProjectile implements GeoEntity {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private static final EntityDataAccessor<Boolean> IN_BLOCK =
            SynchedEntityData.defineId(GrapplingClawEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> ROPE_LENGTH =
            SynchedEntityData.defineId(GrapplingClawEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> HOOKED_ID =
            SynchedEntityData.defineId(GrapplingClawEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PULLING =
            SynchedEntityData.defineId(GrapplingClawEntity.class, EntityDataSerializers.BOOLEAN);

    public static final double BASE_RANGE = 24.0;
    public static final double RANGE_PER_REACH_LEVEL = 8.0;
    private static final double ANCHORED_SLACK = 8.0;
    public static final double SEARCH_RANGE = BASE_RANGE + 3 * RANGE_PER_REACH_LEVEL + ANCHORED_SLACK;

    // Rope
    private static final float ROPE_SHRINK = 0.5F;
    private static final float ROPE_SLACK_OFF = 3.0F;
    private static final float MIN_ROPE_LENGTH = 1.5F;

    // Pull
    private static final double PULL_STRENGTH = 0.075;
    private static final double VERTICAL_PULL_BOOST = 1.1;

    private static final float BASE_DAMAGE = 3.0F;
    private static final float SCRATCH_DAMAGE_PER_LEVEL = 1.0F;

    // Yank
    private static final double YANK_HORIZONTAL_PER_BLOCK = 0.12;
    private static final double YANK_LIFT = 0.45;
    private static final double YANK_LIFT_PER_BLOCK_UP = 0.1;
    private static final double FLING_GRAVITY = 0.08;
    private static final double FLING_VERTICAL_DRAG = 0.98;
    private static final double FLING_HORIZONTAL_DRAG = 0.91;
    private static final double FLING_ARRIVAL_DISTANCE = 1.5;
    private static final int FLING_MAX_TICKS = 40;

    private static final Map<Player, GrapplingClawEntity> CLIENT_CASTS = new WeakHashMap<>();

    @Nullable
    private BlockPos attachedPos;
    private int scratchLevel;
    private double range = BASE_RANGE;
    private boolean silkTouch;
    private boolean itemCatcher;

    @Nullable
    private Vec3 flingVelocity;
    private int flingTicks;

    public GrapplingClawEntity(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    public GrapplingClawEntity(Player owner, Level level, ItemStack claw) {
        super(EntityRegistry.GRAPPLING_CLAW.get(), level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
        this.scratchLevel = EnchantmentsRegistry.getLevel(claw, level, EnchantmentsRegistry.SCRATCH);
        this.silkTouch = EnchantmentsRegistry.getLevel(claw, level, Enchantments.SILK_TOUCH) > 0;
        this.itemCatcher = EnchantmentsRegistry.getLevel(claw, level, EnchantmentsRegistry.ITEM_CATCHER) > 0;
        this.range = BASE_RANGE + EnchantmentsRegistry.getLevel(claw, level, EnchantmentsRegistry.REACH) * RANGE_PER_REACH_LEVEL;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(IN_BLOCK, false);
        builder.define(ROPE_LENGTH, 0.0F);
        builder.define(HOOKED_ID, 0);
        builder.define(PULLING, false);
    }

    public boolean isInBlock() {
        return this.entityData.get(IN_BLOCK);
    }

    @Nullable
    public Entity getHookedEntity() {
        int id = this.entityData.get(HOOKED_ID);
        return id > 0 ? this.level().getEntity(id - 1) : null;
    }

    public boolean isHookedToEntity() {
        return this.entityData.get(HOOKED_ID) > 0;
    }

    public boolean isPulling() {
        return this.entityData.get(PULLING);
    }

    public boolean isAnchored() {
        return this.isInBlock() || this.isHookedToEntity();
    }

    public float getRopeLength() {
        return this.entityData.get(ROPE_LENGTH);
    }

    @Nullable
    public Player getPlayerOwner() {
        return this.getOwner() instanceof Player player ? player : null;
    }

    @Nullable
    public static GrapplingClawEntity findFor(Player player) {
        AABB area = player.getBoundingBox().inflate(SEARCH_RANGE);
        return player.level().getEntitiesOfClass(GrapplingClawEntity.class, area, hook -> hook.getOwner() == player)
                .stream().findFirst().orElse(null);
    }

    public static boolean isCast(Player player) {
        GrapplingClawEntity hook = CLIENT_CASTS.get(player);
        return hook != null && !hook.isRemoved();
    }

    // Tick

    @Override
    public void tick() {
        Player player = this.getPlayerOwner();
        if (this.level().isClientSide && player != null) CLIENT_CASTS.put(player, this);
        if (!this.level().isClientSide && this.shouldDiscard(player)) {
            this.discard();
            return;
        }

        if (this.isInBlock()) {
            this.baseTick();
            if (player != null) this.pull(player);
            return;
        }
        Entity hooked = this.getHookedEntity();
        if (hooked != null) {
            this.setPos(hooked.getX(), hooked.getY(0.5), hooked.getZ());
            this.setDeltaMovement(Vec3.ZERO);
            this.baseTick();
            if (player != null && this.isPulling()) this.pull(player);
            if (player != null && this.flingVelocity != null && !this.level().isClientSide) this.carryFling(hooked, player);
            return;
        }
        if (this.isHookedToEntity()) {
            this.baseTick();
            return;
        }
        super.tick();
    }

    private boolean shouldDiscard(@Nullable Player player) {
        if (player == null || player.isRemoved() || !player.isAlive()) return true;
        if (!player.isHolding(ItemsRegistry.GRAPPLING_CLAW.get())) return true;
        double limit = this.isAnchored() ? this.range + ANCHORED_SLACK : this.range;
        if (this.distanceToSqr(player) > limit * limit) return true;
        if (this.isHookedToEntity()) {
            Entity hooked = this.getHookedEntity();
            return hooked == null || !hooked.isAlive();
        }
        return this.isInBlock() && this.attachedPos != null && this.level().getBlockState(this.attachedPos).isAir();
    }

    public void startPulling(Player player) {
        this.entityData.set(ROPE_LENGTH, ropeLengthFor(player, this.position()));
        this.entityData.set(PULLING, true);
    }

    public void yankHooked(Player player) {
        Entity hooked = this.getHookedEntity();
        double factor = hooked == null ? 0.0 : 1.0 - knockbackResistance(hooked);
        if (factor <= 0.0) {
            this.discard();
            return;
        }
        Vec3 toPlayer = player.position().subtract(hooked.position());
        Vec3 horizontal = new Vec3(toPlayer.x, 0.0, toPlayer.z).scale(YANK_HORIZONTAL_PER_BLOCK);
        double lift = YANK_LIFT + Math.max(toPlayer.y, 0.0) * YANK_LIFT_PER_BLOCK_UP;
        this.flingVelocity = new Vec3(horizontal.x, lift, horizontal.z).scale(factor);
        this.flingTicks = 0;
    }

    private static double knockbackResistance(Entity entity) {
        if (!(entity instanceof LivingEntity living)) return 0.0;
        return Mth.clamp(living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0.0, 1.0);
    }

    private void carryFling(Entity hooked, Player player) {
        Vec3 velocity = this.flingVelocity;
        hooked.move(MoverType.SELF, velocity);
        hooked.setDeltaMovement(Vec3.ZERO);
        hooked.resetFallDistance();
        hooked.hurtMarked = true;

        this.flingTicks++;
        this.flingVelocity = new Vec3(velocity.x * FLING_HORIZONTAL_DRAG, (velocity.y - FLING_GRAVITY) * FLING_VERTICAL_DRAG,
                velocity.z * FLING_HORIZONTAL_DRAG);

        boolean arrived = hooked.distanceTo(player) <= FLING_ARRIVAL_DISTANCE;
        boolean blocked = this.flingTicks > 2 && (hooked.horizontalCollision || hooked.onGround() && velocity.y < 0.0);
        if (arrived || blocked || this.flingTicks > FLING_MAX_TICKS) {
            hooked.setDeltaMovement(this.flingVelocity);
            this.discard();
        }
    }

    public boolean isFlinging() {
        return this.flingVelocity != null;
    }

    private static float ropeLengthFor(Player player, Vec3 anchor) {
        float distance = (float) player.getEyePosition().distanceTo(anchor);
        return Math.max(distance * ROPE_SHRINK - ROPE_SLACK_OFF, MIN_ROPE_LENGTH);
    }

    private void pull(Player player) {
        player.resetFallDistance();
        if (!this.level().isClientSide || !player.isLocalPlayer()) return;

        Vec3 toHook = this.position().subtract(player.getEyePosition());
        double distance = toHook.length();
        float length = this.getRopeLength();
        if (distance <= length || distance < 1.0E-4) return;

        double strength = distance / length * PULL_STRENGTH;
        player.addDeltaMovement(toHook.scale(1.0 / distance).multiply(strength, strength * VERTICAL_PULL_BOOST, strength));
    }

    // Collision

    @Override
    protected boolean canHitEntity(Entity target) {
        if (this.isAnchored()) return false;
        if (target instanceof ItemEntity) return this.itemCatcher && target.isAlive();
        return target instanceof LivingEntity && super.canHitEntity(target);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        this.setDeltaMovement(Vec3.ZERO);
        if (this.level().isClientSide) return;
        Entity target = result.getEntity();
        this.entityData.set(HOOKED_ID, target.getId() + 1);
        this.playClank();
        if (target instanceof LivingEntity && this.getOwner() instanceof ServerPlayer player) {
            FncAdvancements.grant(player, "forge/grapple");
        }
        if (target instanceof LivingEntity living && !this.silkTouch) {
            living.hurt(this.damageSources().thrown(this, this.getOwner()),
                    BASE_DAMAGE + this.scratchLevel * SCRATCH_DAMAGE_PER_LEVEL);
        }
    }

    public boolean isHookedToItem() {
        return this.getHookedEntity() instanceof ItemEntity;
    }

    public void retrieveItem(Player player) {
        if (this.getHookedEntity() instanceof ItemEntity item && item.isAlive()) {
            ItemStack stack = item.getItem().copy();
            if (!player.addItem(stack)) player.drop(stack, false);
            item.discard();
        }
        this.discard();
    }

    private void playClank() {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundsRegistry.GRAPPLING_CLAW_RETRIEVE.get(),
                SoundSource.NEUTRAL, 0.25F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        this.setDeltaMovement(Vec3.ZERO);
        this.setPos(result.getLocation());
        if (this.level().isClientSide) return;

        this.attachedPos = result.getBlockPos();
        this.entityData.set(IN_BLOCK, true);
        this.playClank();

        Player player = this.getPlayerOwner();
        if (player != null) this.entityData.set(ROPE_LENGTH, ropeLengthFor(player, result.getLocation()));
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    // Save

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("InBlock", this.isInBlock());
        tag.putFloat("RopeLength", this.getRopeLength());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(IN_BLOCK, tag.getBoolean("InBlock"));
        this.entityData.set(ROPE_LENGTH, tag.getFloat("RopeLength"));
    }

    // GeckoLib

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) { }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }
}
