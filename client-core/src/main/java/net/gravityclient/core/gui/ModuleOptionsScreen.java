package net.gravityclient.core.gui;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Options for one module: its switches, plus text styling if it draws text. */
public class ModuleOptionsScreen extends Screen {
    private static final int WIDTH = 240;
    private static final int ROW = 22;
    private static final int CONTROL_X = 90;

    private final Screen parent;
    private final String module;
    private final ClientCoreConfig config = ClientCoreMod.getConfig();
    private int left;
    private int top;

    public ModuleOptionsScreen(Screen parent, String module) {
        super(Component.literal(module.equals("ToggleSprint/Sneak") ? "ToggleSprint Options" : module + " Options"));
        this.parent = parent;
        this.module = module;
    }

    private boolean isZoom() {
        return module.equals("Zoom");
    }

    /** ToggleSprint has two switches above the styling rows. */
    private int styleRow() {
        return module.equals("ToggleSprint/Sneak") ? 2 : 0;
    }

    private int panelHeight() {
        int rows = isZoom() ? 1 : styleRow() + 2;
        return 28 + rows * ROW + 30;
    }

    private int rowY(int row) {
        return top + 28 + row * ROW;
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - panelHeight()) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        Ui.panel(context, left, top, WIDTH, panelHeight(), Ui.PANEL);
        context.fill(left, top + 21, left + WIDTH, top + 22, Ui.ACCENT);
        context.centeredText(font, title, width / 2, top + 7, Ui.ACCENT);

        if (isZoom()) {
            context.text(font, "Strength", left + 10, rowY(0) + 3, Ui.TEXT);
            Ui.button(context, font, "-", left + CONTROL_X, rowY(0), 14, 14, Ui.BUTTON, Ui.BUTTON_HOVER);
            context.centeredText(font, config.moduleOptions.zoomFactor + "x", left + 128, rowY(0) + 3, Ui.TEXT);
            Ui.button(context, font, "+", left + 152, rowY(0), 14, 14, Ui.BUTTON, Ui.BUTTON_HOVER);
        } else {
            if (styleRow() > 0) {
                toggle(context, "Toggle sprint", 0, config.moduleOptions.toggleSprint);
                toggle(context, "Toggle sneak", 1, config.moduleOptions.toggleSneak);
            }
            ClientCoreConfig.TextStyle style = config.moduleOptions.style(module);
            context.text(font, "Text colour", left + 10, rowY(styleRow()) + 3, Ui.TEXT);
            for (int i = 0; i < Ui.TEXT_COLORS.length; i++) {
                int x = left + CONTROL_X + i * 18;
                boolean selected = Ui.TEXT_COLORS[i].equalsIgnoreCase(style.color);
                Ui.panel(context, x, rowY(styleRow()), 14, 14, selected ? Ui.ACCENT : Ui.BORDER);
                context.fill(x + 2, rowY(styleRow()) + 2, x + 12, rowY(styleRow()) + 12,
                    ClientCoreConfig.parseColor(Ui.TEXT_COLORS[i], 100, 0xFFFFFF));
            }
            toggle(context, "Background", styleRow() + 1, style.background);
        }
        Ui.button(context, font, "Done", left + WIDTH / 2 - 40, top + panelHeight() - 26, 80, 18,
            Ui.BUTTON, Ui.BUTTON_HOVER);
    }

    private void toggle(GuiGraphicsExtractor context, String label, int row, boolean on) {
        context.text(font, label, left + 10, rowY(row) + 3, Ui.TEXT);
        Ui.button(context, font, on ? "ON" : "OFF", left + CONTROL_X, rowY(row), 50, 14,
            on ? Ui.ON : Ui.OFF, on ? Ui.ON_HOVER : Ui.OFF_HOVER);
    }

    private boolean onToggle(double x, double y, int row) {
        return Ui.inside(x, y, left + CONTROL_X, rowY(row), 50, 14);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x();
        double y = event.y();
        if (Ui.inside(x, y, left + WIDTH / 2 - 40, top + panelHeight() - 26, 80, 18)) {
            Ui.clickSound();
            onClose();
            return true;
        }
        if (click(x, y)) {
            Ui.clickSound();
            config.saveFromGame();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean click(double x, double y) {
        ClientCoreConfig.ModuleOptions options = config.moduleOptions;
        if (isZoom()) {
            int step = Ui.inside(x, y, left + CONTROL_X, rowY(0), 14, 14) ? -1
                : Ui.inside(x, y, left + 152, rowY(0), 14, 14) ? 1 : 0;
            options.zoomFactor = Math.max(2, Math.min(10, options.zoomFactor + step));
            return step != 0;
        }
        if (styleRow() > 0 && onToggle(x, y, 0)) {
            options.toggleSprint = !options.toggleSprint;
            return true;
        }
        if (styleRow() > 0 && onToggle(x, y, 1)) {
            options.toggleSneak = !options.toggleSneak;
            return true;
        }
        ClientCoreConfig.TextStyle style = options.style(module);
        for (int i = 0; i < Ui.TEXT_COLORS.length; i++) {
            if (Ui.inside(x, y, left + CONTROL_X + i * 18, rowY(styleRow()), 14, 14)) {
                style.color = Ui.TEXT_COLORS[i];
                return true;
            }
        }
        if (onToggle(x, y, styleRow() + 1)) {
            style.background = !style.background;
            return true;
        }
        return false;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
