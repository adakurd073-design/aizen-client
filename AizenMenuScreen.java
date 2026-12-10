package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Three-column Aizen menu: HUD | Player | Keybinds. */
public class AizenMenuScreen extends Screen {
    private static final String[][] KEYS = {{"RShift", "Menu"}};

    private int colW, gap = 4, x0, top, rowH, keyH;
    private static final int HEAD_H = 18;

    public AizenMenuScreen() {
        super(Text.literal("Aizen Client"));
    }

    /** One ON/OFF row: purple bar + bright square when ON, dim when OFF. */
    private static class ToggleRow extends ButtonWidget {
        private final String name;
        private final BooleanSupplier get;

        ToggleRow(int x, int y, int w, int h, String name, BooleanSupplier get, Consumer<Boolean> set) {
            super(x, y, w, h, Text.literal(name), b -> set.accept(!get.getAsBoolean()), DEFAULT_NARRATION_SUPPLIER);
            this.name = name;
            this.get = get;
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean on = get.getAsBoolean();
            boolean hov = this.isHovered() || this.isFocused();
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            var tr = MinecraftClient.getInstance().textRenderer;
            if (on) {
                ctx.fill(x, y, x + w, y + h, hov ? Theme.onHover() : Theme.on());
                ctx.fill(x, y, x + 3, y + h, Theme.accent());
            } else {
                ctx.fill(x, y, x + w, y + h, hov ? Colors.get(Colors.OFF_ROW_HOVER) : Colors.get(Colors.OFF_ROW));
            }
            ctx.drawText(tr, name, x + 10, y + (h - 8) / 2, on ? Colors.get(Colors.ON_TEXT) : Colors.get(Colors.OFF_TEXT), false);
            int s = 5;
            ctx.fill(x + w - 10 - s, y + (h - s) / 2, x + w - 10, y + (h + s) / 2, on ? Theme.knob() : Colors.get(Colors.OFF_KNOB));
        }
    }

    /** Cycles the hitbox color; shows a color swatch. */
    private static class ColorRow extends ButtonWidget {
        ColorRow(int x, int y, int w, int h) {
            super(x, y, w, h, Text.literal("Hitbox Color"),
                    b -> { ClientTweaksClient.hitboxColor = (ClientTweaksClient.hitboxColor + 1) % HitboxRenderer.COLORS.length; Colors.reset(Colors.HB_BASE); Config.save(); },
                    DEFAULT_NARRATION_SUPPLIER);
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean hov = this.isHovered() || this.isFocused();
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            int i = Math.floorMod(ClientTweaksClient.hitboxColor, HitboxRenderer.COLORS.length);
            int col = Colors.get(Colors.HB_BASE);
            var tr = MinecraftClient.getInstance().textRenderer;
            ctx.fill(x, y, x + w, y + h, hov ? Theme.onHover() : Theme.on());
            ctx.fill(x, y, x + 3, y + h, col);
            ctx.drawText(tr, Colors.isCustom(Colors.HB_BASE) ? "Color: Custom" : "Color: " + HitboxRenderer.NAMES[i], x + 10, y + (h - 8) / 2, Colors.get(Colors.ON_TEXT), false);
            ctx.fill(x + w - 18, y + (h - 8) / 2, x + w - 10, y + (h + 8) / 2, col);
        }
    }

    /** Cycles the menu color; shows a swatch in the current color. */
    private static class ThemeRow extends ButtonWidget {
        ThemeRow(int x, int y, int w, int h) {
            super(x, y, w, h, Text.literal("Menu Color"), b -> { Theme.next(); Config.save(); }, DEFAULT_NARRATION_SUPPLIER);
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean hov = this.isHovered() || this.isFocused();
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            var tr = MinecraftClient.getInstance().textRenderer;
            ctx.fill(x, y, x + w, y + h, hov ? Theme.onHover() : Theme.on());
            ctx.fill(x, y, x + 3, y + h, Theme.accent());
            ctx.drawText(tr, "Menu Color: " + Theme.name(), x + 10, y + (h - 8) / 2, Colors.get(Colors.ON_TEXT), false);
            ctx.fill(x + w - 18, y + (h - 8) / 2, x + w - 10, y + (h + 8) / 2, Theme.accent());
        }
    }

    /** Click to cycle through a list of options (crosshair style / color). */
    private static class CycleRow extends ButtonWidget {
        private final String name;
        private final java.util.function.Supplier<String> value;

        CycleRow(int x, int y, int w, int h, String name, java.util.function.Supplier<String> value, Runnable next) {
            super(x, y, w, h, Text.literal(name), b -> { next.run(); Config.save(); }, DEFAULT_NARRATION_SUPPLIER);
            this.name = name;
            this.value = value;
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean hov = this.isHovered() || this.isFocused();
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            var tr = MinecraftClient.getInstance().textRenderer;
            ctx.fill(x, y, x + w, y + h, hov ? Theme.onHover() : Theme.on());
            ctx.fill(x, y, x + 3, y + h, Theme.accent());
            ctx.drawText(tr, name + ": " + value.get(), x + 10, y + (h - 8) / 2, Colors.get(Colors.ON_TEXT), false);
        }
    }

