package net.gravityclient.core.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Low Fire: draw the burning overlay further down the screen. */
@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectMixin {
    @Inject(method = "submitFire", at = @At("HEAD"))
    private static void gravity$lowerFire(PoseStack pose, SubmitNodeCollector collector,
                                          TextureAtlasSprite sprite, CallbackInfo info) {
        pose.pushPose();
        if (ClientCoreMod.enabled("Low Fire")) {
            pose.translate(0f, -0.3f, 0f);
        }
    }

    @Inject(method = "submitFire", at = @At("RETURN"))
    private static void gravity$restore(PoseStack pose, SubmitNodeCollector collector,
                                        TextureAtlasSprite sprite, CallbackInfo info) {
        pose.popPose();
    }
}
