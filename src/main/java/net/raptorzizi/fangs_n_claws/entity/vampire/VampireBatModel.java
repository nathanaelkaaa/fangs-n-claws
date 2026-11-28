package net.raptorzizi.fangs_n_claws.entity.vampire;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class VampireBatModel extends GeoModel<VampireBatEntity> {

    private static final ResourceLocation MODEL = FangsClawsMod.id("geo/vampire_bat.geo.json");
    private static final ResourceLocation TEXTURE = FangsClawsMod.id("textures/entity/vampire_bat.png");
    private static final ResourceLocation ANIMATION = FangsClawsMod.id("animations/evil_bat.animation.json");

    @Override
    public RenderType getRenderType(VampireBatEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutout(texture);
    }

    @Override
    public ResourceLocation getModelResource(VampireBatEntity entity) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(VampireBatEntity entity) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(VampireBatEntity entity) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(VampireBatEntity entity, long instanceId, AnimationState<VampireBatEntity> animationState) {
        if (animationState == null) return;
        EntityModelData data = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        float pitch = data.headPitch() * Mth.DEG_TO_RAD;

        GeoBone body = getAnimationProcessor().getBone("body");
        if (body != null) body.setRotX(pitch);
        GeoBone head = getAnimationProcessor().getBone("Head");
        if (head != null) head.setRotX(pitch);
    }
}
