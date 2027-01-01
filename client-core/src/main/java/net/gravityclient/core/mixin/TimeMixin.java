package net.gravityclient.core.mixin;

import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.ClientClockManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Time Changer: show the chosen hour, keeping the day the server is on. */
@Mixin(ClientClockManager.ClientClockInstance.class)
public class TimeMixin {
    @Inject(method = "totalTicks", at = @At("RETURN"), cancellable = true)
    private void gravity$time(CallbackInfoReturnable<Long> info) {
        if (ClientCoreMod.enabled("Time Changer")) {
            int hour = ClientCoreMod.getConfig().moduleOptions.number("Time Changer/hour", 12);
            // Tick 0 of a day is six in the morning.
            long ofDay = Math.floorMod(hour - 6, 24) * 1000L;
            long ticks = info.getReturnValueJ();
            info.setReturnValue(ticks - Math.floorMod(ticks, 24000L) + ofDay);
        }
    }
}
