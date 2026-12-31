package net.gravityclient.core.hud;

import net.gravityclient.core.config.ClientCoreConfig;
import net.gravityclient.core.feature.ToggleSprint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

/** Says when sprint or sneak is being held for you. */
public class ToggleSprintHudModule implements HudModule {
    @Override
    public String moduleName() {
        return "ToggleSprint/Sneak";
    }

    @Override
    public HudAnchor anchor() {
        return HudAnchor.TOP_LEFT;
    }

    @Override
    public void render(GuiGraphicsExtractor context, Minecraft client, ClientCoreConfig config, HudLayout layout) {
        List<String> lines = new ArrayList<>();
        if (ToggleSprint.sprinting() || layout.isEditing()) {
            lines.add("[Sprinting (Toggled)]");
        }
        if (ToggleSprint.sneaking()) {
            lines.add("[Sneaking (Toggled)]");
        }
        HudPainter.drawLines(context, client, lines, HudStyle.forModule(config, moduleName()), anchor(), layout);
    }
}
