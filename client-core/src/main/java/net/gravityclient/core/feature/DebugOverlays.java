package net.gravityclient.core.feature;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.resources.ResourceKey;

/**
 * Keeps Minecraft's own hitbox and chunk border overlays on while their feature
 * is enabled. The game saves those switches, so the client remembers that it
 * flipped one and only undoes its own change, never one made with the debug keys.
 */
public final class DebugOverlays {
    private DebugOverlays() {}

    public static void tick(Minecraft client) {
        ClientCoreConfig config = ClientCoreMod.getConfig();
        if (config == null) {
            return;
        }
        ClientCoreConfig.ModuleOptions options = config.moduleOptions;
        boolean hitboxes = config.isModEnabled("Hitbox Display");
        boolean borders = config.isModEnabled("Chunk Borders");
        if (hitboxes != options.hitboxesShown) {
            show(client, DebugScreenEntries.ENTITY_HITBOXES, hitboxes);
            options.hitboxesShown = hitboxes;
            config.save();
        }
        if (borders != options.chunkBordersShown) {
            show(client, DebugScreenEntries.CHUNK_BORDERS, borders);
            options.chunkBordersShown = borders;
            config.save();
        }
    }

    private static void show(Minecraft client, ResourceKey<DebugScreenEntry> entry, boolean shown) {
        client.debugEntries.setStatus(entry,
            shown ? DebugScreenEntryStatus.ALWAYS_ON : DebugScreenEntryStatus.NEVER);
        client.debugEntries.save();
    }
}
