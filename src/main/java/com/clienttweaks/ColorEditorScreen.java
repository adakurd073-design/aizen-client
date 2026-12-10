package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Color Editor with a "Pick a Colour" style picker: pick a color slot on the left
 * (Menu / Hitbox / HUD / Title tabs), then use the hex box, the color square
 * (saturation / brightness) and the rainbow bar (hue) on the right. Saved to the config.
 */
public class ColorEditorScreen extends Screen {
    /** Widgets we draw ourselves (drawn again after super.render so the global button mixin can't restyle them). */
    private final List<SelfPaint> paints = new ArrayList<>();

    private static int group = 0, page = 0, sel = Colors.ACCENT;

    private final Screen parent;
    private TextFieldWidget hex;
    private boolean updatingHex;
    private Pad dragging;
    private float hue, sat, val;
    private int x0, top, lw, rw, gap = 6, rowH = 14, rows, rx, ry, panelBottom;

    public ColorEditorScreen(Screen parent) {
        super(Text.literal("Color Editor"));
        this.parent = parent;
    }

    // ---- helpers -------------------------------------------------------------

    private double mouseScaledX() {
        MinecraftClient c = MinecraftClient.getInstance();
        return c.mouse.getX() * (double) c.getWindow().getScaledWidth() / (double) c.getWindow().getWidth();
    }

    private double mouseScaledY() {
        MinecraftClient c = MinecraftClient.getInstance();
        return c.mouse.getY() * (double) c.getWindow().getScaledHeight() / (double) c.getWindow().getHeight();
    }

