package com.clienttweaks.mixin;

import com.clienttweaks.ClientTweaksClient;
import com.clienttweaks.FreeLook;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Free Look: mouse movement turns the camera instead of the player while Free Look is on. */
@Mixin(Entity.class)
public abstract class FreeLookEntityMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true, require = 0)
    private void clienttweaks$freeLook(double dx, double dy, CallbackInfo ci) {
        if (!ClientTweaksClient.freeLook) return;
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player != null && (Object) this == c.player && c.currentScreen == null) {
            FreeLook.turn(dx, dy);
            ci.cancel();
        }
    }
}
