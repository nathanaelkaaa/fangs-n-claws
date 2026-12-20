package net.raptorzizi.fangs_n_claws.entity.chimera_shield;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChimeraShieldSnakeEntity extends Entity {

    // Length
    public static final double SEGMENT_LENGTH = 8.0 / 16.0;
    private static final int SEGMENTS_PER_PART = 5;
    private static final int SHIELD_PARTS = 9;
    public static final double PART_LENGTH = SEGMENT_LENGTH * SEGMENTS_PER_PART;
    public static final double MAX_LENGTH = PART_LENGTH * SHIELD_PARTS;

    // Movement
    private static final float SPEED = 1.3F;
    private static final int HOLD_TICKS = 3;

    // Bite
    private static final float DAMAGE = 6.0F;
    private static final int POISON_TICKS = 100;
    private static final int POISON_AMPLIFIER = 1;

    // Shield position
    private static final double SHIELD_FORWARD = 0.55;
    private static final double SHIELD_SIDE = 0.35;
    private static final double SHIELD_HEIGHT = 0.6;

    private static final String TARGETS_KEY = "Targets";

    private static final EntityDataAccessor<Integer> OWNER =
            SynchedEntityData.defineId(ChimeraShieldSnakeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> OFFHAND =
            SynchedEntityData.defineId(ChimeraShieldSnakeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<CompoundTag> TARGETS =
            SynchedEntityData.defineId(ChimeraShieldSnakeEntity.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Float> LENGTH =
            SynchedEntityData.defineId(ChimeraShieldSnakeEntity.class, EntityDataSerializers.FLOAT);

    private final Map<Integer, Vec3> lastPositions = new HashMap<>();
    private float oldLength;
    private float length;
    private int bites;
    private int holdTicks;
    private boolean retracting;

    public ChimeraShieldSnakeEntity(EntityType<? extends ChimeraShieldSnakeEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public ChimeraShieldSnakeEntity(Level level, Player owner, boolean offhand, List<LivingEntity> path) {
        this(EntityRegistry.CHIMERA_SHIELD_SNAKE.get(), level);
        CompoundTag targets = new CompoundTag();
        targets.putIntArray(TARGETS_KEY, path.stream().mapToInt(Entity::getId).toArray());
        this.entityData.set(OWNER, owner.getId());
        this.entityData.set(OFFHAND, offhand);
        this.entityData.set(TARGETS, targets);
        this.setPos(owner.position());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER, -1);
        builder.define(OFFHAND, false);
        builder.define(TARGETS, new CompoundTag());
        builder.define(LENGTH, 0.0F);
    }

    @Nullable
    public static ChimeraShieldSnakeEntity findFor(Player player) {
        for (ChimeraShieldSnakeEntity snake : player.level().getEntitiesOfClass(ChimeraShieldSnakeEntity.class,
                player.getBoundingBox().inflate(3.0))) {
            if (snake.entityData.get(OWNER) == player.getId()) return snake;
        }
        return null;
    }

    @Nullable
    public Player getOwner() {
        return this.level().getEntity(this.entityData.get(OWNER)) instanceof Player player ? player : null;
    }

    public InteractionHand getShieldHand() {
        return this.entityData.get(OFFHAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    public float getLength(float partialTick) {
        return Mth.lerp(partialTick, this.oldLength, this.length);
    }

    private int[] targetIds() {
        return this.entityData.get(TARGETS).getIntArray(TARGETS_KEY);
    }

    // Path

    public boolean isShieldOnLeft(Player owner) {
        return (owner.getMainArm() == HumanoidArm.LEFT) != this.entityData.get(OFFHAND);
    }

    public Vec3 shieldPosition(Player owner, float partialTick) {
        float yaw = Mth.rotLerp(partialTick, owner.yBodyRotO, owner.yBodyRot) * Mth.DEG_TO_RAD;
        double side = isShieldOnLeft(owner) ? -SHIELD_SIDE : SHIELD_SIDE;
        return owner.getPosition(partialTick).add(
                -Mth.sin(yaw) * SHIELD_FORWARD - Mth.cos(yaw) * side,
                owner.getBbHeight() * SHIELD_HEIGHT,
                Mth.cos(yaw) * SHIELD_FORWARD - Mth.sin(yaw) * side);
    }

    public List<Vec3> path(Vec3 start, float partialTick) {
        List<Vec3> points = new ArrayList<>();
        points.add(start);
        for (int id : targetIds()) {
            Entity target = this.level().getEntity(id);
            if (target != null) {
                this.lastPositions.put(id, target.getPosition(partialTick).add(0.0, target.getBbHeight() / 2.0, 0.0));
            }
            Vec3 position = this.lastPositions.get(id);
            points.add(position != null ? position : points.getLast());
        }
        return points;
    }

    // Tick

    @Override
    public void tick() {
        this.setOldPosAndRot();
        Player owner = getOwner();
        if (owner != null) this.setPos(owner.position());
        if (this.level().isClientSide) {
            this.oldLength = this.length;
            this.length = this.entityData.get(LENGTH);
            return;
        }
        if (owner == null || !owner.isAlive() || owner.isSpectator()
                || !owner.getItemInHand(getShieldHand()).is(ItemsRegistry.CHIMERA_SHIELD.get())) {
            this.discard();
            return;
        }
        if (this.retracting) {
            retract();
        } else {
            extend(owner);
        }
        this.entityData.set(LENGTH, this.length);
    }

    private void extend(Player owner) {
        if (this.holdTicks > 0) {
            this.retracting = --this.holdTicks == 0;
            return;
        }
        List<Vec3> points = path(shieldPosition(owner, 1.0F), 1.0F);
        int[] targets = targetIds();
        this.length = (float) Math.min(this.length + SPEED, MAX_LENGTH);
        double distance = 0.0;
        for (int i = 0; i < targets.length; i++) {
            distance += points.get(i + 1).distanceTo(points.get(i));
            if (distance > this.length) break;
            if (i < this.bites) continue;
            this.bites = i + 1;
            bite(owner, targets[i]);
        }
        if (this.bites == targets.length) this.length = (float) Math.min(this.length, distance);
        if (this.bites == targets.length || this.length >= MAX_LENGTH) this.holdTicks = HOLD_TICKS;
    }

    private void retract() {
        this.length = Math.max(this.length - SPEED, 0.0F);
        if (this.length <= 0.0F) this.discard();
    }

    private void bite(Player owner, int targetId) {
        if (!(this.level().getEntity(targetId) instanceof LivingEntity target) || !target.isAlive()) return;
        if (target.hurt(this.damageSources().playerAttack(owner), DAMAGE)) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, POISON_TICKS, POISON_AMPLIFIER), owner);
        }
    }

    // Entity

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) { return false; }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) { }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) { }
}
