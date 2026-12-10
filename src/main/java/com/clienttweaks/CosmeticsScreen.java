package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** Cosmetics tab: each cosmetic with a picture, the cosmetic color, and the theme picker. */
public class CosmeticsScreen extends Screen {
    private static final String[] FILES = {"halo", "crown", "china_hat", "wings", "sparkles", "cat_ears",
            "horns", "santa_hat", "cape", "aura_ring", "trail", "name_badge"};
    private static final float[] THEME_HUES = {0.736f, 0.60f, 0.50f, 0.38f, 0.14f, 0.07f, 0.0f, 0.90f, -1f};
    private static final int HEAD_H = 18;

    private final Screen parent;
    private int px, py, pw, ph;

    public CosmeticsScreen(Screen parent) {
        super(Text.literal("Cosmetics"));
        this.parent = parent;
    }

    /** Toggle card with a picture of the cosmetic. */
    private static class CosmeticCard extends ButtonWidget {
        private final int index;
        private final Identifier icon;

        CosmeticCard(int x, int y, int w, int h, int index) {
            super(x, y, w, h, Text.literal(Cosmetics.NAMES[index]),
                    b -> { Cosmetics.ON[index] = !Cosmetics.ON[index]; Config.save(); }, DEFAULT_NARRATION_SUPPLIER);
            this.index = index;
            this.icon = Identifier.of("clienttweaks", "textures/gui/cosmetics/" + FILES[index] + ".png");
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean on = Cosmetics.ON[index];
            boolean hov = this.isHovered() || this.isFocused();
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            var tr = MinecraftClient.getInstance().textRenderer;
            if (on) {
                ctx.fill(x, y, x + w, y + h, hov ? Theme.onHover() : Theme.on());
                ctx.fill(x, y, x + 3, y + h, Theme.accent());
            } else {
                ctx.fill(x, y, x + w, y + h, hov ? Colors.get(Colors.OFF_ROW_HOVER) : Colors.get(Colors.OFF_ROW));
            }
            // picture
            int s = Math.max(8, Math.min(24, h - 4));
            int ix = x + 6, iy = y + (h - s) / 2;
            ctx.fill(ix - 1, iy - 1, ix + s + 1, iy + s + 1, on ? Theme.a(110, Theme.accent()) : 0x50000000);
            ctx.drawTexture(RenderLayer::getGuiTextured, icon, ix, iy, 0f, 0f, s, s, 32, 32, 32, 32);
            // name (shortened if the card is narrow)
            int knob = 5;
            int tx = ix + s + 5, room = w - (tx - x) - 18;
            String name = Cosmetics.NAMES[index];
            if (tr.getWidth(name) > room) {
                while (name.length() > 1 && tr.getWidth(name + "..") > room) name = name.substring(0, name.length() - 1);
                name = name + "..";
            }
            ctx.drawText(tr, name, tx, y + (h - 8) / 2, on ? Colors.get(Colors.ON_TEXT) : Colors.get(Colors.OFF_TEXT), false);
            ctx.fill(x + w - 10 - knob, y + (h - knob) / 2, x + w - 10, y + (h + knob) / 2, on ? Theme.knob() : Colors.get(Colors.OFF_KNOB));
        }
    }

    /** Cycles the cosmetic color; shows a swatch. */
    private static class ColorRow extends ButtonWidget {
        ColorRow(int x, int y, int w, int h) {
            super(x, y, w, h, Text.literal("Cosmetic Color"),
                    b -> { Cosmetics.color = Math.floorMod(Cosmetics.color + 1, Cosmetics.COLOR_NAMES.length); Config.save(); },
                    DEFAULT_NARRATION_SUPPLIER);
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean hov = this.isHovered() || this.isFocused();
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            var tr = MinecraftClient.getInstance().textRenderer;
            int col = Cosmetics.color(0);
            ctx.fill(x, y, x + w, y + h, hov ? Theme.onHover() : Theme.on());
            ctx.fill(x, y, x + 3, y + h, col);
            ctx.drawText(tr, "Cosmetic Color: " + Cosmetics.colorName(), x + 10, y + (h - 8) / 2, Colors.get(Colors.ON_TEXT), false);
            ctx.fill(x + w - 18, y + (h - 8) / 2, x + w - 10, y + (h + 8) / 2, col);
        }
    }

    /** One theme swatch: switches the client theme, and cosmetics follow it. */
    private static class ThemeChip extends ButtonWidget {
        private final int index;

