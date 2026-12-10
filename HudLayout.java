package com.clienttweaks;

import net.minecraft.client.gui.DrawContext;

/** Per-element HUD offsets (moved in the "Edit HUD Positions" screen, saved in the config). */
public class HudLayout {
    public static final int COORDS = 0, KEYS = 1, INFO = 2, ARMOR = 3, EFFECTS = 4, COUNT = 5;
    public static final String[] NAMES = {"Coordinates", "Keystrokes", "FPS / Ping", "Armor + Totems", "Potion Effects"};
    public static final int[] dx = new int[COUNT];
    public static final int[] dy = new int[COUNT];

    /** Default {x, y, w, h} of each block on a screen of the given scaled size. */
    public static int[] defaultRect(int id, int sw, int sh) {
        return switch (id) {
            case COORDS -> new int[]{6, 6, 130, 22};
            case KEYS -> new int[]{6, sh - 96, 64, 86};
            case INFO -> new int[]{6, 128, 112, 24};
            case ARMOR -> new int[]{sw - 60, sh / 2 - 45, 56, 92};
            default -> new int[]{sw - 104, sh / 2 - 45 + 102, 100, 44};
        };
    }

    public static void reset() {
        for (int i = 0; i < COUNT; i++) {
            dx[i] = 0;
            dy[i] = 0;
        }
    }

    public static void begin(DrawContext ctx, int id) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate((float) dx[id], (float) dy[id], 0.0f);
    }

    public static void end(DrawContext ctx) {
        ctx.getMatrices().pop();
    }
}
