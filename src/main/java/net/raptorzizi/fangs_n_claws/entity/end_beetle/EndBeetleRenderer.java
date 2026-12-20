package net.raptorzizi.fangs_n_claws.entity.end_beetle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class EndBeetleRenderer extends GeoEntityRenderer<EndBeetleEntity> {

    private static final float SHADOW_RADIUS = 0.4F;

    public EndBeetleRenderer(EntityRendererProvider.Context context) {
        super(context, new EndBeetleModel());
        this.shadowRadius = SHADOW_RADIUS;
    }

    @Override
    protected void applyRotations(EndBeetleEntity animatable, PoseStack poseStack, float ageInTicks,
                                  float rotationYaw, float partialTick, float nativeScale) {
        Vec3 offset = animatable.getRenderOffset(partialTick);
        poseStack.translate(offset.x, offset.y, offset.z);
        poseStack.mulPose(animatable.getRenderRotation(partialTick));
        poseStack.mulPose(Axis.YP.rotationDegrees(EndBeetleEntity.MODEL_YAW));
    }
}
