package net.raptorzizi.fangs_n_claws.effect;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.raptorzizi.fangs_n_claws.registries.ParticlesRegistry;

public class RabiesEffect extends MobEffect {
    public RabiesEffect() {
        super(MobEffectCategory.HARMFUL, 0x7A8B3A);
    }

    @Override
    public ParticleOptions createParticleOptions(MobEffectInstance effect) {
        return ParticlesRegistry.RABIES_SKULL.get();
    }
}
