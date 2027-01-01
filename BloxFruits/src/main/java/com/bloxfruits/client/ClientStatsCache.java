package com.bloxfruits.client;

public final class ClientStatsCache {
    public static int level = 1;
    public static long xp;
    public static long xpRequired = 100L;
    public static int energy;
    public static int maxEnergy = 100;
    public static long beli;
    public static int melee;
    public static int defense;
    public static int sword;
    public static int fruit;

    private ClientStatsCache() { }

    public static void update(int newLevel, long newXp, long newXpRequired, int newEnergy,
                              int newMaxEnergy, long newBeli, int newMelee, int newDefense,
                              int newSword, int newFruit) {
        level = newLevel;
        xp = newXp;
        xpRequired = newXpRequired;
        energy = newEnergy;
        maxEnergy = newMaxEnergy;
        beli = newBeli;
        melee = newMelee;
        defense = newDefense;
        sword = newSword;
        fruit = newFruit;
    }
}
