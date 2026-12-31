package net.gravityclient.core.mixin;

import net.gravityclient.core.feature.Zoom;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Slows the mouse by the zoom factor, so aiming stays steady while zoomed. */
@Mixin(MouseHandler.class)
public class MouseZoomMixin {
    private static final String TURN = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V";

    @ModifyArg(method = "turnPlayer", at = @At(value = "INVOKE", target = TURN), index = 0)
    private double gravity$slowYaw(double amount) {
        return amount / Zoom.factor();
    }

    @ModifyArg(method = "turnPlayer", at = @At(value = "INVOKE", target = TURN), index = 1)
    private double gravity$slowPitch(double amount) {
        return amount / Zoom.factor();
    }
}
