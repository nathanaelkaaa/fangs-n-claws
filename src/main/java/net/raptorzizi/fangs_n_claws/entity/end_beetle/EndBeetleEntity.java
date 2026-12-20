package net.raptorzizi.fangs_n_claws.entity.end_beetle;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.registries.FluidRegistry;
import net.raptorzizi.fangs_n_claws.registries.MobEffectsRegistry;
import net.raptorzizi.fangs_n_claws.registries.SoundsRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class EndBeetleEntity extends PathfinderMob implements GeoEntity {

    public static final float SIZE = 0.8F;
    private static final double HALF = SIZE / 2.0;

    private static final double CRAWL_SPEED = 0.045;
    private static final double PANIC_SPEED = 0.11;
    private static final float MAX_TURN_RATE = 0.08F;
    private static final double NUDGE = 0.01;
    private static final double CORNER_REACH = 0.35;
    private static final double EPS = 1.0E-3;
    private static final double DESYNC_DISTANCE = 0.5;

    private static final int MIN_WALK = 40;
    private static final int MAX_WALK = 160;
    private static final int MIN_PAUSE = 20;
    private static final int MAX_PAUSE = 100;
    private static final int PANIC_TICKS = 60;

    // Sounds
    private static final double STEP_SOUND_DISTANCE = 0.4;
    private static final float STEP_VOLUME = 0.3F;
    private static final float AMBIENT_VOLUME = 0.6F;
    private static final int AMBIENT_INTERVAL = 160;

    private static final float ROT_SMOOTHING = 0.35F;
    public static final float MODEL_YAW = 90.0F;

    private static final byte DETACHED = -1;

    private static final EntityDataAccessor<Byte> SURFACE =
            SynchedEntityData.defineId(EndBeetleEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Float> HEADING =
            SynchedEntityData.defineId(EndBeetleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> CRAWLING =
            SynchedEntityData.defineId(EndBeetleEntity.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    private Vec3 anchor = Vec3.ZERO;
    private float turnRate;
    private int walkTicks;
    private int pauseTicks;
    private int panicTicks;
    private double stepSoundDistance;

    private final Quaternionf renderRot = new Quaternionf();
    private final Quaternionf prevRenderRot = new Quaternionf();
    private Vec3 renderOffset = Vec3.ZERO;
    private Vec3 prevRenderOffset = Vec3.ZERO;
    private boolean renderInit;

    public EndBeetleEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.FOLLOW_RANGE, 8.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SURFACE, DETACHED);
        builder.define(HEADING, 0.0F);
        builder.define(CRAWLING, false);
    }

    // Surface

    @Nullable
    public Direction getSurface() {
        byte id = this.entityData.get(SURFACE);
        return id < 0 ? null : Direction.from3DDataValue(id);
    }

    private void setSurface(@Nullable Direction surface) {
        this.entityData.set(SURFACE, surface == null ? DETACHED : (byte) surface.get3DDataValue());
        this.setNoGravity(surface != null);
    }

    public boolean isAttached() {
        return getSurface() != null;
    }

    // Tick

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            tickRender();
            return;
        }
        if (isAttached()) {
            crawl();
        } else if (this.onGround() && !this.isInLiquid()) {
            attach(Direction.DOWN, this.position(), headingFromYaw(this.getYRot()));
        }
    }

    @Override
    public void travel(@NotNull Vec3 input) {
        if (isAttached() && !this.level().isClientSide) {
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }
        super.travel(input);
    }

    private void attach(Direction surface, Vec3 point, Vec3 heading) {
        if (!isSupport(cellOf(point, surface).relative(surface), surface.getOpposite())) return;
        this.anchor = point;
        setSurface(surface);
        setHeading(surface, heading);
        this.setDeltaMovement(Vec3.ZERO);
        placeOnAnchor();
    }

    private void detach() {
        setSurface(null);
        this.entityData.set(CRAWLING, false);
    }

    private void crawl() {
        Direction surface = getSurface();
        this.resetFallDistance();

        Vec3 expected = positionFor(this.anchor, surface);
        BlockPos cell = cellOf(this.anchor, surface);
        if (this.position().distanceToSqr(expected) > DESYNC_DISTANCE * DESYNC_DISTANCE
                || this.isInLiquid()
                || this.isPassenger()
                || !isFree(cell)
                || !isSupport(cell.relative(surface), surface.getOpposite())) {
            detach();
            return;
        }

        boolean moving = wander();
        this.entityData.set(CRAWLING, moving);
        if (moving) {
            double speed = this.panicTicks > 0 ? PANIC_SPEED : CRAWL_SPEED;
            step(surface, cell, speed);
            tickStepSound(speed);
        }
        placeOnAnchor();
    }

    private boolean wander() {
        if (this.panicTicks > 0) {
            this.panicTicks--;
            turn(this.random.nextFloat() * 0.3F - 0.15F);
            return true;
        }
        if (this.pauseTicks > 0) {
            this.pauseTicks--;
            if (this.pauseTicks == 0) {
                this.walkTicks = Mth.nextInt(this.random, MIN_WALK, MAX_WALK);
                this.turnRate = 0.0F;
            }
            return false;
        }
        if (--this.walkTicks <= 0) {
            this.pauseTicks = Mth.nextInt(this.random, MIN_PAUSE, MAX_PAUSE);
            return false;
        }
        this.turnRate = Mth.clamp(this.turnRate + (this.random.nextFloat() - 0.5F) * 0.03F,
                -MAX_TURN_RATE, MAX_TURN_RATE);
        turn(this.turnRate);
        return true;
    }

    private void turn(float radians) {
        this.entityData.set(HEADING, Mth.wrapDegrees(getHeadingAngle() + radians * Mth.RAD_TO_DEG));
    }

    private void step(Direction surface, BlockPos cell, double speed) {
        Vec3 heading = getHeading(surface);
        Direction up = surface.getOpposite();

        BlockPos probeCell = cellOf(this.anchor.add(heading.scale(speed + CORNER_REACH)), surface);
        if (!probeCell.equals(cell)) {
            Direction probed = crossedDirection(cell, probeCell, heading, surface);
            BlockPos wall = cell.relative(probed);
            if (!isFree(wall)) {
                if (isSupport(wall, probed.getOpposite())) {
                    Vec3 upVec = Vec3.atLowerCornerOf(up.getNormal());
                    setSurface(probed);
                    setHeading(probed, upVec);
                    this.anchor = onBoundary(this.anchor, cell, probed).add(upVec.scale(CORNER_REACH));
                } else {
                    turnAround();
                }
                return;
            }
        }

        Vec3 next = this.anchor.add(heading.scale(speed));
        BlockPos nextCell = cellOf(next, surface);
        if (nextCell.equals(cell)) {
            this.anchor = next;
            return;
        }

        Direction crossed = crossedDirection(cell, nextCell, heading, surface);
        BlockPos ahead = cell.relative(crossed);
        Vec3 edge = onBoundary(this.anchor, cell, crossed);

        if (!isFree(ahead)) {
            turnAround();
            return;
        }

        BlockPos aheadSupport = ahead.relative(surface);
        if (isSupport(aheadSupport, up)) {
            this.anchor = next;
            return;
        }

        BlockPos support = cell.relative(surface);
        if (isFree(aheadSupport) && isSupport(support, crossed)) {
            Direction newSurface = crossed.getOpposite();
            Vec3 down = Vec3.atLowerCornerOf(surface.getNormal());
            setSurface(newSurface);
            setHeading(newSurface, down);
            this.anchor = edge.add(down.scale(NUDGE));
        } else {
            turnAround();
        }
    }

    private void turnAround() {
        turn((float) Math.PI + (this.random.nextFloat() - 0.5F));
        this.turnRate = 0.0F;
    }

    private static Direction crossedDirection(BlockPos from, BlockPos to, Vec3 heading, Direction surface) {
        Direction best = null;
        double bestWeight = -1.0;
        for (Direction.Axis axis : Direction.Axis.values()) {
            if (axis == surface.getAxis()) continue;
            int delta = to.get(axis) - from.get(axis);
            if (delta == 0) continue;
            double weight = Math.abs(heading.get(axis));
            if (weight > bestWeight) {
                bestWeight = weight;
                best = Direction.fromAxisAndDirection(axis,
                        delta > 0 ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE);
            }
        }
        return best;
    }

    private static Vec3 onBoundary(Vec3 point, BlockPos cell, Direction side) {
        Direction.Axis axis = side.getAxis();
        double boundary = cell.get(axis) + (side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 : 0);
        return switch (axis) {
            case X -> new Vec3(boundary, point.y, point.z);
            case Y -> new Vec3(point.x, boundary, point.z);
            case Z -> new Vec3(point.x, point.y, boundary);
        };
    }

    // Geometry

    private static BlockPos cellOf(Vec3 anchor, Direction surface) {
        Vec3 up = Vec3.atLowerCornerOf(surface.getOpposite().getNormal());
        return BlockPos.containing(anchor.add(up.scale(EPS)));
    }

    private static Vec3 positionFor(Vec3 anchor, Direction surface) {
        Vec3 up = Vec3.atLowerCornerOf(surface.getOpposite().getNormal());
        return anchor.add(up.scale(HALF)).subtract(0.0, HALF, 0.0);
    }

    private void placeOnAnchor() {
        Vec3 pos = positionFor(this.anchor, getSurface());
        this.setPos(pos.x, pos.y, pos.z);
        Vec3 heading = getHeading(getSurface());
        if (getSurface().getAxis() == Direction.Axis.Y) {
            float yaw = (float) (Mth.atan2(heading.z, heading.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
        }
    }

    private boolean isFree(BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);
        FluidState fluid = state.getFluidState();
        return state.getCollisionShape(this.level(), pos).isEmpty()
                && (fluid.isEmpty() || fluid.getFluidType() == FluidRegistry.ACID_TYPE.get());
    }

    private boolean isSupport(BlockPos pos, Direction face) {
        return this.level().getBlockState(pos).isFaceSturdy(this.level(), pos, face);
    }

    private static Vec3 tangent1(Direction surface) {
        return surface.getAxis() == Direction.Axis.X ? new Vec3(0, 0, 1) : new Vec3(1, 0, 0);
    }

    private static Vec3 tangent2(Direction surface) {
        return surface.getAxis() == Direction.Axis.Y ? new Vec3(0, 0, 1) : new Vec3(0, 1, 0);
    }

    public float getHeadingAngle() {
        return this.entityData.get(HEADING);
    }

    public Vec3 getHeading(Direction surface) {
        float angle = getHeadingAngle() * Mth.DEG_TO_RAD;
        return tangent1(surface).scale(Mth.cos(angle)).add(tangent2(surface).scale(Mth.sin(angle)));
    }

    private void setHeading(Direction surface, Vec3 heading) {
        double angle = Mth.atan2(heading.dot(tangent2(surface)), heading.dot(tangent1(surface)));
        this.entityData.set(HEADING, (float) (angle * Mth.RAD_TO_DEG));
    }

    private static Vec3 headingFromYaw(float yaw) {
        float rad = yaw * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(rad), 0.0, Mth.cos(rad));
    }

    // Damage

    @Override
    public boolean canBeAffected(@NotNull MobEffectInstance effect) {
        return !effect.is(MobEffectsRegistry.ACID) && super.canBeAffected(effect);
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide && isAttached()) {
            this.panicTicks = PANIC_TICKS;
            this.pauseTicks = 0;
            turnAround();
        }
        return hurt;
    }

    @Override
    public void knockback(double strength, double x, double z) {
        if (isAttached()) return;
        super.knockback(strength, x, z);
    }

    @Override
    public boolean isInWall() {
        return !isAttached() && super.isInWall();
    }

    @Override
    public boolean isPushable() {
        return !isAttached() && super.isPushable();
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, @NotNull BlockState state, @NotNull BlockPos pos) {
        if (isAttached()) return;
        super.checkFallDamage(y, onGround, state, pos);
    }

    // Render (client)

    private void tickRender() {
        Direction surface = getSurface();
        Vec3 heading = surface != null ? getHeading(surface) : headingFromYaw(this.yBodyRot);
        Direction effective = surface != null ? surface : Direction.DOWN;
        Vec3 up = Vec3.atLowerCornerOf(effective.getOpposite().getNormal());

        Vec3 right = heading.cross(up);
        Matrix3f basis = new Matrix3f(
                (float) right.x, (float) right.y, (float) right.z,
                (float) up.x, (float) up.y, (float) up.z,
                (float) -heading.x, (float) -heading.y, (float) -heading.z);
        Quaternionf target = new Quaternionf().setFromNormalized(basis);
        Vec3 offset = new Vec3(0.0, HALF, 0.0).subtract(up.scale(HALF));

        this.prevRenderRot.set(this.renderRot);
        this.prevRenderOffset = this.renderOffset;
        if (!this.renderInit) {
            this.renderRot.set(target);
            this.prevRenderRot.set(target);
            this.renderOffset = offset;
            this.prevRenderOffset = offset;
            this.renderInit = true;
        } else {
            this.renderRot.slerp(target, ROT_SMOOTHING);
            this.renderOffset = this.renderOffset.lerp(offset, ROT_SMOOTHING);
        }
    }

    public Quaternionf getRenderRotation(float partialTick) {
        return new Quaternionf(this.prevRenderRot).slerp(this.renderRot, partialTick);
    }

    public Vec3 getRenderOffset(float partialTick) {
        return this.prevRenderOffset.lerp(this.renderOffset, partialTick);
    }

    // Save

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Surface", this.entityData.get(SURFACE));
        tag.putFloat("Heading", getHeadingAngle());
        tag.putDouble("AnchorX", this.anchor.x);
        tag.putDouble("AnchorY", this.anchor.y);
        tag.putDouble("AnchorZ", this.anchor.z);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.anchor = new Vec3(tag.getDouble("AnchorX"), tag.getDouble("AnchorY"), tag.getDouble("AnchorZ"));
        this.entityData.set(HEADING, tag.getFloat("Heading"));
        byte surface = tag.contains("Surface") ? tag.getByte("Surface") : DETACHED;
        setSurface(surface < 0 ? null : Direction.from3DDataValue(surface));
    }

    // Sounds

    private void tickStepSound(double distance) {
        this.stepSoundDistance += distance;
        if (this.stepSoundDistance < STEP_SOUND_DISTANCE) return;
        this.stepSoundDistance = 0.0;
        this.playSound(SoundsRegistry.END_BEETLE_STEP.get(), STEP_VOLUME, 0.9F + this.random.nextFloat() * 0.2F);
    }

    @Override
    public void playAmbientSound() {
        this.playSound(SoundsRegistry.END_BEETLE_AMBIENT.get(), AMBIENT_VOLUME, getVoicePitch());
    }

    @Override public int getAmbientSoundInterval() { return AMBIENT_INTERVAL; }
    @Override protected SoundEvent getHurtSound(@NotNull DamageSource source) { return SoundsRegistry.END_BEETLE_HURT.get(); }
    @Override protected SoundEvent getDeathSound()                            { return SoundsRegistry.END_BEETLE_DEATH.get(); }

    // GeckoLib

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, "movement", 4, state -> {
            boolean moving = isAttached() ? this.entityData.get(CRAWLING) : state.isMoving();
            return state.setAndContinue(moving ? WALK_ANIM : IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }
}
