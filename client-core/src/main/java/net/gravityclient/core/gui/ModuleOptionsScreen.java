package net.gravityclient.core.gui;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Options for ToggleSprint and Zoom. */
public class ModuleOptionsScreen extends Screen {
    private static final int WIDTH = 220;
    private static final int HEIGHT = 110;

    private final Screen parent;
    private final boolean zoom;
    private final ClientCoreConfig config = ClientCoreMod.getConfig();
    private int left;
    private int top;

    public ModuleOptionsScreen(Screen parent, String feature) {
        super(Component.literal(feature.equals("Zoom") ? "Zoom Options" : "ToggleSprint Options"));
        this.parent = parent;
        this.zoom = feature.equals("Zoom");
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        Ui.panel(context, left, top, WIDTH, HEIGHT, Ui.PANEL);
        context.fill(left, top + 21, left + WIDTH, top + 22, Ui.ACCENT);
        context.centeredText(font, title, width / 2, top + 7, Ui.ACCENT);

        ClientCoreConfig.ModuleOptions options = config.moduleOptions;
        if (zoom) {
            context.text(font, "Strength", left + 10, top + 33, Ui.TEXT);
            Ui.button(context, font, "-", left + 110, top + 30, 14, 14, Ui.BUTTON, Ui.BUTTON_HOVER);
            context.centeredText(font, options.zoomFactor + "x", left + 148, top + 33, Ui.TEXT);
            Ui.button(context, font, "+", left + 172, top + 30, 14, 14, Ui.BUTTON, Ui.BUTTON_HOVER);
        } else {
            toggle(context, "Toggle sprint", top + 30, options.toggleSprint);
            toggle(context, "Toggle sneak", top + 52, options.toggleSneak);
        }
        Ui.button(context, font, "Done", left + WIDTH / 2 - 40, top + HEIGHT - 26, 80, 18,
            Ui.BUTTON, Ui.BUTTON_HOVER);
    }

    private void toggle(GuiGraphicsExtractor context, String label, int y, boolean on) {
        context.text(font, label, left + 10, y + 3, Ui.TEXT);
        Ui.button(context, font, on ? "ON" : "OFF", left + 110, y, 50, 14,
            on ? Ui.ON : Ui.OFF, on ? Ui.ON_HOVER : Ui.OFF_HOVER);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x();
        double y = event.y();
        if (Ui.inside(x, y, left + WIDTH / 2 - 40, top + HEIGHT - 26, 80, 18)) {
            Ui.clickSound();
            onClose();
            return true;
        }

        ClientCoreConfig.ModuleOptions options = config.moduleOptions;
        boolean changed = false;
        if (zoom) {
            int step = Ui.inside(x, y, left + 110, top + 30, 14, 14) ? -1
                : Ui.inside(x, y, left + 172, top + 30, 14, 14) ? 1 : 0;
            if (step != 0) {
                options.zoomFactor = Math.max(2, Math.min(10, options.zoomFactor + step));
                changed = true;
            }
        } else if (Ui.inside(x, y, left + 110, top + 30, 50, 14)) {
            options.toggleSprint = !options.toggleSprint;
            changed = true;
        } else if (Ui.inside(x, y, left + 110, top + 52, 50, 14)) {
            options.toggleSneak = !options.toggleSneak;
            changed = true;
        }
        if (changed) {
            Ui.clickSound();
            config.saveFromGame();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
