package net.gravityclient.core.mixin;

import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ThreadLocalRandom;

/** Particles: keep only the chosen share of new particles. */
@Mixin(ParticleEngine.class)
public class ParticleMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void gravity$thin(Particle particle, CallbackInfo info) {
        if (ClientCoreMod.enabled("Particles")
                && ThreadLocalRandom.current().nextInt(100)
                    >= ClientCoreMod.getConfig().moduleOptions.number("Particles/amount", 30)) {
            info.cancel();
        }
    }
}
