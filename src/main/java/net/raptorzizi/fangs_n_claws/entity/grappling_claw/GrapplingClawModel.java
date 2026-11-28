package net.raptorzizi.fangs_n_claws.entity.grappling_claw;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

public class GrapplingClawModel extends GeoModel<GrapplingClawEntity> {

    private static final ResourceLocation MODEL = FangsClawsMod.id("geo/hook.geo.json");
    private static final ResourceLocation TEXTURE = FangsClawsMod.id("textures/entity/hook.png");
    private static final ResourceLocation ANIMATION = FangsClawsMod.id("animations/vampire.animation.json");

    private static final String[] CLAWS = { "claw_1", "claw_2", "claw_3" };
    private static final float OPEN_ROTATION = 30.0F * Mth.DEG_TO_RAD;

    @Override
    public ResourceLocation getModelResource(GrapplingClawEntity hook) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(GrapplingClawEntity hook) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(GrapplingClawEntity hook) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(GrapplingClawEntity hook, long instanceId, AnimationState<GrapplingClawEntity> animationState) {
        float rotation = hook.isInBlock() ? 0.0F : OPEN_ROTATION;
        for (String name : CLAWS) {
            GeoBone claw = getAnimationProcessor().getBone(name);
            if (claw != null) claw.setRotX(rotation);
        }
    }
}
