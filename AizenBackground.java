package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** Shared Aizen background (hero image + top/bottom bars) used behind every menu screen. */
public class AizenBackground {
    private static final Identifier BG = Identifier.of("clienttweaks", "textures/gui/menu_bg.png");
    private static final int TEX_W = 1280, TEX_H = 720;
    private static final int ACCENT = -5735430;
    public static final int TOP_H = 32, FOOT_H = 33;

    /** In a world: keep the game visible behind a purple tint instead of the hero image. */
    public static void draw(DrawContext ctx, int width, int height, boolean inWorld) {
        if (inWorld) {
            ctx.fillGradient(0, 0, width, height, Theme.a(0x90, Theme.deep()), Theme.a(0xC0, Theme.deep2()));
        } else {
            image(ctx, width, height);
        }
        bars(ctx, width, height);
    }

    private static void image(DrawContext ctx, int width, int height) {
        float imgAspect = (float) TEX_W / TEX_H;
        float scrAspect = (float) width / height;
        int rw = TEX_W, rh = TEX_H, u = 0, v = 0;
        if (scrAspect > imgAspect) {
            rh = (int) (TEX_W / scrAspect);
            v = TEX_H - rh;
        } else {
            rw = (int) (TEX_H * scrAspect);
            u = TEX_W - rw;
        }
        ctx.drawTexture(RenderLayer::getGuiTextured, BG, 0, 0, (float) u, (float) v,
                width, height, rw, rh, TEX_W, TEX_H);
        ctx.fillGradient(0, 0, width, height, 0x40100520, 0xA0100520);
    }

    private static void bars(DrawContext ctx, int width, int height) {
        // top bar: same rounded bar and logo as the title screen
        round(ctx, 9, 8, width - 7, 38, 0x40000000, 0);
        round(ctx, 8, 6, width - 8, 36, -669244368, -5661720);
        diamond(ctx, 24, 21, 9, ACCENT);
        diamond(ctx, 24, 21, 6, -14932944);
        diamond(ctx, 24, 21, 4, -1);
        // bottom bar
        ctx.fill(0, height - FOOT_H, width, height, Colors.get(Colors.FOOTER));
        ctx.fill(0, height - FOOT_H - 1, width, height - FOOT_H, 0x50FFFFFF);

        var tr = MinecraftClient.getInstance().textRenderer;
        ctx.drawTextWithShadow(tr, Text.literal("AIZEN").formatted(Formatting.BOLD), 38, 13, -1);
        ctx.drawTextWithShadow(tr, Text.literal("C L I E N T"), 38, 24, ACCENT);
    }

    private static int inset(int r, int i) {
        double d = r - i - 0.5;
        return r - (int) Math.round(Math.sqrt(Math.max(0, r * r - d * d)));
    }
    private static void round(DrawContext g, int x0, int y0, int x1, int y1, int fill, int border) {
        int r = 9, n = y1 - y0;
        for (int i = 0; i < n; i++) {
            int e = Math.min(i, n - 1 - i), y = y0 + i;
            int in = e < r ? inset(r, e) : 0;
            if (border == 0) { g.fill(x0 + in, y, x1 - in, y + 1, fill); continue; }
            if (e == 0) { g.fill(x0 + in, y, x1 - in, y + 1, border); continue; }
            int prev = e - 1 < r ? inset(r, e - 1) : 0;
            int t = Math.max(1, prev - in);
            g.fill(x0 + in, y, x0 + in + t, y + 1, border);
            g.fill(x1 - in - t, y, x1 - in, y + 1, border);
            g.fill(x0 + in + t, y, x1 - in - t, y + 1, fill);
        }
    }
    private static void diamond(DrawContext g, int x, int y, int r, int c) {
        for (int i = -r; i <= r; i++) {
            int k = r - Math.abs(i);
            g.fill(x - k, y + i, x + k + 1, y + i + 1, c);
        }
    }
}
