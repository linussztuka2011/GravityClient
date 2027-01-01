package net.gravityclient.core.hud;

import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;

/** The real time, for when the game hides the system clock. */
public class ClockHudModule implements HudModule {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public String moduleName() {
        return "Clock";
    }

    @Override
    public HudAnchor anchor() {
        return HudAnchor.TOP_RIGHT;
    }

    @Override
    public void render(GuiGraphicsExtractor context, Minecraft client, ClientCoreConfig config, HudLayout layout) {
        HudPainter.drawLines(context, client, Collections.singletonList(LocalTime.now().format(FORMAT)),
            HudStyle.forModule(config, moduleName()), anchor(), layout);
    }
}
