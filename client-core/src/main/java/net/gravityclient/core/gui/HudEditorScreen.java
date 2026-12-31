package net.gravityclient.core.gui;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.gravityclient.core.hud.HudLayout;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.Map;

/** Drag the HUD modules to where you want them. */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private final ClientCoreConfig config = ClientCoreMod.getConfig();
    private String dragged;
    private double grabX;
    private double grabY;
    private boolean moved;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("Edit HUD Layout"));
        this.parent = parent;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** No blur or dimming: the player is judging positions against the game. */
    @Override
    public void extractBackground(GuiGraphicsExtractor context) {
    }

    private int buttonY() {
        return height / 2 + 6;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        for (Map.Entry<String, HudLayout.Box> entry : ClientCoreMod.hudLayout().boxes().entrySet()) {
            HudLayout.Box box = entry.getValue();
            boolean active = entry.getKey().equals(dragged)
                || dragged == null && box.contains(context.mouseX(), context.mouseY());
            context.outline(box.x() - 1, box.y() - 1, box.width() + 2, box.height() + 2,
                active ? Ui.ACCENT : 0x80FFFFFF);
        }
        context.centeredText(font, "Drag a module to move it", width / 2, height / 2 - 14, Ui.TEXT);
        Ui.button(context, font, "Reset", width / 2 - 74, buttonY(), 70, 18, Ui.BUTTON, Ui.BUTTON_HOVER);
        Ui.button(context, font, "Done", width / 2 + 4, buttonY(), 70, 18, Ui.ON, Ui.ON_HOVER);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x();
        double y = event.y();
        for (Map.Entry<String, HudLayout.Box> entry : ClientCoreMod.hudLayout().boxes().entrySet()) {
            if (entry.getValue().contains(x, y)) {
                dragged = entry.getKey();
                grabX = x - entry.getValue().x();
                grabY = y - entry.getValue().y();
                return true;
            }
        }
        if (Ui.inside(x, y, width / 2 - 74, buttonY(), 70, 18)) {
            Ui.clickSound();
            config.hudPositions.clear();
            config.saveFromGame();
            return true;
        }
        if (Ui.inside(x, y, width / 2 + 4, buttonY(), 70, 18)) {
            Ui.clickSound();
            onClose();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        HudLayout.Box box = dragged == null ? null : ClientCoreMod.hudLayout().boxes().get(dragged);
        if (box == null) {
            return false;
        }
        config.hudPositions.put(dragged, new ClientCoreConfig.HudPosition(
            share(event.x() - grabX, width - box.width()),
            share(event.y() - grabY, height - box.height())));
        moved = true;
        return true;
    }

    private static float share(double position, int free) {
        return free <= 0 ? 0f : (float) Math.max(0, Math.min(1, position / free));
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragged = null;
        save();
        return true;
    }

    private void save() {
        if (moved) {
            config.saveFromGame();
            moved = false;
        }
    }

    @Override
    public void removed() {
        save();
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
