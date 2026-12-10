package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Move HUD elements yourself: click (or tap) a box to pick it up, move the mouse, click again to drop it.
 * Works with touch controls too (tap the element, then tap where it should go).
 */
public class HudEditScreen extends Screen {
    private final Screen parent;
    private int grabbed = -1;
    private int grabOffX, grabOffY;

    public HudEditScreen(Screen parent) {
        super(Text.literal("Edit HUD"));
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

    private int[] rect(int id) {
        int[] r = HudLayout.defaultRect(id, this.width, this.height);
        return new int[]{r[0] + HudLayout.dx[id], r[1] + HudLayout.dy[id], r[2], r[3]};
    }

    private void moveGrabbed(double mx, double my) {
        if (grabbed < 0) return;
        int[] def = HudLayout.defaultRect(grabbed, this.width, this.height);
        int nx = (int) Math.round(mx) - grabOffX;
        int ny = (int) Math.round(my) - grabOffY;
        nx = Math.max(0, Math.min(this.width - def[2], nx));
        ny = Math.max(0, Math.min(this.height - def[3], ny));
        HudLayout.dx[grabbed] = nx - def[0];
        HudLayout.dy[grabbed] = ny - def[1];
    }

    private void clickScreen() {
        double mx = mouseScaledX(), my = mouseScaledY();
        if (grabbed >= 0) {
            moveGrabbed(mx, my);
            grabbed = -1;
            Config.save();
            return;
        }
        for (int id = HudLayout.COUNT - 1; id >= 0; id--) {
            int[] r = rect(id);
            if (mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3]) {
                grabbed = id;
                grabOffX = (int) Math.round(mx) - r[0];
                grabOffY = (int) Math.round(my) - r[1];
                return;
            }
        }
    }

    // ---- widgets -------------------------------------------------------------

    private static class Btn extends ButtonWidget {
        private final String label;

        Btn(int x, int y, int w, int h, String label, ButtonWidget.PressAction a) {
            super(x, y, w, h, Text.literal(label), a, DEFAULT_NARRATION_SUPPLIER);
            this.label = label;
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean hov = this.isHovered() || this.isFocused();
            var tr = MinecraftClient.getInstance().textRenderer;
            ctx.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), hov ? Theme.hover() : Theme.button());
            ctx.fill(getX(), getY(), getX() + getWidth(), getY() + 1, Theme.light());
            ctx.drawCenteredTextWithShadow(tr, label, getX() + getWidth() / 2, getY() + (getHeight() - 8) / 2, 0xFFFFFFFF);
        }
    }

    /** Invisible full-screen button that receives every click not on a real button. */
    private static class Catcher extends ButtonWidget {
        Catcher(int w, int h, Runnable onClick) {
            super(0, 0, w, h, Text.literal(""), b -> onClick.run(), DEFAULT_NARRATION_SUPPLIER);
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        }
    }

    @Override
    protected void init() {
        int by = this.height - 30;
        // real buttons first: they get the click before the full-screen catcher
        addDrawableChild(new Btn(this.width / 2 - 85, by, 80, 20, "Done", b -> this.close()));
        addDrawableChild(new Btn(this.width / 2 + 5, by, 80, 20, "Reset all", b -> {
            HudLayout.reset();
            grabbed = -1;
            Config.save();
        }));
        addDrawableChild(new Catcher(this.width, this.height, this::clickScreen));
    }

    // ---- drawing -------------------------------------------------------------

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, this.width, this.height, 0x70000000, 0x90000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (grabbed >= 0) moveGrabbed(mouseScaledX(), mouseScaledY());
        super.render(ctx, mouseX, mouseY, delta);

        var tr = this.textRenderer;
        for (int id = 0; id < HudLayout.COUNT; id++) {
            int[] r = rect(id);
            boolean g = id == grabbed;
            int col = g ? Theme.light() : Theme.accent();
            ctx.fill(r[0], r[1], r[0] + r[2], r[1] + r[3], Theme.a(g ? 0x70 : 0x38, Theme.mid()));
            ctx.fill(r[0], r[1], r[0] + r[2], r[1] + 1, col);
            ctx.fill(r[0], r[1] + r[3] - 1, r[0] + r[2], r[1] + r[3], col);
            ctx.fill(r[0], r[1], r[0] + 1, r[1] + r[3], col);
            ctx.fill(r[0] + r[2] - 1, r[1], r[0] + r[2], r[1] + r[3], col);
            ctx.drawText(tr, HudLayout.NAMES[id], r[0] + 3, r[1] + 3, 0xFFFFFFFF, true);
        }

        String t1 = grabbed >= 0 ? "Move it, then click to drop" : "Click a box to pick it up";
        ctx.drawCenteredTextWithShadow(tr, "EDIT HUD POSITIONS", this.width / 2, this.height / 2 - 18, Theme.accent());
        ctx.drawCenteredTextWithShadow(tr, t1, this.width / 2, this.height / 2 - 4, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(tr, "Click again to drop it where you want", this.width / 2, this.height / 2 + 8, 0xFFB8B0D0);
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
