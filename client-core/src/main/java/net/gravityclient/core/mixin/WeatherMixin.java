package net.gravityclient.core.mixin;

import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Weather Changer: only what this client sees, never the world itself. */
@Mixin(Level.class)
public class WeatherMixin {
    @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
    private void gravity$rain(float partialTicks, CallbackInfoReturnable<Float> info) {
        if ((Object) this instanceof ClientLevel && ClientCoreMod.enabled("Weather Changer")) {
            String weather = ClientCoreMod.getConfig().moduleOptions.text("Weather Changer/weather", "Clear");
            info.setReturnValue(weather.equals("Clear") ? 0f : 1f);
        }
    }

    @Inject(method = "getThunderLevel", at = @At("HEAD"), cancellable = true)
    private void gravity$thunder(float partialTicks, CallbackInfoReturnable<Float> info) {
        if ((Object) this instanceof ClientLevel && ClientCoreMod.enabled("Weather Changer")) {
            String weather = ClientCoreMod.getConfig().moduleOptions.text("Weather Changer/weather", "Clear");
            info.setReturnValue(weather.equals("Thunder") ? 1f : 0f);
        }
    }
}
