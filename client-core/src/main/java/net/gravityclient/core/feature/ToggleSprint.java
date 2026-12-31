package net.gravityclient.core.feature;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Press sprint (or sneak) once to hold it, press again to let go.
 *
 * Holding is done by keeping the game's own key binding down, so servers see
 * ordinary sprinting. Where the player already uses Minecraft's built-in toggle
 * option for a key, that key is left alone.
 */
public final class ToggleSprint {
    private static final Held SPRINT = new Held();
    private static final Held SNEAK = new Held();

    private ToggleSprint() {}

    private static final class Held {
        private boolean on;

        void tick(KeyMapping key, boolean wanted, boolean canPress) {
            if (!wanted) {
                while (key.consumeClick()) {
                    // Presses made while off must not count later.
                }
                if (on) {
                    on = false;
                    key.setDown(false);
                }
                return;
            }
            while (key.consumeClick()) {
                on = !on;
                if (!on) {
                    key.setDown(false);
                }
            }
            if (on && canPress) {
                key.setDown(true);
            }
        }
    }

    public static void tick(Minecraft client) {
        ClientCoreConfig config = ClientCoreMod.getConfig();
        if (client.player == null || config == null) {
            SPRINT.on = false;
            SNEAK.on = false;
            return;
        }
        boolean enabled = config.isModEnabled("ToggleSprint/Sneak");
        // Menus release every key; press again once they are closed.
        boolean canPress = client.gui.screen() == null;
        SPRINT.tick(client.options.keySprint,
            enabled && config.moduleOptions.toggleSprint && !client.options.toggleSprint().get(), canPress);
        SNEAK.tick(client.options.keyShift,
            enabled && config.moduleOptions.toggleSneak && !client.options.toggleCrouch().get(), canPress);
    }

    public static boolean sprinting() {
        return SPRINT.on;
    }

    public static boolean sneaking() {
        return SNEAK.on;
    }
}
