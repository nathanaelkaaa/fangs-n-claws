package net.raptorzizi.fangs_n_claws.block.coffin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class CoffinRenderer extends GeoBlockRenderer<CoffinBlockEntity> {

    public CoffinRenderer(BlockEntityRendererProvider.Context context) {
        super(new CoffinModel());
    }

    @Override
    public void render(CoffinBlockEntity coffin, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource,
                       int packedLight, int packedOverlay) {
        if (coffin.getBlockState().getValue(BedBlock.PART) != BedPart.HEAD) return;
        super.render(coffin, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
    }

    @Override
    protected void rotateBlock(Direction facing, PoseStack poseStack) {
        super.rotateBlock(facing, poseStack);
        poseStack.translate(0.0F, 0.0F, 0.5F);
    }

    @Override
    public AABB getRenderBoundingBox(CoffinBlockEntity coffin) {
        return new AABB(coffin.getBlockPos()).inflate(1.0, 0.0, 1.0);
    }
}
