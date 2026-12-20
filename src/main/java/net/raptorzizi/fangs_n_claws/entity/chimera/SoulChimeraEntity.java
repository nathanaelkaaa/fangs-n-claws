package net.raptorzizi.fangs_n_claws.entity.chimera;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.raptorzizi.fangs_n_claws.registries.SoundsRegistry;

public class SoulChimeraEntity extends ChimeraEntity {

    private static final float VOICE_PITCH_FACTOR = 0.85F;

    public SoulChimeraEntity(EntityType<? extends SoulChimeraEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public String textureBaseName() { return "soul_chimera"; }

    @Override
    protected boolean isSoul() { return true; }

    @Override
    protected SoundEvent fireBallSound() { return SoundsRegistry.CHIMERA_SOUL_FIRE_BALL.get(); }

    @Override
    public float getVoicePitch() { return super.getVoicePitch() * VOICE_PITCH_FACTOR; }

    @Override
    protected MobEffectInstance snakeBiteEffect() {
        return new MobEffectInstance(MobEffects.WITHER, SNAKE_EFFECT_TICKS, 0);
    }
}
