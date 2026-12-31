package net.gravityclient.core.feature;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;

/**
 * Keeps Minecraft's own hitbox outlines on while the module is enabled. The
 * game saves that switch, so the client remembers that it flipped it and only
 * undoes its own change, never one the player made with the debug keys.
 */
public final class Hitboxes {
    private Hitboxes() {}

    public static void tick(Minecraft client) {
        ClientCoreConfig config = ClientCoreMod.getConfig();
        if (config == null) {
            return;
        }
        boolean wanted = config.isModEnabled("Hitbox Display");
        if (wanted == config.moduleOptions.hitboxesShown) {
            return;
        }
        client.debugEntries.setStatus(DebugScreenEntries.ENTITY_HITBOXES,
            wanted ? DebugScreenEntryStatus.ALWAYS_ON : DebugScreenEntryStatus.NEVER);
        client.debugEntries.save();
        config.moduleOptions.hitboxesShown = wanted;
        config.save();
    }
}
