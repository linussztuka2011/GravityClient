package net.gravityclient.core.hud;

import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;

import java.util.Collections;

/** Shows the player's own latency to the current server. */
public class PingHudModule implements HudModule {
    @Override
    public String moduleName() {
        return "Ping Display";
    }

    @Override
    public HudAnchor anchor() {
        return HudAnchor.TOP_RIGHT;
    }

    @Override
    public void render(GuiGraphicsExtractor context, Minecraft client, ClientCoreConfig config, HudLayout layout) {
        if (client.player == null || client.getConnection() == null) {
            return;
        }

        PlayerInfo entry = client.getConnection().getPlayerInfo(client.player.getUUID());
        if (entry == null && !layout.isEditing()) {
            return; // Singleplayer, or the list has not synced yet.
        }

        HudPainter.drawLines(
            context,
            client,
            Collections.singletonList("Ping: " + (entry == null ? 0 : entry.getLatency()) + " ms"),
            HudStyle.forModule(config, moduleName()),
            anchor(),
            layout
        );
    }
}
