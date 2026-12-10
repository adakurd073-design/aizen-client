package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Custom crosshair styles. Style 0 keeps the vanilla crosshair. */
public class Crosshair {
    public static final String[] STYLES = {
            "Vanilla", "Dot", "Plus", "Thin Cross", "Circle", "Square", "Dot + Plus", "T-Shape", "X Cross", "Diamond"
    };
    public static final String[] COLOR_NAMES = {"White", "Red", "Green", "Cyan", "Purple", "Yellow", "Orange", "Theme"};
    private static final int[] COLORS = {
            0xFFFFFFFF, 0xFFFF3030, 0xFF40FF60, 0xFF30E0FF, 0xFFB050FF, 0xFFFFE040, 0xFFFF9020, 0
    };

    public static int color() {
        int i = Math.floorMod(ClientTweaksClient.crosshairColor, COLORS.length);
        return i == COLORS.length - 1 ? Theme.accent() : COLORS[i];
    }

    public static String colorName() {
        return COLOR_NAMES[Math.floorMod(ClientTweaksClient.crosshairColor, COLOR_NAMES.length)];
    }

    public static String styleName() {
        return STYLES[Math.floorMod(ClientTweaksClient.crosshairStyle, STYLES.length)];
    }

    public static boolean custom() {
        return Math.floorMod(ClientTweaksClient.crosshairStyle, STYLES.length) != 0;
    }

    private static final int SHADOW = 0xC0000000;

    /** Draws shadows first, then colour on top, so neighbouring pieces do not cover each other. */
    private static void shape(DrawContext g, int cx, int cy, int style, boolean shadow, int col) {
        switch (style) {
            case 1 -> r(g, cx - 1, cy - 1, 2, 2, shadow, col);
            case 2 -> plus(g, cx, cy, 3, 5, shadow, col);
            case 3 -> plus(g, cx, cy, 0, 6, shadow, col);
            case 4 -> {
                int[][] ring = {{-1, -4}, {0, -4}, {1, -4}, {-3, -3}, {-2, -3}, {2, -3}, {3, -3},
                        {-4, -1}, {-4, 0}, {-4, 1}, {4, -1}, {4, 0}, {4, 1},
                        {-3, 3}, {-2, 3}, {2, 3}, {3, 3}, {-1, 4}, {0, 4}, {1, 4}};
                for (int[] p : ring) r(g, cx + p[0], cy + p[1], 1, 1, shadow, col);
            }
            case 5 -> {
                r(g, cx - 4, cy - 4, 9, 1, shadow, col);
                r(g, cx - 4, cy + 4, 9, 1, shadow, col);
                r(g, cx - 4, cy - 3, 1, 7, shadow, col);
                r(g, cx + 4, cy - 3, 1, 7, shadow, col);
            }
            case 6 -> {
                plus(g, cx, cy, 3, 5, shadow, col);
                r(g, cx, cy, 1, 1, shadow, col);
            }
            case 7 -> {
                r(g, cx - 5, cy, 11, 1, shadow, col);
                r(g, cx, cy, 1, 6, shadow, col);
            }
            case 8 -> {
                for (int i = 2; i <= 5; i++) {
                    r(g, cx - i, cy - i, 1, 1, shadow, col);
                    r(g, cx + i, cy - i, 1, 1, shadow, col);
                    r(g, cx - i, cy + i, 1, 1, shadow, col);
                    r(g, cx + i, cy + i, 1, 1, shadow, col);
                }
            }
            case 9 -> {
                for (int i = 0; i <= 4; i++) {
                    r(g, cx - i, cy - 4 + i, 1, 1, shadow, col);
                    r(g, cx + i, cy - 4 + i, 1, 1, shadow, col);
                    r(g, cx - i, cy + 4 - i, 1, 1, shadow, col);
                    r(g, cx + i, cy + 4 - i, 1, 1, shadow, col);
                }
            }
            default -> { }
        }
    }

    private static void r(DrawContext g, int x, int y, int w, int h, boolean shadow, int col) {
        if (shadow) g.fill(x - 1, y - 1, x + w + 1, y + h + 1, SHADOW);
        else g.fill(x, y, x + w, y + h, col);
    }

    private static void plus(DrawContext g, int cx, int cy, int gap, int len, boolean shadow, int col) {
        r(g, cx, cy - gap - len, 1, len, shadow, col);
        r(g, cx, cy + gap + 1, 1, len, shadow, col);
        r(g, cx - gap - len, cy, len, 1, shadow, col);
        r(g, cx + gap + 1, cy, len, 1, shadow, col);
    }

    public static void render(DrawContext ctx) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.options.hudHidden || !c.options.getPerspective().isFirstPerson()) return;
        int style = Math.floorMod(ClientTweaksClient.crosshairStyle, STYLES.length);
        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;
        shape(ctx, cx, cy, style, true, 0);
        shape(ctx, cx, cy, style, false, color());
    }
}
