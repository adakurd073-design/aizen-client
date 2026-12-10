package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;

/**
 * Client-side cosmetics on your own player (visible in third person, F5). Only you can see them.
 * Drawn as thin 3D lines on the HUD layer, the same way the hitbox wireframe is drawn.
 */
public final class Cosmetics {
    private Cosmetics() {}

    public static final String[] NAMES = {"Halo", "Crown", "China Hat", "Wings", "Sparkles", "Cat Ears",
            "Horns", "Santa Hat", "Cape", "Aura Ring", "Trail", "Name Badge"};
    public static final String[] KEYS = {"halo", "crown", "chinaHat", "wings", "sparkles", "catEars",
            "horns", "santaHat", "cape", "auraRing", "trail", "nameBadge"};
    public static final boolean[] ON = new boolean[NAMES.length];

    public static final String[] COLOR_NAMES = {"Theme", "Rainbow", "Gold", "Red", "Cyan", "Pink", "Green", "White"};
    private static final int[] RGB = {0, 0, 0xFFC83C, 0xFF4B55, 0x48E5FF, 0xFF76C8, 0x5DFF8A, 0xFFFFFF};
    public static int color = 0;

    private static final double NEAR = 0.05;
    private static final ArrayDeque<double[]> TRAIL = new ArrayDeque<>();

    // camera
    private static double camX, camY, camZ, fx, fy, fz, rx, ry, rz, ux, uy, uz, tanHalf, aspect;
    private static int W, H;
    // player frame
    private static double footX, footY, footZ, neck;
    private static double bfx, bfz, brx, brz;                  // body forward / right (flat)
    private static double hfx, hfy, hfz, hrx, hrz, hux, huy, huz; // head forward / right / up
    private static double torsoDepth, torsoSide, torsoTop, torsoBot;

    public static String colorName() {
        return COLOR_NAMES[Math.floorMod(color, COLOR_NAMES.length)];
    }

    /** Current cosmetic color (opaque ARGB). phase shifts the rainbow along a shape. */
    public static int color(double phase) {
        int i = Math.floorMod(color, COLOR_NAMES.length);
        if (i == 0) return 0xFF000000 | Theme.accent();
        if (i == 1) return Theme.hsv((float) ((System.currentTimeMillis() % 4000L) / 4000.0 + phase), 0.75f, 1f);
        return 0xFF000000 | RGB[i];
    }

    private static boolean any() {
        for (boolean b : ON) if (b) return true;
        return false;
    }

    /** Called every client tick: records the trail. */
    public static void tick(MinecraftClient c) {
        if (c.player == null || !ON[10]) {
            TRAIL.clear();
            return;
        }
        long now = System.currentTimeMillis();
        TRAIL.addLast(new double[]{c.player.getX(), c.player.getY() + 0.05, c.player.getZ(), now});
        while (TRAIL.size() > 24) TRAIL.removeFirst();
        while (!TRAIL.isEmpty() && now - (long) TRAIL.peekFirst()[3] > 1200) TRAIL.removeFirst();
    }

    public static void render(DrawContext ctx, float pt) {
        MinecraftClient c = MinecraftClient.getInstance();
        ClientPlayerEntity p = c.player;
        if (p == null || c.world == null || !any()) return;
        if (c.options.getPerspective().isFirstPerson() || p.isInvisible() || p.isSpectator()) return;

        Camera cam = c.gameRenderer.getCamera();
        Vec3d cp = cam.getPos();
        camX = cp.x; camY = cp.y; camZ = cp.z;
        double yaw = Math.toRadians(cam.getYaw()), pitch = Math.toRadians(cam.getPitch());
        double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cpp = Math.cos(pitch);
        fx = -sy * cpp; fy = -sp; fz = cy * cpp;
        rx = -cy; ry = 0; rz = -sy;
        ux = ry * fz - rz * fy; uy = rz * fx - rx * fz; uz = rx * fy - ry * fx;
        W = ctx.getScaledWindowWidth();
        H = ctx.getScaledWindowHeight();
        tanHalf = Math.tan(Math.toRadians(c.options.getFov().getValue()) / 2.0);
        aspect = (double) W / H;

        Vec3d f = p.getLerpedPos(pt);
        footX = f.x; footY = f.y; footZ = f.z;
        double eye = p.getEyeHeight(p.getPose());
        neck = eye - 0.12;

        float prevB = p.prevBodyYaw, curB = p.bodyYaw;
        float db = curB - prevB;
        while (db > 180) db -= 360;
        while (db < -180) db += 360;
        double by = Math.toRadians(prevB + db * pt);
        bfx = -Math.sin(by); bfz = Math.cos(by);
        brx = -Math.cos(by); brz = -Math.sin(by);

        double hy = Math.toRadians(p.getYaw(pt)), hp = Math.toRadians(p.getPitch(pt));
        hfx = -Math.sin(hy) * Math.cos(hp); hfy = -Math.sin(hp); hfz = Math.cos(hy) * Math.cos(hp);
        hrx = -Math.cos(hy); hrz = -Math.sin(hy);
        hux = 0 * hfz - hrz * hfy; huy = hrz * hfx - hrx * hfz; huz = hrx * hfy - 0 * hfx;

        // torso position in camera space, used to hide lines that are behind your body
        double[] t = cam(footX, footY + eye * 0.55, footZ);
        torsoDepth = t[2]; torsoSide = t[0];
        torsoTop = cam(footX, footY + eye + 0.25, footZ)[1];
        torsoBot = cam(footX, footY, footZ)[1];

        double time = (System.currentTimeMillis() % 100000L) / 1000.0;
        if (ON[10]) trail();
        if (ON[9]) aura(time);
        if (ON[8]) cape(p, time);
        if (ON[3]) wings(time);
        if (ON[0]) halo(time);
        if (ON[1]) crown();
        if (ON[2]) chinaHat();
        if (ON[5]) ears();
        if (ON[6]) horns();
        if (ON[7]) santa();
        if (ON[4]) sparkles(ctx, time);
        flush(ctx);
        if (ON[11]) badge(ctx, c, p);
    }

