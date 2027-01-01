package com.bloxfruits;

import com.bloxfruits.data.ProgressionEvents;
import com.bloxfruits.network.ModPackets;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BloxFruitsMod implements ModInitializer {
    public static final String MOD_ID = "bloxfruits";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static long tickCounter;

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModPackets.registerPayloadTypes();
        ModPackets.registerServerReceivers();
        ProgressionEvents.register();
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                ModPackets.sendStats(handler.player));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % 20L == 0L) {
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    ModPackets.sendStats(player);
                }
            }
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server ->
                server.getOverworld().getPersistentStateManager().save());
        LOGGER.info("Blox Fruits Adventure stage 1 initialized");
    }
}
