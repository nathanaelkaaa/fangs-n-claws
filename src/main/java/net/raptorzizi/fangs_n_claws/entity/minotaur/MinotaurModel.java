package net.raptorzizi.fangs_n_claws.entity.minotaur;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class MinotaurModel extends GeoModel<MinotaurEntity> {

    private static final ResourceLocation MODEL = FangsClawsMod.id("geo/minotaur.geo.json");
    private static final ResourceLocation TEXTURE = FangsClawsMod.id("textures/entity/minotaur.png");
    private static final ResourceLocation ANIMATION = FangsClawsMod.id("animations/minotaur.animation.json");

    @Override
    public ResourceLocation getModelResource(MinotaurEntity entity) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(MinotaurEntity entity) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(MinotaurEntity entity) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(MinotaurEntity animatable, long instanceId, AnimationState<MinotaurEntity> animationState) {
        if (animatable.isInChargeSequence()) return;
        GeoBone head = getAnimationProcessor().getBone("Head");
        if (head == null) return;

        boolean animated = head.hasRotationChanged();
        float baseX = animated ? head.getRotX() : head.getInitialSnapshot().getRotX();
        float baseY = animated ? head.getRotY() : head.getInitialSnapshot().getRotY();

        EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        head.setRotX(baseX + entityData.headPitch() * Mth.DEG_TO_RAD);
        head.setRotY(baseY + entityData.netHeadYaw() * Mth.DEG_TO_RAD);
    }
}
