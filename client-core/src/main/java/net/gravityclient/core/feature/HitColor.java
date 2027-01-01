package net.gravityclient.core.feature;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.gravityclient.core.mixin.GameRendererAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Tints the flash on a hurt mob. The game bakes the colour into a texture when
 * it creates it, so a change of colour means creating that texture again.
 */
public final class HitColor {
    public static final int VANILLA = 0xB2FF0000;
    private static int applied = -1;

    private HitColor() {}

    /** The colour the overlay texture should be built with. */
    public static int color() {
        ClientCoreConfig config = ClientCoreMod.getConfig();
        if (config == null || !config.isModEnabled("Hit Color")) {
            return VANILLA;
        }
        // The texture's alpha is how much of the mob shows through: lower is stronger.
        return ClientCoreConfig.parseColor(
            config.moduleOptions.text("Hit Color/colour", "#FF5555"),
            100 - config.moduleOptions.number("Hit Color/strength", 40), 0xFF0000);
    }

    public static void tick(Minecraft client) {
        int wanted = color();
        // The first texture was already built with the colour in force at start-up.
        if (applied == -1 && wanted == VANILLA) {
            applied = wanted;
        }
        if (wanted == applied) {
            return;
        }
        applied = wanted;
        GameRendererAccessor renderer = (GameRendererAccessor) client.gameRenderer;
        OverlayTexture old = client.gameRenderer.overlayTexture();
        renderer.gravity$setOverlayTexture(new OverlayTexture());
        old.close();
    }
}
