package com.clienttweaks;

import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Saves your toggles and menu color to config/aizenclient.properties so they stay after restart. */
public class Config {
    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("aizenclient.properties");
    }

    private static boolean b(Properties p, String k, boolean def) {
        String v = p.getProperty(k);
        return v == null ? def : Boolean.parseBoolean(v);
    }

    private static int i(Properties p, String k, int def) {
        try {
            String v = p.getProperty(k);
            return v == null ? def : Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static void load() {
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            Properties p = new Properties();
            try (InputStream in = Files.newInputStream(f)) {
                p.load(in);
            }
            ClientTweaksClient.hud = b(p, "hud", ClientTweaksClient.hud);
            ClientTweaksClient.keystrokes = b(p, "keystrokes", ClientTweaksClient.keystrokes);
            ClientTweaksClient.armorHud = b(p, "armorHud", ClientTweaksClient.armorHud);
            ClientTweaksClient.effectsHud = b(p, "effectsHud", ClientTweaksClient.effectsHud);
            ClientTweaksClient.coordsHud = b(p, "coordsHud", ClientTweaksClient.coordsHud);
            ClientTweaksClient.pingHud = b(p, "pingHud", ClientTweaksClient.pingHud);
            ClientTweaksClient.toggleSprint = b(p, "toggleSprint", ClientTweaksClient.toggleSprint);
            ClientTweaksClient.lowFire = b(p, "lowFire", ClientTweaksClient.lowFire);
            ClientTweaksClient.noHurtCam = b(p, "noHurtCam", ClientTweaksClient.noHurtCam);
            ClientTweaksClient.freshTarget = b(p, "freshTarget", ClientTweaksClient.freshTarget);
            ClientTweaksClient.lowShield = b(p, "lowShield", ClientTweaksClient.lowShield);
            ClientTweaksClient.sideShield = b(p, "sideShield", ClientTweaksClient.sideShield);
            ClientTweaksClient.hitboxes = b(p, "hitboxes", ClientTweaksClient.hitboxes);
            ClientTweaksClient.hitboxCombat = b(p, "hitboxCombat", ClientTweaksClient.hitboxCombat);
            ClientTweaksClient.hitboxPlayersOnly = b(p, "hitboxPlayersOnly", ClientTweaksClient.hitboxPlayersOnly);
            ClientTweaksClient.hitboxColor = i(p, "hitboxColor", ClientTweaksClient.hitboxColor);
            ClientTweaksClient.crosshairStyle = i(p, "crosshairStyle", ClientTweaksClient.crosshairStyle);
            ClientTweaksClient.crosshairColor = i(p, "crosshairColor", ClientTweaksClient.crosshairColor);
            for (int k = 0; k < HudLayout.COUNT; k++) {
                HudLayout.dx[k] = i(p, "hudx" + k, 0);
                HudLayout.dy[k] = i(p, "hudy" + k, 0);
            }
            Colors.load(p);
            Theme.index = Math.floorMod(i(p, "theme", Theme.index), Theme.NAMES.length);
            for (int k = 0; k < Cosmetics.KEYS.length; k++)
                Cosmetics.ON[k] = b(p, "cosmetic." + Cosmetics.KEYS[k], Cosmetics.ON[k]);
            Cosmetics.color = Math.floorMod(i(p, "cosmeticColor", Cosmetics.color), Cosmetics.COLOR_NAMES.length);
        } catch (Exception ignored) {
            // a broken config must never stop the game
        }
    }

    public static void save() {
        try {
            Properties p = new Properties();
            p.setProperty("hud", String.valueOf(ClientTweaksClient.hud));
            p.setProperty("keystrokes", String.valueOf(ClientTweaksClient.keystrokes));
            p.setProperty("armorHud", String.valueOf(ClientTweaksClient.armorHud));
            p.setProperty("effectsHud", String.valueOf(ClientTweaksClient.effectsHud));
            p.setProperty("coordsHud", String.valueOf(ClientTweaksClient.coordsHud));
            p.setProperty("pingHud", String.valueOf(ClientTweaksClient.pingHud));
            p.setProperty("toggleSprint", String.valueOf(ClientTweaksClient.toggleSprint));
            p.setProperty("lowFire", String.valueOf(ClientTweaksClient.lowFire));
            p.setProperty("noHurtCam", String.valueOf(ClientTweaksClient.noHurtCam));
            p.setProperty("freshTarget", String.valueOf(ClientTweaksClient.freshTarget));
            p.setProperty("lowShield", String.valueOf(ClientTweaksClient.lowShield));
            p.setProperty("sideShield", String.valueOf(ClientTweaksClient.sideShield));
            p.setProperty("hitboxes", String.valueOf(ClientTweaksClient.hitboxes));
            p.setProperty("hitboxCombat", String.valueOf(ClientTweaksClient.hitboxCombat));
            p.setProperty("hitboxPlayersOnly", String.valueOf(ClientTweaksClient.hitboxPlayersOnly));
            p.setProperty("hitboxColor", String.valueOf(ClientTweaksClient.hitboxColor));
            p.setProperty("crosshairStyle", String.valueOf(ClientTweaksClient.crosshairStyle));
            p.setProperty("crosshairColor", String.valueOf(ClientTweaksClient.crosshairColor));
            p.setProperty("theme", String.valueOf(Theme.index));
            for (int k = 0; k < Cosmetics.KEYS.length; k++)
                p.setProperty("cosmetic." + Cosmetics.KEYS[k], String.valueOf(Cosmetics.ON[k]));
            p.setProperty("cosmeticColor", String.valueOf(Cosmetics.color));
            Colors.save(p);
            for (int k = 0; k < HudLayout.COUNT; k++) {
                p.setProperty("hudx" + k, String.valueOf(HudLayout.dx[k]));
                p.setProperty("hudy" + k, String.valueOf(HudLayout.dy[k]));
            }
            Path f = file();
            Files.createDirectories(f.getParent());
            try (OutputStream out = Files.newOutputStream(f)) {
                p.store(out, "Aizen Client settings");
            }
        } catch (Exception ignored) {
        }
    }
}
