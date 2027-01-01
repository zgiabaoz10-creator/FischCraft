package com.bloxfruits.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class StatsScreen extends Screen {
    private final int level;
    private final long xp;
    private final long xpRequired;
    private final int energy;
    private final int maxEnergy;
    private final long beli;
    private final int melee;
    private final int defense;
    private final int sword;
    private final int fruit;

    public StatsScreen(int level, long xp, long xpRequired, int energy, int maxEnergy, long beli,
                       int melee, int defense, int sword, int fruit) {
        super(Text.literal("Blox Fruits - Player Stats"));
        this.level = level;
        this.xp = xp;
        this.xpRequired = xpRequired;
        this.energy = energy;
        this.maxEnergy = maxEnergy;
        this.beli = beli;
        this.melee = melee;
        this.defense = defense;
        this.sword = sword;
        this.fruit = fruit;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int left = (width - 220) / 2;
        int top = (height - 190) / 2;
        context.fill(left, top, left + 220, top + 190, 0xEE111827);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, top + 12, 0xFFFFD76A);
        int y = top + 38;
        String[] lines = {
                "Level: " + level + " / 1000",
                "XP: " + xp + " / " + xpRequired,
                "Energy: " + energy + " / " + maxEnergy,
                "Beli: " + beli,
                "Melee: " + melee,
                "Defense: " + defense,
                "Sword: " + sword,
                "Fruit: " + fruit
        };
        for (String line : lines) {
            context.drawTextWithShadow(textRenderer, line, left + 16, y, 0xFFFFFFFF);
            y += 16;
        }
        context.drawCenteredTextWithShadow(textRenderer, "Press ESC to close", width / 2, top + 174, 0xFF9CA3AF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
