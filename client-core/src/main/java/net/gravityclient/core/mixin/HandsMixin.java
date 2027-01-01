package net.gravityclient.core.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Low Shield: hold the shield lower so it covers less of the view. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class HandsMixin {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void gravity$lowerShield(PlayerRenderState player, FirstPersonHandsAndItemsRenderState hands,
                                     float a, float b, InteractionHand hand, float c, ItemStack stack, float d,
                                     PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo info) {
        pose.pushPose();
        if (stack.is(Items.SHIELD) && ClientCoreMod.enabled("Low Shield")) {
            pose.translate(0f, -0.2f, 0f);
        }
    }

    @Inject(method = "submitArmWithItem", at = @At("RETURN"))
    private void gravity$restore(PlayerRenderState player, FirstPersonHandsAndItemsRenderState hands,
                                 float a, float b, InteractionHand hand, float c, ItemStack stack, float d,
                                 PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo info) {
        pose.popPose();
    }
}
