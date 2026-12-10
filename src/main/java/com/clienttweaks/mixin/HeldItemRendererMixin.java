package com.clienttweaks.mixin;

import com.clienttweaks.ShieldShift;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Hooks renderFirstPersonItem by ARGUMENT TYPE (ItemStack, Hand, MatrixStack) instead of its full
 * signature, so changes to its other parameters (like the render queue) cannot break it.
 * All the real work is in ShieldShift.
 */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true, require = 0)
    private ItemStack clienttweaks$item(ItemStack item) {
        ShieldShift.gotItem(item);
        return item;
    }

    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true, require = 0)
    private Hand clienttweaks$hand(Hand hand) {
        ShieldShift.gotHand(hand);
        return hand;
    }

    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true, require = 0)
    private MatrixStack clienttweaks$matrix(MatrixStack matrices) {
        ShieldShift.gotMatrix(matrices);
        return matrices;
    }

    @ModifyVariable(method = "renderFirstPersonItem", at = @At("RETURN"), argsOnly = true, require = 0)
    private MatrixStack clienttweaks$matrixEnd(MatrixStack matrices) {
        ShieldShift.finish(matrices);
        return matrices;
    }
}
