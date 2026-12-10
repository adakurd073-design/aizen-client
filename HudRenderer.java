package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Direction;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

public class HudRenderer {
    private static final Deque<Long> leftClicks = new ArrayDeque<>();
    private static final Deque<Long> rightClicks = new ArrayDeque<>();
    private static boolean lastLeft, lastRight;

    private static int white() { return Colors.get(Colors.HUD_TEXT); }
    private static int bg() { return Colors.get(Colors.KEY_BG); }
    private static int bgOn() { return Colors.get(Colors.KEY_ON); }
    private static int black() { return Colors.get(Colors.KEY_ON_TEXT); }

    private static void poll(MinecraftClient c) {
        long now = System.currentTimeMillis();
        long win = c.getWindow().getHandle();
        boolean l = c.currentScreen == null
                && GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = c.currentScreen == null
                && GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (l && !lastLeft) leftClicks.add(now);
        if (r && !lastRight) rightClicks.add(now);
        lastLeft = l;
        lastRight = r;
        while (!leftClicks.isEmpty() && now - leftClicks.peekFirst() > 1000) leftClicks.pollFirst();
        while (!rightClicks.isEmpty() && now - rightClicks.peekFirst() > 1000) rightClicks.pollFirst();
    }

    private static void key(DrawContext ctx, MinecraftClient c, String label, KeyBinding kb,
                            int x, int y, int w, int h) {
        boolean on = kb.isPressed();
        ctx.fill(x, y, x + w, y + h, on ? bgOn() : bg());
        int tw = c.textRenderer.getWidth(label);
        ctx.drawText(c.textRenderer, label, x + (w - tw) / 2, y + (h - 8) / 2, on ? black() : white(), false);
    }

    private static void mouseBox(DrawContext ctx, MinecraftClient c, String label, int cps,
                                 boolean on, int x, int y, int w, int h) {
        ctx.fill(x, y, x + w, y + h, on ? bgOn() : bg());
        int col = on ? black() : white();
        int tw = c.textRenderer.getWidth(label);
        ctx.drawText(c.textRenderer, label, x + (w - tw) / 2, y + 3, col, false);
        String s = cps + " CPS";
        int sw = c.textRenderer.getWidth(s);
        ctx.drawText(c.textRenderer, s, x + (w - sw) / 2, y + h - 11, col, false);
    }

