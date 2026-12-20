package net.raptorzizi.fangs_n_claws.entity.projectile;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;
import net.raptorzizi.fangs_n_claws.registries.ParticlesRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ChimeraFireballProjectile extends ThrowableProjectile {

    private static final int MAX_LIFETIME = 80;
    private static final int TRAIL_PARTICLES = 3;
    private static final float BURN_SECONDS = 5.0F;

    private static final double EXPLOSION_RADIUS = 3.5;
    private static final float EXPLOSION_DAMAGE_FACTOR = 0.5F;
    private static final int EXPLOSION_PARTICLES = 20;
    private static final double EXPLOSION_BLOCK_OFFSET = 0.3;

    private static final EntityDataAccessor<Boolean> SOUL =
            SynchedEntityData.defineId(ChimeraFireballProjectile.class, EntityDataSerializers.BOOLEAN);

    private float damage = 8.0F;

    public ChimeraFireballProjectile(EntityType<? extends ChimeraFireballProjectile> type, Level level) {
        super(type, level);
    }

    public ChimeraFireballProjectile(Level level, LivingEntity shooter, boolean soul, float damage) {
        super(EntityRegistry.CHIMERA_FIREBALL.get(), shooter, level);
        this.entityData.set(SOUL, soul);
        this.damage = damage;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SOUL, false);
    }

    public boolean isSoul() { return this.entityData.get(SOUL); }

    private ParticleOptions flame() {
        return isSoul() ? ParticlesRegistry.SOUL_FIRE.get() : ParticlesRegistry.FIRE.get();
    }

    @Override
    protected double getDefaultGravity() { return 0.0; }

    @Override
    public void tick() {
        if (!this.level().isClientSide && (this.tickCount >= MAX_LIFETIME || this.isInWater())) {
            this.discard();
            return;
        }
        super.tick();
        if (!this.level().isClientSide) return;
        for (int i = 0; i < TRAIL_PARTICLES; i++) {
            double back = (double) i / TRAIL_PARTICLES;
            this.level().addParticle(flame(),
                    this.getRandomX(0.3) + (this.xo - this.getX()) * back,
                    this.getRandomY() + (this.yo - this.getY()) * back,
                    this.getRandomZ(0.3) + (this.zo - this.getZ()) * back,
                    0.0, 0.0, 0.0);
        }
    }

    // Impact

    @Override
    protected boolean canHitEntity(@NotNull Entity entity) {
        return super.canHitEntity(entity) && entity != this.getOwner();
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide) return;
        LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;
        Entity target = result.getEntity();
        if (target.hurt(this.damageSources().mobProjectile(this, owner), this.damage)) {
            target.igniteForSeconds(BURN_SECONDS);
        }
    }

    @Override
    protected void onHit(@NotNull HitResult result) {
        super.onHit(result);
        if (!(this.level() instanceof ServerLevel server)) return;
        Entity struck = result instanceof EntityHitResult hit ? hit.getEntity() : null;
        Vec3 center = result.getLocation();
        if (struck != null) {
            center = struck.getBoundingBox().getCenter();
        } else if (result instanceof BlockHitResult hit) {
            center = center.add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(EXPLOSION_BLOCK_OFFSET));
        }
        explode(server, center, struck);
        this.discard();
    }

    private void explode(ServerLevel level, Vec3 center, @Nullable Entity struck) {
        Entity owner = this.getOwner();
        AABB box = AABB.ofSize(center, EXPLOSION_RADIUS * 2, EXPLOSION_RADIUS * 2, EXPLOSION_RADIUS * 2);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (target == owner || target == struck) continue;
            if (target.getBoundingBox().distanceToSqr(center) > EXPLOSION_RADIUS * EXPLOSION_RADIUS) continue;
            if (Explosion.getSeenPercent(center, target) <= 0.0F) continue;
            if (target.hurt(this.damageSources().explosion(this, owner), this.damage * EXPLOSION_DAMAGE_FACTOR)) {
                target.igniteForSeconds(BURN_SECONDS);
            }
        }

        ParticleOptions blast = isSoul() ? ParticlesRegistry.SOUL_FIRE_EXPLOSION.get() : ParticlesRegistry.FIRE_EXPLOSION.get();
        level.sendParticles(blast, center.x, center.y, center.z, EXPLOSION_PARTICLES, 1.0, 1.0, 1.0, 0.05);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.HOSTILE, 2.5F, 0.9F + this.random.nextFloat() * 0.2F);
    }

    // Save

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Soul", isSoul());
        tag.putFloat("Damage", this.damage);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(SOUL, tag.getBoolean("Soul"));
        if (tag.contains("Damage")) this.damage = tag.getFloat("Damage");
    }
}
