package net.raptorzizi.fangs_n_claws.entity.watcher;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.texture.AnimatableTexture;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.Color;

public class WatcherRenderer extends GeoEntityRenderer<WatcherEntity> {

    private static final ResourceLocation EYES_TEXTURE =
            FangsClawsMod.id("textures/entity/glowing_eyes/watcher_flipbook_eye.png");
    private static final ResourceLocation BEAM_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/entity/guardian_beam.png");
    private static final RenderType BEAM_RENDER_TYPE = RenderType.entityCutoutNoCull(BEAM_TEXTURE);

    private static final int BEAM_R = 190;
    private static final int BEAM_G = 70;
    private static final int BEAM_B = 255;
    private static final float BEAM_WIDTH = 0.2F;
    private static final float BEAM_OUTER = 0.282F;

    public WatcherRenderer(EntityRendererProvider.Context context) {
        super(context, new WatcherModel());
        this.withScale(WatcherEntity.SCALE);
        this.shadowRadius = 0.8F;

        this.addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(PoseStack poseStack, WatcherEntity animatable, BakedGeoModel bakedModel,
                               @Nullable RenderType renderType, MultiBufferSource bufferSource,
                               @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
                if (animatable.isInvisible()) return;
                AnimatableTexture.setAndUpdate(EYES_TEXTURE);
                int glow = (int) (animatable.appearanceAlpha * 255.0F);
                int colour = FastColor.ARGB32.color(255, glow, glow, glow);
                RenderType eyes = RenderType.eyes(EYES_TEXTURE);
                getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, eyes,
                        bufferSource.getBuffer(eyes), partialTick, LightTexture.FULL_SKY, packedOverlay, colour);
            }
        });
    }

    @Override
    protected void applyRotations(WatcherEntity animatable, PoseStack poseStack, float ageInTicks,
                                  float rotationYaw, float partialTick, float nativeScale) {
        super.applyRotations(animatable, poseStack, ageInTicks, rotationYaw, partialTick, nativeScale);
        float pitch = Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot());
        poseStack.translate(0.0F, WatcherEntity.MODEL_EYE_HEIGHT, 0.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
        poseStack.translate(0.0F, -WatcherEntity.MODEL_EYE_HEIGHT, 0.0F);
    }

    @Override
    public RenderType getRenderType(WatcherEntity animatable, ResourceLocation texture,
                                    @Nullable MultiBufferSource bufferSource, float partialTick) {
        if (animatable.appearanceAlpha < 1.0F) return RenderType.entityTranslucent(texture);
        return super.getRenderType(animatable, texture, bufferSource, partialTick);
    }

    @Override
    public Color getRenderColor(WatcherEntity animatable, float partialTick, int packedLight) {
        if (animatable.appearanceAlpha < 1.0F) return Color.ofRGBA(1.0F, 1.0F, 1.0F, animatable.appearanceAlpha);
        return super.getRenderColor(animatable, partialTick, packedLight);
    }

    @Override
    public boolean shouldRender(@NotNull WatcherEntity watcher, @NotNull Frustum frustum,
                                double camX, double camY, double camZ) {
        if (super.shouldRender(watcher, frustum, camX, camY, camZ)) return true;
        Vec3 from = eye(watcher, 1.0F);
        for (int slot = 0; slot < WatcherEntity.MAX_CONTROLLED; slot++) {
            EnderMan enderman = linked(watcher, slot);
            if (enderman != null && frustum.isVisible(new AABB(from, chest(enderman, 1.0F)))) return true;
        }
        return false;
    }

    @Override
    public void render(@NotNull WatcherEntity watcher, float entityYaw, float partialTick,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight) {
        super.render(watcher, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        Vec3 from = eye(watcher, partialTick);
        for (int slot = 0; slot < WatcherEntity.MAX_CONTROLLED; slot++) {
            EnderMan enderman = linked(watcher, slot);
            if (enderman != null)
                renderBeam(watcher, from, chest(enderman, partialTick), partialTick, poseStack, bufferSource);
        }
    }

    @Nullable
    private static EnderMan linked(WatcherEntity watcher, int slot) {
        int id = watcher.getLinkedId(slot);
        if (id < 0) return null;
        Entity entity = watcher.level().getEntity(id);
        return entity instanceof EnderMan enderman && enderman.isAlive() ? enderman : null;
    }

    private static Vec3 eye(WatcherEntity watcher, float partialTick) {
        return position(watcher, WatcherEntity.EYE_HEIGHT, partialTick);
    }

    private static Vec3 chest(EnderMan enderman, float partialTick) {
        return position(enderman, enderman.getBbHeight() * 0.75, partialTick);
    }

    private static Vec3 position(Entity entity, double yOffset, float partialTick) {
        return new Vec3(Mth.lerp(partialTick, entity.xOld, entity.getX()),
                Mth.lerp(partialTick, entity.yOld, entity.getY()) + yOffset,
                Mth.lerp(partialTick, entity.zOld, entity.getZ()));
    }

    private static void renderBeam(WatcherEntity watcher, Vec3 from, Vec3 to, float partialTick,
                                   PoseStack poseStack, MultiBufferSource bufferSource) {
        Vec3 delta = to.subtract(from);
        float length = (float) delta.length();
        if (length < 0.01F) return;
        Vec3 dir = delta.normalize();
        float time = watcher.tickCount + partialTick;
        float scroll = time * 0.5F % 1.0F;
        float spin = time * 0.05F * -1.5F;

        poseStack.pushPose();
        poseStack.translate(0.0F, WatcherEntity.EYE_HEIGHT, 0.0F);
        poseStack.mulPose(Axis.YP.rotation((float) (Math.PI / 2) - (float) Math.atan2(dir.z, dir.x)));
        poseStack.mulPose(Axis.XP.rotation((float) Math.acos(dir.y)));

        VertexConsumer buffer = bufferSource.getBuffer(BEAM_RENDER_TYPE);
        PoseStack.Pose pose = poseStack.last();
        float v0 = -1.0F + scroll;
        float v1 = length * 2.5F + v0;
        quad(buffer, pose, spin + (float) Math.PI, spin, BEAM_WIDTH, length, 0.4999F, 0.0F, v0, v1);
        quad(buffer, pose, spin + (float) (Math.PI / 2), spin + (float) (Math.PI * 3 / 2), BEAM_WIDTH, length, 0.4999F, 0.0F, v0, v1);
        float capV = watcher.tickCount % 2 == 0 ? 0.5F : 0.0F;
        cap(buffer, pose, spin, length, capV);
        poseStack.popPose();
    }

    private static void quad(VertexConsumer buffer, PoseStack.Pose pose, float angleA, float angleB,
                             float radius, float length, float uA, float uB, float v0, float v1) {
        float ax = Mth.cos(angleA) * radius, az = Mth.sin(angleA) * radius;
        float bx = Mth.cos(angleB) * radius, bz = Mth.sin(angleB) * radius;
        vertex(buffer, pose, ax, length, az, uA, v1);
        vertex(buffer, pose, ax, 0.0F, az, uA, v0);
        vertex(buffer, pose, bx, 0.0F, bz, uB, v0);
        vertex(buffer, pose, bx, length, bz, uB, v1);
    }

    private static void cap(VertexConsumer buffer, PoseStack.Pose pose, float spin, float length, float v) {
        float[] angles = {(float) (Math.PI * 3 / 4), (float) (Math.PI / 4), (float) (Math.PI * 7 / 4), (float) (Math.PI * 5 / 4)};
        float[] us = {0.5F, 1.0F, 1.0F, 0.5F};
        float[] vs = {v + 0.5F, v + 0.5F, v, v};
        for (int i = 0; i < 4; i++)
            vertex(buffer, pose, Mth.cos(spin + angles[i]) * BEAM_OUTER, length,
                    Mth.sin(spin + angles[i]) * BEAM_OUTER, us[i], vs[i]);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float u, float v) {
        buffer.addVertex(pose, x, y, z)
                .setColor(BEAM_R, BEAM_G, BEAM_B, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
