package net.raptorzizi.fangs_n_claws.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AcidSwirlParticle extends TextureSheetParticle {

    // Acid cloud colours
    private static final float[] START = { 0.4627F, 0.9451F, 0.3294F };
    private static final float[] END   = { 0.1373F, 0.8314F, 0.2824F };

    // Swirl
    private static final double START_RADIUS = 0.12;
    private static final double RADIUS_GROWTH = 0.015;
    private static final float SPIN_SPEED = 0.45F;
    private static final double FORWARD_SPEED = 0.03;
    private static final float MAX_ALPHA = 0.8F;

    private final SpriteSet sprites;
    private final Vec3 axis;
    private final Vec3 sideA;
    private final Vec3 sideB;
    private Vec3 center;
    private double radius;
    private float angle;
    private final float spin;

    protected AcidSwirlParticle(ClientLevel level, double x, double y, double z,
                                double xd, double yd, double zd, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        Vec3 direction = new Vec3(xd, yd, zd);
        this.axis = direction.lengthSqr() > 1.0E-6 ? direction.normalize() : new Vec3(0.0, 1.0, 0.0);

        Vec3 helper = Math.abs(this.axis.y) < 0.9 ? new Vec3(0.0, 1.0, 0.0) : new Vec3(1.0, 0.0, 0.0);
        this.sideA = this.axis.cross(helper).normalize();
        this.sideB = this.axis.cross(this.sideA).normalize();

        this.center = new Vec3(x, y, z);
        this.radius = START_RADIUS * (0.7 + this.random.nextDouble() * 0.6);
        this.angle = this.random.nextFloat() * Mth.TWO_PI;
        this.spin = SPIN_SPEED * (0.8F + this.random.nextFloat() * 0.4F);

        this.lifetime = 12 + this.random.nextInt(8);
        this.quadSize = 0.18F + this.random.nextFloat() * 0.1F;
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.xd = this.yd = this.zd = 0.0;
        this.setSpriteFromAge(sprites);
        applyLook(0.0F);
        placeOnCircle();
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
    }

    private void placeOnCircle() {
        Vec3 offset = this.sideA.scale(Mth.cos(this.angle) * this.radius)
                .add(this.sideB.scale(Mth.sin(this.angle) * this.radius));
        this.setPos(this.center.x + offset.x, this.center.y + offset.y, this.center.z + offset.z);
    }

    private void applyLook(float t) {
        this.setColor(Mth.lerp(t, START[0], END[0]), Mth.lerp(t, START[1], END[1]), Mth.lerp(t, START[2], END[2]));
        float fade = t < 0.2F ? t / 0.2F : 1.0F - (t - 0.2F) / 0.8F;
        this.setAlpha(MAX_ALPHA * Mth.clamp(fade, 0.0F, 1.0F));
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.angle += this.spin;
        this.radius += RADIUS_GROWTH;
        this.center = this.center.add(this.axis.scale(FORWARD_SPEED));
        placeOnCircle();
        this.setSpriteFromAge(this.sprites);
        applyLook((float) this.age / this.lifetime);
    }

    @Override
    public float getQuadSize(float partialTick) {
        float t = Mth.clamp((this.age + partialTick) / this.lifetime, 0.0F, 1.0F);
        return this.quadSize * (1.0F + t);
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
            return new AcidSwirlParticle(level, x, y, z, dx, dy, dz, this.sprites);
        }
    }
}
