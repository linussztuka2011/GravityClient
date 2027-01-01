package net.gravityclient.core.hud;

import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A strip across the top showing which way you are looking. */
public class CompassBarModule implements HudModule {
    private static final int WIDTH = 160;
    private static final int HEIGHT = 14;
    /** Degrees visible from one end to the other. */
    private static final int SPAN = 120;
    private static final String[] NAMES = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    @Override
    public String moduleName() {
        return "Compass Bar";
    }

    @Override
    public HudAnchor anchor() {
        return HudAnchor.TOP_CENTER;
    }

    @Override
    public void render(GuiGraphicsExtractor context, Minecraft client, ClientCoreConfig config, HudLayout layout) {
        if (client.player == null) {
            return;
        }
        HudStyle style = HudStyle.forModule(config, moduleName());
        HudLayout.Box box = layout.place(anchor(), WIDTH, HEIGHT,
            client.getWindow().getGuiScaledWidth(), client.getWindow().getGuiScaledHeight());
        if (style.showBackground) {
            context.fill(box.x(), box.y(), box.x() + WIDTH, box.y() + HEIGHT, style.backgroundColor);
        }
        float yaw = client.player.getYRot();
        int middle = box.x() + WIDTH / 2;
        for (int i = 0; i < NAMES.length; i++) {
            // How far this direction is from where the player looks, -180 to 180.
            float offset = ((i * 45 - yaw) % 360 + 540) % 360 - 180;
            if (Math.abs(offset) < SPAN / 2f - 5) {
                context.centeredText(client.font, NAMES[i], middle + Math.round(offset * WIDTH / SPAN),
                    box.y() + 3, style.textColor);
            }
        }
        context.fill(middle, box.y(), middle + 1, box.y() + 2, 0xFF66FCF1);
        context.fill(middle, box.y() + HEIGHT - 2, middle + 1, box.y() + HEIGHT, 0xFF66FCF1);
    }
}
