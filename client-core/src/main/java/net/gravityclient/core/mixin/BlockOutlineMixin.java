package net.gravityclient.core.mixin;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LevelRenderer.class)
public class BlockOutlineMixin {
    @ModifyVariable(method = "submitHitOutline", at = @At("HEAD"), argsOnly = true)
    private int gravity$outlineColour(int color) {
        if (!ClientCoreMod.enabled("Block Outline")) {
            return color;
        }
        String chosen = ClientCoreMod.getConfig().moduleOptions.text("Block Outline/colour", "#66FCF1");
        return ClientCoreConfig.parseColor(chosen, 100, 0x66FCF1);
    }

    @ModifyVariable(method = "submitHitOutline", at = @At("HEAD"), argsOnly = true)
    private float gravity$outlineWidth(float width) {
        return ClientCoreMod.enabled("Block Outline")
            ? ClientCoreMod.getConfig().moduleOptions.number("Block Outline/width", 3)
            : width;
    }
}
