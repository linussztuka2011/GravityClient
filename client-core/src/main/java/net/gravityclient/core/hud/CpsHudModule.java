package net.gravityclient.core.hud;

import net.gravityclient.core.config.ClientCoreConfig;
import net.gravityclient.core.feature.ClickCounter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Collections;

/** Left and right clicks per second. */
public class CpsHudModule implements HudModule {
    @Override
    public String moduleName() {
        return "CPS Counter";
    }

    @Override
    public HudAnchor anchor() {
        return HudAnchor.TOP_LEFT;
    }

    @Override
    public void render(GuiGraphicsExtractor context, Minecraft client, ClientCoreConfig config, HudLayout layout) {
        String text = "CPS: " + ClickCounter.ATTACK.perSecond() + " | " + ClickCounter.USE.perSecond();
        HudPainter.drawLines(context, client, Collections.singletonList(text), HudStyle.forModule(config, moduleName()), anchor(), layout);
    }
}
