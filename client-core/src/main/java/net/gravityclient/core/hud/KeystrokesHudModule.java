package net.gravityclient.core.hud;

import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.KeyMapping;

/**
 * Draws the classic WASD + mouse key display, reading live pressed state from
 * the player's own keybindings so remapped keys still light up correctly.
 */
public class KeystrokesHudModule implements HudModule {
    private static final int KEY = 20;
    private static final int GAP = 2;
    private static final int PRESSED_BG = 0xC0FFFFFF;
    private static final int IDLE_BG = 0x60000000;
    private static final int PRESSED_TEXT = 0xFF101010;
    private static final int IDLE_TEXT = 0xFFFFFFFF;

    @Override
    public String moduleName() {
        return "Keystrokes";
    }

    @Override
    public HudAnchor anchor() {
        return HudAnchor.BOTTOM_LEFT;
    }

    private void drawKey(GuiGraphicsExtractor context, Minecraft client, int x, int y, int w, String label, boolean pressed) {
        context.fill(x, y, x + w, y + KEY, pressed ? PRESSED_BG : IDLE_BG);
        int textWidth = client.font.width(label);
        context.text(
            client.font,
            label,
            x + (w - textWidth) / 2,
            y + (KEY - 8) / 2,
            pressed ? PRESSED_TEXT : IDLE_TEXT
        );
    }

    @Override
    public void render(GuiGraphicsExtractor context, Minecraft client, ClientCoreConfig config, HudLayout layout) {
        if (client.player == null || client.options == null || client.font == null || client.getWindow() == null) {
            return;
        }

        // Three rows: W / ASD / LMB-RMB, plus a space bar.
        int rowWidth = KEY * 3 + GAP * 2;
        int totalHeight = KEY * 4 + GAP * 3;

        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        int offset = layout.claim(anchor(), totalHeight);

        int left = anchor().isLeft() ? HudPainter.MARGIN : screenWidth - HudPainter.MARGIN - rowWidth;
        int top = anchor().isTop()
            ? HudPainter.MARGIN + offset
            : screenHeight - HudPainter.MARGIN - totalHeight - offset;

        KeyMapping forward = client.options.keyUp;
        KeyMapping back = client.options.keyDown;
        KeyMapping leftKey = client.options.keyLeft;
        KeyMapping rightKey = client.options.keyRight;
        KeyMapping jump = client.options.keyJump;
        KeyMapping attack = client.options.keyAttack;
        KeyMapping use = client.options.keyUse;

        // Row 1: forward, centred.
        drawKey(context, client, left + KEY + GAP, top, KEY, "W", forward.isDown());

        // Row 2: strafe left, back, strafe right.
        int row2 = top + KEY + GAP;
        drawKey(context, client, left, row2, KEY, "A", leftKey.isDown());
        drawKey(context, client, left + KEY + GAP, row2, KEY, "S", back.isDown());
        drawKey(context, client, left + (KEY + GAP) * 2, row2, KEY, "D", rightKey.isDown());

        // Row 3: mouse buttons, each spanning half the block.
        int row3 = row2 + KEY + GAP;
        int halfWidth = (rowWidth - GAP) / 2;
        drawKey(context, client, left, row3, halfWidth, "LMB", attack.isDown());
        drawKey(context, client, left + halfWidth + GAP, row3, rowWidth - halfWidth - GAP, "RMB", use.isDown());

        // Row 4: jump, full width.
        drawKey(context, client, left, row3 + KEY + GAP, rowWidth, "____", jump.isDown());
    }
}
