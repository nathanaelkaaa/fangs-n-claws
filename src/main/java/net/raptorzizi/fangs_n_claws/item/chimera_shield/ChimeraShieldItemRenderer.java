package net.raptorzizi.fangs_n_claws.item.chimera_shield;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.entity.chimera_shield.ChimeraShieldSnakeEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class ChimeraShieldItemRenderer extends GeoItemRenderer<ChimeraShieldItem> {

    // Resources
    private static final ResourceLocation MODEL = FangsClawsMod.id("geo/chimera_shield.geo.json");
    private static final ResourceLocation TEXTURE = FangsClawsMod.id("textures/item/chimera_shield.png");
    private static final ResourceLocation ANIMATION = FangsClawsMod.id("animations/chimera_shield.animation.json");

    // Coiled snake, from head to tail
    private static final String[] SNAKE_PARTS =
            {"part0", "part2", "part3", "part4", "part5", "part6", "part7", "part8", "part9"};

    // GeckoLib offset
    private static final float GECKOLIB_ITEM_Y = 0.51F;

    private int uncoiledParts;

    public ChimeraShieldItemRenderer() {
        super(new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(ChimeraShieldItem item) { return MODEL; }

            @Override
            public ResourceLocation getTextureResource(ChimeraShieldItem item) { return TEXTURE; }

            @Override
            public ResourceLocation getAnimationResource(ChimeraShieldItem item) { return ANIMATION; }
        });
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        this.uncoiledParts = countUncoiledParts(stack);
        super.renderByItem(stack, displayContext, poseStack, bufferSource, packedLight, packedOverlay);
    }

    @Override
    public void preRender(PoseStack poseStack, ChimeraShieldItem animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick,
                          int packedLight, int packedOverlay, int colour) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight,
                packedOverlay, colour);
        for (int i = 0; i < SNAKE_PARTS.length; i++) {
            GeoBone part = model.getBone(SNAKE_PARTS[i]).orElse(null);
            if (part != null) part.setHidden(i < this.uncoiledParts);
        }
        if (isReRender) return;
        poseStack.translate(0.0F, -GECKOLIB_ITEM_Y, 0.0F);
    }

    private static int countUncoiledParts(ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return 0;
        for (Player player : level.players()) {
            if (player.getMainHandItem() != stack && player.getOffhandItem() != stack) continue;
            ChimeraShieldSnakeEntity snake = ChimeraShieldSnakeEntity.findFor(player);
            if (snake == null || player.getItemInHand(snake.getShieldHand()) != stack) return 0;
            float length = snake.getLength(mc.getTimer().getGameTimeDeltaPartialTick(true));
            return Mth.ceil(length / ChimeraShieldSnakeEntity.PART_LENGTH);
        }
        return 0;
    }
}
