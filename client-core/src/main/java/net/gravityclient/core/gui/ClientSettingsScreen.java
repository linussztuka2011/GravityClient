package net.gravityclient.core.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;

import java.util.ArrayList;
import java.util.List;

public class ClientSettingsScreen extends Screen {
    /**
     * Since 1.21.6, GuiGraphicsExtractor.text returns without drawing anything when the
     * colour's alpha byte is zero, so a plain 0xRRGGBB literal is invisible
     * rather than opaque. Every colour below is built through opaque().
     */
    private static final int ALPHA_OPAQUE = 0xFF000000;
    private static final int TITLE_COLOR = 0x66FCF1;
    private static final int STATUS_COLOR = 0x4EAF0A;
    private static final int PRIMARY_COLOR = 0xFFFFFF;
    private static final int SECONDARY_COLOR = 0xC5C6C7;
    private static final int DETAIL_COLOR = 0x9AA4AE;
    private static final int MUTED_COLOR = 0x8B949E;

    private final Screen parent;
    private ClientCoreConfig config;

    public ClientSettingsScreen(Screen parent) {
        super(Component.literal("Gravity Client Settings"));
        this.parent = parent;
        this.config = ClientCoreMod.getConfig();
        if (this.config == null) {
            this.config = ClientCoreConfig.load();
        }
    }

    @Override
    protected void init() {
        super.init();

        int buttonWidth = 150;
        int buttonHeight = 20;
        int centerX = this.width / 2;

        // Pull in any changes the launcher wrote while the game was running.
        this.addRenderableWidget(Button.builder(Component.literal("Reload from Launcher"), button -> {
            this.config = ClientCoreMod.reloadConfig();
        }).bounds(centerX - buttonWidth - 5, this.height - 40, buttonWidth, buttonHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("Back"), button -> {
            this.onClose();
        }).bounds(centerX + 5, this.height - 40, buttonWidth, buttonHeight).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        // This only extracts the widgets; the game has already extracted the
        // background before calling it, so do not do that again.
        super.extractRenderState(context);

        int centerX = this.width / 2;
        context.centeredText(this.font, this.title, centerX, 12, opaque(TITLE_COLOR));
        context.centeredText(
            this.font,
            Component.literal("LAUNCHER SYNCHRONIZATION STATUS: ACTIVE"),
            centerX, 26, opaque(STATUS_COLOR)
        );

        ClientCoreConfig.FpsSettings fps = this.config.fps;
        // Compact enough that everything clears the footer in the default
        // 854x480 window at GUI scale 2, which is only 240 units tall.
        int y = 42;
        int spacing = 12;

        y = line(context, centerX, y, spacing, "Preset Theme: " + safeUpper(this.config.theme), PRIMARY_COLOR);
        y = line(context, centerX, y, spacing, "HUD Branding: " + onOff(this.config.enableBranding), SECONDARY_COLOR);
        y = line(context, centerX, y, spacing, "FPS Overlay: " + onOff(this.config.renderFpsOnHUD), SECONDARY_COLOR);
        y = line(context, centerX, y, spacing,
            "  Position: " + fps.position + "   Size: " + fps.fontSize + "px", DETAIL_COLOR);
        y = line(context, centerX, y, spacing,
            "  Text: " + fps.textColor + "   Background: " + fps.background
                + " @ " + fps.backgroundOpacity + "%", DETAIL_COLOR);
        y = line(context, centerX, y, spacing, "  Rolling Average: " + onOff(fps.showAverage), DETAIL_COLOR);
        y = line(context, centerX, y, spacing, "Debug Overlay: " + onOff(this.config.debugOverlay), SECONDARY_COLOR);

        int modCount = this.config.enabledMods == null ? 0 : this.config.enabledMods.size();
        y = line(context, centerX, y + 6, spacing, "Enabled launcher modules: " + modCount, PRIMARY_COLOR);
        if (modCount > 0) {
            for (String row : wrap(this.config.enabledMods, this.width - 20)) {
                y = line(context, centerX, y, spacing, row, MUTED_COLOR);
            }
        }

        context.centeredText(
            this.font,
            Component.literal("Change these in the GravityClient launcher, then press Reload."),
            centerX, this.height - 58, opaque(MUTED_COLOR)
        );
    }

    private int line(GuiGraphicsExtractor context, int centerX, int y, int spacing, String text, int color) {
        context.centeredText(this.font, Component.literal(text), centerX, y, opaque(color));
        return y + spacing;
    }

    /** Joins names into as many comma-separated rows as the width needs. */
    private List<String> wrap(List<String> names, int maxWidth) {
        List<String> rows = new ArrayList<>();
        String row = "";
        for (String name : names) {
            String longer = row.isEmpty() ? name : row + ", " + name;
            if (!row.isEmpty() && this.font.width(longer) > maxWidth) {
                rows.add(row + ",");
                row = name;
            } else {
                row = longer;
            }
        }
        if (!row.isEmpty()) {
            rows.add(row);
        }
        return rows;
    }

    /** Adds the alpha byte that the text renderer requires to draw anything at all. */
    private static int opaque(int rgb) {
        return ALPHA_OPAQUE | rgb;
    }

    private static String onOff(boolean value) {
        return value ? "ENABLED" : "DISABLED";
    }

    private static String safeUpper(String value) {
        return value == null ? "DEFAULT" : value.toUpperCase();
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
