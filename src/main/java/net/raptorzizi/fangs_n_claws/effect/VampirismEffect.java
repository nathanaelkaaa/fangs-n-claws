package net.raptorzizi.fangs_n_claws.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.EffectCure;
import net.neoforged.neoforge.common.EffectCures;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.block.coffin.CoffinEvents;
import net.raptorzizi.fangs_n_claws.entity.vampire.VampireEntity;
import net.raptorzizi.fangs_n_claws.registries.MobEffectsRegistry;

import java.util.Set;

public class VampirismEffect extends MobEffect {

    private static final int COLOR = 0x7A0F1E;
    private static final int BURN_SECONDS = 8;
    private static final double SPEED_BONUS = 0.2;

    public VampirismEffect() {
        this("vampirism_speed");
    }

    protected VampirismEffect(String speedModifierId) {
        super(MobEffectCategory.NEUTRAL, COLOR);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED,
                ResourceLocation.fromNamespaceAndPath(FangsClawsMod.MOD_ID, speedModifierId),
                SPEED_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    public static boolean isVampire(LivingEntity entity) {
        return entity.hasEffect(MobEffectsRegistry.VAMPIRISM) || entity.hasEffect(MobEffectsRegistry.ETERNAL_VAMPIRISM);
    }

    @Override
    public void fillEffectCures(Set<EffectCure> cures, MobEffectInstance effectInstance) {
        cures.add(EffectCures.PROTECTED_BY_TOTEM);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (VampireEntity.isConvertible(entity) && !entity.level().isClientSide) {
            VampireEntity.convertToVampire((Mob) entity);
            return false;
        }
        if (isSunBurnTick(entity)) entity.igniteForSeconds(BURN_SECONDS);
        return true;
    }

    private static boolean isSunBurnTick(LivingEntity entity) {
        Level level = entity.level();
        if (level.isClientSide || !level.isDay()) return false;
        if (entity.isSleeping() && CoffinEvents.isInCoffin(entity)) return false;
        float light = entity.getLightLevelDependentMagicValue();
        BlockPos eyes = BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ());
        boolean wet = entity.isInWaterRainOrBubble() || entity.isInPowderSnow || entity.wasInPowderSnow;
        return light > 0.5F
                && entity.getRandom().nextFloat() * 30.0F < (light - 0.4F) * 2.0F
                && !wet
                && level.canSeeSky(eyes);
    }
}
