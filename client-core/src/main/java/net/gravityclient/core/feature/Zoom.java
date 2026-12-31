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

    /** How much to divide the field of view by right now; 1 when not zooming. */
    public static float factor() {
        ClientCoreConfig config = ClientCoreMod.getConfig();
        if (key == null || !key.isDown() || config == null || !config.isModEnabled("Zoom")) {
            return 1f;
        }
        return config.moduleOptions.zoomFactor;
    }
}
