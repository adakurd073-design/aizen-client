package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** A floating "glass card" style button (translucent purple, glowing edge). */
public class GlassButton extends ButtonWidget {
    public GlassButton(int x, int y, int w, int h, Text label, PressAction onPress) {
        super(x, y, w, h, label, onPress, DEFAULT_NARRATION_SUPPLIER);
    }

    public static void drawCard(DrawContext ctx, int x, int y, int w, int h, boolean hot) {
        // soft outer glow
        ctx.fill(x - 2, y - 2, x + w + 2, y + h + 2, hot ? Theme.a(0x40, Theme.light()) : Theme.a(0x18, Theme.accent()));
        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, hot ? Theme.a(0x70, Theme.light()) : Theme.a(0x30, Theme.accent()));
        // glass body
        ctx.fill(x, y, x + w, y + h, hot ? Theme.a(0xB0, Theme.mid()) : Theme.a(0x90, Theme.deep()));
        // top shine
        ctx.fillGradient(x, y, x + w, y + h / 2, hot ? 0x40FFFFFF : 0x28FFFFFF, 0x00FFFFFF);
        // thin border
        int b = hot ? Theme.light() : Theme.accent();
        ctx.fill(x, y, x + w, y + 1, b);
        ctx.fill(x, y + h - 1, x + w, y + h, b);
        ctx.fill(x, y, x + 1, y + h, b);
        ctx.fill(x + w - 1, y, x + w, y + h, b);
    }

    @Override
    public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        boolean hot = this.isHovered() || this.isFocused();
        drawCard(ctx, getX(), getY(), getWidth(), getHeight(), hot);
        var tr = MinecraftClient.getInstance().textRenderer;
        ctx.drawCenteredTextWithShadow(tr, getMessage(), getX() + getWidth() / 2,
                getY() + (getHeight() - 8) / 2, hot ? Colors.get(Colors.BTN_TEXT_HOT) : Colors.get(Colors.BTN_TEXT));
    }
}
