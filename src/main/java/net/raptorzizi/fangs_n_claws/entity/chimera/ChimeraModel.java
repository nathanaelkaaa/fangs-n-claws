package net.raptorzizi.fangs_n_claws.entity.chimera;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class ChimeraModel extends GeoModel<ChimeraEntity> {

    private static final ResourceLocation MODEL = FangsClawsMod.id("geo/chimera.geo.json");
    private static final ResourceLocation ANIMATION = FangsClawsMod.id("animations/chimera.animation.json");

    @Override
    public ResourceLocation getModelResource(ChimeraEntity entity) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ChimeraEntity entity) {
        String suffix = entity.isNapping() ? "_sleep" : "";
        return FangsClawsMod.id("textures/entity/" + entity.textureBaseName() + suffix + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(ChimeraEntity entity) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(ChimeraEntity animatable, long instanceId, AnimationState<ChimeraEntity> animationState) {
        if (animatable.isNapping()) return;
        GeoBone head = getAnimationProcessor().getBone("Head");
        if (head == null) return;

        EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        head.setRotX(head.getRotX() + entityData.headPitch() * Mth.DEG_TO_RAD);
        head.setRotY(head.getRotY() + entityData.netHeadYaw() * Mth.DEG_TO_RAD);
        head.resetStateChanges();
    }
}
