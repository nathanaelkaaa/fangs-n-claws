package net.raptorzizi.fangs_n_claws.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.item.DaggerOffhandAttack;

public record OffhandAttackPayload(int targetId) implements CustomPacketPayload {

    public static final Type<OffhandAttackPayload> TYPE = new Type<>(FangsClawsMod.id("offhand_attack"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OffhandAttackPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, OffhandAttackPayload::targetId, OffhandAttackPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleServer(OffhandAttackPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) DaggerOffhandAttack.performServer(player, payload.targetId());
        });
    }
}
