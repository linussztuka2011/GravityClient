package net.gravityclient.core.mixin;

import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.client.renderer.entity.state.TntRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;

/** TNT Timer: the seconds left on lit TNT, as a name tag. */
@Mixin(TntRenderer.class)
public class TntTimerMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/PrimedTnt;"
        + "Lnet/minecraft/client/renderer/entity/state/TntRenderState;F)V", at = @At("TAIL"))
    private void gravity$timer(PrimedTnt tnt, TntRenderState state, float partialTicks, CallbackInfo info) {
        if (ClientCoreMod.enabled("TNT Timer")) {
            state.nameTag = Component.literal(
                String.format(Locale.ROOT, "%.1f s", Math.max(0f, tnt.getFuse() - partialTicks) / 20f));
            state.nameTagAttachment = new Vec3(0, 1.0, 0);
        }
    }
}
