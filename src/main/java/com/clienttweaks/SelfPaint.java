package com.clienttweaks;

import net.minecraft.client.gui.DrawContext;

/** Widgets that draw themselves. The global button restyle mixin hands drawing to them instead of overriding it. */
public interface SelfPaint {
    void paint(DrawContext ctx);
}
