package net.gravityclient.core.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;

/**
 * Colours and drawing shared by the client's screens. Every colour carries an
 * alpha byte: text with a zero alpha is not drawn at all.
 */
final class Ui {
    static final int ACCENT = 0xFF66FCF1;
    static final int PANEL = 0xEE0D1015;
    static final int HEADER = 0xFF12161D;
    static final int CARD = 0xF01A212B;
    static final int CARD_HOVER = 0xF0232D3A;
    static final int BORDER = 0xFF2C3846;
    static final int BUTTON = 0xFF2B3542;
    static final int BUTTON_HOVER = 0xFF3A4757;
    static final int TAB = 0xFF1C6F8C;
    static final int TAB_HOVER = 0xFF2489AC;
    static final int ON = 0xFF1F9D6B;
    static final int ON_HOVER = 0xFF27B67D;
    static final int OFF = 0xFF8C2F45;
    static final int OFF_HOVER = 0xFFA63A53;
    static final int TEXT = 0xFFFFFFFF;
    static final int MUTED = 0xFF8B949E;

    static final String[] TEXT_COLORS = {
        "#FFFFFF", "#66FCF1", "#55FF55", "#FFFF55", "#FFAA00", "#FF5555", "#FF55FF", "#5599FF"
    };

    private Ui() {}

    static boolean inside(double px, double py, int x, int y, int width, int height) {
        return px >= x && px < x + width && py >= y && py < y + height;
    }

    /** A filled rectangle with its corner pixels left out, which reads as rounded. */
    static void panel(GuiGraphicsExtractor context, int x, int y, int width, int height, int color) {
        context.fill(x + 1, y, x + width - 1, y + 1, color);
        context.fill(x, y + 1, x + width, y + height - 1, color);
        context.fill(x + 1, y + height - 1, x + width - 1, y + height, color);
    }

    static void button(GuiGraphicsExtractor context, Font font, String label,
                       int x, int y, int width, int height, int color, int hoverColor) {
        boolean hover = inside(context.mouseX(), context.mouseY(), x, y, width, height);
        panel(context, x, y, width, height, hover ? hoverColor : color);
        context.centeredText(font, label, x + width / 2, y + (height - 8) / 2, TEXT);
    }

    static void clickSound() {
        AbstractWidget.playButtonClickSound(Minecraft.getInstance().getSoundManager());
    }
}
