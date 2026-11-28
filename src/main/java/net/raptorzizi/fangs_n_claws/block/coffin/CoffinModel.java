package net.raptorzizi.fangs_n_claws.block.coffin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.BedBlock;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

public class CoffinModel extends GeoModel<CoffinBlockEntity> {

    public static final ResourceLocation MODEL = FangsClawsMod.id("geo/coffin.geo.json");
    public static final ResourceLocation TEXTURE = FangsClawsMod.id("textures/block/coffin.png");
    public static final ResourceLocation ANIMATION = FangsClawsMod.id("animations/vampire.animation.json");
    public static final String LID = "coffin_top";

    @Override
    public ResourceLocation getModelResource(CoffinBlockEntity coffin) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(CoffinBlockEntity coffin) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(CoffinBlockEntity coffin) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(CoffinBlockEntity coffin, long instanceId, AnimationState<CoffinBlockEntity> animationState) {
        GeoBone lid = getAnimationProcessor().getBone(LID);
        if (lid != null) lid.setHidden(!coffin.getBlockState().getValue(BedBlock.OCCUPIED));
    }
}
