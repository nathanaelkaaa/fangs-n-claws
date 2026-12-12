package net.raptorzizi.fangs_n_claws.entity.minotaur;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

public class MinotaurRenderer extends GeoEntityRenderer<MinotaurEntity> {

    private static final float SCALE = 1.62F;

    private static final String HAND_BONE = "leftItem";
    private static final float ITEM_SCALE = 1.2F;
    private static final float ITEM_OFFSET_Y = -0.1F;
    private static final float ITEM_OFFSET_Z = -0.1F;

    public MinotaurRenderer(EntityRendererProvider.Context context) {
        super(context, new MinotaurModel());
        this.shadowRadius = 1.4F;

        this.addRenderLayer(new BlockAndItemGeoLayer<>(this) {
            @Nullable
            @Override
            protected ItemStack getStackForBone(GeoBone bone, MinotaurEntity animatable) {
                return HAND_BONE.equals(bone.getName()) ? animatable.getItemBySlot(EquipmentSlot.MAINHAND) : null;
            }

            @Override
            protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, MinotaurEntity animatable) {
                return ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
            }

            @Override
            protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack,
                                              MinotaurEntity animatable, MultiBufferSource bufferSource,
                                              float partialTick, int packedLight, int packedOverlay) {
                poseStack.pushPose();
                poseStack.translate(0.0F, ITEM_OFFSET_Y, ITEM_OFFSET_Z);
                poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
                super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource,
                        partialTick, packedLight, packedOverlay);
                poseStack.popPose();
            }
        });
    }

    @Override
    public void scaleModelForRender(float widthScale, float heightScale, PoseStack poseStack,
                                    MinotaurEntity animatable, BakedGeoModel model,
                                    boolean isReRender, float partialTick, int packedLight, int packedOverlay) {
        super.scaleModelForRender(widthScale * SCALE, heightScale * SCALE, poseStack, animatable, model,
                isReRender, partialTick, packedLight, packedOverlay);
    }
}
