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

public record AbilityCooldown(long end, int duration) {

    public static final Codec<AbilityCooldown> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("end").forGetter(AbilityCooldown::end),
            Codec.INT.fieldOf("duration").forGetter(AbilityCooldown::duration)
    ).apply(instance, AbilityCooldown::new));

    public static final StreamCodec<ByteBuf, AbilityCooldown> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, AbilityCooldown::end,
            ByteBufCodecs.VAR_INT, AbilityCooldown::duration,
            AbilityCooldown::new);

    public static boolean isActive(ItemStack stack, Level level, Supplier<DataComponentType<AbilityCooldown>> type) {
        AbilityCooldown cooldown = stack.get(type);
        return cooldown != null && level.getGameTime() < cooldown.end();
    }

    public static void start(ItemStack stack, Level level, int ticks, Supplier<DataComponentType<AbilityCooldown>> type) {
        stack.set(type, new AbilityCooldown(level.getGameTime() + ticks, ticks));
    }

    public static void cancel(ItemStack stack, Supplier<DataComponentType<AbilityCooldown>> type) {
        stack.remove(type);
    }

    public static float getPercent(ItemStack stack, Level level, float partialTick,
                                   Supplier<DataComponentType<AbilityCooldown>> type) {
        AbilityCooldown cooldown = stack.get(type);
        if (cooldown == null || cooldown.duration() <= 0) return 0.0F;
        float remaining = cooldown.end() - level.getGameTime() - partialTick;
        return Mth.clamp(remaining / cooldown.duration(), 0.0F, 1.0F);
    }

    public static void clearExpired(ItemStack stack, Level level) {
        if (level.isClientSide) return;
        for (Supplier<DataComponentType<AbilityCooldown>> type : DataComponentsRegistry.ABILITY_COOLDOWNS) {
            AbilityCooldown cooldown = stack.get(type);
            if (cooldown != null && level.getGameTime() >= cooldown.end()) stack.remove(type);
        }
    }
}
