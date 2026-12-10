package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.RotationAxis;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Small Totem. We do not need to know the game's field name: every tick we watch all ItemStack fields of the
 * game renderer and the in-game HUD (and the objects they hold). When one of them suddenly becomes a totem
 * (right after the server's totem-pop packet) that IS the vanilla pop-up. We take it away before it is drawn
 * and draw our own small version of the same animation.
 * The log line "small totem: watching ..." lists which fields were being watched.
 */
public class TotemPop {
    private static final float PEAK_SCALE = 2.0f;
    private static final int DURATION = 40;

    private static final List<Object[]> watch = new ArrayList<>(); // {owner, Field, isGameRenderer}
    private static final Map<Field, Object> last = new HashMap<>();
    private static boolean built;
    private static int window;      // ticks during which a pop is expected (set by the packet hook)
    private static ItemStack stack;
    private static int age;
    private static float offX, offY;

    /** Called by PopStatusMixin when the server says "totem popped". */
    public static void expectPop() {
        window = 12;
        Diag.once("pop-packet", "small totem: totem pop packet seen");
    }

    private static void addOwner(List<Object> owners, Set<Object> seen, Object o) {
        if (o != null && !(o instanceof MinecraftClient) && seen.add(o)) owners.add(o);
    }

    private static void build(MinecraftClient c) {
        built = true;
        try {
            Set<Object> seen = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
            List<Object> owners = new ArrayList<>();
            addOwner(owners, seen, c.gameRenderer);
            addOwner(owners, seen, c.inGameHud);
            for (Object o : new ArrayList<>(owners)) {
                for (Field f : o.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                    try {
                        f.setAccessible(true);
                        Object v = f.get(o);
                        if (v != null && v.getClass().getName().startsWith("net.minecraft")) addOwner(owners, seen, v);
                    } catch (Throwable ignored) {
                    }
                }
            }
            StringBuilder names = new StringBuilder();
            for (Object o : owners) {
                for (Field f : o.getClass().getDeclaredFields()) {
                    if (f.getType() != ItemStack.class || Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    watch.add(new Object[]{o, f, o == c.gameRenderer});
                    names.append(o.getClass().getSimpleName()).append('.').append(f.getName()).append(' ');
                }
            }
            Diag.once("totem-watch", "small totem: watching " + watch.size() + " item fields: " + names);
        } catch (Throwable t) {
            Diag.once("totem-watch", "small totem: setup failed: " + t);
        }
    }

    private static void start(ItemStack s) {
        stack = s;
        age = 0;
        offX = (float) (Math.random() * 2 - 1);
        offY = (float) (Math.random() * 2 - 1);
    }

    /** Called every tick and every frame. */
    public static void poll(MinecraftClient c) {
        if (!ClientTweaksClient.smallTotem || c.gameRenderer == null) return;
        if (!built) build(c);
        try {
            for (Object[] w : watch) {
                Object owner = w[0];
                Field f = (Field) w[1];
                boolean renderer = (Boolean) w[2];
                Object cur = f.get(owner);
                boolean known = last.containsKey(f);
                Object prev = last.put(f, cur);
                if (!known) continue; // first look at this field: no earlier value to compare with
                // Only touch fields that were NULL before (the vanilla pop-up slot is null when idle).
                // Fields that always hold a stack (held-item renderer, HUD tooltip) must never be nulled,
                // or the game crashes with a NullPointerException right after a pop.
                if (cur != prev && prev == null && cur instanceof ItemStack s && !s.isEmpty()
                        && s.isOf(Items.TOTEM_OF_UNDYING) && (window > 0 || renderer)) {
                    start(s.copy());
                    f.set(owner, null);
                    last.put(f, null);
                    Diag.once("totem-pop", "small totem: replaced a vanilla pop via "
                            + owner.getClass().getSimpleName() + "." + f.getName());
                }
            }
        } catch (Throwable t) {
            watch.clear();
            Diag.once("totem-fail", "small totem: disabled, " + t);
        }
    }

    public static void tick(MinecraftClient c) {
        poll(c);
        if (window > 0) window--;
        if (stack != null && ++age >= DURATION) stack = null;
    }

    public static void render(DrawContext ctx, float pt) {
        if (stack == null) return;
        float t = age + pt;
        float f = t / DURATION;
        if (f >= 1f) return;
        float g = f * f, h = f * g;
        float j = 10.25f * h * g - 24.95f * g * g + 25.5f * h - 13.8f * g + 4.0f * f;
        float k = j * (float) Math.PI;
        float sin = (float) Math.sin(k);
        float size = PEAK_SCALE * (0.22f + 0.78f * Math.max(0f, sin));
        float spin = Math.max(0.15f, (float) Math.abs(Math.cos(Math.toRadians(900.0 * Math.abs(sin)))));
        float tilt = (float) Math.toRadians(6.0 * Math.cos(f * 8.0));
        float move = (float) Math.abs(Math.sin(k * 2f));
        float cx = ctx.getScaledWindowWidth() / 2f + offX * (ctx.getScaledWindowWidth() / 10f) * move;
        float cy = ctx.getScaledWindowHeight() / 2f + offY * (ctx.getScaledWindowHeight() / 10f) * move;

        var m = ctx.getMatrices();
        m.push();
        m.translate(cx, cy, 0f);
        m.multiply(RotationAxis.POSITIVE_Z.rotation(tilt));
        m.scale(size * spin, size, 1f);
        m.translate(-8f, -8f, 0f);
        ctx.drawItem(stack, 0, 0);
        m.pop();
    }
}
