package com.bloxfruits.data;

import com.bloxfruits.network.ModPackets;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ProgressionEvents {
    private ProgressionEvents() { }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (!(damageSource.getAttacker() instanceof ServerPlayerEntity player)) return;
            if (entity == player) return;
            double healthScale = Math.max(1.0, entity.getMaxHealth());
            long xpReward = Math.max(5L, Math.round(healthScale * 3.0));
            long beliReward = Math.max(2L, Math.round(healthScale * 1.5));
            ModAttachments attachments = ModAttachments.get(player.getServer());
            PlayerStatsData stats = attachments.getOrCreate(player.getUuid());
            stats.addXp(xpReward);
            stats.addBeli(beliReward);
            attachments.markPlayerDirty();
            ModPackets.sendStats(player);
        });
    }
}
