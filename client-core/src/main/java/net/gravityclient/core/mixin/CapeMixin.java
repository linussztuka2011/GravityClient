package net.gravityclient.core.mixin;

import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** GravityClient Cape: drawn on your own player, on your screen only. */
@Mixin(AvatarRenderer.class)
public class CapeMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;"
        + "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void gravity$cape(Avatar avatar, AvatarRenderState state, float partialTicks, CallbackInfo info) {
        if (avatar != Minecraft.getInstance().player || !ClientCoreMod.enabled("Cape")) {
            return;
        }
        PlayerSkin skin = state.skin;
        state.skin = new PlayerSkin(skin.body(),
            new ClientAsset.ResourceTexture(Identifier.fromNamespaceAndPath(ClientCoreMod.MOD_ID, "cape")),
            skin.elytra(), skin.model(), skin.secure());
        state.showCape = true;
    }
}
