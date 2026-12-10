package com.clienttweaks;

import java.util.HashSet;
import java.util.Set;

/** Prints one line to the launcher log the first time a hook really runs, so you can see what works. */
public class Diag {
    private static final Set<String> seen = new HashSet<>();

    public static void once(String key, String msg) {
        if (seen.add(key)) System.out.println("[AizenClient] " + msg);
    }
}
