package net.raptorzizi.fangs_n_claws.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class RabiesSkullParticle extends TextureSheetParticle {

    private static final float SIZE = 0.2F;
    private static final double RISE_SPEED = 0.03;
    private static final int LIFETIME = 20;
    private static final int LIFETIME_SPREAD = 10;

    protected RabiesSkullParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
        this.xd = 0.0;
        this.yd = RISE_SPEED;
        this.zd = 0.0;
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.quadSize = SIZE;
        this.lifetime = LIFETIME + this.random.nextInt(LIFETIME_SPREAD);
    }

    @Override
    public void tick() {
        super.tick();
        float life = (float) this.age / this.lifetime;
        this.alpha = life < 0.5F ? 1.0F : 1.0F - (life - 0.5F) * 2.0F;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double dx, double dy, double dz) {
            RabiesSkullParticle particle = new RabiesSkullParticle(level, x, y, z);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}
