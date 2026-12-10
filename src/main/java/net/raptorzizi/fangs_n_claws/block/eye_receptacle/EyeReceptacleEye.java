package net.raptorzizi.fangs_n_claws.block.eye_receptacle;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public enum EyeReceptacleEye implements StringRepresentable {
    NONE("none", () -> Items.AIR),
    ENDER_PEARL("ender_pearl", () -> Items.ENDER_PEARL),
    ENDER_EYE("ender_eye", () -> Items.ENDER_EYE),
    EVIL_EYE("evil_eye", () -> ItemsRegistry.EVIL_EYE.get());

    private final String name;
    private final Supplier<Item> item;
    private final ResourceLocation texture;
    private final ResourceLocation frontTexture;

    EyeReceptacleEye(String name, Supplier<Item> item) {
        this.name = name;
        this.item = item;
        this.texture = FangsClawsMod.id("textures/entity/eye_receptacle/eye_receptacle_" + name + ".png");
        this.frontTexture = FangsClawsMod.id("textures/entity/eye_receptacle/eye_receptacle_" + name + "_front.png");
    }

    public static EyeReceptacleEye fromItem(ItemStack stack) {
        for (EyeReceptacleEye eye : values()) {
            if (eye != NONE && stack.is(eye.item.get())) return eye;
        }
        return NONE;
    }

    public ItemStack toStack() {
        return this == NONE ? ItemStack.EMPTY : new ItemStack(item.get());
    }

    public boolean emitsSignal() {
        return this == ENDER_PEARL || this == ENDER_EYE;
    }

    public ResourceLocation texture() {
        return texture;
    }

    public ResourceLocation frontTexture() {
        return frontTexture;
    }

    @Override
    public @NotNull String getSerializedName() {
        return name;
    }
}
