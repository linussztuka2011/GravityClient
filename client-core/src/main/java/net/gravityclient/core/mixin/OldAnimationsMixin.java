package net.gravityclient.core.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Old Animations: as in 1.7, the hand still swings while you eat or drink and
 * hold attack. Only the drawing changes; nothing extra is sent to the server.
 */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class OldAnimationsMixin {
    private static final int SWING_MS = 300;

    @Shadow
    private void applyItemArmAttackTransform(PoseStack pose, HumanoidArm arm, float attack) {}

    @Inject(method = "applyEatTransform", at = @At("TAIL"))
    private void gravity$swingWhileEating(CallbackInfo info,
                                          @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) PoseStack pose,
                                          @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) HumanoidArm arm) {
        if (ClientCoreMod.enabled("Old Animations") && Minecraft.getInstance().options.keyAttack.isDown()) {
            applyItemArmAttackTransform(pose, arm, System.currentTimeMillis() % SWING_MS / (float) SWING_MS);
        }
    }
}
