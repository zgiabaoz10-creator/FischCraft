package com.bloxfruits.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

public final class HudOverlayRenderer implements HudRenderCallback {
    private int level = 1;
    private long xp;
    private long xpRequired = 100L;
    private int energy;
    private int maxEnergy = 100;
    private long beli;

    public void update(int level, long xp, long xpRequired, int energy, int maxEnergy, long beli) {
        this.level = level;
        this.xp = xp;
        this.xpRequired = Math.max(1L, xpRequired);
        this.energy = energy;
        this.maxEnergy = Math.max(1, maxEnergy);
        this.beli = beli;
    }

    @Override
    public void onHudRender(DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        int x = 10;
        int y = context.getScaledWindowHeight() - 52;
        int width = 150;
        context.fill(x - 4, y - 5, x + width + 4, y + 43, 0x990B1020);
        context.drawText(client.textRenderer, "Level " + level, x, y, 0xFFFFFFFF, true);
        drawBar(context, x, y + 12, width, 5, xp / (double) xpRequired, 0xFF39C5FF);
        context.drawText(client.textRenderer, "Energy " + energy + "/" + maxEnergy, x, y + 20, 0xFFB8F5FF, true);
        drawBar(context, x, y + 32, width, 4, energy / (double) maxEnergy, 0xFF27D6A2);
        context.drawText(client.textRenderer, "Beli: " + formatBeli(beli), x + 164, y + 1, 0xFFFFD76A, true);
    }

    private static void drawBar(DrawContext context, int x, int y, int width, int height,
                                double progress, int color) {
        context.fill(x, y, x + width, y + height, 0xFF303747);
        int filled = MathHelper.clamp((int) Math.round(width * MathHelper.clamp(progress, 0.0, 1.0)), 0, width);
        context.fill(x, y, x + filled, y + height, color);
    }

    private static String formatBeli(long value) {
        if (value >= 1_000_000_000L) return String.format("%.2fB", value / 1_000_000_000.0);
        if (value >= 1_000_000L) return String.format("%.2fM", value / 1_000_000.0);
        if (value >= 1_000L) return String.format("%.1fK", value / 1_000.0);
        return Long.toString(value);
    }
}