    // ---------- shapes ----------

    private static void halo(double time) {
        double y = 0.62 + Math.sin(time * 2.0) * 0.03;
        ringHead(0.30, y, 24, 0);
        ringHead(0.26, y, 24, 0.5);
    }

    private static void crown() {
        int n = 10;
        double r = 0.29, base = 0.47;
        double[] prevB = null, prevT = null;
        for (int i = 0; i <= n; i++) {
            double a = Math.PI * 2 * i / n;
            double x = Math.cos(a) * r, z = Math.sin(a) * r;
            double[] b = head(x, base, z);
            double[] top = head(x, base + (i % 2 == 0 ? 0.26 : 0.12), z);
            if (prevB != null) {
                line(prevB, b, color(i / (double) n));
                line(prevT, top, color(i / (double) n + 0.1));
            }
            line(b, top, color(i / (double) n));
            prevB = b; prevT = top;
        }
    }

    private static void chinaHat() {
        int n = 20;
        double[] apex = head(0, 0.78, 0);
        double[] prev = null;
        for (int i = 0; i <= n; i++) {
            double a = Math.PI * 2 * i / n;
            double[] rim = head(Math.cos(a) * 0.6, 0.47, Math.sin(a) * 0.6);
            if (prev != null) line(prev, rim, color(i / (double) n));
            if (i % 2 == 0) line(rim, apex, color(i / (double) n + 0.3));
            prev = rim;
        }
    }

    private static void ears() {
        for (int s = -1; s <= 1; s += 2) {
            double[] a = head(s * 0.25, 0.47, 0.02);
            double[] b = head(s * 0.06, 0.47, 0.02);
            double[] tip = head(s * 0.2, 0.74, 0.0);
            double[] ia = head(s * 0.21, 0.5, 0.01);
            double[] ib = head(s * 0.1, 0.5, 0.01);
            double[] it = head(s * 0.18, 0.66, 0.0);
            int col = color(0), inner = 0xFFFF96BE;
            line(a, tip, col); line(tip, b, col); line(a, b, col);
            line(ia, it, inner); line(it, ib, inner);
        }
    }

    private static void horns() {
        for (int s = -1; s <= 1; s += 2) {
            double[] prev = null;
            for (int i = 0; i <= 8; i++) {
                double t = i / 8.0;
                double x = s * (0.18 + 0.16 * t + 0.05 * Math.sin(t * Math.PI));
                double y = 0.42 + 0.34 * t;
                double z = -0.02 - 0.14 * t * t;
                double[] q = head(x, y, z);
                if (prev != null) line(prev, q, color(t * 0.3));
                prev = q;
            }
        }
    }

    private static void santa() {
        int n = 16;
        int red = 0xFFD2232D, white = 0xFFF5F5F5;
        double[] tip = head(0.0, 0.92, -0.32);
        double[] prev = null;
        for (int i = 0; i <= n; i++) {
            double a = Math.PI * 2 * i / n;
            double[] rim = head(Math.cos(a) * 0.3, 0.46, Math.sin(a) * 0.3);
            double[] rim2 = head(Math.cos(a) * 0.31, 0.52, Math.sin(a) * 0.31);
            if (prev != null) line(prev, rim, white);
            line(rim, rim2, white);
            if (i % 2 == 0) line(rim2, tip, red);
            prev = rim;
        }
        double[] prevP = null;
        for (int i = 0; i <= 8; i++) {
            double a = Math.PI * 2 * i / 8;
            double[] q = head(Math.cos(a) * 0.06, 0.92 + Math.sin(a) * 0.06, -0.32);
            if (prevP != null) line(prevP, q, white);
            prevP = q;
        }
    }

