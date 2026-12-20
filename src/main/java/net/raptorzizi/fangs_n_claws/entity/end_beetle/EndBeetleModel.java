package net.raptorzizi.fangs_n_claws.entity.end_beetle;

import net.minecraft.resources.ResourceLocation;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import software.bernie.geckolib.model.GeoModel;

public class EndBeetleModel extends GeoModel<EndBeetleEntity> {

    private static final ResourceLocation MODEL = FangsClawsMod.id("geo/end_beetle.geo.json");
    private static final ResourceLocation TEXTURE = FangsClawsMod.id("textures/entity/end_beetle.png");
    private static final ResourceLocation ANIMATION = FangsClawsMod.id("animations/end_beetle.animation.json");

    @Override
    public ResourceLocation getModelResource(EndBeetleEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(EndBeetleEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(EndBeetleEntity animatable) {
        return ANIMATION;
    }
}
