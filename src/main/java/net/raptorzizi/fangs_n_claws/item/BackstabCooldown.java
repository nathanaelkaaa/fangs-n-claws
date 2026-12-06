package net.raptorzizi.fangs_n_claws.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.raptorzizi.fangs_n_claws.registries.DataComponentsRegistry;

import java.util.function.Supplier;

public record BackstabCooldown(long end, int duration) {

    public static final Codec<BackstabCooldown> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("end").forGetter(BackstabCooldown::end),
            Codec.INT.fieldOf("duration").forGetter(BackstabCooldown::duration)
    ).apply(instance, BackstabCooldown::new));

    public static final StreamCodec<ByteBuf, BackstabCooldown> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, BackstabCooldown::end,
            ByteBufCodecs.VAR_INT, BackstabCooldown::duration,
            BackstabCooldown::new);

    // Backstab
    public static boolean isActive(ItemStack stack, Level level) {
        return isActive(stack, level, DataComponentsRegistry.BACKSTAB_COOLDOWN);
    }

    public static void start(ItemStack stack, Level level, int ticks) {
        start(stack, level, ticks, DataComponentsRegistry.BACKSTAB_COOLDOWN);
    }

    public static float getPercent(ItemStack stack, Level level, float partialTick) {
        return getPercent(stack, level, partialTick, DataComponentsRegistry.BACKSTAB_COOLDOWN);
    }

    // Generic
    public static boolean isActive(ItemStack stack, Level level, Supplier<DataComponentType<BackstabCooldown>> type) {
        BackstabCooldown cooldown = stack.get(type);
        return cooldown != null && level.getGameTime() < cooldown.end();
    }

    public static void start(ItemStack stack, Level level, int ticks, Supplier<DataComponentType<BackstabCooldown>> type) {
        stack.set(type, new BackstabCooldown(level.getGameTime() + ticks, ticks));
    }

    public static float getPercent(ItemStack stack, Level level, float partialTick,
                                   Supplier<DataComponentType<BackstabCooldown>> type) {
        BackstabCooldown cooldown = stack.get(type);
        if (cooldown == null || cooldown.duration() <= 0) return 0.0F;
        float remaining = cooldown.end() - level.getGameTime() - partialTick;
        return Mth.clamp(remaining / cooldown.duration(), 0.0F, 1.0F);
    }

    public static void clearExpired(ItemStack stack, Level level) {
        if (level.isClientSide) return;
        clearExpired(stack, level, DataComponentsRegistry.BACKSTAB_COOLDOWN);
        clearExpired(stack, level, DataComponentsRegistry.SHADOW_STEP_COOLDOWN);
    }

    private static void clearExpired(ItemStack stack, Level level, Supplier<DataComponentType<BackstabCooldown>> type) {
        BackstabCooldown cooldown = stack.get(type);
        if (cooldown != null && level.getGameTime() >= cooldown.end()) stack.remove(type);
    }
}
