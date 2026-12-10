package com.clienttweaks.mixin;

import com.clienttweaks.ClientTweaksClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fresh Target: right before an attack is sent, re-check what the crosshair is on using the newest
 * positions of you and the target, so a click is not judged on a target that was calculated a moment ago.
 * Reach is NOT changed (vanilla reach), this only removes stale-target misses.
 */
@Mixin(MinecraftClient.class)
public abstract class AttackMixin {
    @Shadow @Final GameRenderer gameRenderer;

    @Inject(method = "doAttack", at = @At("HEAD"), require = 0)
    private void clienttweaks$freshTarget(CallbackInfoReturnable<Boolean> cir) {
        if (ClientTweaksClient.freshTarget && this.gameRenderer != null) {
            this.gameRenderer.updateCrosshairTarget(1.0f);
        }
    }
}
