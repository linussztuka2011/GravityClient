package net.gravityclient.core.feature;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.Minecraft;

import java.util.Map;

/** Everything the player has bound to a key: feature toggles, the stopwatch and chat macros. */
public final class Keybinds {
    public static final int MACROS = 4;

    private Keybinds() {}

    public static void pressed(int key) {
        ClientCoreConfig config = ClientCoreMod.getConfig();
        Minecraft client = Minecraft.getInstance();
        // Typing in chat or a menu must not trigger anything.
        if (config == null || client.gui.screen() != null) {
            return;
        }
        ClientCoreConfig.ModuleOptions options = config.moduleOptions;
        for (Map.Entry<String, Integer> bind : options.keybinds.entrySet()) {
            if (bind.getValue() == key) {
                config.setModEnabled(bind.getKey(), !config.isModEnabled(bind.getKey()));
                config.saveFromGame();
            }
        }
        if (config.isModEnabled("Stopwatch")) {
            if (key == options.number("Stopwatch/start", -1)) {
                Stopwatch.startStop();
            }
            if (key == options.number("Stopwatch/reset", -1)) {
                Stopwatch.reset();
            }
        }
        if (config.isModEnabled("Chat Macros") && client.player != null) {
            for (int i = 0; i < MACROS; i++) {
                String text = options.text("Chat Macros/text" + i, "").trim();
                if (key != options.number("Chat Macros/key" + i, -1) || text.isEmpty()) {
                    continue;
                }
                if (text.startsWith("/")) {
                    client.player.connection.sendCommand(text.substring(1));
                } else {
                    client.player.connection.sendChat(text);
                }
            }
        }
    }
}
