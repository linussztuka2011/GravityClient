package net.gravityclient.core.mixin;

import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Own Nametag: your name above your head in third person. */
@Mixin(LivingEntityRenderer.class)
public class OwnNametagMixin {
    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z",
        at = @At("HEAD"), cancellable = true)
    private void gravity$ownName(LivingEntity entity, double distance, CallbackInfoReturnable<Boolean> info) {
        Minecraft client = Minecraft.getInstance();
        // Not in menus, where the player is drawn as a preview.
        if (entity == client.player && client.gui.screen() == null && !client.gui.hud.isHidden()
                && !client.options.getCameraType().isFirstPerson() && ClientCoreMod.enabled("Own Nametag")) {
            info.setReturnValue(true);
        }
    }
}
