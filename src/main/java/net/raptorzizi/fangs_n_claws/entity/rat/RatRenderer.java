package net.raptorzizi.fangs_n_claws.entity.rat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

public class RatRenderer extends GeoEntityRenderer<RatEntity> {

    private static final ResourceLocation COLLAR_TEXTURE = FangsClawsMod.id("textures/entity/rat_collar.png");
    private static final ResourceLocation RABIES_TEXTURE = FangsClawsMod.id("textures/entity/rat_rabies.png");

    private static final String MOUTH_BONE = "Head";
    private static final float MOUTH_Y = -0.04F;
    private static final float MOUTH_Z = -0.38F;
    private static final float ITEM_SCALE = 0.675F;

    public RatRenderer(EntityRendererProvider.Context context) {
        super(context, new RatModel());
        this.shadowRadius = 0.3F;

        this.addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(PoseStack poseStack, RatEntity animatable, BakedGeoModel bakedModel,
                               @Nullable RenderType renderType, MultiBufferSource bufferSource,
                               @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
                if (animatable.isInvisible()) return;
                RatWork.Job job = animatable.getJob();
                if (job != null && !animatable.isBaby()) {
                    renderOverlay(FangsClawsMod.id("textures/entity/rat_" + job.textureName() + ".png"),
                            poseStack, animatable, bakedModel, bufferSource, partialTick, packedLight, packedOverlay);
                }
                if (animatable.isTame()) {
                    RenderType collar = RenderType.entityCutout(COLLAR_TEXTURE);
                    getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, collar,
                            bufferSource.getBuffer(collar), partialTick, packedLight, packedOverlay,
                            animatable.getCollarColor().getTextureDiffuseColor());
                }
                if (animatable.isRabid()) {
                    renderOverlay(RABIES_TEXTURE, poseStack, animatable, bakedModel, bufferSource,
                            partialTick, packedLight, packedOverlay);
                }
            }

            private void renderOverlay(ResourceLocation texture, PoseStack poseStack, RatEntity animatable,
                                       BakedGeoModel bakedModel, MultiBufferSource bufferSource,
                                       float partialTick, int packedLight, int packedOverlay) {
                RenderType overlay = RenderType.entityCutout(texture);
                getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, overlay,
                        bufferSource.getBuffer(overlay), partialTick, packedLight, packedOverlay, -1);
            }
        });

        this.addRenderLayer(new BlockAndItemGeoLayer<>(this) {
            @Nullable
            @Override
            protected ItemStack getStackForBone(GeoBone bone, RatEntity animatable) {
                return MOUTH_BONE.equals(bone.getName()) ? animatable.getMouthItem() : null;
            }

            @Override
            protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, RatEntity animatable) {
                return ItemDisplayContext.GROUND;
            }

            @Override
            protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack,
                                              RatEntity animatable, MultiBufferSource bufferSource,
                                              float partialTick, int packedLight, int packedOverlay) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.XP.rotation(-bone.getRotX()));
                poseStack.mulPose(Axis.YP.rotation(-bone.getRotY()));
                poseStack.mulPose(Axis.ZP.rotation(-bone.getRotZ()));
                poseStack.translate(0.0F, MOUTH_Y, MOUTH_Z);
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
                super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource,
                        partialTick, packedLight, packedOverlay);
                poseStack.popPose();
            }
        });
    }

    @Override
    public boolean isShaking(RatEntity animatable) {
        return animatable.isCuring() || super.isShaking(animatable);
    }

    @Override
    public RenderType getRenderType(RatEntity animatable, ResourceLocation texture,
                                    @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutout(texture);
    }
}
