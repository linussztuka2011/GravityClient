package net.gravityclient.core.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class HurtCamMixin {
    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void gravity$noHurtCam(CameraRenderState camera, PoseStack pose, CallbackInfo info) {
        if (ClientCoreMod.enabled("No Hurt Cam")) {
            info.cancel();
        }
    }
}