    /** Opens another screen (shows an arrow). */
    private static class ActionRow extends ButtonWidget {
        private final String name;

        ActionRow(int x, int y, int w, int h, String name, ButtonWidget.PressAction action) {
            super(x, y, w, h, Text.literal(name), action, DEFAULT_NARRATION_SUPPLIER);
            this.name = name;
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean hov = this.isHovered() || this.isFocused();
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            var tr = MinecraftClient.getInstance().textRenderer;
            ctx.fill(x, y, x + w, y + h, hov ? Theme.hover() : Theme.button());
            ctx.fill(x, y, x + w, y + 1, Theme.light());
            ctx.drawText(tr, name, x + 10, y + (h - 8) / 2, Colors.get(Colors.BTN_TEXT_HOT), false);
            ctx.drawText(tr, ">", x + w - 14, y + (h - 8) / 2, Colors.get(Colors.BTN_TEXT_HOT), false);
        }
    }

    /** Solid purple button (Done). */
    private static class PanelButton extends ButtonWidget {
        PanelButton(int x, int y, int w, int h, String label, PressAction onPress) {
            super(x, y, w, h, Text.literal(label), onPress, DEFAULT_NARRATION_SUPPLIER);
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean hov = this.isHovered() || this.isFocused();
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            ctx.fill(x, y, x + w, y + h, hov ? Theme.hover() : Theme.button());
            ctx.fill(x, y, x + w, y + 1, Theme.light());
            var tr = MinecraftClient.getInstance().textRenderer;
            ctx.drawCenteredTextWithShadow(tr, getMessage(), x + w / 2, y + (h - 8) / 2, Colors.get(Colors.BTN_TEXT_HOT));
        }
    }

