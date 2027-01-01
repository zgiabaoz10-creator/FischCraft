package com.bloxfruits.network;

import com.bloxfruits.BloxFruitsMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record RequestStatsPayload() implements CustomPayload {
    public static final Id<RequestStatsPayload> ID = new Id<>(BloxFruitsMod.id("request_stats"));
    public static final PacketCodec<RegistryByteBuf, RequestStatsPayload> CODEC =
            PacketCodec.unit(new RequestStatsPayload());

    @Override
    public Id<? extends CustomPayload> getId() { return ID; }
}
