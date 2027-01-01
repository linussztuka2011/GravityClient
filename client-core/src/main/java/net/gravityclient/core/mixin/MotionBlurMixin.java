package net.gravityclient.core.mixin;

import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Motion Blur: one more post effect that blends in the previous frame. */
@Mixin(GameRenderer.class)
public class MotionBlurMixin {
    @ModifyVariable(method = "preparePostEffects", at = @At("HEAD"), argsOnly = true)
    private List<Identifier> gravity$motionBlur(List<Identifier> effects) {
        if (Minecraft.getInstance().level == null || !ClientCoreMod.enabled("Motion Blur")) {
            return effects;
        }
        String strength = ClientCoreMod.getConfig().moduleOptions.text("Motion Blur/strength", "Medium");
        List<Identifier> withBlur = new ArrayList<>(effects);
        withBlur.add(Identifier.fromNamespaceAndPath(ClientCoreMod.MOD_ID,
            "motion_blur_" + strength.toLowerCase(Locale.ROOT)));
        return withBlur;
    }
}
