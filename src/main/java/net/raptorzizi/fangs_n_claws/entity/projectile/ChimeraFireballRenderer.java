package net.raptorzizi.fangs_n_claws.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import org.jetbrains.annotations.NotNull;

public class ChimeraFireballRenderer extends EntityRenderer<ChimeraFireballProjectile> {

    private static final ResourceLocation TEXTURE = FangsClawsMod.id("textures/entity/chimera_fireball.png");
    private static final ResourceLocation SOUL_TEXTURE = FangsClawsMod.id("textures/entity/soul_chimera_fireball.png");

    private static final float RENDER_SCALE = 2.0F;
    private static final float MODEL_CENTER = 3.0F / 16.0F;

    private final AcidSplitModel model;

    public ChimeraFireballRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new AcidSplitModel(context.bakeLayer(AcidSplitModel.LAYER));
    }

    @Override
    public void render(@NotNull ChimeraFireballProjectile entity, float yaw, float partialTick,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int light) {
        poseStack.pushPose();
        poseStack.translate(0.0F, entity.getBbHeight() / 2.0F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot()) - 180.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
        poseStack.scale(RENDER_SCALE, RENDER_SCALE, RENDER_SCALE);
        poseStack.translate(0.0F, MODEL_CENTER, 0.0F);

        VertexConsumer consumer = buffer.getBuffer(this.model.renderType(getTextureLocation(entity)));
        this.model.renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
        super.render(entity, yaw, partialTick, poseStack, buffer, light);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull ChimeraFireballProjectile entity) {
        return entity.isSoul() ? SOUL_TEXTURE : TEXTURE;
    }
}
