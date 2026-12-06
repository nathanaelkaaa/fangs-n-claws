package net.raptorzizi.fangs_n_claws.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.entity.grappling_claw.GrapplingClawEntity;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class GrapplingClawItemRenderer extends GeoItemRenderer<GrapplingClawItem> {

    // Resources
    private static final ResourceLocation MODEL = FangsClawsMod.id("geo/grappling_claw.geo.json");
    private static final ResourceLocation TEXTURE = FangsClawsMod.id("textures/models/item/grappling_claw.png");
    private static final ResourceLocation ANIMATION = FangsClawsMod.id("animations/vampire.animation.json");
    private static final String HOOK_BONE = "hook";

    // GeckoLib offset
    private static final float GECKOLIB_ITEM_Y = 0.51F;

    private boolean hookHidden;

    public GrapplingClawItemRenderer() {
        super(new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(GrapplingClawItem item) {
                return MODEL;
            }

            @Override
            public ResourceLocation getTextureResource(GrapplingClawItem item) {
                return TEXTURE;
            }

            @Override
            public ResourceLocation getAnimationResource(GrapplingClawItem item) {
                return ANIMATION;
            }
        });
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Player holder = findHolder(stack);
        this.hookHidden = holder != null && GrapplingClawEntity.isCast(holder) && isActiveClaw(holder, stack);
        super.renderByItem(stack, displayContext, poseStack, bufferSource, packedLight, packedOverlay);
    }

    @Override
    public void preRender(PoseStack poseStack, GrapplingClawItem animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick,
                          int packedLight, int packedOverlay, int colour) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight,
                packedOverlay, colour);
        GeoBone hook = model.getBone(HOOK_BONE).orElse(null);
        if (hook != null) hook.setHidden(this.hookHidden);
        if (isReRender) return;
        poseStack.translate(0.0F, -GECKOLIB_ITEM_Y, 0.0F);
    }

    private static Player findHolder(ItemStack stack) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return null;
        for (Player player : level.players()) {
            if (player.getMainHandItem() == stack || player.getOffhandItem() == stack) return player;
        }
        return null;
    }

    private static boolean isActiveClaw(Player player, ItemStack stack) {
        if (player.getMainHandItem() == stack) return true;
        return !player.getMainHandItem().is(ItemsRegistry.GRAPPLING_CLAW.get());
    }
}
