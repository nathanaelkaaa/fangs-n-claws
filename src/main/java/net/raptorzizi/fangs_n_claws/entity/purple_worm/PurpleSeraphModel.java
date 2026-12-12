package net.raptorzizi.fangs_n_claws.entity.purple_worm;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class PurpleSeraphModel extends GeoModel<PurpleSeraphEntity> {

    private static final ResourceLocation MODEL     = FangsClawsMod.id("geo/purple_seraph.geo.json");
    private static final ResourceLocation TEXTURE   = FangsClawsMod.id("textures/entity/purple_seraph.png");
    private static final ResourceLocation ANIMATION = FangsClawsMod.id("animations/purple_seraph.animation.json");

    @Override
    public ResourceLocation getModelResource(PurpleSeraphEntity entity) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(PurpleSeraphEntity entity) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(PurpleSeraphEntity entity) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(PurpleSeraphEntity animatable, long instanceId,
                                    AnimationState<PurpleSeraphEntity> animationState) {
        GeoBone main = getAnimationProcessor().getBone("Main");
        if (main != null) {
            main.setRotZ(main.getRotZ() + animatable.getFlyAngle(animationState.getPartialTick()) * Mth.DEG_TO_RAD);
        }

        GeoBone head = getAnimationProcessor().getBone("Head");
        if (head == null) return;

        EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        float yaw = entityData.netHeadYaw() * Mth.DEG_TO_RAD;
        float pitch = entityData.headPitch() * Mth.DEG_TO_RAD;

        Vector3f vertical = parentRotation(head).conjugate().transform(new Vector3f(0.0F, 1.0F, 0.0F));

        Quaternionf animated = new Quaternionf().rotationZYX(head.getRotZ(), head.getRotY(), head.getRotX());
        Quaternionf gaze = new Quaternionf().rotationAxis(yaw, vertical).mul(animated).rotateX(pitch);

        Vector3f euler = gaze.getEulerAnglesZYX(new Vector3f());
        head.setRotX(euler.x());
        head.setRotY(euler.y());
        head.setRotZ(euler.z());
    }

    private static Quaternionf parentRotation(GeoBone bone) {
        Quaternionf rotation = new Quaternionf();
        for (GeoBone parent = bone.getParent(); parent != null; parent = parent.getParent()) {
            Quaternionf local = new Quaternionf().rotationZYX(parent.getRotZ(), parent.getRotY(), parent.getRotX());
            rotation = local.mul(rotation);
        }
        return rotation;
    }
}
