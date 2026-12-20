package net.raptorzizi.fangs_n_claws.entity.chimera_shield;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;

import java.util.List;

public class ChimeraShieldSnakeRenderer extends EntityRenderer<ChimeraShieldSnakeEntity> {

    private static final ResourceLocation MODEL = FangsClawsMod.id("geo/snake_part.geo.json");
    private static final ResourceLocation HEAD_TEXTURE = FangsClawsMod.id("textures/entity/snake_head.png");
    private static final ResourceLocation BODY_TEXTURE = FangsClawsMod.id("textures/entity/snake_part.png");

    private static final float MODEL_CENTER = 1.5F / 16.0F;

    private static final float VIEW_FORWARD = 0.8F;
    private static final float VIEW_SIDE = 0.45F;
    private static final float VIEW_DOWN = 0.35F;

    public ChimeraShieldSnakeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(@NotNull ChimeraShieldSnakeEntity snake, @NotNull Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(@NotNull ChimeraShieldSnakeEntity snake, float yaw, float partialTick, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int light) {
        Player owner = snake.getOwner();
        BakedGeoModel model = GeckoLibCache.getBakedModels().get(MODEL);
        float length = snake.getLength(partialTick);
        if (owner == null || model == null || length <= 0.0F) return;

        List<Vec3> path = snake.path(startPosition(snake, owner, partialTick), partialTick);
        Vec3 origin = new Vec3(Mth.lerp(partialTick, snake.xOld, snake.getX()),
                Mth.lerp(partialTick, snake.yOld, snake.getY()),
                Mth.lerp(partialTick, snake.zOld, snake.getZ()));
        double head = Math.min(length, pathLength(path));

        for (double end = head; end > 0.0; end -= ChimeraShieldSnakeEntity.SEGMENT_LENGTH) {
            Vec3 front = pointAt(path, end);
            Vec3 back = pointAt(path, Math.max(0.0, end - ChimeraShieldSnakeEntity.SEGMENT_LENGTH));
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(end == head ? HEAD_TEXTURE : BODY_TEXTURE));
            renderSegment(snake, model, front, back, origin, poseStack, consumer);
        }
        super.render(snake, yaw, partialTick, poseStack, buffer, light);
    }

    private static Vec3 startPosition(ChimeraShieldSnakeEntity snake, Player owner, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (owner != mc.getCameraEntity() || !mc.options.getCameraType().isFirstPerson()) {
            return snake.shieldPosition(owner, partialTick);
        }
        Vec3 forward = owner.getViewVector(partialTick);
        Vec3 up = owner.getUpVector(partialTick);
        Vec3 right = forward.cross(up);
        return owner.getEyePosition(partialTick).add(forward.scale(VIEW_FORWARD))
                .add(right.scale(snake.isShieldOnLeft(owner) ? -VIEW_SIDE : VIEW_SIDE))
                .subtract(up.scale(VIEW_DOWN));
    }

    // Path

    private static double pathLength(List<Vec3> path) {
        double total = 0.0;
        for (int i = 1; i < path.size(); i++) total += path.get(i).distanceTo(path.get(i - 1));
        return total;
    }

    private static Vec3 pointAt(List<Vec3> path, double distance) {
        for (int i = 1; i < path.size(); i++) {
            double step = path.get(i).distanceTo(path.get(i - 1));
            if (distance <= step && step > 0.0) return path.get(i - 1).lerp(path.get(i), distance / step);
            distance -= step;
        }
        return path.getLast();
    }

    // Segment

    private static void renderSegment(ChimeraShieldSnakeEntity snake, BakedGeoModel model, Vec3 front, Vec3 back, Vec3 origin,
                                      PoseStack poseStack, VertexConsumer consumer) {
        Vec3 direction = front.subtract(back);
        double size = direction.length();
        if (size < 1.0E-3) return;
        Vec3 center = front.add(back).scale(0.5);
        int light = LevelRenderer.getLightColor(snake.level(), BlockPos.containing(center));

        poseStack.pushPose();
        poseStack.translate(center.x - origin.x, center.y - origin.y, center.z - origin.z);
        poseStack.mulPose(Axis.YP.rotation((float) Mth.atan2(direction.x, direction.z)));
        poseStack.mulPose(Axis.XP.rotation((float) -Math.asin(Mth.clamp(direction.y / size, -1.0, 1.0))));
        poseStack.translate(0.0F, -MODEL_CENTER, 0.0F);
        poseStack.scale(1.0F, 1.0F, (float) (size / ChimeraShieldSnakeEntity.SEGMENT_LENGTH));
        PoseStack.Pose pose = poseStack.last();
        for (GeoBone bone : model.topLevelBones()) {
            for (GeoCube cube : bone.getCubes()) {
                for (GeoQuad quad : cube.quads()) {
                    if (quad != null) renderQuad(quad, pose, consumer, light);
                }
            }
        }
        poseStack.popPose();
    }

    private static void renderQuad(GeoQuad quad, PoseStack.Pose pose, VertexConsumer consumer, int light) {
        Vector3f normal = quad.normal();
        for (GeoVertex vertex : quad.vertices()) {
            Vector3f position = vertex.position();
            consumer.addVertex(pose, position.x(), position.y(), position.z())
                    .setColor(-1)
                    .setUv(vertex.texU(), vertex.texV())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(pose, normal.x(), normal.y(), normal.z());
        }
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull ChimeraShieldSnakeEntity snake) {
        return BODY_TEXTURE;
    }
}
