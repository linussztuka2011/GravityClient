package net.gravityclient.core.mixin;

import net.gravityclient.core.feature.Freelook;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Point the camera where freelook says, not where the player faces. */
@Mixin(Camera.class)
public class FreelookCameraMixin {
    @ModifyArg(method = "alignWithEntity", index = 0,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"))
    private float gravity$yaw(float yaw) {
        return Freelook.active() ? Freelook.yaw() : yaw;
    }

    @ModifyArg(method = "alignWithEntity", index = 1,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"))
    private float gravity$pitch(float pitch) {
        return Freelook.active() ? Freelook.pitch() : pitch;
    }
}
