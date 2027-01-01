package net.gravityclient.core.mixin;

import net.gravityclient.core.feature.Freelook;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While freelooking, the mouse moves the camera and leaves the player alone. */
@Mixin(Entity.class)
public class FreelookTurnMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void gravity$freelook(double dx, double dy, CallbackInfo info) {
        if ((Object) this == Minecraft.getInstance().player && Freelook.active()) {
            Freelook.turn(dx, dy);
            info.cancel();
        }
    }
}
