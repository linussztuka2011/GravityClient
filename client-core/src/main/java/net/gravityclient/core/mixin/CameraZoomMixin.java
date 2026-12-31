package net.gravityclient.core.mixin;

import net.gravityclient.core.feature.Zoom;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraZoomMixin {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void gravity$zoom(float partialTicks, CallbackInfoReturnable<Float> info) {
        float factor = Zoom.factor();
        if (factor > 1f) {
            info.setReturnValue(info.getReturnValueF() / factor);
        }
    }
}
