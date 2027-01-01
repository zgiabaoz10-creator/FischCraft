package com.bloxfruits.data;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ModAttachments extends PersistentState {
    private static final String STORAGE_KEY = "bloxfruits_player_stats";
    private final Map<UUID, PlayerStatsData> players = new HashMap<>();

    public static final Type<ModAttachments> TYPE = new Type<>(
            ModAttachments::new, ModAttachments::fromNbt, null);

    private ModAttachments() { }

    public static ModAttachments get(MinecraftServer server) {
        PersistentStateManager manager = server.getOverworld().getPersistentStateManager();
        return manager.getOrCreate(TYPE, STORAGE_KEY);
    }

    public PlayerStatsData getOrCreate(UUID uuid) {
        PlayerStatsData data = players.computeIfAbsent(uuid, ignored -> new PlayerStatsData());
        markDirty();
        return data;
    }

    public void markPlayerDirty() { markDirty(); }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound entries = new NbtCompound();
        players.forEach((uuid, data) -> entries.put(uuid.toString(), data.writeNbt()));
        nbt.put("Players", entries);
        return nbt;
    }

    private static ModAttachments fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        ModAttachments state = new ModAttachments();
        NbtCompound entries = nbt.getCompound("Players");
        for (String key : entries.getKeys()) {
            try {
                UUID uuid = UUID.fromString(key);
                NbtElement element = entries.get(key);
                if (element instanceof NbtCompound playerNbt) {
                    state.players.put(uuid, PlayerStatsData.fromNbt(playerNbt));
                }
            } catch (IllegalArgumentException ignored) {
                // Skip malformed UUID keys in edited or damaged save data.
            }
        }
        return state;
    }
}
