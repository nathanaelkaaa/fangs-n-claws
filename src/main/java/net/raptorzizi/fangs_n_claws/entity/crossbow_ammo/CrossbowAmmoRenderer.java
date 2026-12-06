package net.raptorzizi.fangs_n_claws.entity.crossbow_ammo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;

public class CrossbowAmmoRenderer<T extends CrossbowAmmoProjectile> extends EntityRenderer<T> {

    private static final ResourceLocation[] MODELS = {
            FangsClawsMod.id("entity/long_fang_projectile"),
            FangsClawsMod.id("entity/black_horn_projectile")
    };

    private final ItemRenderer itemRenderer;

    public CrossbowAmmoRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    public static void registerModels(ModelEvent.RegisterAdditional event) {
        for (ResourceLocation model : MODELS) event.register(ModelResourceLocation.standalone(model));
    }

    @Override
    public void render(T projectile, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource,
                       int packedLight) {
        ItemStack stack = projectile.getPickupItemStackOrigin();
        if (!stack.isEmpty()) {
            BakedModel model = Minecraft.getInstance().getModelManager()
                    .getModel(ModelResourceLocation.standalone(projectile.getProjectileModel()));
            poseStack.pushPose();
            poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            this.itemRenderer.render(stack, ItemDisplayContext.GROUND, false, poseStack, bufferSource, packedLight,
                    OverlayTexture.NO_OVERLAY, model);
            poseStack.popPose();
        }
        super.render(projectile, yaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(T projectile) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
