package net.raptorzizi.fangs_n_claws.entity.chimera;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ChimeraRenderer extends GeoEntityRenderer<ChimeraEntity> {

    private static final float SHADOW_RADIUS = 0.9F;

    public ChimeraRenderer(EntityRendererProvider.Context context) {
        super(context, new ChimeraModel());
        this.shadowRadius = SHADOW_RADIUS;
        this.withScale(ChimeraEntity.SCALE);
    }
}
