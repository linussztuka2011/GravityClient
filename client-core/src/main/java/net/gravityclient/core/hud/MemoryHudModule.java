package net.gravityclient.core.hud;

import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Collections;
import java.util.Locale;

/** How much of the memory the game may use is in use. */
public class MemoryHudModule implements HudModule {
    private static final double GIB = 1024.0 * 1024.0 * 1024.0;

    @Override
    public String moduleName() {
        return "Memory Usage";
    }

    @Override
    public HudAnchor anchor() {
        return HudAnchor.TOP_RIGHT;
    }

    @Override
    public void render(GuiGraphicsExtractor context, Minecraft client, ClientCoreConfig config, HudLayout layout) {
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        long max = runtime.maxMemory();
        String text = String.format(Locale.ROOT, "Memory: %d%% (%.1f / %.1f GB)",
            used * 100 / max, used / GIB, max / GIB);
        HudPainter.drawLines(context, client, Collections.singletonList(text),
            HudStyle.forModule(config, moduleName()), anchor(), layout);
    }
}
