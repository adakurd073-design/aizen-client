package com.clienttweaks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import org.lwjgl.glfw.GLFW;

public class ClientTweaksClient implements ClientModInitializer {
    public static boolean hud = true;
    public static boolean toggleSprint = false;
    public static boolean fullbright = false;
    public static boolean zooming = false;
    public static boolean effectsHud = true;
    public static boolean coordsHud = true;
    public static boolean pingHud = true;
    public static boolean keystrokes = true;
    public static boolean armorHud = true;
    public static boolean lowShield = true;
    public static boolean sideShield = false;
    public static boolean lowFire = false;
    public static boolean noHurtCam = false;
    public static boolean freeLook = false;
    // Small Totem / Low Pop Particles no longer have menu switches: off by default
    public static boolean smallTotem = false;
    public static boolean lowPop = false;
    public static boolean freshTarget = true;
    public static boolean hitboxes = false;
    public static boolean hitboxCombat = true;
    public static boolean hitboxPlayersOnly = true;
    public static int hitboxColor = 0;
    public static int crosshairStyle = 2;
    public static int crosshairColor = 0;

    private static KeyBinding keyMenu;
    private boolean forcingSprint = false;

    private static KeyBinding reg(String name, int key, String cat) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, InputUtil.Type.KEYSYM, key, cat));
    }

    @Override
    public void onInitializeClient() {
        try {
            Config.load();
        } catch (Throwable ignored) {
        }
        try {
            String cat = "key.category.clienttweaks.main";
            keyMenu = reg("key.clienttweaks.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, cat);
        } catch (Throwable t) {
            System.err.println("[AizenClient] keybind failed: " + t);
        }
        try {
            // Safety net: also swap the vanilla title screen the very first time it opens at startup
            ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
                if (screen instanceof TitleScreen) client.setScreen(new AizenTitleScreen());
            });
        } catch (Throwable t) {
            System.err.println("[AizenClient] title hook failed: " + t);
        }
        try {
            ClientTickEvents.START_CLIENT_TICK.register(c -> {
                try { TotemPop.tick(c); } catch (Throwable ignored) { }
            });
            ClientTickEvents.END_CLIENT_TICK.register(c -> {
                try { ParticleThinner.tick(c); } catch (Throwable ignored) { }
            });
            ClientTickEvents.END_CLIENT_TICK.register(c -> {
                try { Cosmetics.tick(c); } catch (Throwable ignored) { }
            });
            ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        } catch (Throwable t) {
            System.err.println("[AizenClient] tick hook failed: " + t);
        }
        try {
            // 1.21.4 has no HudElementRegistry: draw our HUD at the end of the vanilla HUD.
            // (The custom crosshair is handled by CrosshairMixin.)
            HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
                try {
                    TotemPop.poll(MinecraftClient.getInstance());
                    TotemPop.render(ctx, tickCounter.getTickDelta(false));
                    HudRenderer.render(ctx);
                    HitboxRenderer.render(ctx, tickCounter.getTickDelta(false));
                } catch (Throwable ignored) {
                    // a HUD bug must never close the game
                }
                try {
                    Cosmetics.render(ctx, tickCounter.getTickDelta(false));
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable t) {
            System.err.println("[AizenClient] hud hook failed: " + t);
        }
    }

    public static void setFreeLook(boolean on) {
        freeLook = on;
        MinecraftClient c = MinecraftClient.getInstance();
        if (on && c.player != null) FreeLook.start(c.player.getYaw(), c.player.getPitch());
    }

    public static void setFullbright(boolean on) {
        fullbright = on;
        MinecraftClient c = MinecraftClient.getInstance();
        if (!on && c.player != null) c.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
    }

    private void tick(MinecraftClient c) {
        while (keyMenu != null && keyMenu.wasPressed()) c.setScreen(new AizenMenuScreen());
        if (c.player == null) return;
        if (noHurtCam) c.player.hurtTime = 0; // no screen shake when you take damage

        if (fullbright && !c.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            c.player.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.NIGHT_VISION, 1_000_000, 0, false, false, false));
        }

        boolean want = toggleSprint && c.options.forwardKey.isPressed() && !c.player.isSneaking();
        if (want) {
            c.options.sprintKey.setPressed(true);
            forcingSprint = true;
        } else if (forcingSprint) {
            c.options.sprintKey.setPressed(false);
            forcingSprint = false;
        }
    }
}
