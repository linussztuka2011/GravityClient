package net.gravityclient.core.hud;

import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;
import java.util.function.Function;

/** A module that is just some lines of text. */
public record TextHudModule(String moduleName, HudAnchor anchor, String sample,
                            Function<Minecraft, List<String>> lines) implements HudModule {
    @Override
    public void render(GuiGraphicsExtractor context, Minecraft client, ClientCoreConfig config, HudLayout layout) {
        if (client.player == null || client.level == null) {
            return;
        }
        List<String> text = lines.apply(client);
        if (text.isEmpty() && layout.isEditing()) {
            // Something to drag while there is nothing to report.
            text = List.of(sample);
        }
        HudPainter.drawLines(context, client, text, HudStyle.forModule(config, moduleName), anchor, layout);
    }
}