        ThemeChip(int x, int y, int w, int h, int index) {
            super(x, y, w, h, Text.literal(Theme.NAMES[index]), b -> {
                Theme.index = index;
                Cosmetics.color = 0; // "Theme": cosmetics use the theme color
                Config.save();
            }, DEFAULT_NARRATION_SUPPLIER);
            this.index = index;
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean sel = Theme.index == index;
            boolean hov = this.isHovered() || this.isFocused();
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            ctx.fill(x, y, x + w, y + h, sel ? 0xFFFFFFFF : hov ? 0xFFB8B0D0 : Colors.get(Colors.OFF_ROW));
            int p = sel || hov ? 2 : 1;
            if (index == THEME_HUES.length - 1) {
                int bands = Math.max(1, Math.min(6, (w - 2 * p) / 2));
                int bw = (w - 2 * p) / bands;
                for (int i = 0; i < bands; i++) {
                    int bx = x + p + i * bw, ex = i == bands - 1 ? x + w - p : bx + bw;
                    ctx.fill(bx, y + p, ex, y + h - p, Theme.hsv((float) i / bands, 0.72f, 1f));
                }
            } else {
                ctx.fill(x + p, y + p, x + w - p, y + h - p, Theme.hsv(THEME_HUES[index], 0.72f, 1f));
            }
        }
    }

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

    private int themeLabelY;

    @Override
    protected void init() {
        boolean small = this.height < 300;
        int rowH = small ? 18 : 24, gap = 4;
        int cols = this.width >= 420 ? 3 : 2;
        pw = Math.min(cols == 3 ? 456 : 320, this.width - 16);
        int rows = (Cosmetics.NAMES.length + cols - 1) / cols;
        int bodyRows = rows + 2; // cosmetics + color + themes
        ph = HEAD_H + 8 + bodyRows * (rowH + gap) + 10 + 4;
        int all = ph + 8 + 20;
        px = (this.width - pw) / 2;
        py = Math.max(24, (this.height - all) / 2 + 10);

        int inner = pw - 16, x0 = px + 8, y = py + HEAD_H + 8;
        int cw = (inner - (cols - 1) * gap) / cols;
        for (int i = 0; i < Cosmetics.NAMES.length; i++) {
            int cx = x0 + (i % cols) * (cw + gap);
            int cy = y + (i / cols) * (rowH + gap);
            addDrawableChild(new CosmeticCard(cx, cy, cw, rowH, i));
        }
        y += rows * (rowH + gap) + 6;
        addDrawableChild(new ColorRow(x0, y, inner, rowH));
        y += rowH + gap;

        // theme row: label on the left, 9 swatches on the right
        themeLabelY = y;
        int labelW = 48;
        int n = THEME_HUES.length, cg = 3;
        int area = inner - labelW;
        int chipW = Math.max(8, (area - (n - 1) * cg) / n);
        int cx = x0 + labelW;
        for (int i = 0; i < n; i++) {
            int w = i == n - 1 ? x0 + inner - cx : chipW;
            addDrawableChild(new ThemeChip(cx, y, w, rowH, i));
            cx += chipW + cg;
        }

        int dw = 80;
        addDrawableChild(new PanelButton(this.width / 2 - dw / 2, py + ph + 8, dw, 20, "Back", b -> this.close()));
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, this.width, this.height, Theme.bgTop(), Theme.bgBot());
        ctx.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, Theme.border());
        ctx.fill(px, py, px + pw, py + ph, Colors.get(Colors.PANEL_BG));
        ctx.fillGradient(px, py, px + pw, py + HEAD_H, Theme.headTop(), Theme.headBot());
        ctx.fill(px, py + HEAD_H - 1, px + pw, py + HEAD_H, Theme.light());
        ctx.drawText(this.textRenderer, Text.literal("Cosmetics").formatted(Formatting.BOLD), px + 8, py + (HEAD_H - 8) / 2,
                Colors.get(Colors.TITLE_TEXT), false);
        String hint = "Only you can see them. Press F5 to look.";
        if (pw >= 300) ctx.drawText(this.textRenderer, hint, px + pw - 8 - this.textRenderer.getWidth(hint), py + (HEAD_H - 8) / 2,
                Colors.get(Colors.HINT_TEXT), false);
        ctx.drawText(this.textRenderer, "Theme", px + 8, themeLabelY + (rowH() - 8) / 2, Colors.get(Colors.ON_TEXT), false);
    }

    private int rowH() {
        return this.height < 300 ? 18 : 24;
    }
}
