package net.gravityclient.core.gui;

import net.minecraft.client.KeyMapping;
import net.gravityclient.core.feature.Zoom;
import net.gravityclient.core.feature.Freelook;
import com.mojang.blaze3d.platform.InputConstants;
import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.gravityclient.core.menu.Feature;
import net.gravityclient.core.menu.Features;
import net.gravityclient.core.menu.Option;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** One feature's options, a row each, ending with its on/off key. */
public class ModuleOptionsScreen extends Screen {
    private static final int WIDTH = 250;
    private static final int ROW = 20;
    private static final int CONTROL_X = 100;

    private final Screen parent;
    private final Feature feature;
    private final ClientCoreConfig config = ClientCoreMod.getConfig();
    /** The row waiting for a key press, or -1. */
    private int listening = -1;
    private int left;
    private int top;

    public ModuleOptionsScreen(Screen parent, String name) {
        super(Component.literal(Features.byName(name).label() + " Options"));
        this.parent = parent;
        this.feature = Features.byName(name);
    }

    private List<Option> options() {
        return feature.options().apply(config);
    }

    private int panelHeight() {
        return 28 + (options().size() + 1) * ROW + 30;
    }

    private int rowY(int row) {
        return top + 28 + row * ROW;
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = Math.max(2, (height - panelHeight()) / 2);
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

        List<Option> options = options();
        for (int i = 0; i < options.size(); i++) {
            drawRow(context, options.get(i), i, rowY(i));
        }
        int keyRow = rowY(options.size());
        context.text(font, "On/off key", left + 10, keyRow + 3, Ui.TEXT);
        keyButton(context, options.size(), toggleKey(), keyRow);

        Ui.button(context, font, "Reset", left + WIDTH / 2 - 84, top + panelHeight() - 26, 80, 18,
            Ui.BUTTON, Ui.BUTTON_HOVER);
        Ui.button(context, font, "Done", left + WIDTH / 2 + 4, top + panelHeight() - 26, 80, 18,
            Ui.BUTTON, Ui.BUTTON_HOVER);
    }

    private int toggleKey() {
        return config.moduleOptions.keybinds.getOrDefault(feature.name(), -1);
    }

    private void keyButton(GuiGraphicsExtractor context, int row, int code, int y) {
        String label = listening == row ? "Press a key..."
            : code < 0 ? "None" : InputConstants.Type.KEYBOARD.getOrCreate(code).getDisplayName().getString();
        Ui.button(context, font, label, left + CONTROL_X, y, 90, 14,
            listening == row ? Ui.TAB : Ui.BUTTON, Ui.BUTTON_HOVER);
    }

    /** Puts this feature's settings back to how they started. Word lists and macros stay. */
    private void reset() {
        ClientCoreConfig.ModuleOptions options = config.moduleOptions;
        options.values.keySet().removeIf(key -> key.startsWith(feature.name() + "/")
            && !feature.name().equals("Chat Macros"));
        options.styles.remove(feature.name());
        options.keybinds.remove(feature.name());
        switch (feature.name()) {
            case "FPS Counter" -> config.fps = new ClientCoreConfig.FpsSettings();
            case "Zoom" -> options.zoomFactor = 4;
            case "ToggleSprint/Sneak" -> {
                options.toggleSprint = true;
                options.toggleSneak = false;
            }
            default -> { }
        }
        KeyMapping hold = switch (feature.name()) {
            case "Zoom" -> Zoom.key();
            case "Freelook" -> Freelook.key();
            default -> null;
        };
        if (hold != null) {
            Features.bind(hold, hold.getDefaultKey());
        }
    }

