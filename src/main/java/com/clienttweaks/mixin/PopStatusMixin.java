package com.clienttweaks.mixin;

import com.clienttweaks.TotemPop;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Entity status 35 = "totem of undying popped". Only used to open a short time window for TotemPop. */
@Mixin(ClientPlayNetworkHandler.class)
public abstract class PopStatusMixin {
    @Inject(method = "onEntityStatus", at = @At("HEAD"), require = 0)
    private void clienttweaks$pop(EntityStatusS2CPacket packet, CallbackInfo ci) {
        if (packet.getStatus() == 35) TotemPop.expectPop();
    }
}
