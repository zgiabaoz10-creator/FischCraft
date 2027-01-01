package com.bloxfruits.network;

import com.bloxfruits.BloxFruitsMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record StatsSyncPayload(int level, long xp, long xpRequired, int energy, int maxEnergy,
                               long beli, int melee, int defense, int sword, int fruit) implements CustomPayload {
    public static final Id<StatsSyncPayload> ID = new Id<>(BloxFruitsMod.id("sync_stats"));
    public static final PacketCodec<RegistryByteBuf, StatsSyncPayload> CODEC = PacketCodec.of(
            (value, buf) -> {
                buf.writeVarInt(value.level);
                buf.writeVarLong(value.xp);
                buf.writeVarLong(value.xpRequired);
                buf.writeVarInt(value.energy);
                buf.writeVarInt(value.maxEnergy);
                buf.writeVarLong(value.beli);
                buf.writeVarInt(value.melee);
                buf.writeVarInt(value.defense);
                buf.writeVarInt(value.sword);
                buf.writeVarInt(value.fruit);
            },
            buf -> new StatsSyncPayload(buf.readVarInt(), buf.readVarLong(), buf.readVarLong(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarLong(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

    @Override
    public Id<? extends CustomPayload> getId() { return ID; }
}
