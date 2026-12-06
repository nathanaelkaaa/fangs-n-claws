package net.raptorzizi.fangs_n_claws.entity.vampire;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.effect.VampirismEvents;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class VampireBatEntity extends Monster implements GeoEntity {

    // Flight (vanilla Bat)
    private static final int RETARGET_CHANCE = 30;
    private static final int FLEE_STEP = 6;

    // Recovery
    private static final double THREAT_RANGE = 16.0;
    private static final int BAT_TICKS = 200;

    // Damage (like the vampire)
    private static final float NON_SILVER_DAMAGE_FACTOR = 0.5F;

    private static final RawAnimation FLYING_ANIM = RawAnimation.begin().thenLoop("flying");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    @Nullable private BlockPos targetPosition;
    private int batTicks;

    public VampireBatEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    // Transformation

    @Nullable
    static <T extends Mob> T transform(Mob from, EntityType<T> into) {
        float health = from.getHealth();
        T result = convert(from, into, SoundEvents.BAT_TAKEOFF);
        if (result != null) result.setHealth(Math.min(health, result.getMaxHealth()));
        return result;
    }

    @Nullable
    static <T extends Mob> T convert(Mob from, EntityType<T> into, SoundEvent sound) {
        T result = from.convertTo(into, false);
        if (result == null) return null;
        if (from.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, result.getX(), result.getY(0.5), result.getZ(),
                    20, 0.3, 0.5, 0.3, 0.02);
        }
        result.playSound(sound, 1.0F, 0.8F);
        return result;
    }

    private boolean canRevert() {
        return this.batTicks >= BAT_TICKS
                && this.level().noCollision(EntityRegistry.VAMPIRE.get().getSpawnAABB(this.getX(), this.getY(), this.getZ()));
    }

    // Flight

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.batTicks++;
        if (this.canRevert()) {
            VampireEntity vampire = transform(this, EntityRegistry.VAMPIRE.get());
            if (vampire != null) vampire.markBatFormUsed();
            return;
        }

        if (this.targetPosition != null
                && (!this.level().isEmptyBlock(this.targetPosition) || this.targetPosition.getY() <= this.level().getMinBuildHeight())) {
            this.targetPosition = null;
        }
        if (this.targetPosition == null || this.random.nextInt(RETARGET_CHANCE) == 0
                || this.targetPosition.closerToCenterThan(this.position(), 2.0)) {
            this.targetPosition = this.pickTarget();
        }

        double dx = this.targetPosition.getX() + 0.5 - this.getX();
        double dy = this.targetPosition.getY() + 0.1 - this.getY();
        double dz = this.targetPosition.getZ() + 0.5 - this.getZ();
        Vec3 motion = this.getDeltaMovement();
        Vec3 steered = motion.add((Math.signum(dx) * 0.5 - motion.x) * 0.1F,
                (Math.signum(dy) * 0.7F - motion.y) * 0.1F,
                (Math.signum(dz) * 0.5 - motion.z) * 0.1F);
        this.setDeltaMovement(steered);
        float yaw = (float) (Mth.atan2(steered.z, steered.x) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(this.getYRot() + Mth.wrapDegrees(yaw - this.getYRot()));
        this.zza = 0.5F;
    }

    private BlockPos pickTarget() {
        double x = this.getX() + this.random.nextInt(7) - this.random.nextInt(7);
        double y = this.getY() + this.random.nextInt(6) - 2.0;
        double z = this.getZ() + this.random.nextInt(7) - this.random.nextInt(7);

        Entity threat = this.threat();
        if (threat != null) {
            Vec3 away = this.position().subtract(threat.position()).multiply(1.0, 0.0, 1.0);
            if (away.lengthSqr() > 1.0E-4) {
                away = away.normalize().scale(FLEE_STEP);
                x += away.x;
                z += away.z;
                y += 1.0;
            }
        }
        return BlockPos.containing(x, y, z);
    }

    @Nullable
    private Entity threat() {
        LivingEntity attacker = this.getLastHurtByMob();
        if (attacker != null && attacker.isAlive() && this.distanceTo(attacker) <= THREAT_RANGE) return attacker;
        Player player = this.level().getNearestPlayer(this, THREAT_RANGE);
        return player != null && !player.isCreative() && !player.isSpectator() ? player : null;
    }

    @Override
    public void tick() {
        super.tick();
        this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.6, 1.0));
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) { }

    @Override
    protected void pushEntities() { }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) { }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.EVENTS;
    }

    // Combat

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (VampirismEvents.isSilverHit(source)) {
            amount *= VampirismEvents.SILVER_DAMAGE_FACTOR;
        } else if (!VampirismEvents.isBaneProjectileHit(source) && (source.getDirectEntity() != null || source.getEntity() != null)) {
            amount *= NON_SILVER_DAMAGE_FACTOR;
        }
        return super.hurt(source, amount);
    }

    // Sound

    @Override protected float getSoundVolume()                       { return 0.1F; }
    @Override public float getVoicePitch()                           { return super.getVoicePitch() * 0.8F; }
    @Override protected SoundEvent getAmbientSound()                 { return SoundEvents.BAT_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.BAT_HURT; }
    @Override protected SoundEvent getDeathSound()                   { return SoundEvents.BAT_DEATH; }

    // Animation

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, "movement", 0, state -> state.setAndContinue(FLYING_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }
}
