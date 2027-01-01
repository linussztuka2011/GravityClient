package net.gravityclient.core.feature;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.KeyMapping;

/** Hold a key to narrow the field of view. */
public final class Zoom {
    private static KeyMapping key;
    /** Zoom chosen with the wheel during this press, or 0 for the set strength. */
    private static float scrolled;

    private Zoom() {}

    /** Zoomify already binds C; two zooms at once would multiply. */
    public static boolean providedByAnotherMod() {
        return FabricLoader.getInstance().isModLoaded("zoomify");
    }

    public static void register(KeyMapping.Category category) {
        if (!providedByAnotherMod()) {
            key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.gravityclient.zoom", InputConstants.Type.KEYBOARD, InputConstants.KEY_C, category));
        }
    }

    public static KeyMapping key() {
        return key;
    }

    /** Changes the zoom with the wheel; true if the scroll was used for that. */
    public static boolean scroll(double amount) {
        ClientCoreConfig config = ClientCoreMod.getConfig();
        if (factor() == 1f || config.moduleOptions.text("Zoom/scroll", "true").equals("false")) {
            return false;
        }
        scrolled = (float) Math.max(2, Math.min(30, factor() * (amount > 0 ? 1.25 : 0.8)));
        return true;
    }

    /** How much to divide the field of view by right now; 1 when not zooming. */
    public static float factor() {
        ClientCoreConfig config = ClientCoreMod.getConfig();
        if (key == null || !key.isDown() || config == null || !config.isModEnabled("Zoom")) {
            scrolled = 0;
            return 1f;
        }
        return scrolled > 0 ? scrolled : config.moduleOptions.zoomFactor;
    }
}
