package net.raptorzizi.fangs_n_claws.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {

    @Accessor("attackStrengthTicker")
    int fnc$getAttackStrengthTicker();

    @Accessor("attackStrengthTicker")
    void fnc$setAttackStrengthTicker(int value);
}
