package com.clienttweaks.mixin;

import com.clienttweaks.ClientTweaksClient;
import com.clienttweaks.FreeLook;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Free Look: after the camera is placed, point it where the free-look angles say. */
@Mixin(Camera.class)
public abstract class FreeLookCameraMixin {
    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("RETURN"), require = 0)
    private void clienttweaks$freeLook(CallbackInfo ci) {
        if (ClientTweaksClient.freeLook) setRotation(FreeLook.yaw, FreeLook.pitch);
    }
}
