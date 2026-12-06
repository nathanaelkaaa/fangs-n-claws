package net.raptorzizi.fangs_n_claws.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.item.ShadowStep;

public record ShadowStepPayload(int targetId) implements CustomPacketPayload {

    public static final Type<ShadowStepPayload> TYPE = new Type<>(FangsClawsMod.id("shadow_step"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ShadowStepPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, ShadowStepPayload::targetId, ShadowStepPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleServer(ShadowStepPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) ShadowStep.performServer(player, payload.targetId());
        });
    }
}
