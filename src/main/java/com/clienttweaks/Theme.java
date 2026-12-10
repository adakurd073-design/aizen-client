package com.clienttweaks;

/** Menu color theme. The player picks the accent color in the menu ("Menu Color"). */
public class Theme {
    public static final String[] NAMES = {"Purple", "Blue", "Cyan", "Green", "Yellow", "Orange", "Red", "Pink", "Rainbow"};
    private static final float[] HUES = {0.736f, 0.60f, 0.50f, 0.38f, 0.14f, 0.07f, 0.0f, 0.90f, -1f};
    public static int index = 0;

    public static void next() {
        index = (index + 1) % NAMES.length;
    }

    public static String name() {
        return NAMES[Math.floorMod(index, NAMES.length)];
    }

    private static float hue() {
        float h = HUES[Math.floorMod(index, HUES.length)];
        if (h < 0) h = (System.currentTimeMillis() % 8000L) / 8000f; // rainbow
        return h;
    }

    /** HSV (all 0..1) to opaque ARGB. No java.awt (not available on some launchers). */
    public static int hsv(float h, float s, float v) {
        h = h - (float) Math.floor(h);
        float c = v * s;
        float x = c * (1 - Math.abs((h * 6) % 2 - 1));
        float m = v - c;
        float r, g, b;
        int sector = (int) (h * 6);
        switch (sector) {
            case 0 -> { r = c; g = x; b = 0; }
            case 1 -> { r = x; g = c; b = 0; }
            case 2 -> { r = 0; g = c; b = x; }
            case 3 -> { r = 0; g = x; b = c; }
            case 4 -> { r = x; g = 0; b = c; }
            default -> { r = c; g = 0; b = x; }
        }
        int ri = (int) ((r + m) * 255 + 0.5f), gi = (int) ((g + m) * 255 + 0.5f), bi = (int) ((b + m) * 255 + 0.5f);
        return 0xFF000000 | (ri << 16) | (gi << 8) | bi;
    }

    /** Same color with a new alpha (0..255). */
    public static int a(int alpha, int argb) {
        return (alpha << 24) | (argb & 0xFFFFFF);
    }

    /** Default (theme-computed) color for slots 0..15. */
    static int base(int id) {
        float h = hue();
        return switch (id) {
            case Colors.ACCENT -> hsv(h, 0.72f, 1.00f);
            case Colors.LIGHT -> hsv(h, 0.36f, 1.00f);
            case Colors.KNOB -> hsv(h, 0.56f, 1.00f);
            case Colors.MID -> hsv(h, 0.78f, 0.72f);
            case Colors.HOVER -> hsv(h, 0.72f, 0.88f);
            case Colors.BUTTON -> hsv(h, 0.77f, 0.85f);
            case Colors.ON -> hsv(h, 0.80f, 0.43f);
            case Colors.ON_HOVER -> hsv(h, 0.70f, 0.60f);
            case Colors.BORDER -> hsv(h, 0.70f, 0.44f);
            case Colors.BORDER2 -> hsv(h, 0.78f, 0.66f);
            case Colors.HEAD_TOP -> hsv(h, 0.70f, 0.93f);
            case Colors.HEAD_BOT -> hsv(h, 0.84f, 0.75f);
            case Colors.BG_TOP -> a(0xF0, hsv(h, 0.95f, 0.07f));
            case Colors.BG_BOT -> a(0xF0, hsv(h, 0.85f, 0.24f));
            case Colors.DEEP -> hsv(h, 0.80f, 0.19f);
            default -> hsv(h, 0.70f, 0.31f); // DEEP2
        };
    }

    public static int accent()   { return Colors.get(Colors.ACCENT); }
    public static int light()    { return Colors.get(Colors.LIGHT); }
    public static int knob()     { return Colors.get(Colors.KNOB); }
    public static int mid()      { return Colors.get(Colors.MID); }
    public static int hover()    { return Colors.get(Colors.HOVER); }
    public static int button()   { return Colors.get(Colors.BUTTON); }
    public static int on()       { return Colors.get(Colors.ON); }
    public static int onHover()  { return Colors.get(Colors.ON_HOVER); }
    public static int border()   { return Colors.get(Colors.BORDER); }
    public static int border2()  { return Colors.get(Colors.BORDER2); }
    public static int headTop()  { return Colors.get(Colors.HEAD_TOP); }
    public static int headBot()  { return Colors.get(Colors.HEAD_BOT); }
    public static int bgTop()    { return Colors.get(Colors.BG_TOP); }
    public static int bgBot()    { return Colors.get(Colors.BG_BOT); }
    public static int deep()     { return Colors.get(Colors.DEEP); }
    public static int deep2()    { return Colors.get(Colors.DEEP2); }
}
