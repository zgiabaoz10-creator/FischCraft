package com.bloxfruits.util;

import com.bloxfruits.data.PlayerStatsData;

public final class LevelScalingUtil {
    private LevelScalingUtil() { }

    public static long xpForNextLevel(int level) {
        int safeLevel = Math.max(1, Math.min(PlayerStatsData.LEVEL_CAP, level));
        return Math.max(100L, Math.round(100.0 + 22.0 * safeLevel + 1.15 * safeLevel * safeLevel));
    }

    public static double powerMultiplier(int level) {
        int safeLevel = Math.max(1, Math.min(PlayerStatsData.LEVEL_CAP, level));
        return 1.0 + (safeLevel - 1) * 0.012 + Math.pow(safeLevel - 1, 1.35) * 0.0008;
    }

    public static double maxHealth(int level) {
        return Math.min(2048.0, 20.0 + (powerMultiplier(level) - 1.0) * 18.0);
    }

    public static double meleeDamage(int level, int stat) {
        return 1.0 + Math.max(0, stat) * 0.8 + (powerMultiplier(level) - 1.0) * 2.0;
    }

    public static double weaponDamage(int level, int stat) {
        return 1.0 + Math.max(0, stat) * 0.9 + (powerMultiplier(level) - 1.0) * 2.2;
    }

    public static double fruitDamage(int level, int stat) {
        return 1.0 + Math.max(0, stat) * 1.0 + (powerMultiplier(level) - 1.0) * 2.5;
    }

    public static int maxEnergy(int level) {
        return (int) Math.min(100_000, 100.0 + (powerMultiplier(level) - 1.0) * 450.0);
    }

    public static double defenseMultiplier(int level, int defenseStat) {
        return 1.0 + Math.max(0, defenseStat) * 0.015 + (powerMultiplier(level) - 1.0) * 0.08;
    }

    public static double movementMultiplier(int level) {
        return Math.min(1.75, 1.0 + (powerMultiplier(level) - 1.0) * 0.012);
    }
}
