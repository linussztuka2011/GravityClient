package net.gravityclient.core.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.gravityclient.core.ClientCoreMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(at = @At("TAIL"), method = "extractRenderState")
    private void renderGravityBranding(GuiGraphicsExtractor context, CallbackInfo ci) {
        // Only draw if enabled in our synchronized preset configurations
        if (ClientCoreMod.getConfig() != null && ClientCoreMod.getConfig().enableBranding) {
            String text = "GravityClient v2.0.0 (Synced)";
            // Electric cyan, opaque. The alpha byte is not optional: the game
            // skips the draw entirely when a colour's alpha is zero.
            context.text(this.font, text, 6, 6, 0xFF66FCF1);
        }
    }
}
