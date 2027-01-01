package net.gravityclient.core.mixin;

import net.gravityclient.core.feature.Zoom;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While zoomed, the wheel changes the zoom and not the held item. */
@Mixin(MouseHandler.class)
public class ScrollZoomMixin {
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void gravity$scrollZoom(long window, double horizontal, double vertical, CallbackInfo info) {
        if (Zoom.scroll(vertical)) {
            info.cancel();
        }
    }
}
