package net.gravityclient.core.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.gravityclient.core.feature.Keybinds;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    private void gravity$keybinds(long window, int action, KeyEvent event, CallbackInfo info) {
        if (action == InputConstants.PRESS) {
            Keybinds.pressed(event.key());
        }
    }
}
