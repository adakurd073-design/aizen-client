package com.clienttweaks;

/**
 * Every color in the client lives in one slot here. A slot is either "default" (computed from the
 * menu theme / built-in value) or "custom" (the player picked an RGB value in the Color Editor).
 */
public class Colors {
    // ---- Menu ----
    public static final int ACCENT = 0, LIGHT = 1, KNOB = 2, MID = 3, HOVER = 4, BUTTON = 5, ON = 6, ON_HOVER = 7,
            BORDER = 8, BORDER2 = 9, HEAD_TOP = 10, HEAD_BOT = 11, BG_TOP = 12, BG_BOT = 13, DEEP = 14, DEEP2 = 15,
            PANEL_BG = 16, OFF_ROW = 17, OFF_ROW_HOVER = 18, OFF_KNOB = 19, ON_TEXT = 20, OFF_TEXT = 21,
            HINT_TEXT = 22, TITLE_TEXT = 23, BTN_TEXT = 24, BTN_TEXT_HOT = 25;
    // ---- Hitbox ----
    public static final int HB_BASE = 26, HB_REACH = 27, HB_AIM = 28;
    // ---- HUD ----
    public static final int HUD_TEXT = 29, HUD_GOOD = 30, HUD_WARN = 31, HUD_BAD = 32,
            KEY_BG = 33, KEY_ON = 34, KEY_ON_TEXT = 35;
    // ---- Title screen ----
    public static final int BAR_TOP = 36, BAR_BOT = 37, FOOTER = 38, TAB_TEXT = 39, TITLE_DESC = 40, TITLE_VER = 41;

    public static final int COUNT = 42;
    public static final int THEME_SLOTS = 16; // slots 0..15 follow the Menu Color theme until customized

    public static final String[] GROUPS = {"Menu", "Hitbox", "HUD", "Title"};

    public static final String[] NAMES = {
            "Accent", "Highlight", "Toggle square ON", "Glow / mid", "Button hover", "Button",
            "Row ON", "Row ON hover", "Panel border", "Button border", "Header top", "Header bottom",
            "Background top", "Background bottom", "Dark button top", "Dark button bottom",
            "Panel background", "Row OFF", "Row OFF hover", "Toggle square OFF", "Row text ON",
            "Row text OFF", "Hint text", "Title / logo text", "Button text", "Button text hover",
            "Hitbox color", "Hitbox in reach", "Hitbox aiming",
            "HUD text", "Good (armor high)", "Warning (armor mid)", "Bad (armor low / 0)",
            "Key background", "Key pressed", "Key pressed text",
            "Top bar", "Top bar fade", "Bottom bar", "Tab text", "Description text", "Version text"
    };

    private static final int[] GROUP_OF = new int[COUNT];

    /** Built-in values for slots that do not follow the theme (slots 0..15 are computed by Theme). */
    private static final int[] DEF = new int[COUNT];

    private static final int[] ARGB_ALPHA = new int[COUNT];
    private static final int[] rgb = new int[COUNT];
    private static final boolean[] custom = new boolean[COUNT];

    static {
        for (int i = 0; i < COUNT; i++) {
            GROUP_OF[i] = i <= BTN_TEXT_HOT ? 0 : i <= HB_AIM ? 1 : i <= KEY_ON_TEXT ? 2 : 3;
            ARGB_ALPHA[i] = 0xFF;
        }
        ARGB_ALPHA[BG_TOP] = 0xF0;
        ARGB_ALPHA[BG_BOT] = 0xF0;
        d(PANEL_BG, 0xE00F0720); d(OFF_ROW, 0xFF140C26); d(OFF_ROW_HOVER, 0xFF241A3C); d(OFF_KNOB, 0xFF3A3050);
        d(ON_TEXT, 0xFFFFFFFF); d(OFF_TEXT, 0xFF8A80A0); d(HINT_TEXT, 0xFFB8B0D0); d(TITLE_TEXT, 0xFFFFFFFF);
        d(BTN_TEXT, 0xFFE6D6FF); d(BTN_TEXT_HOT, 0xFFFFFFFF);
        d(HB_REACH, 0xFFFF3030); d(HB_AIM, 0xFFFFFFFF);
        d(HUD_TEXT, 0xFFFFFFFF); d(HUD_GOOD, 0xFF55FF55); d(HUD_WARN, 0xFFFFFF55); d(HUD_BAD, 0xFFFF5555);
        d(KEY_BG, 0x80000000); d(KEY_ON, 0xCCFFFFFF); d(KEY_ON_TEXT, 0xFF000000);
        d(BAR_TOP, 0xE0101018); d(BAR_BOT, 0xB0181028); d(FOOTER, 0xC0101018);
        d(TAB_TEXT, 0xFFBFBFCC); d(TITLE_DESC, 0xFFE6E6F0); d(TITLE_VER, 0xFF9A8AB8);
    }

    private static void d(int id, int argb) {
        DEF[id] = argb;
        ARGB_ALPHA[id] = argb >>> 24;
    }

    public static int group(int id) {
        return GROUP_OF[id];
    }

    public static boolean isCustom(int id) {
        return custom[id];
    }

    /** The color that is used right now (custom if set, otherwise the default). */
    public static int get(int id) {
        if (custom[id]) return (ARGB_ALPHA[id] << 24) | rgb[id];
        if (id < THEME_SLOTS) return Theme.base(id);
        if (id == HB_BASE) return HitboxRenderer.COLORS[Math.floorMod(ClientTweaksClient.hitboxColor, HitboxRenderer.COLORS.length)];
        return DEF[id];
    }

    public static int rgbOf(int id) {
        return get(id) & 0xFFFFFF;
    }

    public static void setRgb(int id, int value) {
        rgb[id] = value & 0xFFFFFF;
        custom[id] = true;
    }

    public static void setChannel(int id, int channel, int v) {
        int c = rgbOf(id);
        int shift = 16 - 8 * channel; // 0=R 1=G 2=B
        c = (c & ~(0xFF << shift)) | ((Math.max(0, Math.min(255, v))) << shift);
        setRgb(id, c);
    }

    public static void reset(int id) {
        custom[id] = false;
    }

    public static void resetAll() {
        for (int i = 0; i < COUNT; i++) custom[i] = false;
    }

    // ---- saved in the config as c<id>=RRGGBB, only for customized slots ----
    public static void save(java.util.Properties p) {
        for (int i = 0; i < COUNT; i++) {
            if (custom[i]) p.setProperty("c" + i, String.format("%06X", rgb[i]));
        }
    }

    public static void load(java.util.Properties p) {
        for (int i = 0; i < COUNT; i++) {
            String v = p.getProperty("c" + i);
            if (v == null) continue;
            try {
                setRgb(i, Integer.parseInt(v.trim(), 16));
            } catch (NumberFormatException ignored) {
            }
        }
    }
}
