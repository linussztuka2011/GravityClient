package net.gravityclient.core.gui;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** A short list of words the player edits, such as chat or item filters. */
public class WordListScreen extends Screen {
    private static final int WIDTH = 220;
    private static final int HEIGHT = 200;
    private static final int ROW = 16;
    private static final int MAX_WORDS = 7;

    private final Screen parent;
    private final List<String> words;
    private final String hint;
    private final ClientCoreConfig config = ClientCoreMod.getConfig();
    private EditBox input;
    private int left;
    private int top;

    public WordListScreen(Screen parent, String title, String hint, List<String> words) {
        super(Component.literal(title));
        this.parent = parent;
        this.hint = hint;
        this.words = words;
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        input = new EditBox(font, left + 10, top + 28, WIDTH - 70, 16, Component.literal("Word"));
        input.setHint(Component.literal(hint));
        input.setMaxLength(32);
        addRenderableWidget(input);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private List<String> words() {
        return words;
    }

    private void add() {
        String word = input.getValue().trim();
        if (word.isEmpty() || words().size() >= MAX_WORDS || words().contains(word)) {
            return;
        }
        words().add(word);
        input.setValue("");
        config.saveFromGame();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        Ui.panel(context, left, top, WIDTH, HEIGHT, Ui.PANEL);
        context.fill(left, top + 21, left + WIDTH, top + 22, Ui.ACCENT);
        super.extractRenderState(context);
        context.centeredText(font, title, width / 2, top + 7, Ui.ACCENT);
        Ui.button(context, font, "Add", left + WIDTH - 54, top + 28, 44, 16, Ui.ON, Ui.ON_HOVER);

        if (words().isEmpty()) {
            context.centeredText(font, "Nothing is hidden yet", width / 2, top + 56, Ui.MUTED);
        }
        for (int i = 0; i < words().size(); i++) {
            int y = top + 50 + i * ROW;
            context.text(font, words().get(i), left + 12, y + 3, Ui.TEXT);
            Ui.button(context, font, "x", left + WIDTH - 24, y, 14, 14, Ui.BUTTON, Ui.OFF_HOVER);
        }
        Ui.button(context, font, "Done", left + WIDTH / 2 - 40, top + HEIGHT - 26, 80, 18,
            Ui.BUTTON, Ui.BUTTON_HOVER);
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
        if (Ui.inside(x, y, left + WIDTH - 54, top + 28, 44, 16)) {
            Ui.clickSound();
            add();
            return true;
        }
        for (int i = 0; i < words().size(); i++) {
            if (Ui.inside(x, y, left + WIDTH - 24, top + 50 + i * ROW, 14, 14)) {
                Ui.clickSound();
                words().remove(i);
                config.saveFromGame();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (input.isFocused() && event.isConfirmation()) {
            add();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
