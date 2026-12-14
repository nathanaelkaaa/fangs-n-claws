package net.raptorzizi.fangs_n_claws.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.raptorzizi.fangs_n_claws.entity.watcher.WatcherEntity;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;
import org.jetbrains.annotations.NotNull;

public class WatcherAppearanceParticle extends Particle {

    private static final int LIFETIME = 30;
    private static final float DISTANCE = 1.5F;
    private final WatcherEntity watcher;

    protected WatcherAppearanceParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
        this.watcher = EntityRegistry.WATCHER.get().create(level);
        this.gravity = 0.0F;
        this.lifetime = LIFETIME;
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }

    @Override
    public void render(@NotNull VertexConsumer buffer, @NotNull Camera camera, float partialTicks) {
        if (this.watcher == null) return;
        float progress = (this.age + partialTicks) / this.lifetime;
        this.watcher.appearanceAlpha = 0.05F + 0.5F * Mth.sin(progress * (float) Math.PI);

        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(camera.rotation());
        poseStack.mulPose(Axis.XP.rotationDegrees(150.0F * progress - 60.0F));
        poseStack.translate(0.0F, 0.0F, -DISTANCE);
        poseStack.scale(1.0F / WatcherEntity.SCALE, 1.0F / WatcherEntity.SCALE, 1.0F / WatcherEntity.SCALE);
        poseStack.translate(0.0F, -WatcherEntity.EYE_HEIGHT, 0.0F);

        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(this.watcher)
                .render(this.watcher, 0.0F, partialTicks, poseStack, bufferSource, LightTexture.FULL_BRIGHT);
        bufferSource.endBatch();
    }

    @Override
    public @NotNull AABB getRenderBoundingBox(float partialTicks) {
        return AABB.INFINITE;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level,
                                       double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new WatcherAppearanceParticle(level, x, y, z);
        }
    }
}
