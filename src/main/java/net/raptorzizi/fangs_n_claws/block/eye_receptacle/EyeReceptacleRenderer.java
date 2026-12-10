package net.raptorzizi.fangs_n_claws.block.eye_receptacle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class EyeReceptacleRenderer implements BlockEntityRenderer<EyeReceptacleBlockEntity> {

    private static final float HALF = 4.5F / 16.0F;

    private static final Vector3f[][] SIDE_FACES = {
            {new Vector3f(0, 0, -1), new Vector3f(-1, 0, 0), new Vector3f(0, 1, 0)},
            {new Vector3f(1, 0, 0), new Vector3f(0, 0, -1), new Vector3f(0, 1, 0)},
            {new Vector3f(-1, 0, 0), new Vector3f(0, 0, 1), new Vector3f(0, 1, 0)},
            {new Vector3f(0, 1, 0), new Vector3f(1, 0, 0), new Vector3f(0, 0, -1)},
            {new Vector3f(0, -1, 0), new Vector3f(1, 0, 0), new Vector3f(0, 0, 1)}
    };
    private static final Vector3f[] FRONT_FACE =
            {new Vector3f(0, 0, 1), new Vector3f(1, 0, 0), new Vector3f(0, 1, 0)};

    public EyeReceptacleRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(EyeReceptacleBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        EyeReceptacleEye eye = blockEntity.getBlockState().getValue(EyeReceptacleBlock.EYE);
        if (eye == EyeReceptacleEye.NONE) return;

        poseStack.pushPose();
        poseStack.translate(0.5, EyeReceptacleBlockEntity.EYE_CENTER_Y, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(blockEntity.getYaw(partialTick)));
        poseStack.mulPose(Axis.XP.rotationDegrees(blockEntity.getPitch(partialTick)));
        PoseStack.Pose pose = poseStack.last();

        VertexConsumer side = bufferSource.getBuffer(RenderType.entityCutout(eye.texture()));
        for (Vector3f[] face : SIDE_FACES) {
            quad(side, pose, face, packedLight, packedOverlay);
        }

        VertexConsumer front = bufferSource.getBuffer(RenderType.entityCutout(eye.frontTexture()));
        quad(front, pose, FRONT_FACE, packedLight, packedOverlay);

        poseStack.popPose();
    }

    private static void quad(VertexConsumer consumer, PoseStack.Pose pose, Vector3f[] face, int light, int overlay) {
        Vector3f normal = face[0];
        Vector3f right = face[1];
        Vector3f up = face[2];
        vertex(consumer, pose, normal, right, up, -1, -1, 0, 1, light, overlay);
        vertex(consumer, pose, normal, right, up, 1, -1, 1, 1, light, overlay);
        vertex(consumer, pose, normal, right, up, 1, 1, 1, 0, light, overlay);
        vertex(consumer, pose, normal, right, up, -1, 1, 0, 0, light, overlay);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Vector3f normal, Vector3f right,
                               Vector3f up, int rightSign, int upSign, float u, float v, int light, int overlay) {
        float x = (normal.x() + right.x() * rightSign + up.x() * upSign) * HALF;
        float y = (normal.y() + right.y() * rightSign + up.y() * upSign) * HALF;
        float z = (normal.z() + right.z() * rightSign + up.z() * upSign) * HALF;
        consumer.addVertex(pose, x, y, z)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, normal.x(), normal.y(), normal.z());
    }
}
