package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;

/**
 * Low Shield / Side Shield. HeldItemRendererMixin hands us the ItemStack, the Hand and the MatrixStack of the
 * first-person item being drawn. When we have all three and the item is a shield, the matrix is pushed and
 * moved; finish() pops it again at the end of the same draw.
 *
 * Low Shield  = shield sits lower.
 * Side Shield = shield turned sideways (edge-on, like the Side Shield pack picture) and moved outward.
 *               If it turns the wrong way for you, change ROT_Y to a negative number.
 */
public class ShieldShift {
    private static final float LOW_Y = -0.25f;
    private static final float SIDE_X = 0.20f;   // outward from the middle (sign flipped per hand)
    private static final float SIDE_Y = -0.15f;
    private static final float ROT_Y = 65f;      // degrees the shield is turned sideways

    private static ItemStack item;
    private static Hand hand;
    private static MatrixStack matrix;
    private static int mask;
    private static boolean pushed;

    public static void gotItem(ItemStack s) { item = s; step(1); }
    public static void gotHand(Hand h) { hand = h; step(2); }
    public static void gotMatrix(MatrixStack m) { matrix = m; step(4); }

    private static void step(int bit) {
        mask |= bit;
        if (mask != 7) return;
        mask = 0;
        try {
            if (pushed || (!ClientTweaksClient.lowShield && !ClientTweaksClient.sideShield)) return;
            if (item == null || matrix == null || hand == null || !item.isOf(Items.SHIELD)) return;
            ClientPlayerEntity p = MinecraftClient.getInstance().player;
            if (p == null) return;
            Arm arm = hand == Hand.MAIN_HAND ? p.getMainArm() : p.getMainArm().getOpposite();
            float side = arm == Arm.RIGHT ? 1f : -1f;
            matrix.push();
            pushed = true;
            if (ClientTweaksClient.sideShield) {
                matrix.translate(SIDE_X * side, SIDE_Y, 0.0f);
                // turn the shield around ITS OWN position (the vanilla hand spot), not around the camera
                float px = 0.56f * side, py = -0.52f, pz = -0.72f;
                matrix.translate(px, py, pz);
                matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(ROT_Y * side));
                matrix.translate(-px, -py, -pz);
                Diag.once("side-shield", "side shield is being applied");
            } else {
                matrix.translate(0.0f, LOW_Y, 0.0f);
                Diag.once("shield", "low shield hook is running");
            }
        } catch (Throwable t) {
            pushed = false;
        }
    }

    public static void finish(MatrixStack m) {
        if (pushed) {
            pushed = false;
            try { m.pop(); } catch (Throwable ignored) { }
        }
    }
}
