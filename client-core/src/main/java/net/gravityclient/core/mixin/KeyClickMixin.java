package net.gravityclient.core.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.gravityclient.core.feature.ClickCounter;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Counts every press of the attack and use bindings, however they are mapped. */
@Mixin(KeyMapping.class)
public class KeyClickMixin {
    @Inject(method = "click", at = @At("HEAD"))
    private static void gravity$count(InputConstants.Key key, CallbackInfo info) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.options == null) {
            return;
        }
        if (client.options.keyAttack.saveString().equals(key.getName())) {
            ClickCounter.ATTACK.click();
        }
        if (client.options.keyUse.saveString().equals(key.getName())) {
            ClickCounter.USE.click();
        }
    }
}
