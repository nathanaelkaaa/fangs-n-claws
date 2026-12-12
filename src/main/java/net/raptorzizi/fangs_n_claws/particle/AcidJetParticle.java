package net.raptorzizi.fangs_n_claws.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AcidJetParticle extends TextureSheetParticle {

    private static final float MIN_SIZE = 0.4F;
    private static final float SIZE_SPREAD = 0.15F;
    private static final double SPEED_PER_TICK = 1.0;
    private static final int MAX_LIFETIME = 30;

    protected AcidJetParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd,
                              SpriteSet sprites) {
        super(level, x, y, z);
        this.pickSprite(sprites);
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.gravity = 0.0F;
        this.friction = 1.0F;
        this.hasPhysics = true;
        this.quadSize = MIN_SIZE + this.random.nextFloat() * SIZE_SPREAD;

        double distance = Math.sqrt(xd * xd + yd * yd + zd * zd);
        this.lifetime = Math.min(MAX_LIFETIME, Math.max(1, (int) Math.ceil(distance / SPEED_PER_TICK)));
        double scale = distance > 1.0E-4 ? SPEED_PER_TICK / distance : 0.0;
        this.xd *= scale;
        this.yd *= scale;
        this.zd *= scale;
    }

    @Override
    public void tick() {
        double expectedX = this.x + this.xd;
        double expectedY = this.y + this.yd;
        double expectedZ = this.z + this.zd;
        super.tick();
        if (Math.abs(this.x - expectedX) > 1.0E-3 || Math.abs(this.y - expectedY) > 1.0E-3
                || Math.abs(this.z - expectedZ) > 1.0E-3) {
            this.remove();
        }
    }

    @Override
    protected int getLightColor(float partialTick) {
        return LightTexture.FULL_BRIGHT;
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
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z, double dx, double dy, double dz) {
            return new AcidJetParticle(level, x, y, z, dx, dy, dz, this.sprites);
        }
    }
}
