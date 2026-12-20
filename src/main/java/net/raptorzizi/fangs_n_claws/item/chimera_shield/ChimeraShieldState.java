package net.raptorzizi.fangs_n_claws.item.chimera_shield;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.raptorzizi.fangs_n_claws.registries.DataComponentsRegistry;

public record ChimeraShieldState(int next, int active, long activeStart) {

    private static final int NO_ATTACK = -1;

    public static final ChimeraShieldState EMPTY = new ChimeraShieldState(0, NO_ATTACK, 0L);

    public static final Codec<ChimeraShieldState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("next").forGetter(ChimeraShieldState::next),
            Codec.INT.fieldOf("active").forGetter(ChimeraShieldState::active),
            Codec.LONG.fieldOf("active_start").forGetter(ChimeraShieldState::activeStart)
    ).apply(instance, ChimeraShieldState::new));

    public static final StreamCodec<ByteBuf, ChimeraShieldState> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ChimeraShieldState::next,
            ByteBufCodecs.VAR_INT, ChimeraShieldState::active,
            ByteBufCodecs.VAR_LONG, ChimeraShieldState::activeStart,
            ChimeraShieldState::new);

    public static ChimeraShieldState of(ItemStack stack) {
        return stack.getOrDefault(DataComponentsRegistry.CHIMERA_SHIELD_STATE.get(), EMPTY);
    }

    public void saveTo(ItemStack stack) {
        stack.set(DataComponentsRegistry.CHIMERA_SHIELD_STATE.get(), this);
    }

    public boolean isAttacking() { return this.active != NO_ATTACK; }

    public ChimeraShieldAttack nextAttack()   { return ChimeraShieldAttack.byIndex(this.next); }
    public ChimeraShieldAttack activeAttack() { return ChimeraShieldAttack.byIndex(this.active); }

    public ChimeraShieldState attacking(ChimeraShieldAttack attack, long gameTime) {
        return new ChimeraShieldState(attack.following().ordinal(), attack.ordinal(), gameTime);
    }

    public ChimeraShieldState finished() {
        return new ChimeraShieldState(this.next, NO_ATTACK, 0L);
    }
}
