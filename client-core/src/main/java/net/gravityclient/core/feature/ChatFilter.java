package net.gravityclient.core.feature;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;

import java.util.Locale;

/** Hides chat and server lines that contain one of the player's filtered words. */
public final class ChatFilter {
    private ChatFilter() {}

    public static void register() {
        ClientReceiveMessageEvents.ALLOW_CHAT.register(
            (message, signed, sender, type, received) -> allows(message.getString()));
        // Action bar text is not chat, so it is always let through.
        ClientReceiveMessageEvents.ALLOW_GAME.register(
            (message, overlay) -> overlay || allows(message.getString()));
    }

    static boolean allows(String line) {
        ClientCoreConfig config = ClientCoreMod.getConfig();
        if (config == null || !config.isModEnabled("Chat Filters")) {
            return true;
        }
        String text = line.toLowerCase(Locale.ROOT);
        return config.moduleOptions.chatFilters.stream()
            .noneMatch(word -> text.contains(word.toLowerCase(Locale.ROOT)));
    }
}