    public static void render(DrawContext ctx) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null) return;
        poll(c);
        if (!ClientTweaksClient.hud || c.options.hudHidden) return;
        PlayerEntity p = c.player;

        // ---- Coordinates + direction (top-left) ----
        HudLayout.begin(ctx, HudLayout.COORDS);
        if (ClientTweaksClient.coordsHud) {
            String xyz = String.format("XYZ: %.1f / %.1f / %.1f", p.getX(), p.getY(), p.getZ());
            ctx.drawText(c.textRenderer, xyz, 6, 6, white(), true);
            Direction d = p.getHorizontalFacing();
            String axis = switch (d) {
                case NORTH -> "-Z";
                case SOUTH -> "+Z";
                case EAST -> "+X";
                case WEST -> "-X";
                default -> "";
            };
            String dir = d.name().charAt(0) + d.name().substring(1).toLowerCase();
            ctx.drawText(c.textRenderer, "Facing: " + dir + " (" + axis + ")", 6, 17, white(), true);
        }

        HudLayout.end(ctx);

        // ---- Keystrokes + CPS (left side) ----
        int[] kr = HudLayout.defaultRect(HudLayout.KEYS, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight());
        int x0 = kr[0], y0 = kr[1], s = 20, g = 2;
        int my = y0 + 2 * (s + g);
        HudLayout.begin(ctx, HudLayout.KEYS);
        if (ClientTweaksClient.keystrokes) {
        key(ctx, c, "W", c.options.forwardKey, x0 + s + g, y0, s, s);
        key(ctx, c, "A", c.options.leftKey, x0, y0 + s + g, s, s);
        key(ctx, c, "S", c.options.backKey, x0 + s + g, y0 + s + g, s, s);
        key(ctx, c, "D", c.options.rightKey, x0 + 2 * (s + g), y0 + s + g, s, s);
        int mw = (3 * s + 2 * g - g) / 2;
        mouseBox(ctx, c, "LMB", leftClicks.size(), c.options.attackKey.isPressed(), x0, my, mw, 26);
        mouseBox(ctx, c, "RMB", rightClicks.size(), c.options.useKey.isPressed(), x0 + mw + g, my, mw, 26);
        key(ctx, c, "SPACE", c.options.jumpKey, x0, my + 28, 3 * s + 2 * g, 14);
        }

        HudLayout.end(ctx);

        // ---- Info: FPS, ping, toggles, server ----
        HudLayout.begin(ctx, HudLayout.INFO);
        int ix = 6;
        int iy = 130;
        String info = c.getCurrentFps() + " FPS";
        if (ClientTweaksClient.pingHud) {
            var handler = c.getNetworkHandler();
            var entry = handler != null ? handler.getPlayerListEntry(p.getUuid()) : null;
            if (entry != null) info += " | " + entry.getLatency() + " ms";
            if (c.getCurrentServerEntry() != null) {
                ctx.drawText(c.textRenderer, c.getCurrentServerEntry().address, ix, iy + 12, white(), true);
            }
        }
        ctx.drawText(c.textRenderer, info, ix, iy, white(), true);

        HudLayout.end(ctx);

        // ---- Armor + totem HUD (right side) ----
        HudLayout.begin(ctx, HudLayout.ARMOR);
        int ax = ctx.getScaledWindowWidth() - 60;
        int ay = ctx.getScaledWindowHeight() / 2 - 45;
        if (ClientTweaksClient.armorHud) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < slots.length; i++) {
            ItemStack st = p.getEquippedStack(slots[i]);
            if (st.isEmpty()) continue;
            ctx.drawItem(st, ax, ay + i * 18);
            if (st.isDamageable()) {
                int left = st.getMaxDamage() - st.getDamage();
                float pct = (float) left / st.getMaxDamage();
                int col = pct > 0.5f ? Colors.get(Colors.HUD_GOOD) : pct > 0.2f ? Colors.get(Colors.HUD_WARN) : Colors.get(Colors.HUD_BAD);
                ctx.drawText(c.textRenderer, String.valueOf(left), ax + 20, ay + i * 18 + 4, col, true);
            }
        }
        int totems = 0;
        for (int i = 0; i < p.getInventory().size(); i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (st.isOf(Items.TOTEM_OF_UNDYING)) totems += st.getCount();
        }
        ctx.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), ax, ay + 4 * 18 + 4);
        ctx.drawText(c.textRenderer, "x" + totems, ax + 20, ay + 4 * 18 + 8,
                totems > 0 ? white() : Colors.get(Colors.HUD_BAD), true);
        }

        HudLayout.end(ctx);

        // ---- Potion effects HUD (right side, under totems) ----
        HudLayout.begin(ctx, HudLayout.EFFECTS);
        if (ClientTweaksClient.effectsHud) {
            List<StatusEffectInstance> effects = new ArrayList<>(p.getStatusEffects());
            effects.sort(Comparator.comparingInt(StatusEffectInstance::getDuration));
            int ey = ay + 4 * 18 + 30;
            int shown = 0;
            for (StatusEffectInstance e : effects) {
                if (shown++ >= 8) break;
                String name = e.getEffectType().value().getName().getString();
                if (e.getAmplifier() > 0) name += " " + roman(e.getAmplifier() + 1);
                String time = e.isInfinite() ? "**:**" : fmt(e.getDuration() / 20);
                int col = 0xFF000000 | e.getEffectType().value().getColor();
                int nw = c.textRenderer.getWidth(name);
                ctx.drawText(c.textRenderer, name, ctx.getScaledWindowWidth() - nw - 4, ey, col, true);
                int tw = c.textRenderer.getWidth(time);
                ctx.drawText(c.textRenderer, time, ctx.getScaledWindowWidth() - tw - 4, ey + 9,
                        e.getDuration() <= 200 && !e.isInfinite() ? Colors.get(Colors.HUD_BAD) : white(), true);
                ey += 22;
            }
        }
        HudLayout.end(ctx);
    }

    private static String fmt(int secs) {
        return String.format("%d:%02d", secs / 60, secs % 60);
    }

    private static String roman(int n) {
        String[] r = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return n >= 1 && n <= 10 ? r[n] : String.valueOf(n);
    }
}
