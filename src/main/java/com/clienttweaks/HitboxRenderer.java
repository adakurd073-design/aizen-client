package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * Draws entity hitboxes as a 3D wireframe on the HUD layer (visual only, does not change real hitboxes).
 * Combat highlight: red when the target is inside your attack reach, white when you are aiming at it.
 *
 * Line of sight: a box corner is only used if nothing solid is between your eyes and it, so boxes
 * behind walls are NOT shown (no ESP / wall hack). Same idea as the vanilla F3+B hitboxes.
 *
 * Fast version: every box edge is ONE rotated 1px quad (12 draw calls per player) instead of
 * hundreds of single-pixel fills, no per-frame allocations, and far-away / off-screen boxes are skipped.
 */
public class HitboxRenderer {
    public static final int[] COLORS = {
            0xFF8A3FFC, 0xFFFF4040, 0xFF40FF70, 0xFF4090FF,
            0xFF40F0FF, 0xFFFFE040, 0xFFFF70D0, 0xFFFFFFFF
    };
    public static final String[] NAMES = {
            "Purple", "Red", "Green", "Blue", "Cyan", "Yellow", "Pink", "White"
    };
    private static final double REACH = 3.0;
    private static final double MAX_DIST_SQ = 40.0 * 40.0;
    private static final int MAX_BOXES = 16;
    private static final double NEAR = 0.05;

    // scratch buffers (reused every frame: no garbage)
    private static final double[][] CAM = new double[8][3];
    private static final double[] A = new double[3];
    private static final double[] B = new double[3];
    private static final boolean[] VIS = new boolean[8];

    /** True if the straight line from your eyes to this point is not blocked by any block. */
    private static boolean seen(MinecraftClient c, Entity self, Vec3d eye,
                                double x, double y, double z, double cx, double cy, double cz) {
        // aim 4% toward the box centre so a corner that touches a wall is not hidden by that same wall
        double tx = x + (cx - x) * 0.04, ty = y + (cy - y) * 0.04, tz = z + (cz - z) * 0.04;
        try {
            return c.world.raycast(new RaycastContext(eye, new Vec3d(tx, ty, tz),
                    RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, self))
                    .getType() == HitResult.Type.MISS;
        } catch (Throwable t) {
            return false; // if unsure, hide it
        }
    }

    public static void render(DrawContext ctx, float pt) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (!ClientTweaksClient.hitboxes || c.player == null || c.world == null) return;
        if (c.currentScreen != null || ClientTweaksClient.zooming) return;
        if (!c.options.getPerspective().isFirstPerson()) return;

        PlayerEntity me = c.player;
        Vec3d eye = me.getLerpedPos(pt).add(0, me.getEyeHeight(me.getPose()), 0);
        double yaw = Math.toRadians(me.getYaw(pt));
        double pitch = Math.toRadians(me.getPitch(pt));
        double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
        double fx = -sy * cp, fy = -sp, fz = cy * cp;      // forward
        double rx = -cy, ry = 0, rz = -sy;                  // right
        double ux = ry * fz - rz * fy, uy = rz * fx - rx * fz, uz = rx * fy - ry * fx; // up

        int W = ctx.getScaledWindowWidth(), H = ctx.getScaledWindowHeight();
        double tanHalf = Math.tan(Math.toRadians(c.options.getFov().getValue()) / 2.0);
        double aspect = (double) W / H;
        int base = Colors.get(Colors.HB_BASE);
        int aimColor = Colors.get(Colors.HB_AIM), reachColor = Colors.get(Colors.HB_REACH);

