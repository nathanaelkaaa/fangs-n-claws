package net.raptorzizi.fangs_n_claws.block.coffin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class CoffinItemRenderer extends GeoItemRenderer<CoffinItem> {

    private static final float GECKOLIB_ITEM_Y = 0.51F;
    private static final float HALF_BLOCK = 0.5F;

    public CoffinItemRenderer() {
        super(new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(CoffinItem item) {
                return CoffinModel.MODEL;
            }

            @Override
            public ResourceLocation getTextureResource(CoffinItem item) {
                return CoffinModel.TEXTURE;
            }

            @Override
            public ResourceLocation getAnimationResource(CoffinItem item) {
                return CoffinModel.ANIMATION;
            }

            @Override
            public void setCustomAnimations(CoffinItem item, long instanceId, AnimationState<CoffinItem> animationState) {
                GeoBone lid = getAnimationProcessor().getBone(CoffinModel.LID);
                if (lid != null) lid.setHidden(false);
            }
        });
    }

    @Override
    public void preRender(PoseStack poseStack, CoffinItem animatable, BakedGeoModel model, MultiBufferSource bufferSource,
                          VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay,
                          int colour) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight,
                packedOverlay, colour);
        if (isReRender) return;
        poseStack.translate(0.0F, -GECKOLIB_ITEM_Y, -HALF_BLOCK);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
    }
}