    private int bodyH;

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    protected void init() {
        colW = Math.min(150, (this.width - 24 - 2 * gap) / 3);
        int total = colW * 3 + gap * 2;
        x0 = (this.width - total) / 2;
        boolean small = this.height < 300;
        rowH = small ? 16 : 20;
        keyH = small ? 12 : 14;
        int step = rowH + 4;
        bodyH = HEAD_H + 8 * step + 6;
        int all = bodyH + 8 + rowH;
        top = Math.max(24, (this.height - all) / 2 + 12);
        int rw = colW - 16, y = top + HEAD_H + 6;

        // Column 1: HUD
        int c1 = x0 + 8;
        addDrawableChild(new ToggleRow(c1, y, rw, rowH, "HUD", () -> ClientTweaksClient.hud, v -> ClientTweaksClient.hud = v));
        addDrawableChild(new ToggleRow(c1, y + step, rw, rowH, "Keystrokes + CPS", () -> ClientTweaksClient.keystrokes, v -> ClientTweaksClient.keystrokes = v));
        addDrawableChild(new ToggleRow(c1, y + 2 * step, rw, rowH, "Armor + Totems", () -> ClientTweaksClient.armorHud, v -> ClientTweaksClient.armorHud = v));
        addDrawableChild(new ToggleRow(c1, y + 3 * step, rw, rowH, "Potion Effects", () -> ClientTweaksClient.effectsHud, v -> ClientTweaksClient.effectsHud = v));
        addDrawableChild(new ToggleRow(c1, y + 4 * step, rw, rowH, "Coordinates", () -> ClientTweaksClient.coordsHud, v -> ClientTweaksClient.coordsHud = v));
        addDrawableChild(new ToggleRow(c1, y + 5 * step, rw, rowH, "Ping + Server", () -> ClientTweaksClient.pingHud, v -> ClientTweaksClient.pingHud = v));
        addDrawableChild(new CycleRow(c1, y + 6 * step, rw, rowH, "Crosshair", Crosshair::styleName,
                () -> ClientTweaksClient.crosshairStyle = Math.floorMod(ClientTweaksClient.crosshairStyle + 1, Crosshair.STYLES.length)));
        addDrawableChild(new ActionRow(c1, y + 7 * step, rw, rowH, "Edit HUD Positions", b -> this.client.setScreen(new HudEditScreen(this))));

        // Column 2: Player
        int c2 = x0 + colW + gap + 8;
        addDrawableChild(new ToggleRow(c2, y, rw, rowH, "Toggle Sprint", () -> ClientTweaksClient.toggleSprint, v -> ClientTweaksClient.toggleSprint = v));
        addDrawableChild(new ToggleRow(c2, y + step, rw, rowH, "Fullbright", () -> ClientTweaksClient.fullbright, ClientTweaksClient::setFullbright));
        addDrawableChild(new ToggleRow(c2, y + 2 * step, rw, rowH, "Hitboxes", () -> ClientTweaksClient.hitboxes, v -> ClientTweaksClient.hitboxes = v));
        addDrawableChild(new ToggleRow(c2, y + 3 * step, rw, rowH, "Combat Highlight", () -> ClientTweaksClient.hitboxCombat, v -> ClientTweaksClient.hitboxCombat = v));
        addDrawableChild(new ToggleRow(c2, y + 4 * step, rw, rowH, "Players Only", () -> ClientTweaksClient.hitboxPlayersOnly, v -> ClientTweaksClient.hitboxPlayersOnly = v));
        addDrawableChild(new ColorRow(c2, y + 5 * step, rw, rowH));
        addDrawableChild(new ToggleRow(c2, y + 6 * step, rw, rowH, "Fresh Hit Target", () -> ClientTweaksClient.freshTarget, v -> ClientTweaksClient.freshTarget = v));

        addDrawableChild(new CycleRow(c2, y + 7 * step, rw, rowH, "Crosshair Color", Crosshair::colorName,
                () -> ClientTweaksClient.crosshairColor = Math.floorMod(ClientTweaksClient.crosshairColor + 1, Crosshair.COLOR_NAMES.length)));

        // Column 3: Visuals
        int c3 = x0 + 2 * (colW + gap) + 8;
        addDrawableChild(new ToggleRow(c3, y, rw, rowH, "Low Fire", () -> ClientTweaksClient.lowFire, v -> ClientTweaksClient.lowFire = v));
        addDrawableChild(new ToggleRow(c3, y + step, rw, rowH, "No Hurt Cam", () -> ClientTweaksClient.noHurtCam, v -> { ClientTweaksClient.noHurtCam = v; Config.save(); }));
        addDrawableChild(new ToggleRow(c3, y + 2 * step, rw, rowH, "Free Look", () -> ClientTweaksClient.freeLook, v -> { ClientTweaksClient.setFreeLook(v); Config.save(); }));
        addDrawableChild(new ToggleRow(c3, y + 3 * step, rw, rowH, "Low Shield", () -> ClientTweaksClient.lowShield, v -> ClientTweaksClient.lowShield = v));
        addDrawableChild(new ToggleRow(c3, y + 4 * step, rw, rowH, "Side Shield", () -> ClientTweaksClient.sideShield, v -> ClientTweaksClient.sideShield = v));
        addDrawableChild(new ThemeRow(c3, y + 5 * step, rw, rowH));

        addDrawableChild(new ActionRow(c3, y + 6 * step, rw, rowH, "Edit All Colors", b -> this.client.setScreen(new ColorEditorScreen(this))));
        addDrawableChild(new ActionRow(c3, y + 7 * step, rw, rowH, "Cosmetics", b -> this.client.setScreen(new CosmeticsScreen(this))));

        int dw = 80;
        addDrawableChild(new PanelButton(this.width / 2 - dw / 2, top + bodyH + 8, dw, rowH, "Done", b -> this.close()));
    }

    private void panel(DrawContext ctx, int x, int y, int w, int h, String title) {
        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, Theme.border());
        ctx.fill(x, y, x + w, y + h, Colors.get(Colors.PANEL_BG));
        ctx.fillGradient(x, y, x + w, y + HEAD_H, Theme.headTop(), Theme.headBot());
        ctx.fill(x, y + HEAD_H - 1, x + w, y + HEAD_H, Theme.light());
        ctx.drawText(this.textRenderer, Text.literal(title).formatted(Formatting.BOLD), x + 8, y + (HEAD_H - 8) / 2, Colors.get(Colors.TITLE_TEXT), false);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, this.width, this.height, Theme.bgTop(), Theme.bgBot());

        panel(ctx, x0, top, colW, bodyH, "HUD");
        panel(ctx, x0 + colW + gap, top, colW, bodyH, "Player");
        panel(ctx, x0 + 2 * (colW + gap), top, colW, bodyH, "Visuals");
        String hint = "Menu: Right Shift";
        ctx.drawText(this.textRenderer, hint, this.width / 2 - this.textRenderer.getWidth(hint) / 2,
                this.height - 12, Colors.get(Colors.HINT_TEXT), false);

        // title
        Text a = Text.literal("AIZEN ").formatted(Formatting.BOLD);
        Text b = Text.literal("CLIENT").formatted(Formatting.BOLD);
        int tw = this.textRenderer.getWidth(a) + this.textRenderer.getWidth(b);
        int tx = this.width / 2 - tw / 2;
        ctx.drawText(this.textRenderer, a, tx, top - 16, Theme.accent(), false);
        ctx.drawText(this.textRenderer, b, tx + this.textRenderer.getWidth(a), top - 16, Colors.get(Colors.TITLE_TEXT), false);
    }
}
