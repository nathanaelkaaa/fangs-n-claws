package net.raptorzizi.fangs_n_claws.entity.vampire;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class VampireBatRenderer extends GeoEntityRenderer<VampireBatEntity> {

    public VampireBatRenderer(EntityRendererProvider.Context context) {
        super(context, new VampireBatModel());
        this.shadowRadius = 0.25F;
    }

    @Override
    protected float getDeathMaxRotation(VampireBatEntity animatable) {
        return 0.0F;
    }
}
