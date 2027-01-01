package com.bloxfruits.data;

import com.bloxfruits.util.LevelScalingUtil;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;

public final class PlayerStatsData {
    public static final int LEVEL_CAP = 1000;
    private int level = 1;
    private long xp;
    private long beli;
    private int energy;
    private int meleeStat;
    private int defenseStat;
    private int swordStat;
    private int fruitStat;

    public PlayerStatsData() {
        energy = LevelScalingUtil.maxEnergy(level);
    }

    public int getLevel() { return level; }
    public long getXp() { return xp; }
    public long getBeli() { return beli; }
    public int getEnergy() { return energy; }
    public int getMeleeStat() { return meleeStat; }
    public int getDefenseStat() { return defenseStat; }
    public int getSwordStat() { return swordStat; }
    public int getFruitStat() { return fruitStat; }

    public long xpToNextLevel() {
        return level >= LEVEL_CAP ? 0L : LevelScalingUtil.xpForNextLevel(level);
    }

    public void addXp(long amount) {
        if (amount <= 0 || level >= LEVEL_CAP) return;
        xp = Math.min(Long.MAX_VALUE - amount, xp) + amount;
        while (level < LEVEL_CAP && xp >= xpToNextLevel()) {
            xp -= xpToNextLevel();
            level++;
            meleeStat++;
            defenseStat++;
            swordStat++;
            fruitStat++;
            energy = LevelScalingUtil.maxEnergy(level);
        }
        if (level == LEVEL_CAP) xp = 0L;
    }

    public void addBeli(long amount) {
        if (amount > 0) beli = Math.min(Long.MAX_VALUE - amount, beli) + amount;
    }

    public boolean trySpendBeli(long amount) {
        if (amount < 0 || beli < amount) return false;
        beli -= amount;
        return true;
    }

    public void setEnergy(int value) {
        energy = MathHelper.clamp(value, 0, LevelScalingUtil.maxEnergy(level));
    }

    public boolean spendEnergy(int amount) {
        if (amount < 0 || energy < amount) return false;
        energy -= amount;
        return true;
    }

    public void restoreEnergy(int amount) {
        if (amount > 0) setEnergy(energy + amount);
    }

    public void applyLevelAttributes(ServerPlayerEntity player) {
        player.setHealth((float) Math.min(player.getMaxHealth(), LevelScalingUtil.maxHealth(level)));
    }

    public NbtCompound writeNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putInt("Level", level);
        nbt.putLong("Xp", xp);
        nbt.putLong("Beli", beli);
        nbt.putInt("Energy", energy);
        nbt.putInt("MeleeStat", meleeStat);
        nbt.putInt("DefenseStat", defenseStat);
        nbt.putInt("SwordStat", swordStat);
        nbt.putInt("FruitStat", fruitStat);
        return nbt;
    }

    public static PlayerStatsData fromNbt(NbtCompound nbt) {
        PlayerStatsData data = new PlayerStatsData();
        data.level = MathHelper.clamp(nbt.getInt("Level"), 1, LEVEL_CAP);
        data.xp = Math.max(0L, nbt.getLong("Xp"));
        data.beli = Math.max(0L, nbt.getLong("Beli"));
        data.meleeStat = Math.max(0, nbt.getInt("MeleeStat"));
        data.defenseStat = Math.max(0, nbt.getInt("DefenseStat"));
        data.swordStat = Math.max(0, nbt.getInt("SwordStat"));
        data.fruitStat = Math.max(0, nbt.getInt("FruitStat"));
        data.energy = MathHelper.clamp(nbt.getInt("Energy"), 0, LevelScalingUtil.maxEnergy(data.level));
        return data;
    }
}
