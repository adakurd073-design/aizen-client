package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.TotemParticle;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Low Pop Particles. Right after each tick, 3 out of 4 totem particles are removed from the particle
 * lists BEFORE they are ever drawn, so the green burst is only a quarter as thick. The lists are found
 * by TYPE (Map / Collection fields) so this does not depend on any Minecraft method or field names.
 */
public class ParticleThinner {
    private static Field pmField;
    private static boolean searched, failed;
    private static final Map<Class<?>, List<Field>> containerFields = new HashMap<>();

    private static void find() {
        searched = true;
        try {
            for (Field f : MinecraftClient.class.getDeclaredFields()) {
                if (f.getType() == ParticleManager.class) {
                    f.setAccessible(true);
                    pmField = f;
                    break;
                }
            }
            Diag.once("pop-find", pmField != null ? "low pop: found the particle manager"
                    : "low pop: could not find the particle manager");
        } catch (Throwable t) {
            Diag.once("pop-find", "low pop: reflection failed: " + t);
        }
    }

    public static void tick(MinecraftClient c) {
        if (!ClientTweaksClient.lowPop || failed) return;
        if (!searched) find();
        if (pmField == null) return;
        try {
            Object pm = pmField.get(c);
            if (pm == null) return;
            for (Field f : containers(pm.getClass())) scan(f.get(pm), 0);
        } catch (Throwable t) {
            failed = true;
            Diag.once("pop-fail", "low pop: disabled, " + t);
        }
    }

    private static List<Field> containers(Class<?> cls) {
        List<Field> list = containerFields.get(cls);
        if (list != null) return list;
        list = new ArrayList<>();
        for (Class<?> k = cls; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                if (Map.class.isAssignableFrom(f.getType()) || Collection.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        list.add(f);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        containerFields.put(cls, list);
        return list;
    }

    private static void scan(Object o, int depth) throws IllegalAccessException {
        if (o == null || depth > 3) return;
        if (o instanceof Collection<?> col) {
            thin(col);
        } else if (o instanceof Map<?, ?> map) {
            for (Object v : map.values()) {
                if (v instanceof Collection<?> || v instanceof Map<?, ?>) {
                    scan(v, depth + 1);
                } else if (v != null && v.getClass().getName().startsWith("net.minecraft")) {
                    // a per-texture-sheet holder object: look at its own lists
                    for (Field f : containers(v.getClass())) scan(f.get(v), depth + 1);
                }
            }
        }
    }

    private static void thin(Collection<?> col) {
        try {
            col.removeIf(p -> p instanceof TotemParticle && (System.identityHashCode(p) & 3) != 0);
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
