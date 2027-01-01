package net.gravityclient.core.mixin;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.feature.ChatTweaks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerTabOverlay.class)
public class TabListMixin {
    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
    private void gravity$hideName(PlayerInfo info, CallbackInfoReturnable<Component> result) {
        result.setReturnValue(ChatTweaks.hideName(result.getReturnValue()));
    }

    /** Tab Ping: the delay in milliseconds in place of the signal bars. */
    @Inject(method = "extractPingIcon", at = @At("HEAD"), cancellable = true)
    private void gravity$pingNumber(GuiGraphicsExtractor context, int width, int x, int y, PlayerInfo info,
                                    CallbackInfo callback) {
        if (!ClientCoreMod.enabled("Tab Ping")) {
            return;
        }
        int ping = info.getLatency();
        int color = ping < 80 ? 0xFF55FF55 : ping < 150 ? 0xFFFFFF55 : 0xFFFF5555;
        String text = String.valueOf(ping);
        context.text(Minecraft.getInstance().font, text,
            x + width - 1 - Minecraft.getInstance().font.width(text), y, color);
        callback.cancel();
    }
}
