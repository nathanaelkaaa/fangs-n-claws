package net.raptorzizi.fangs_n_claws.entity.grappling_claw;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import org.joml.Vector3f;

public class GrapplingClawRenderer extends EntityRenderer<GrapplingClawEntity> {

    private static final ResourceLocation ROPE_TEXTURE = FangsClawsMod.id("textures/entity/hook_rope.png");

    private static final float ROPE_HALF_WIDTH = 0.1F;
    private static final float ROPE_TEXTURE_PER_BLOCK = 2.5F;
    private static final float HALF_U = 0.4999F;

    private static final float HOOK_SCALE = 2.0F;
    private static final float HOOK_BACK_OFFSET = 0.8F;

    private static final double HAND_SIDE = 0.35;
    private static final double HAND_DROP = 0.45;
    private static final double SWING_REACH = 0.8;

    private final HookGeoRenderer hookRenderer = new HookGeoRenderer();

    public GrapplingClawRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(GrapplingClawEntity hook, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        Player player = hook.getPlayerOwner();
        if (player != null) {
            Vec3 hookPos = hook.getPosition(partialTick);
            Entity hooked = hook.getHookedEntity();
            if (hooked != null) {
                Vec3 anchor = hooked.getPosition(partialTick).add(0.0, hooked.getBbHeight() * 0.5, 0.0);
                Vec3 shift = anchor.subtract(hookPos);
                poseStack.pushPose();
                poseStack.translate(shift.x, shift.y, shift.z);
                hookPos = anchor;
            }
            Vec3 toHand = handPosition(player, partialTick).subtract(hookPos);
            int light = lightOutsideBlock(hook, hookPos, toHand);
            this.renderHook(hook, toHand, partialTick, poseStack, bufferSource, light);
            Vec3 ropeStart = toHand.lengthSqr() > HOOK_BACK_OFFSET * HOOK_BACK_OFFSET
                    ? toHand.normalize().scale(HOOK_BACK_OFFSET) : Vec3.ZERO;
            poseStack.pushPose();
            poseStack.translate(ropeStart.x, ropeStart.y, ropeStart.z);
            renderRope(toHand.subtract(ropeStart), poseStack, bufferSource, light);
            poseStack.popPose();
            if (hooked != null) poseStack.popPose();
        }
        super.render(hook, yaw, partialTick, poseStack, bufferSource, packedLight);
    }

    private static int lightOutsideBlock(GrapplingClawEntity hook, Vec3 hookPos, Vec3 toHand) {
        if (toHand.lengthSqr() < 1.0E-6) return LevelRenderer.getLightColor(hook.level(), hook.blockPosition());
        Vec3 sample = hookPos.add(toHand.normalize().scale(HOOK_BACK_OFFSET));
        return LevelRenderer.getLightColor(hook.level(), BlockPos.containing(sample));
    }

    private void renderHook(GrapplingClawEntity hook, Vec3 toHand, float partialTick, PoseStack poseStack,
                            MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        Vec3 forward = toHand.scale(-1.0);
        float yaw = (float) (Mth.atan2(forward.x, forward.z) * Mth.RAD_TO_DEG);
        float elevation = (float) (Mth.atan2(forward.y, forward.horizontalDistance()) * Mth.RAD_TO_DEG);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F - elevation));
        poseStack.translate(0.0F, -HOOK_BACK_OFFSET, 0.0F);
        poseStack.scale(HOOK_SCALE, HOOK_SCALE, HOOK_SCALE);
        this.hookRenderer.render(poseStack, hook, bufferSource, null, null, packedLight, partialTick);
        poseStack.popPose();
    }

    private static final class HookGeoRenderer extends GeoObjectRenderer<GrapplingClawEntity> {

        HookGeoRenderer() {
            super(new GrapplingClawModel());
        }

        @Override
        public void preRender(PoseStack poseStack, GrapplingClawEntity hook, BakedGeoModel model,
                              MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                              float partialTick, int packedLight, int packedOverlay, int colour) {
            this.objectRenderTranslations = new Matrix4f(poseStack.last().pose());
        }

        @Override
        public long getInstanceId(GrapplingClawEntity hook) {
            return hook.getId();
        }
    }

    private static void renderRope(Vec3 toHand, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float length = (float) toHand.length();
        if (length < 1.0E-3F) return;
        Vector3f direction = new Vector3f((float) toHand.x, (float) toHand.y, (float) toHand.z).normalize();
        Vector3f side = new Vector3f(direction).cross(0.0F, 1.0F, 0.0F);
        if (side.lengthSquared() < 1.0E-6F) side.set(1.0F, 0.0F, 0.0F);
        side.normalize(ROPE_HALF_WIDTH);
        Vector3f up = new Vector3f(direction).cross(side).normalize(ROPE_HALF_WIDTH);

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(ROPE_TEXTURE));
        PoseStack.Pose pose = poseStack.last();
        Vector3f end = new Vector3f(direction).mul(length);
        float v = length * ROPE_TEXTURE_PER_BLOCK;
        quad(consumer, pose, side, end, 0.0F, HALF_U, v, packedLight);
        quad(consumer, pose, up, end, HALF_U, 1.0F, v, packedLight);
    }

    private static void quad(VertexConsumer consumer, PoseStack.Pose pose, Vector3f offset, Vector3f end,
                             float u0, float u1, float v, int packedLight) {
        Matrix4f matrix = pose.pose();
        vertex(consumer, pose, matrix, -offset.x, -offset.y, -offset.z, u0, 0.0F, packedLight);
        vertex(consumer, pose, matrix, offset.x, offset.y, offset.z, u1, 0.0F, packedLight);
        vertex(consumer, pose, matrix, end.x + offset.x, end.y + offset.y, end.z + offset.z, u1, v, packedLight);
        vertex(consumer, pose, matrix, end.x - offset.x, end.y - offset.y, end.z - offset.z, u0, v, packedLight);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Matrix4f matrix, float x, float y, float z,
                               float u, float v, int packedLight) {
        consumer.addVertex(matrix, x, y, z).setColor(255, 255, 255, 255).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    private static Vec3 handPosition(Player player, float partialTick) {
        Vec3 feet = player.getPosition(partialTick);
        float swing = Mth.sin(Mth.sqrt(player.getAttackAnim(partialTick)) * Mth.PI);
        float bodyYaw = Mth.lerp(partialTick, player.yBodyRotO, player.yBodyRot) * Mth.DEG_TO_RAD;
        double sin = Mth.sin(bodyYaw);
        double cos = Mth.cos(bodyYaw);
        boolean rightHanded = player.getMainArm() == HumanoidArm.RIGHT;
        boolean inMainHand = player.getMainHandItem().is(ItemsRegistry.GRAPPLING_CLAW.get());
        double side = (rightHanded == inMainHand) ? 1.0 : -1.0;
        return new Vec3(
                feet.x - cos * HAND_SIDE * side + sin * SWING_REACH * swing,
                feet.y + player.getEyeHeight(player.getPose()) - HAND_DROP + 0.1 * swing,
                feet.z - sin * HAND_SIDE * side - cos * SWING_REACH * swing);
    }

    @Override
    public ResourceLocation getTextureLocation(GrapplingClawEntity hook) {
        return ROPE_TEXTURE;
    }
}