    private static void wings(double time) {
        double flap = Math.sin(time * 3.0) * 0.12;
        for (int s = -1; s <= 1; s += 2) {
            double[] root = body(s * 0.08, 1.32, -0.18);
            double[] shoulder = body(s * 0.45, 1.6 + flap * 0.5, -0.32 - flap * 0.3);
            double[] tip = body(s * 0.95, 1.75 + flap, -0.48 - flap);
            double[] lower = body(s * 0.7, 0.95 + flap * 0.4, -0.4 - flap * 0.5);
            double[] bottom = body(s * 0.2, 1.0, -0.22);
            line(root, shoulder, color(0));
            line(shoulder, tip, color(0.1));
            line(tip, lower, color(0.2));
            line(lower, bottom, color(0.3));
            line(bottom, root, color(0.4));
            for (int k = 1; k <= 3; k++) {
                double t = k / 4.0;
                double[] a = mix(root, tip, 0.25 + t * 0.6);
                double[] b = mix(bottom, lower, 0.2 + t * 0.7);
                line(a, b, color(0.1 * k));
            }
        }
    }

    private static void cape(ClientPlayerEntity p, double time) {
        Vec3d v = p.getVelocity();
        double back = -(v.x * bfx + v.z * bfz);                // moving forward pushes the cape back
        double swing = Math.min(0.55, Math.max(0, -back * 2.2 + Math.hypot(v.x, v.z) * 1.5)) + 0.08
                + Math.sin(time * 2.0) * 0.02;
        double top = p.isInSneakingPose() ? 1.2 : 1.4;
        int cols = 4, rows = 5;
        double[][] grid = new double[(cols + 1) * (rows + 1)][];
        for (int r = 0; r <= rows; r++) {
            double t = r / (double) rows;
            double y = top - t * 1.0;
            double z = -0.17 - swing * t * t - 0.02;
            for (int k = 0; k <= cols; k++) {
                double x = -0.3 + 0.6 * k / cols;
                grid[r * (cols + 1) + k] = body(x, y + swing * 0.3 * t * t, z);
            }
        }
        for (int r = 0; r <= rows; r++)
            for (int k = 0; k <= cols; k++) {
                double[] q = grid[r * (cols + 1) + k];
                if (k < cols && (r == 0 || r == rows)) line(q, grid[r * (cols + 1) + k + 1], color(r * 0.05));
                if (r < rows && (k == 0 || k == cols || k == cols / 2)) line(q, grid[(r + 1) * (cols + 1) + k], color(r * 0.05));
            }
    }

    private static void aura(double time) {
        int n = 32;
        double pulse = (time * 0.6) % 1.0;
        double[] prev = null, prev2 = null;
        for (int i = 0; i <= n; i++) {
            double a = Math.PI * 2 * i / n + time * 0.8;
            double[] q = world(footX + Math.cos(a) * 0.7, footY + 0.04, footZ + Math.sin(a) * 0.7);
            double[] q2 = world(footX + Math.cos(a) * 0.55, footY + 0.04 + pulse * 1.6, footZ + Math.sin(a) * 0.55);
            if (prev != null) {
                line(prev, q, color(i / (double) n));
                line(prev2, q2, Theme.a((int) (220 * (1 - pulse)), color(i / (double) n)));
            }
            prev = q; prev2 = q2;
        }
    }

    private static void trail() {
        double[] prev = null;
        int i = 0, n = TRAIL.size();
        long now = System.currentTimeMillis();
        for (double[] t : TRAIL) {
            double[] q = world(t[0], t[1], t[2]);
            if (prev != null) {
                int alpha = (int) (255 * Math.max(0, 1 - (now - (long) t[3]) / 1200.0) * (i / (double) n));
                if (alpha > 8) line(prev, q, Theme.a(alpha, color(i / (double) n)));
            }
            prev = q;
            i++;
        }
    }

    private static void sparkles(DrawContext ctx, double time) {
        for (int i = 0; i < 10; i++) {
            double a = time * (0.6 + i * 0.07) + i * 2.4;
            double r = 0.55 + 0.15 * Math.sin(i * 1.3 + time);
            double y = footY + 0.2 + ((i * 0.37 + time * 0.25) % 1.0) * 1.9;
            double[] q = cam(footX + Math.cos(a) * r, y, footZ + Math.sin(a) * r);
            if (q[2] < NEAR || behind(q)) continue;
            int sx = (int) screenX(q), sy = (int) screenY(q);
            int s = (int) Math.max(1, Math.min(4, 6 / q[2]));
            int col = Theme.a((int) (180 + 75 * Math.sin(time * 6 + i)), color(i * 0.1));
            ctx.fill(sx - s, sy, sx + s + 1, sy + 1, col);
            ctx.fill(sx, sy - s, sx + 1, sy + s + 1, col);
        }
    }

