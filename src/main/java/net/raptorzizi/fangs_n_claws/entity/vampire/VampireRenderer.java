package net.raptorzizi.fangs_n_claws.entity.vampire;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class VampireRenderer extends GeoEntityRenderer<VampireEntity> {

    public VampireRenderer(EntityRendererProvider.Context context) {
        super(context, new VampireModel());
        this.shadowRadius = 0.5F;
    }

    @Override
    public void render(VampireEntity vampire, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        if (vampire.isSleeping()) return;
        super.render(vampire, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