    private void drawRow(GuiGraphicsExtractor context, Option option, int row, int y) {
        context.text(font, option.label(), left + 10, y + 3, Ui.TEXT);
        int x = left + CONTROL_X;
        if (option instanceof Option.Toggle toggle) {
            boolean on = toggle.get().getAsBoolean();
            Ui.button(context, font, on ? "ON" : "OFF", x, y, 50, 14,
                on ? Ui.ON : Ui.OFF, on ? Ui.ON_HOVER : Ui.OFF_HOVER);
        } else if (option instanceof Option.Slider slider) {
            Ui.button(context, font, "-", x, y, 14, 14, Ui.BUTTON, Ui.BUTTON_HOVER);
            context.centeredText(font, slider.format().apply(slider.get().getAsInt()), x + 45, y + 3, Ui.TEXT);
            Ui.button(context, font, "+", x + 76, y, 14, 14, Ui.BUTTON, Ui.BUTTON_HOVER);
        } else if (option instanceof Option.Choice choice) {
            Ui.button(context, font, choice.get().get(), x, y, 90, 14, Ui.BUTTON, Ui.BUTTON_HOVER);
        } else if (option instanceof Option.Colour colour) {
            for (int i = 0; i < Ui.TEXT_COLORS.length; i++) {
                int swatch = x + i * 17;
                boolean selected = Ui.TEXT_COLORS[i].equalsIgnoreCase(colour.get().get());
                Ui.panel(context, swatch, y, 14, 14, selected ? Ui.ACCENT : Ui.BORDER);
                context.fill(swatch + 2, y + 2, swatch + 12, y + 12,
                    ClientCoreConfig.parseColor(Ui.TEXT_COLORS[i], 100, 0xFFFFFF));
            }
        } else if (option instanceof Option.Key key) {
            keyButton(context, row, key.get().getAsInt(), y);
        } else if (option instanceof Option.Action action) {
            Ui.button(context, font, action.button(), x, y, 90, 14, Ui.BUTTON, Ui.BUTTON_HOVER);
        }
    }

    /** Applies a click on one row; true if it changed or opened something. */
    private boolean clickRow(Option option, double px, double py, int y) {
        int x = left + CONTROL_X;
        if (option instanceof Option.Toggle toggle && Ui.inside(px, py, x, y, 50, 14)) {
            toggle.set().accept(!toggle.get().getAsBoolean());
            return true;
        }
        if (option instanceof Option.Slider slider) {
            int direction = Ui.inside(px, py, x, y, 14, 14) ? -1 : Ui.inside(px, py, x + 76, y, 14, 14) ? 1 : 0;
            int value = slider.get().getAsInt() + direction * slider.step();
            slider.set().accept(Math.max(slider.min(), Math.min(slider.max(), value)));
            return direction != 0;
        }
        if (option instanceof Option.Choice choice && Ui.inside(px, py, x, y, 90, 14)) {
            int next = (choice.choices().indexOf(choice.get().get()) + 1) % choice.choices().size();
            choice.set().accept(choice.choices().get(next));
            return true;
        }
        if (option instanceof Option.Colour colour) {
            for (int i = 0; i < Ui.TEXT_COLORS.length; i++) {
                if (Ui.inside(px, py, x + i * 17, y, 14, 14)) {
                    colour.set().accept(Ui.TEXT_COLORS[i]);
                    return true;
                }
            }
        }
        if (option instanceof Option.Action action && Ui.inside(px, py, x, y, 90, 14)) {
            action.run().run();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x();
        double y = event.y();
        if (Ui.inside(x, y, left + WIDTH / 2 + 4, top + panelHeight() - 26, 80, 18)) {
            Ui.clickSound();
            onClose();
            return true;
        }
        List<Option> options = options();
        if (Ui.inside(x, y, left + CONTROL_X, rowY(options.size()), 90, 14)) {
            Ui.clickSound();
            listening = listening == options.size() ? -1 : options.size();
            return true;
        }
        if (Ui.inside(x, y, left + WIDTH / 2 - 84, top + panelHeight() - 26, 80, 18)) {
            Ui.clickSound();
            reset();
            config.saveFromGame();
            return true;
        }
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i) instanceof Option.Key && Ui.inside(x, y, left + CONTROL_X, rowY(i), 90, 14)) {
                Ui.clickSound();
                listening = i;
                return true;
            }
        }
        for (int i = 0; i < options.size(); i++) {
            if (clickRow(options.get(i), x, y, rowY(i))) {
                Ui.clickSound();
                config.saveFromGame();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (listening < 0) {
            return super.keyPressed(event);
        }
        // Escape clears the key; the menu key stays the menu key.
        if (!ClientCoreMod.settingsKey().matches(event)) {
            int code = event.isEscape() ? -1 : event.key();
            List<Option> options = options();
            if (listening < options.size() && options.get(listening) instanceof Option.Key key) {
                key.set().accept(code);
            } else if (code < 0) {
                config.moduleOptions.keybinds.remove(feature.name());
            } else {
                config.moduleOptions.keybinds.put(feature.name(), code);
            }
        }
        listening = -1;
        config.saveFromGame();
        return true;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