    private List<Integer> ids() {
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < Colors.COUNT; i++) if (Colors.group(i) == group) l.add(i);
        return l;
    }

    /** Reads the selected color into hue / saturation / brightness (keeps hue for grays). */
    private void loadHsv() {
        int c = Colors.rgbOf(sel);
        float r = ((c >> 16) & 0xFF) / 255f, g = ((c >> 8) & 0xFF) / 255f, b = (c & 0xFF) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min;
        val = max;
        sat = max == 0 ? 0 : d / max;
        if (d > 0.0001f) {
            float h;
            if (max == r) h = ((g - b) / d) % 6f;
            else if (max == g) h = (b - r) / d + 2f;
            else h = (r - g) / d + 4f;
            h /= 6f;
            hue = h < 0 ? h + 1f : h;
        }
    }

    private void syncHex() {
        if (hex == null) return;
        updatingHex = true;
        hex.setText(String.format("%06X", Colors.rgbOf(sel)));
        updatingHex = false;
    }

    private void applyHsv() {
        Colors.setRgb(sel, Theme.hsv(hue, sat, val) & 0xFFFFFF);
        syncHex();
    }

    private void applyPad(Pad p, double mx, double my) {
        double fx = Math.max(0, Math.min(1, (mx - p.getX()) / Math.max(1, p.getWidth() - 1)));
        if (p.kind == 0) {
            double fy = Math.max(0, Math.min(1, (my - p.getY()) / Math.max(1, p.getHeight() - 1)));
            sat = (float) fx;
            val = (float) (1 - fy);
        } else {
            hue = (float) Math.min(fx, 0.999);
        }
        applyHsv();
    }

    private void refresh() {
        loadHsv();
        syncHex();
    }

    // ---- widgets -------------------------------------------------------------

    private static class Btn extends ButtonWidget implements SelfPaint {
        private final String label;
        private final boolean active;

        Btn(int x, int y, int w, int h, String label, boolean active, PressAction a) {
            super(x, y, w, h, Text.literal(label), a, DEFAULT_NARRATION_SUPPLIER);
            this.label = label;
            this.active = active;
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            paint(ctx);
        }

        @Override
        public void paint(DrawContext ctx) {
            boolean hov = this.isHovered() || this.isFocused();
            var tr = MinecraftClient.getInstance().textRenderer;
            int bg = active ? Theme.on() : (hov ? Theme.hover() : Theme.button());
            ctx.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), bg);
            ctx.fill(getX(), getY(), getX() + getWidth(), getY() + 1, Theme.light());
            ctx.drawCenteredTextWithShadow(tr, label, getX() + getWidth() / 2, getY() + (getHeight() - 8) / 2,
                    Colors.get(Colors.BTN_TEXT_HOT));
        }
    }

    private static class SlotRow extends ButtonWidget implements SelfPaint {
        private final int id;

        SlotRow(int x, int y, int w, int h, int id, PressAction a) {
            super(x, y, w, h, Text.literal(Colors.NAMES[id]), a, DEFAULT_NARRATION_SUPPLIER);
            this.id = id;
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            paint(ctx);
        }

        @Override
        public void paint(DrawContext ctx) {
            boolean hov = this.isHovered() || this.isFocused();
            var tr = MinecraftClient.getInstance().textRenderer;
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            ctx.fill(x, y, x + w, y + h, id == sel ? Theme.onHover() : hov ? Theme.on() : Colors.get(Colors.OFF_ROW));
            if (id == sel) ctx.fill(x, y, x + 2, y + h, Theme.accent());
            ctx.drawText(tr, Colors.NAMES[id], x + 6, y + (h - 8) / 2, Colors.get(Colors.ON_TEXT), false);
            int col = 0xFF000000 | Colors.rgbOf(id);
            ctx.fill(x + w - 17, y + 2, x + w - 3, y + h - 2, 0xFFFFFFFF);
            ctx.fill(x + w - 16, y + 3, x + w - 4, y + h - 3, col);
            if (Colors.isCustom(id)) ctx.fill(x + w - 22, y + h / 2 - 1, x + w - 19, y + h / 2 + 2, Theme.knob());
        }
    }

    /** The color square (kind 0: saturation across, brightness down) or the rainbow bar (kind 1: hue). */
    private class Pad extends ButtonWidget implements SelfPaint {
        final int kind;

        Pad(int x, int y, int w, int h, int kind, Consumer<Pad> onDown) {
            super(x, y, w, h, Text.literal(""), b -> onDown.accept((Pad) b), DEFAULT_NARRATION_SUPPLIER);
            this.kind = kind;
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            paint(ctx);
        }

        @Override
        public void paint(DrawContext ctx) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
            if (kind == 0) {
                for (int i = 0; i < w; i += 2) {
                    int sw = Math.min(2, w - i);
                    ctx.fillGradient(x + i, y, x + i + sw, y + h, Theme.hsv(hue, i / (float) Math.max(1, w - 1), 1f), 0xFF000000);
                }
                int cx = x + Math.round(sat * (w - 1)), cy = y + Math.round((1 - val) * (h - 1));
                int cur = 0xFF000000 | (Theme.hsv(hue, sat, val) & 0xFFFFFF);
                ctx.fill(cx - 4, cy - 4, cx + 5, cy + 5, 0xFF000000);
                ctx.fill(cx - 3, cy - 3, cx + 4, cy + 4, 0xFFFFFFFF);
                ctx.fill(cx - 2, cy - 2, cx + 3, cy + 3, cur);
            } else {
                for (int i = 0; i < w; i += 2) {
                    int sw = Math.min(2, w - i);
                    ctx.fill(x + i, y, x + i + sw, y + h, Theme.hsv(i / (float) Math.max(1, w - 1), 1f, 1f));
                }
                int hx = x + Math.round(hue * (w - 1));
                ctx.fill(hx - 3, y - 2, hx + 4, y + h + 2, 0xFFFFFFFF);
                ctx.fill(hx - 2, y - 1, hx + 3, y + h + 1, Theme.hsv(hue, 1f, 1f));
            }
        }
    }

    private <T extends net.minecraft.client.gui.widget.ClickableWidget> T add(T w) {
        if (w instanceof SelfPaint p) paints.add(p);
        return addDrawableChild(w);
    }

    @Override
    protected void init() {
        paints.clear();
        loadHsv();
        lw = Math.min(160, (this.width - 24 - gap) / 2);
        rw = Math.min(200, this.width - 24 - gap - lw);
        x0 = (this.width - (lw + gap + rw)) / 2;
        top = 22;
        int tabW = (lw + gap + rw) / Colors.GROUPS.length;
        for (int g = 0; g < Colors.GROUPS.length; g++) {
            final int gg = g;
            add(new Btn(x0 + g * tabW, top, tabW - 2, 16, Colors.GROUPS[g], g == group, b -> {
                group = gg;
                page = 0;
                sel = ids().get(0);
                this.clearAndInit();
            }));
        }

        // slot list (paged)
        int listTop = top + 20, bottomBar = this.height - 24;
        panelBottom = bottomBar - 4;
        rows = Math.max(3, (panelBottom - 14 - listTop) / (rowH + 1));
        List<Integer> ids = ids();
        int pages = Math.max(1, (ids.size() + rows - 1) / rows);
        page = Math.max(0, Math.min(page, pages - 1));
        for (int r = 0; r < rows; r++) {
            int k = page * rows + r;
            if (k >= ids.size()) break;
            final int id = ids.get(k);
            add(new SlotRow(x0, listTop + r * (rowH + 1), lw, rowH, id, b -> {
                sel = id;
                refresh();
            }));
        }
        if (pages > 1) {
            int py = listTop + rows * (rowH + 1) + 1;
            add(new Btn(x0, py, lw / 2 - 1, 13, "<", false, b -> { page = Math.max(0, page - 1); this.clearAndInit(); }));
            add(new Btn(x0 + lw / 2 + 1, py, lw / 2 - 1, 13, ">", false, b -> { page = Math.min(pages - 1, page + 1); this.clearAndInit(); }));
        }

        // picker (right): hex box + preview, color square, rainbow bar, reset
        rx = x0 + lw + gap;
        ry = listTop;
        hex = new TextFieldWidget(this.textRenderer, rx + 16, ry + 4, rw - 16 - 6 - 26, 14, Text.literal("hex"));
        hex.setMaxLength(6);
        hex.setChangedListener(s -> {
            if (updatingHex || s.length() != 6) return;
            try {
                Colors.setRgb(sel, Integer.parseInt(s, 16));
                loadHsv();
            } catch (NumberFormatException ignored) {
            }
        });
        addDrawableChild(hex);
        syncHex();

        int sqY = ry + 24;
        int sq = Math.max(40, Math.min(rw - 16, panelBottom - sqY - 6 - 12 - 6 - 15 - 4));
        int sqX = rx + (rw - sq) / 2;
        add(new Pad(sqX, sqY, sq, sq, 0, p -> { dragging = p; applyPad(p, mouseScaledX(), mouseScaledY()); }));
        int hueY = sqY + sq + 6;
        add(new Pad(sqX, hueY, sq, 10, 1, p -> { dragging = p; applyPad(p, mouseScaledX(), mouseScaledY()); }));
        add(new Btn(sqX, hueY + 16, sq, 14, "Reset this color", false, b -> {
            Colors.reset(sel);
            refresh();
        }));
        panelBottom = Math.max(panelBottom, hueY + 16 + 14 + 4);

        // bottom bar
        int by = this.height - 22, bw = Math.min(90, (lw + gap + rw - 8) / 3);
        int bx = this.width / 2 - (bw * 3 + 8) / 2;
        add(new Btn(bx, by, bw, 18, "Reset all", false, b -> { Colors.resetAll(); refresh(); }));
        add(new Btn(bx + bw + 4, by, bw, 18, "Menu Color", false, b -> { Theme.next(); Colors.resetAll(); refresh(); }));
        add(new Btn(bx + 2 * (bw + 4), by, bw, 18, "Select", false, b -> this.close()));
    }

    // ---- drawing -------------------------------------------------------------

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, this.width, this.height, Theme.bgTop(), Theme.bgBot());
        ctx.fill(rx - 1, ry - 1, rx + rw + 1, panelBottom + 1, Theme.border());
        ctx.fill(rx, ry, rx + rw, panelBottom, Colors.get(Colors.PANEL_BG));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (dragging != null) {
            long win = MinecraftClient.getInstance().getWindow().getHandle();
            if (GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS) {
                applyPad(dragging, mouseScaledX(), mouseScaledY());
            } else {
                dragging = null;
                Config.save();
            }
        }
        super.render(ctx, mouseX, mouseY, delta);
        for (SelfPaint p : paints) p.paint(ctx);
        var tr = this.textRenderer;
        ctx.drawCenteredTextWithShadow(tr, "PICK A COLOUR - " + Colors.NAMES[sel]
                + (Colors.isCustom(sel) ? " (custom)" : ""), this.width / 2, 8, Theme.accent());
        ctx.drawText(tr, "#", rx + 8, ry + 8, Colors.get(Colors.HINT_TEXT), false);
        int sx = rx + rw - 6 - 22;
        ctx.fill(sx - 1, ry + 3, sx + 23, ry + 19, 0xFFFFFFFF);
        ctx.fill(sx, ry + 4, sx + 22, ry + 18, 0xFF000000 | Colors.rgbOf(sel));
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
