package net.raptorzizi.fangs_n_claws.entity.watcher;

import net.minecraft.resources.ResourceLocation;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import software.bernie.geckolib.model.GeoModel;

public class WatcherModel extends GeoModel<WatcherEntity> {

    private static final ResourceLocation MODEL = FangsClawsMod.id("geo/watcher.geo.json");
    private static final ResourceLocation TEXTURE = FangsClawsMod.id("textures/entity/watcher_flipbook.png");
    private static final ResourceLocation ANIMATION = FangsClawsMod.id("animations/watcher.animation.json");

    @Override
    public ResourceLocation getModelResource(WatcherEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(WatcherEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(WatcherEntity animatable) {
        return ANIMATION;
    }
}
