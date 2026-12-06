package net.raptorzizi.fangs_n_claws.entity.crossbow_ammo;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;
import net.raptorzizi.fangs_n_claws.registries.MobEffectsRegistry;
import org.jetbrains.annotations.Nullable;

public class LongFangProjectile extends CrossbowAmmoProjectile {

    private static final ResourceLocation MODEL = FangsClawsMod.id("entity/long_fang_projectile");

    // Bleeding
    private static final int BLEEDING_DURATION = 200;
    private static final int BLEEDING_AMPLIFIER = 0;

    public LongFangProjectile(EntityType<? extends LongFangProjectile> type, Level level) {
        super(type, level);
    }

    public LongFangProjectile(Level level, LivingEntity shooter, ItemStack pickupStack, @Nullable ItemStack weapon) {
        super(EntityRegistry.LONG_FANG_PROJECTILE.get(), shooter, level, pickupStack, weapon);
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        target.addEffect(new MobEffectInstance(MobEffectsRegistry.BLEEDING, BLEEDING_DURATION, BLEEDING_AMPLIFIER),
                this.getEffectSource());
    }

    @Override
    public ResourceLocation getProjectileModel() {
        return MODEL;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ItemsRegistry.LONG_FANG.get());
    }
}
