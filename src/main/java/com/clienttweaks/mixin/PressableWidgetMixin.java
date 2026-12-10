package com.clienttweaks.mixin;

import com.clienttweaks.Colors;
import com.clienttweaks.SelfPaint;
import com.clienttweaks.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gives every normal vanilla button the flat Aizen "tab" look. */
@Mixin(PressableWidget.class)
public abstract class PressableWidgetMixin {
    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true, require = 0)
    private void clienttweaks$style(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        PressableWidget w = (PressableWidget) (Object) this;
        if (w instanceof TexturedButtonWidget) return; // keep icon buttons intact
        if (w instanceof SelfPaint sp) { // our own widgets draw themselves
            sp.paint(ctx);
            ci.cancel();
            return;
        }

        int x = w.getX(), y = w.getY(), bw = w.getWidth(), bh = w.getHeight();
        boolean hot = (w.isHovered() || w.isFocused()) && w.active;
        if (!w.active) {
            ctx.fill(x, y, x + bw, y + bh, 0xB0141020);
        } else if (hot) {
            ctx.fillGradient(x, y, x + bw, y + bh, Theme.a(0xF0, Theme.mid()), Theme.a(0xF0, Theme.hover()));
        } else {
            ctx.fillGradient(x, y, x + bw, y + bh, Theme.a(0xD0, Theme.deep()), Theme.a(0xD0, Theme.deep2()));
        }
        int border = !w.active ? 0xFF2A2440 : (hot ? Theme.light() : Theme.border2());
        ctx.fill(x, y, x + bw, y + 1, border);
        ctx.fill(x, y + bh - 1, x + bw, y + bh, border);
        ctx.fill(x, y, x + 1, y + bh, border);
        ctx.fill(x + bw - 1, y, x + bw, y + bh, border);
        if (hot) ctx.fill(x + 1, y + bh - 3, x + bw - 1, y + bh - 1, Theme.light());

        var tr = MinecraftClient.getInstance().textRenderer;
        int col = !w.active ? 0xFF6A6080 : (hot ? Colors.get(Colors.BTN_TEXT_HOT) : Colors.get(Colors.BTN_TEXT));
        ctx.drawCenteredTextWithShadow(tr, w.getMessage(), x + bw / 2, y + (bh - 8) / 2, col);
        ci.cancel();
    }
}
