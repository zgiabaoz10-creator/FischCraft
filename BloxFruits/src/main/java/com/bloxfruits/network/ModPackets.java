package com.bloxfruits.network;

import com.bloxfruits.data.ModAttachments;
import com.bloxfruits.data.PlayerStatsData;
import com.bloxfruits.util.LevelScalingUtil;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ModPackets {
    private ModPackets() { }

    public static void registerPayloadTypes() {
        PayloadTypeRegistry.playC2S().register(RequestStatsPayload.ID, RequestStatsPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(StatsSyncPayload.ID, StatsSyncPayload.CODEC);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(RequestStatsPayload.ID,
                (payload, context) -> sendStats(context.player()));
    }

    public static void sendStats(ServerPlayerEntity player) {
        PlayerStatsData data = ModAttachments.get(player.getServer()).getOrCreate(player.getUuid());
        ServerPlayNetworking.send(player, new StatsSyncPayload(
                data.getLevel(), data.getXp(), data.xpToNextLevel(), data.getEnergy(),
                LevelScalingUtil.maxEnergy(data.getLevel()), data.getBeli(), data.getMeleeStat(),
                data.getDefenseStat(), data.getSwordStat(), data.getFruitStat()));
    }
}
