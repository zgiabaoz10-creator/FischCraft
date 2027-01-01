package com.bloxfruits.client;

import com.bloxfruits.network.RequestStatsPayload;
import com.bloxfruits.network.StatsSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class BloxFruitsClient implements ClientModInitializer {
    private static final HudOverlayRenderer HUD = new HudOverlayRenderer();
    private static KeyBinding statsKey;

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register(HUD);
        statsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bloxfruits.open_stats", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.bloxfruits.main"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (statsKey.wasPressed()) {
                if (client.player != null) {
                    client.setScreen(new StatsScreen(ClientStatsCache.level, ClientStatsCache.xp,
                            ClientStatsCache.xpRequired, ClientStatsCache.energy, ClientStatsCache.maxEnergy,
                            ClientStatsCache.beli, ClientStatsCache.melee, ClientStatsCache.defense,
                            ClientStatsCache.sword, ClientStatsCache.fruit));
                }
            }
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                ClientPlayNetworking.send(new RequestStatsPayload()));
        ClientPlayNetworking.registerGlobalReceiver(StatsSyncPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    ClientStatsCache.update(payload.level(), payload.xp(), payload.xpRequired(),
                            payload.energy(), payload.maxEnergy(), payload.beli(), payload.melee(),
                            payload.defense(), payload.sword(), payload.fruit());
                    HUD.update(payload.level(), payload.xp(), payload.xpRequired(), payload.energy(),
                            payload.maxEnergy(), payload.beli());
                }));
    }
}
