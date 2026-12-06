package net.raptorzizi.fangs_n_claws.entity.crossbow_ammo;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;
import net.raptorzizi.fangs_n_claws.registries.ParticlesRegistry;
import org.jetbrains.annotations.Nullable;

public class BlackHornProjectile extends CrossbowAmmoProjectile {

    private static final ResourceLocation MODEL = FangsClawsMod.id("entity/black_horn_projectile");

    // Damage
    private static final double BASE_DAMAGE = 5.5;

    // Explosion
    private static final float EXPLOSION_RADIUS = 2.0F;
    private static final float EXPLOSION_DAMAGE = 4.0F;
    private static final int FIRE_TICKS = 60;

    private boolean exploded;

    public BlackHornProjectile(EntityType<? extends BlackHornProjectile> type, Level level) {
        super(type, level);
        this.setBaseDamage(BASE_DAMAGE);
    }

    public BlackHornProjectile(Level level, LivingEntity shooter, ItemStack pickupStack, @Nullable ItemStack weapon) {
        super(EntityRegistry.BLACK_HORN_PROJECTILE.get(), shooter, level, pickupStack, weapon);
        this.setBaseDamage(BASE_DAMAGE);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        this.explode();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        this.explode();
    }

    private void explode() {
        if (this.exploded || !(this.level() instanceof ServerLevel level)) return;
        this.exploded = true;
        float radiusSqr = EXPLOSION_RADIUS * EXPLOSION_RADIUS;
        Entity owner = this.getOwner();
        DamageSource source = this.damageSources().indirectMagic(this, owner);
        AABB box = this.getBoundingBox().inflate(EXPLOSION_RADIUS);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (target == owner || target.distanceToSqr(this.position()) >= radiusSqr) continue;
            target.invulnerableTime = 0;
            target.hurt(source, EXPLOSION_DAMAGE);
            target.setRemainingFireTicks(FIRE_TICKS);
        }
        level.sendParticles(ParticlesRegistry.FIRE_EXPLOSION.get(), this.getX(), this.getY(), this.getZ(),
                10, 0.5, 0.5, 0.5, 0.05);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.NEUTRAL, 1.5F, 1.1F + level.random.nextFloat() * 0.2F);
        this.discard();
    }

    @Override
    public ResourceLocation getProjectileModel() {
        return MODEL;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ItemsRegistry.BLACK_HORN.get());
    }
}
