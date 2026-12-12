package net.raptorzizi.fangs_n_claws.entity.purple_worm;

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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class PurpleSeraphRenderer extends GeoEntityRenderer<PurpleSeraphEntity> {

    private static final ResourceLocation JET_TEXTURE = FangsClawsMod.id("textures/entity/acid_beam.png");

    private static final float START_HALF_WIDTH = 0.06F;
    private static final float END_HALF_WIDTH = 0.12F;
    private static final float SEGMENT = 0.5F;

    private static final float SCROLL_PERIOD = 10.0F;
    private static final float SCROLL_SPEED = 0.2F;
    private static final float WIGGLE = 0.02F;
    private static final float WIGGLE_SPEED = 0.8F;

    private static final int CORE_COLOR = 0xE6FFFFFF;

    public PurpleSeraphRenderer(EntityRendererProvider.Context context) {
        super(context, new PurpleSeraphModel());
        this.shadowRadius = 0.7F;
    }

    @Override
    public void render(PurpleSeraphEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);

        if (entity.getBeamState() == PurpleSeraphEntity.BEAM_FIRING) {
            renderJet(entity, partialTick, poseStack, bufferSource);
        }
    }

    @Override
    public boolean shouldRender(PurpleSeraphEntity entity, Frustum frustum,
                                double camX, double camY, double camZ) {
        return entity.getBeamState() == PurpleSeraphEntity.BEAM_FIRING
                || super.shouldRender(entity, frustum, camX, camY, camZ);
    }

    private void renderJet(PurpleSeraphEntity entity, float partialTick, PoseStack poseStack,
                           MultiBufferSource bufferSource) {
        Entity target = entity.getBeamTarget();
        if (target == null) return;

        Vec3 origin = entity.jetOrigin(partialTick);
        Vec3 targetCenter = target.getPosition(partialTick).add(0.0, target.getBbHeight() * 0.5, 0.0);
        Vec3 end = PurpleSeraphEntity.beamEnd(entity.level(), entity, origin, targetCenter);

        Vec3 delta = end.subtract(origin);
        float length = (float) delta.length();
        if (length < 1.0E-3F) return;

        float time = entity.tickCount + partialTick;
        float horizontal = (float) Math.sqrt(delta.x * delta.x + delta.z * delta.z);

        float scroll = -time % SCROLL_PERIOD;
        float vMax = Mth.frac(scroll * SCROLL_SPEED - (float) Mth.floor(scroll * SCROLL_SPEED * 0.5F));
        float vMin = vMax - 1.0F;

        poseStack.pushPose();
        Vec3 local = origin.subtract(entity.getPosition(partialTick));
        poseStack.translate(local.x, local.y, local.z);
        poseStack.mulPose(Axis.YP.rotation((float) Mth.atan2(delta.x, delta.z)));
        poseStack.mulPose(Axis.XP.rotation((float) Mth.atan2(-delta.y, horizontal)));
        PoseStack.Pose pose = poseStack.last();

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucent(JET_TEXTURE));
        float xFrom = 0.0F;
        float yFrom = 0.0F;
        for (float zFrom = 0.0F; zFrom < length; zFrom += SEGMENT) {
            float zTo = Math.min(zFrom + SEGMENT, length);
            float xTo = zTo < length ? Mth.sin(time * WIGGLE_SPEED + zTo) * WIGGLE : 0.0F;
            float yTo = zTo < length ? Mth.cos(time * WIGGLE_SPEED + zTo * 1.3F) * WIGGLE : 0.0F;
            box(consumer, pose, xFrom, yFrom, halfWidth(zFrom, length), xTo, yTo, halfWidth(zTo, length),
                    zFrom, zTo, vMin, vMax);
            xFrom = xTo;
            yFrom = yTo;
        }

        poseStack.popPose();
    }

    private static float halfWidth(float z, float length) {
        return Mth.lerp(z / length, START_HALF_WIDTH, END_HALF_WIDTH);
    }

    private static void box(VertexConsumer consumer, PoseStack.Pose pose,
                            float xFrom, float yFrom, float wFrom, float xTo, float yTo, float wTo,
                            float zFrom, float zTo, float vMin, float vMax) {
        side(consumer, pose, xFrom - wFrom, yFrom - wFrom, xFrom + wFrom, yFrom - wFrom,
                xTo - wTo, yTo - wTo, xTo + wTo, yTo - wTo, zFrom, zTo, vMin, vMax);
        side(consumer, pose, xFrom + wFrom, yFrom - wFrom, xFrom + wFrom, yFrom + wFrom,
                xTo + wTo, yTo - wTo, xTo + wTo, yTo + wTo, zFrom, zTo, vMin, vMax);
        side(consumer, pose, xFrom + wFrom, yFrom + wFrom, xFrom - wFrom, yFrom + wFrom,
                xTo + wTo, yTo + wTo, xTo - wTo, yTo + wTo, zFrom, zTo, vMin, vMax);
        side(consumer, pose, xFrom - wFrom, yFrom + wFrom, xFrom - wFrom, yFrom - wFrom,
                xTo - wTo, yTo + wTo, xTo - wTo, yTo - wTo, zFrom, zTo, vMin, vMax);
    }

    private static void side(VertexConsumer consumer, PoseStack.Pose pose,
                             float ax, float ay, float bx, float by, float cx, float cy, float dx, float dy,
                             float zFrom, float zTo, float vMin, float vMax) {
        vertex(consumer, pose, ax, ay, zFrom, 0.0F, vMin);
        vertex(consumer, pose, bx, by, zFrom, 1.0F, vMin);
        vertex(consumer, pose, dx, dy, zTo, 1.0F, vMax);
        vertex(consumer, pose, cx, cy, zTo, 0.0F, vMax);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                               float u, float v) {
        consumer.addVertex(pose, x, y, z)
                .setColor(CORE_COLOR)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
