package net.raptorzizi.fangs_n_claws.entity.rat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;
import org.joml.Quaternionf;
import org.joml.Matrix3f;

public class RatModel extends GeoModel<RatEntity> {

    private static final ResourceLocation MODEL = FangsClawsMod.id("geo/rat.geo.json");
    private static final ResourceLocation BABY_MODEL = FangsClawsMod.id("geo/baby_rat.geo.json");
    private static final float MAX_HEAD_YAW = 75.0F;
    private static final ResourceLocation ANIMATION = FangsClawsMod.id("animations/rat.animation.json");
    private static final ResourceLocation BABY_ANIMATION = FangsClawsMod.id("animations/baby_rat.animation.json");

    @Override
    public ResourceLocation getModelResource(RatEntity entity) {
        return entity.isBaby() ? BABY_MODEL : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(RatEntity entity) {
        return FangsClawsMod.id("textures/entity/rat_" + entity.variantName() + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(RatEntity entity) {
        return entity.isBaby() ? BABY_ANIMATION : ANIMATION;
    }

    @Override
    public void setCustomAnimations(RatEntity animatable, long instanceId, AnimationState<RatEntity> animationState) {
        if (animatable.isEating() || animatable.isOnHead()) return;
        GeoBone head = getAnimationProcessor().getBone("Head");
        GeoBone body = getAnimationProcessor().getBone("Body");
        if (head == null || body == null) return;

        float baseX = head.getRotX();
        float baseY = head.getRotY();
        float baseZ = head.getRotZ();

        EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        float yaw = Mth.clamp(entityData.netHeadYaw(), -MAX_HEAD_YAW, MAX_HEAD_YAW) * Mth.DEG_TO_RAD;
        float pitch = entityData.headPitch() * Mth.DEG_TO_RAD;

        Quaternionf bodyRot = new Quaternionf().rotationZYX(body.getRotZ(), body.getRotY(), body.getRotX());
        Quaternionf look = new Quaternionf().rotationY(yaw).rotateX(pitch);
        Quaternionf headRot = new Quaternionf(bodyRot).conjugate().mul(look).mul(bodyRot)
                .mul(new Quaternionf().rotationZYX(baseZ, baseY, baseX));
        Matrix3f matrix = new Matrix3f().set(headRot);
        head.setRotX((float) Math.atan2(matrix.m12, matrix.m22));
        head.setRotY((float) Math.asin(Mth.clamp(-matrix.m02, -1.0F, 1.0F)));
        head.setRotZ((float) Math.atan2(matrix.m01, matrix.m00));
        head.resetStateChanges();
    }
}
