package net.gravityclient.core.feature;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.Minecraft;

import java.util.Map;

/** Switches a feature on or off when its key is pressed during play. */
public final class Keybinds {
    private Keybinds() {}

    public static void pressed(int key) {
        ClientCoreConfig config = ClientCoreMod.getConfig();
        // Typing in chat or a menu must not flip features.
        if (config == null || Minecraft.getInstance().gui.screen() != null) {
            return;
        }
        for (Map.Entry<String, Integer> bind : config.moduleOptions.keybinds.entrySet()) {
            if (bind.getValue() == key) {
                config.setModEnabled(bind.getKey(), !config.isModEnabled(bind.getKey()));
                config.saveFromGame();
            }
        }
    }
}
