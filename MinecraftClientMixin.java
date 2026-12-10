package com.clienttweaks.mixin;

import com.clienttweaks.AizenTitleScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    // Replace the vanilla title screen with the Aizen one
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true, require = 0)
    private Screen clienttweaks$replaceTitle(Screen screen) {
        if (screen instanceof TitleScreen) {
            return new AizenTitleScreen();
        }
        return screen;
    }
}
