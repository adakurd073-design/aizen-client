package com.clienttweaks;

/** Free Look: the camera turns with the mouse while your body (and aim) stay where they were. */
public class FreeLook {
    public static float yaw, pitch;

    public static void start(float y, float p) {
        yaw = y;
        pitch = p;
    }

    public static void turn(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Math.max(-90f, Math.min(90f, pitch + (float) dy * 0.15f));
    }
}
