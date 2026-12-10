package com.clienttweaks.mixin;

import com.clienttweaks.ClientTweaksClient;
import com.clienttweaks.Diag;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TotemParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Low Pop Particles: 3 out of 4 totem particles are killed on their first tick. tick() takes no arguments. */
@Mixin(Particle.class)
public abstract class ParticleTickMixin {
    @Inject(method = "tick", at = @At("HEAD"), require = 0)
    private void clienttweaks$thin(CallbackInfo ci) {
        if (!ClientTweaksClient.lowPop) return;
        Particle self = (Particle) (Object) this;
        if (self instanceof TotemParticle && (System.identityHashCode(self) & 3) != 0) {
            self.markDead();
            Diag.once("lowpop", "low pop: totem particle hook is running");
        }
    }
}
