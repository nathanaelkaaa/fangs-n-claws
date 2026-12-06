package net.raptorzizi.fangs_n_claws.entity.crossbow_ammo;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;
import org.jetbrains.annotations.Nullable;

public abstract class CrossbowAmmoProjectile extends AbstractArrow {

    public static final TagKey<Item> CROSSBOW_AMMO = TagKey.create(Registries.ITEM, FangsClawsMod.id("crossbow_ammo"));

    private static final double BASE_DAMAGE = 4.5;

    protected CrossbowAmmoProjectile(EntityType<? extends CrossbowAmmoProjectile> type, Level level) {
        super(type, level);
        this.setBaseDamage(BASE_DAMAGE);
    }

    protected CrossbowAmmoProjectile(EntityType<? extends CrossbowAmmoProjectile> type, LivingEntity shooter,
                                     Level level, ItemStack pickupStack, @Nullable ItemStack weapon) {
        super(type, shooter, level, pickupStack, weapon);
        this.setBaseDamage(BASE_DAMAGE);
    }

    public abstract ResourceLocation getProjectileModel();

    // Factory
    @Nullable
    public static CrossbowAmmoProjectile create(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo) {
        ItemStack pickup = ammo.copyWithCount(1);
        if (ammo.is(ItemsRegistry.LONG_FANG.get())) return new LongFangProjectile(level, shooter, pickup, weapon);
        if (ammo.is(ItemsRegistry.BLACK_HORN.get())) return new BlackHornProjectile(level, shooter, pickup, weapon);
        return null;
    }
}
