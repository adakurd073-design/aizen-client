package com.clienttweaks.mixin;

import com.clienttweaks.ClientTweaksClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void clienttweaks$zoom(Camera camera, float tickProgress, boolean changingFov,
                                   CallbackInfoReturnable<Object> cir) {
        if (ClientTweaksClient.zooming) {
            Object v = cir.getReturnValue();
            if (v instanceof Float f) cir.setReturnValue(f * 0.25f);
            else if (v instanceof Double d) cir.setReturnValue(d * 0.25);
        }
    }
}
