package net.gravityclient.core.mixin;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fullbright: light the world as full-strength white night vision would. */
@Mixin(LightmapRenderStateExtractor.class)
public class LightmapMixin {
    @Inject(method = "extract", at = @At("TAIL"))
    private void gravity$fullbright(LightmapRenderState state, float partialTicks, CallbackInfo info) {
        ClientCoreConfig config = ClientCoreMod.getConfig();
        if (state.needsUpdate && config != null && config.isModEnabled("Fullbright")) {
            state.nightVisionEffectIntensity = 1.0f;
            state.nightVisionColor = LightmapRenderStateExtractor.WHITE;
        }
    }
}
