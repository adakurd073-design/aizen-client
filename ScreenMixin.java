package com.clienttweaks.mixin;

import com.clienttweaks.AizenBackground;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.pack.PackScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    // require = 0: if this ever fails to apply, the game still starts (it just keeps the vanilla look)
    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void clienttweaks$background(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        boolean inWorld = MinecraftClient.getInstance().world != null;
        // In a world, only restyle menu screens (pause, options pages, packs), not inventory/chat/etc.
        if (inWorld && !(self instanceof GameMenuScreen || self instanceof OptionsScreen
                || self instanceof GameOptionsScreen || self instanceof PackScreen)) return;
        AizenBackground.draw(ctx, self.width, self.height, inWorld);
        ci.cancel();
    }
}
