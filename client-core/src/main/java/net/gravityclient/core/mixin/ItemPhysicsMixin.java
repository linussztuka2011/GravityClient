package net.gravityclient.core.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Item Physics: dropped items rest on the ground instead of bobbing and spinning. */
@Mixin(ItemEntityRenderer.class)
public class ItemPhysicsMixin {
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;"
        + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;"
        + "Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At("HEAD"), cancellable = true)
    private void gravity$rest(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                              CameraRenderState camera, CallbackInfo info) {
        if (!ClientCoreMod.enabled("Item Physics") || state.item.isEmpty()) {
            return;
        }
        AABB box = state.item.getModelBoundingBox();
        pose.pushPose();
        // Each stack keeps its own heading.
        float heading = (float) ((state.seed + state.bobOffset * 100) % (Math.PI * 2));
        if (box.getZsize() < 0.1) {
            // A flat item: tip it onto its face and centre it on the spot.
            pose.translate(0f, (float) box.getZsize() / 2 + 0.01f, 0f);
            pose.rotate(Axis.YP, heading);
            pose.rotate(Axis.XP, (float) (Math.PI / 2));
            pose.translate(0f, (float) -(box.minY + box.maxY) / 2, 0f);
        } else {
            // A block: sit it on the ground.
            pose.translate(0f, (float) -box.minY, 0f);
            pose.rotate(Axis.YP, heading);
        }
        ItemEntityRenderer.submitMultipleFromCount(pose, collector, state.lightCoords, state,
            RandomSource.create(), box);
        pose.popPose();
        info.cancel();
    }
}
