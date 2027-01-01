package net.gravityclient.core.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.gravityclient.core.feature.Keybinds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** A few messages or commands, each with the key that sends it. */
public class MacroScreen extends Screen {
    private static final int WIDTH = 300;
    private static final int ROW = 22;

    private final Screen parent;
    private final ClientCoreConfig config = ClientCoreMod.getConfig();
    private int listening = -1;
    private int left;
    private int top;

    public MacroScreen(Screen parent) {
        super(Component.literal("Chat Macros"));
        this.parent = parent;
    }

    private int panelHeight() {
        return 28 + Keybinds.MACROS * ROW + 30;
    }

    private int rowY(int row) {
        return top + 28 + row * ROW;
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - panelHeight()) / 2;
        for (int i = 0; i < Keybinds.MACROS; i++) {
            String key = "Chat Macros/text" + i;
            EditBox box = new EditBox(font, left + 10, rowY(i), 200, 16, Component.literal("Message"));
            box.setHint(Component.literal("Message or /command"));
            box.setMaxLength(256);
            box.setValue(config.moduleOptions.text(key, ""));
            box.setResponder(value -> {
                config.moduleOptions.set(key, value);
                config.saveFromGame();
            });
            addRenderableWidget(box);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        Ui.panel(context, left, top, WIDTH, panelHeight(), Ui.PANEL);
        context.fill(left, top + 21, left + WIDTH, top + 22, Ui.ACCENT);
        super.extractRenderState(context);
        context.centeredText(font, title, width / 2, top + 7, Ui.ACCENT);
        for (int i = 0; i < Keybinds.MACROS; i++) {
            int code = config.moduleOptions.number("Chat Macros/key" + i, -1);
            String label = listening == i ? "Press..."
                : code < 0 ? "Set key" : InputConstants.Type.KEYBOARD.getOrCreate(code).getDisplayName().getString();
            Ui.button(context, font, label, left + 216, rowY(i), 74, 16,
                listening == i ? Ui.TAB : Ui.BUTTON, Ui.BUTTON_HOVER);
        }
        Ui.button(context, font, "Done", left + WIDTH / 2 - 40, top + panelHeight() - 26, 80, 18,
            Ui.BUTTON, Ui.BUTTON_HOVER);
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
        for (int i = 0; i < Keybinds.MACROS; i++) {
            if (Ui.inside(x, y, left + 216, rowY(i), 74, 16)) {
                Ui.clickSound();
                listening = i;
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
        if (!ClientCoreMod.settingsKey().matches(event)) {
            config.moduleOptions.set("Chat Macros/key" + listening, event.isEscape() ? -1 : event.key());
            config.saveFromGame();
        }
        listening = -1;
        return true;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
