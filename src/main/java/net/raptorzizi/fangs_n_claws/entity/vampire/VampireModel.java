package net.raptorzizi.fangs_n_claws.entity.vampire;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class VampireModel extends GeoModel<VampireEntity> {

    private static final ResourceLocation MODEL = FangsClawsMod.id("geo/vampire.geo.json");
    private static final ResourceLocation TEXTURE = FangsClawsMod.id("textures/entity/vampire.png");
    private static final ResourceLocation ANIMATION = FangsClawsMod.id("animations/vampire.animation.json");

    private static final float WALK_FREQUENCY = 0.6662F;
    private static final float WALK_AMPLITUDE = 1.4F;

    @Override
    public ResourceLocation getModelResource(VampireEntity entity) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(VampireEntity entity) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(VampireEntity entity) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(VampireEntity entity, long instanceId, AnimationState<VampireEntity> animationState) {
        if (animationState == null) return;
        EntityModelData data = animationState.getData(DataTickets.ENTITY_MODEL_DATA);

        GeoBone head = getAnimationProcessor().getBone("head");
        AnimationController<?> attack = entity.getAnimatableInstanceCache().getManagerForId(instanceId)
                .getAnimationControllers().get(VampireEntity.ATTACK_CONTROLLER);
        boolean attacking = attack != null && attack.getAnimationState() != AnimationController.State.STOPPED;
        if (head != null && !attacking) {
            head.setRotX(data.headPitch() * Mth.DEG_TO_RAD);
            head.setRotY(data.netHeadYaw() * Mth.DEG_TO_RAD);
        }

        float swing = Mth.cos(animationState.getLimbSwing() * WALK_FREQUENCY) * WALK_AMPLITUDE
                * animationState.getLimbSwingAmount() * 0.5F;
        GeoBone rightLeg = getAnimationProcessor().getBone("RightLeg");
        if (rightLeg != null) rightLeg.setRotX(swing);
        GeoBone leftLeg = getAnimationProcessor().getBone("LeftLeg");
        if (leftLeg != null) leftLeg.setRotX(-swing);

        setHidden("arms", attacking);
        setHidden("RightArm", !attacking);
        setHidden("LeftArm", !attacking);
    }

    private void setHidden(String boneName, boolean hidden) {
        GeoBone bone = getAnimationProcessor().getBone(boneName);
        if (bone != null) bone.setHidden(hidden);
    }
}