    private static void badge(DrawContext ctx, MinecraftClient c, ClientPlayerEntity p) {
        double[] q = cam(footX, footY + neck + 1.05, footZ);
        if (q[2] < NEAR) return;
        String s = "\u2726 " + p.getName().getString();
        var tr = c.textRenderer;
        int w = tr.getWidth(s);
        int x = (int) screenX(q) - w / 2, y = (int) screenY(q) - 4;
        ctx.fill(x - 3, y - 2, x + w + 3, y + 10, 0x90000000);
        ctx.fill(x - 3, y + 10, x + w + 3, y + 11, color(0));
        ctx.drawText(tr, s, x, y, color(0), true);
    }

    // ---------- math ----------

    private static void ringHead(double r, double y, int n, double phase) {
        double[] prev = null;
        for (int i = 0; i <= n; i++) {
            double a = Math.PI * 2 * i / n;
            double[] q = head(Math.cos(a) * r, y, Math.sin(a) * r);
            if (prev != null) line(prev, q, color(i / (double) n + phase));
            prev = q;
        }
    }

    /** Point relative to the neck, turning with your head (x right, y up, z forward). */
    private static double[] head(double x, double y, double z) {
        return world(footX + hrx * x + hux * y + hfx * z,
                footY + neck + huy * y + hfy * z,
                footZ + hrz * x + huz * y + hfz * z);
    }

    /** Point relative to your feet, turning with your body. */
    private static double[] body(double x, double y, double z) {
        return world(footX + brx * x + bfx * z, footY + y, footZ + brz * x + bfz * z);
    }

    private static double[] world(double x, double y, double z) {
        return new double[]{x, y, z};
    }

    private static double[] mix(double[] a, double[] b, double t) {
        return new double[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    private static double[] cam(double x, double y, double z) {
        double dx = x - camX, dy = y - camY, dz = z - camZ;
        return new double[]{dx * rx + dy * ry + dz * rz, dx * ux + dy * uy + dz * uz, dx * fx + dy * fy + dz * fz};
    }

    private static double screenX(double[] q) {
        return W / 2.0 * (1 + q[0] / (q[2] * tanHalf * aspect));
    }

    private static double screenY(double[] q) {
        return H / 2.0 * (1 - q[1] / (q[2] * tanHalf));
    }

    /** True when a point is hidden behind your own body. */
    private static boolean behind(double[] q) {
        if (q[2] <= torsoDepth + 0.12) return false;
        double sx = q[0] * torsoDepth / q[2];
        double sy = q[1] * torsoDepth / q[2];
        return Math.abs(sx - torsoSide) < 0.28 && sy < torsoTop && sy > torsoBot;
    }

    // ---------- line drawing ----------

    private static final java.util.ArrayList<double[]> LINES = new java.util.ArrayList<>();

    private static void line(double[] wa, double[] wb, int color) {
        double[] a = cam(wa[0], wa[1], wa[2]);
        double[] b = cam(wb[0], wb[1], wb[2]);
        if (a[2] < NEAR && b[2] < NEAR) return;
        if (behind(a) && behind(b)) return;
        if (a[2] < NEAR) clip(a, b);
        else if (b[2] < NEAR) clip(b, a);
        double x0 = screenX(a), y0 = screenY(a), x1 = screenX(b), y1 = screenY(b);
        if (Double.isNaN(x0) || Double.isNaN(y0) || Double.isNaN(x1) || Double.isNaN(y1)) return;
        if ((x0 < 0 && x1 < 0) || (x0 > W && x1 > W) || (y0 < 0 && y1 < 0) || (y0 > H && y1 > H)) return;
        LINES.add(new double[]{x0, y0, x1, y1, color});
    }

    private static void flush(DrawContext ctx) {
        var m = ctx.getMatrices();
        for (double[] l : LINES) {
            double dx = l[2] - l[0], dy = l[3] - l[1];
            int len = (int) Math.round(Math.sqrt(dx * dx + dy * dy));
            if (len < 1) continue;
            m.push();
            m.translate((float) l[0], (float) l[1], 0.0f);
            m.multiply(RotationAxis.POSITIVE_Z.rotation((float) Math.atan2(dy, dx)));
            ctx.fill(0, 0, len, 1, (int) (long) l[4]);
            m.pop();
        }
        LINES.clear();
    }

    private static void clip(double[] p, double[] q) {
        double t = (NEAR - p[2]) / (q[2] - p[2]);
        p[0] += (q[0] - p[0]) * t;
        p[1] += (q[1] - p[1]) * t;
        p[2] = NEAR;
    }
}
