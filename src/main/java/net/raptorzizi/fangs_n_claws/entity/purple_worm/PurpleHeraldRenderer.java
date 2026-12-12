package net.raptorzizi.fangs_n_claws.entity.purple_worm;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class PurpleHeraldRenderer extends GeoEntityRenderer<PurpleHeraldEntity> {

    private static final float MODEL_SCALE = 1.2F;

    public PurpleHeraldRenderer(EntityRendererProvider.Context context) {
        super(context, new PurpleHeraldModel());
        this.withScale(MODEL_SCALE);
        this.shadowRadius = 0.9F * MODEL_SCALE;
    }
}