        int drawn = 0;
        for (Entity e : c.world.getEntities()) {
            if (drawn >= MAX_BOXES) break;
            if (e == me || !(e instanceof LivingEntity le) || e.isSpectator() || !le.isAlive()) continue;
            if (ClientTweaksClient.hitboxPlayersOnly && !(e instanceof PlayerEntity)) continue;
            if (e.squaredDistanceTo(me) > MAX_DIST_SQ) continue;

            Vec3d p = e.getLerpedPos(pt);
            double hw = e.getWidth() / 2.0, h = e.getHeight();
            double minX = p.x - hw, maxX = p.x + hw, minY = p.y, maxY = p.y + h, minZ = p.z - hw, maxZ = p.z + hw;

            // skip boxes completely behind you
            double ccx = p.x - eye.x, ccy = p.y + h / 2 - eye.y, ccz = p.z - eye.z;
            if (ccx * fx + ccy * fy + ccz * fz < -(h + hw + 1)) continue;

            int color = base;
            if (ClientTweaksClient.hitboxCombat) {
                double dx = Math.max(Math.max(minX - eye.x, 0), eye.x - maxX);
                double dy = Math.max(Math.max(minY - eye.y, 0), eye.y - maxY);
                double dz = Math.max(Math.max(minZ - eye.z, 0), eye.z - maxZ);
                if (c.targetedEntity == e) color = aimColor;
                else if (dx * dx + dy * dy + dz * dz <= REACH * REACH) color = reachColor;
            }

            double mx = p.x, my = p.y + h / 2, mz = p.z;
            int visCount = 0;
            for (int i = 0; i < 8; i++) {
                double wx = (i & 1) == 0 ? minX : maxX;
                double wy = (i & 2) == 0 ? minY : maxY;
                double wz = (i & 4) == 0 ? minZ : maxZ;
                VIS[i] = seen(c, me, eye, wx, wy, wz, mx, my, mz);
                if (VIS[i]) visCount++;
                double x = wx - eye.x, y = wy - eye.y, z = wz - eye.z;
                double[] q = CAM[i];
                q[0] = x * rx + y * ry + z * rz;
                q[1] = x * ux + y * uy + z * uz;
                q[2] = x * fx + y * fy + z * fz;
            }
            if (visCount == 0) continue; // fully hidden behind blocks
            for (int i = 0; i < 8; i++) {
                for (int bit = 1; bit <= 4; bit <<= 1) {
                    if ((i & bit) == 0 && VIS[i] && VIS[i | bit]) edge(ctx, CAM[i], CAM[i | bit], W, H, tanHalf, aspect, color);
                }
            }
            drawn++;
        }
    }

    private static void edge(DrawContext ctx, double[] a0, double[] b0, int W, int H,
                             double tanHalf, double aspect, int color) {
        if (a0[2] < NEAR && b0[2] < NEAR) return;
        System.arraycopy(a0, 0, A, 0, 3);
        System.arraycopy(b0, 0, B, 0, 3);
        if (A[2] < NEAR) clip(A, B);
        else if (B[2] < NEAR) clip(B, A);

        double x0 = W / 2.0 * (1 + A[0] / (A[2] * tanHalf * aspect));
        double y0 = H / 2.0 * (1 - A[1] / (A[2] * tanHalf));
        double x1 = W / 2.0 * (1 + B[0] / (B[2] * tanHalf * aspect));
        double y1 = H / 2.0 * (1 - B[1] / (B[2] * tanHalf));
        if (Double.isNaN(x0) || Double.isNaN(y0) || Double.isNaN(x1) || Double.isNaN(y1)) return;

        // trivially off-screen
        if ((x0 < 0 && x1 < 0) || (x0 > W && x1 > W) || (y0 < 0 && y1 < 0) || (y0 > H && y1 > H)) return;

        double dx = x1 - x0, dy = y1 - y0;
        int len = (int) Math.round(Math.sqrt(dx * dx + dy * dy));
        if (len < 1) return;

        // one rotated 1px quad per edge
        var m = ctx.getMatrices();
        m.push();
        m.translate((float) x0, (float) y0, 0.0f);
        m.multiply(RotationAxis.POSITIVE_Z.rotation((float) Math.atan2(dy, dx)));
        ctx.fill(0, 0, len, 1, color);
        m.pop();
    }

    /** Moves point p (behind the camera) onto the near plane along the segment p -> q. */
    private static void clip(double[] p, double[] q) {
        double t = (NEAR - p[2]) / (q[2] - p[2]);
        p[0] += (q[0] - p[0]) * t;
        p[1] += (q[1] - p[1]) * t;
        p[2] = NEAR;
    }
}
