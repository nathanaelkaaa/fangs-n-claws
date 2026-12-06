package net.raptorzizi.fangs_n_claws.mixin;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.raptorzizi.fangs_n_claws.entity.crossbow_ammo.CrossbowAmmoProjectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin {

    @Inject(method = "getAllSupportedProjectiles()Ljava/util/function/Predicate;", at = @At("RETURN"), cancellable = true)
    private void fnc$acceptAmmo(CallbackInfoReturnable<Predicate<ItemStack>> cir) {
        cir.setReturnValue(cir.getReturnValue().or(stack -> stack.is(CrossbowAmmoProjectile.CROSSBOW_AMMO)));
    }

    @Inject(method = "getSupportedHeldProjectiles()Ljava/util/function/Predicate;", at = @At("RETURN"), cancellable = true)
    private void fnc$acceptHeldAmmo(CallbackInfoReturnable<Predicate<ItemStack>> cir) {
        cir.setReturnValue(cir.getReturnValue().or(stack -> stack.is(CrossbowAmmoProjectile.CROSSBOW_AMMO)));
    }

    @Inject(method = "createProjectile", at = @At("HEAD"), cancellable = true)
    private void fnc$createAmmoProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo,
                                          boolean isCrit, CallbackInfoReturnable<Projectile> cir) {
        CrossbowAmmoProjectile projectile = CrossbowAmmoProjectile.create(level, shooter, weapon, ammo);
        if (projectile == null) return;
        if (isCrit) projectile.setCritArrow(true);
        projectile.setSoundEvent(SoundEvents.CROSSBOW_HIT);
        cir.setReturnValue(projectile);
    }
}
