package net.gravityclient.core.gui;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Appearance of the FPS counter; the same settings the launcher offers. */
public class FpsOptionsScreen extends Screen {
    private static final String[] TEXT_COLORS = {
        "#FFFFFF", "#66FCF1", "#55FF55", "#FFFF55", "#FFAA00", "#FF5555", "#FF55FF", "#5599FF"
    };
    private static final int WIDTH = 240;
    private static final int HEIGHT = 172;
    private static final int ROW = 22;

    private final Screen parent;
    private final ClientCoreConfig config = ClientCoreMod.getConfig();
    private int left;
    private int top;

    public FpsOptionsScreen(Screen parent) {
        super(Component.literal("FPS Counter Options"));
        this.parent = parent;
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

    private int rowY(int row) {
        return top + 28 + row * ROW;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        Ui.panel(context, left, top, WIDTH, HEIGHT, Ui.PANEL);
        context.fill(left, top + 21, left + WIDTH, top + 22, Ui.ACCENT);
        context.centeredText(font, title, width / 2, top + 7, Ui.ACCENT);

        ClientCoreConfig.FpsSettings fps = config.fps;
        label(context, 0, "Text colour");
        for (int i = 0; i < TEXT_COLORS.length; i++) {
            int x = left + 90 + i * 18;
            boolean selected = TEXT_COLORS[i].equalsIgnoreCase(fps.textColor) && fps.useCustomTextColor;
            Ui.panel(context, x, rowY(0), 14, 14, selected ? Ui.ACCENT : Ui.BORDER);
            context.fill(x + 2, rowY(0) + 2, x + 12, rowY(0) + 12,
                ClientCoreConfig.parseColor(TEXT_COLORS[i], 100, 0xFFFFFF));
        }
        label(context, 1, "Background");
        toggle(context, 1, fps.showBackground);
        label(context, 2, "Opacity");
        stepper(context, 2, fps.backgroundOpacity + "%");
        label(context, 3, "Size");
        stepper(context, 3, fps.fontSize + " px");
        label(context, 4, "Show average");
        toggle(context, 4, fps.showAverage);

        Ui.button(context, font, "Done", left + WIDTH / 2 - 40, top + HEIGHT - 26, 80, 18,
            Ui.BUTTON, Ui.BUTTON_HOVER);
    }

    private void label(GuiGraphicsExtractor context, int row, String text) {
        context.text(font, text, left + 10, rowY(row) + 3, Ui.TEXT);
    }

    private void toggle(GuiGraphicsExtractor context, int row, boolean on) {
        Ui.button(context, font, on ? "ON" : "OFF", left + 90, rowY(row), 50, 14,
            on ? Ui.ON : Ui.OFF, on ? Ui.ON_HOVER : Ui.OFF_HOVER);
    }

    private void stepper(GuiGraphicsExtractor context, int row, String value) {
        Ui.button(context, font, "-", left + 90, rowY(row), 14, 14, Ui.BUTTON, Ui.BUTTON_HOVER);
        context.centeredText(font, value, left + 128, rowY(row) + 3, Ui.TEXT);
        Ui.button(context, font, "+", left + 152, rowY(row), 14, 14, Ui.BUTTON, Ui.BUTTON_HOVER);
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

        ClientCoreConfig.FpsSettings fps = config.fps;
        boolean changed = false;
        for (int i = 0; i < TEXT_COLORS.length; i++) {
            if (Ui.inside(x, y, left + 90 + i * 18, rowY(0), 14, 14)) {
                fps.textColor = TEXT_COLORS[i];
                fps.useCustomTextColor = true;
                changed = true;
            }
        }
        if (Ui.inside(x, y, left + 90, rowY(1), 50, 14)) {
            fps.showBackground = !fps.showBackground;
            changed = true;
        }
        int opacityStep = step(x, y, 2);
        if (opacityStep != 0) {
            fps.backgroundOpacity = Math.max(0, Math.min(100, fps.backgroundOpacity + opacityStep * 10));
            changed = true;
        }
        int sizeStep = step(x, y, 3);
        if (sizeStep != 0) {
            fps.fontSize = Math.max(6, Math.min(48, fps.fontSize + sizeStep));
            changed = true;
        }
        if (Ui.inside(x, y, left + 90, rowY(4), 50, 14)) {
            fps.showAverage = !fps.showAverage;
            changed = true;
        }

        if (changed) {
            Ui.clickSound();
            config.saveFromGame();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private int step(double x, double y, int row) {
        if (Ui.inside(x, y, left + 90, rowY(row), 14, 14)) {
            return -1;
        }
        return Ui.inside(x, y, left + 152, rowY(row), 14, 14) ? 1 : 0;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
