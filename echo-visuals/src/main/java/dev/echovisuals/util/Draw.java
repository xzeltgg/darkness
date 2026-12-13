package dev.echovisuals.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Small 2D drawing helpers used by the HUD and the menu. */
public final class Draw {
    public static final int BG = 0xB0101018;
    public static final int BG_DARK = 0xF0101018;
    public static final int TEXT = 0xFFE8E8F0;
    public static final int TEXT_DIM = 0xFF9A9AAE;
    public static final int TRACK = 0xFF2A2A3A;

    private Draw() {
    }

    public static void panel(DrawContext c, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, BG);
        c.fill(x, y, x + w, y + 1, Theme.accent());
    }

    public static void text(DrawContext c, String s, int x, int y, int color) {
        c.drawText(MinecraftClient.getInstance().textRenderer, s, x, y, color, true);
    }

    public static int width(String s) {
        return MinecraftClient.getInstance().textRenderer.getWidth(s);
    }

    public static void centeredText(DrawContext c, String s, int x, int y, int w, int color) {
        text(c, s, x + (w - width(s)) / 2, y, color);
    }

    public static void outline(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x, y, x + w, y + 1, color);
        c.fill(x, y + h - 1, x + w, y + h, color);
        c.fill(x, y, x + 1, y + h, color);
        c.fill(x + w - 1, y, x + w, y + h, color);
    }

    /** An 18x8 on/off switch. */
    public static void toggle(DrawContext c, int x, int y, boolean on) {
        c.fill(x, y, x + 18, y + 8, on ? Theme.accent() : 0xFF3A3A4A);
        int knobX = on ? x + 11 : x + 1;
        c.fill(knobX, y + 1, knobX + 6, y + 7, 0xFFFFFFFF);
    }

    public static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
