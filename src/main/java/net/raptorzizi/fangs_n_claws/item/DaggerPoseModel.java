package net.raptorzizi.fangs_n_claws.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;

public class DaggerPoseModel extends BakedModelWrapper<BakedModel> {

    private static final String[] DAGGERS = {"fang_dagger"};

    private final BakedModel backstabModel;
    private final ItemOverrides overrides;
    private float progress;

    public DaggerPoseModel(BakedModel originalModel, BakedModel backstabModel) {
        super(originalModel);
        this.backstabModel = backstabModel;
        this.overrides = new ItemOverrides() {
            @Override
            public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level,
                                      @Nullable LivingEntity entity, int seed) {
                float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
                DaggerPoseModel.this.progress = entity == null ? 0.0F
                        : DaggerBackstabAnimator.getProgress(entity, stack, partialTick);
                return DaggerPoseModel.this;
            }
        };
    }

    // Registration
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        for (String dagger : DAGGERS) event.register(backstabLocation(dagger));
    }

    public static void wrapModels(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        for (String dagger : DAGGERS) {
            ModelResourceLocation key = ModelResourceLocation.inventory(FangsClawsMod.id(dagger));
            BakedModel original = models.get(key);
            BakedModel backstab = models.get(backstabLocation(dagger));
            if (original != null && backstab != null) models.put(key, new DaggerPoseModel(original, backstab));
        }
    }

    private static ModelResourceLocation backstabLocation(String dagger) {
        return ModelResourceLocation.standalone(FangsClawsMod.id("item/" + dagger + "_backstab"));
    }

    @Override
    public ItemOverrides getOverrides() {
        return this.overrides;
    }

    // Pose
    @Override
    public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
        ItemTransform from = this.originalModel.getTransforms().getTransform(context);
        if (this.progress <= 0.0F || !isHand(context)) {
            from.apply(leftHand, poseStack);
            return this;
        }
        ItemTransform to = this.backstabModel.getTransforms().getTransform(context);
        float t = this.progress;
        Vector3f translation = new Vector3f(from.translation).lerp(to.translation, t);
        Vector3f scale = new Vector3f(from.scale).lerp(to.scale, t);
        poseStack.translate((leftHand ? -1.0F : 1.0F) * translation.x(), translation.y(), translation.z());
        poseStack.mulPose(rotation(from.rotation, leftHand).slerp(rotation(to.rotation, leftHand), t));
        poseStack.scale(scale.x(), scale.y(), scale.z());
        return this;
    }

    private static boolean isHand(ItemDisplayContext context) {
        return context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
    }

    private static Quaternionf rotation(Vector3f degrees, boolean leftHand) {
        float sign = leftHand ? -1.0F : 1.0F;
        return new Quaternionf().rotationXYZ(
                degrees.x() * Mth.DEG_TO_RAD,
                sign * degrees.y() * Mth.DEG_TO_RAD,
                sign * degrees.z() * Mth.DEG_TO_RAD);
    }
}
