package com.clienttweaks.mixin;

import com.clienttweaks.ClientTweaksClient;
import com.clienttweaks.Diag;
import com.clienttweaks.OverlayState;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Low Fire. Uses @ModifyVariable on the MatrixStack argument (found by TYPE), so it still attaches even if
 * Minecraft changes the other parameters of renderFireOverlay. Non-required config: worst case = does nothing.
 */
@Mixin(InGameOverlayRenderer.class)
public abstract class InGameOverlayRendererMixin {
    @ModifyVariable(method = "renderFireOverlay", at = @At("HEAD"), argsOnly = true, require = 0)
    private static MatrixStack clienttweaks$fireStart(MatrixStack matrices) {
        if (ClientTweaksClient.lowFire && !OverlayState.firePushed) {
            matrices.push();
            matrices.translate(0.0, -0.35, 0.0);
            OverlayState.firePushed = true;
            Diag.once("fire", "low fire hook is running");
        }
        return matrices;
    }

    @ModifyVariable(method = "renderFireOverlay", at = @At("RETURN"), argsOnly = true, require = 0)
    private static MatrixStack clienttweaks$fireEnd(MatrixStack matrices) {
        if (OverlayState.firePushed) {
            matrices.pop();
            OverlayState.firePushed = false;
        }
        return matrices;
    }
}
