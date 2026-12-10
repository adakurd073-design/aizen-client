package com.clienttweaks.mixin;

import com.clienttweaks.Crosshair;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Custom crosshair (1.21.4 has no HudElementRegistry, so we hook the vanilla crosshair draw instead).
 * Style "Vanilla" leaves the normal crosshair alone. require = 0: if it ever fails to attach, you just keep the vanilla one.
 */
@Mixin(InGameHud.class)
public abstract class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true, require = 0)
    private void clienttweaks$crosshair(DrawContext ctx, RenderTickCounter tickCounter, CallbackInfo ci) {
        try {
            if (Crosshair.custom()) {
                Crosshair.render(ctx);
                ci.cancel();
            }
        } catch (Throwable ignored) {
            // a HUD bug must never close the game
        }
    }
}
