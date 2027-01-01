package net.gravityclient.core.mixin;

import net.gravityclient.core.feature.HitColor;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(OverlayTexture.class)
public class OverlayColorMixin {
    @ModifyConstant(method = "<init>", constant = @Constant(intValue = HitColor.VANILLA))
    private int gravity$hitColor(int vanilla) {
        return HitColor.color();
    }
}
