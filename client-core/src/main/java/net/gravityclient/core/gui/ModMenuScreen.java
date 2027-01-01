package net.gravityclient.core.gui;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.gravityclient.core.feature.Zoom;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2fStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The click GUI: one card per feature, clicked to switch it on or off. */
public class ModMenuScreen extends Screen {
    private record Feature(String name, String label, Item icon, String description, boolean hasOptions) {}

    /** Names must match the launcher's Mod-Menu; only features that work are listed. */
    private static final List<Feature> FEATURES = List.of(
        new Feature("FPS Counter", "FPS Counter", Items.CLOCK, "Frame rate and its average", true),
        new Feature("CPS Counter", "CPS Counter", Items.IRON_SWORD, "Clicks per second", true),
        new Feature("Ping Display", "Ping Display", Items.ENDER_PEARL, "Your delay to the server", true),
        new Feature("Direction HUD", "Direction HUD", Items.COMPASS, "Facing and coordinates", true),
        new Feature("Keystrokes", "Keystrokes", null, "Shows the keys you press", false),
        new Feature("Armor Status", "Armor Status", Items.DIAMOND_CHESTPLATE, "Armour and tool durability", false),
        new Feature("ToggleSprint/Sneak", "ToggleSprint", Items.FEATHER, "Press once to keep sprinting", true),
        new Feature("Zoom", "Zoom", Items.SPYGLASS, "Hold C to zoom in", true),
        new Feature("Potion Effects", "Potion Effects", Items.POTION, "Active effects and time left", true),
        new Feature("Hitbox Display", "Hitboxes", Items.ARMOR_STAND, "Outlines around entities", false),
        new Feature("Fullbright", "Fullbright", Items.TORCH, "See in the dark", false),
        new Feature("Chat Filters", "Chat Filters", Items.PAPER, "Hide lines with chosen words", true),
        new Feature("Clock", "Clock", Items.DAYLIGHT_DETECTOR, "The time of day where you are", true),
        new Feature("Memory Usage", "Memory", Items.REDSTONE, "How full the game's memory is", true)
    );

    /** Zoomify, from the mod pack, owns zooming when it is installed. */
    private static boolean providedElsewhere(Feature feature) {
        return feature.name().equals("Zoom") && Zoom.providedByAnotherMod();
    }

    private static final int HEADER_HEIGHT = 24;
    private static final int SEARCH_HEIGHT = 22;
    private static final int FOOTER_HEIGHT = 26;
    private static final int CARD_HEIGHT = 70;
    private static final int SPACING = 6;

    private final ClientCoreConfig config = ClientCoreMod.getConfig();
    private String query = "";
    private int scroll = 0;
    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;

    public ModMenuScreen() {
        super(Component.literal("Gravity Client"));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(width - 16, 372);
        panelHeight = Math.min(height - 8, 228);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;

        EditBox search = new EditBox(font, left + panelWidth - 126, top + HEADER_HEIGHT + 3, 120, 16,
            Component.literal("Search"));
        search.setHint(Component.literal("Search..."));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            scroll = 0;
        });
        addRenderableWidget(search);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private List<Feature> visible() {
        String wanted = query.trim().toLowerCase(Locale.ROOT);
        List<Feature> matches = new ArrayList<>();
        for (Feature feature : FEATURES) {
            if (feature.name().toLowerCase(Locale.ROOT).contains(wanted)) {
                matches.add(feature);
            }
        }
        return matches;
    }

    private int columns() {
        return Math.max(1, (panelWidth - SPACING) / (84 + SPACING));
    }

    private int cardWidth() {
        return (panelWidth - SPACING * (columns() + 1)) / columns();
    }

    private int gridTop() {
        return top + HEADER_HEIGHT + SEARCH_HEIGHT;
    }

    private int gridHeight() {
        return panelHeight - HEADER_HEIGHT - SEARCH_HEIGHT - FOOTER_HEIGHT;
    }

    private int maxScroll() {
        int rows = (visible().size() + columns() - 1) / columns();
        return Math.max(0, rows * (CARD_HEIGHT + SPACING) - SPACING - gridHeight());
    }

    private int cardX(int index) {
        return left + SPACING + (index % columns()) * (cardWidth() + SPACING);
    }

    private int cardY(int index) {
        return gridTop() + (index / columns()) * (CARD_HEIGHT + SPACING) - scroll;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        // The panel goes first so the search box is drawn on top of it.
        Ui.panel(context, left, top, panelWidth, panelHeight, Ui.PANEL);
        context.fill(left, top + HEADER_HEIGHT - 1, left + panelWidth, top + HEADER_HEIGHT, Ui.ACCENT);
        super.extractRenderState(context);

        context.text(font, "GRAVITY", left + 8, top + 8, Ui.ACCENT);
        context.text(font, "CLIENT", left + 8 + font.width("GRAVITY "), top + 8, Ui.TEXT);
        Ui.button(context, font, "x", left + panelWidth - 20, top + 4, 16, 16, Ui.BUTTON, Ui.OFF_HOVER);

        long on = FEATURES.stream().filter(feature -> config.isModEnabled(feature.name())).count();
        context.text(font, on + " of " + FEATURES.size() + " enabled",
            left + 8, top + HEADER_HEIGHT + 7, Ui.MUTED);

        List<Feature> features = visible();
        scroll = Math.min(scroll, maxScroll());
        context.enableScissor(left, gridTop(), left + panelWidth, gridTop() + gridHeight());
        for (int i = 0; i < features.size(); i++) {
            drawCard(context, features.get(i), cardX(i), cardY(i), cardWidth());
        }
        context.disableScissor();
        if (maxScroll() > 0) {
            // A thin bar, so it is clear there are more cards below.
            int track = gridHeight();
            int thumb = Math.max(12, track * track / (track + maxScroll()));
            int y = gridTop() + (track - thumb) * scroll / maxScroll();
            context.fill(left + panelWidth - 3, y, left + panelWidth - 1, y + thumb, Ui.ACCENT);
        }
        if (features.isEmpty()) {
            context.centeredText(font, "Nothing matches \"" + query + "\"",
                left + panelWidth / 2, gridTop() + 30, Ui.MUTED);
        }

        int footerY = top + panelHeight - FOOTER_HEIGHT + 5;
        Ui.button(context, font, "Edit HUD Layout", left + SPACING, footerY, 110, 16,
            0xFF1C6F8C, 0xFF2489AC);
        context.text(font, "Right Shift closes",
            left + panelWidth - 8 - font.width("Right Shift closes"), footerY + 4, Ui.MUTED);
    }

    private void drawCard(GuiGraphicsExtractor context, Feature feature, int x, int y, int w) {
        boolean enabled = config.isModEnabled(feature.name());
        boolean hover = hoversGrid(context.mouseX(), context.mouseY())
            && Ui.inside(context.mouseX(), context.mouseY(), x, y, w, CARD_HEIGHT);

        Ui.panel(context, x, y, w, CARD_HEIGHT, hover ? Ui.ACCENT : Ui.BORDER);
        Ui.panel(context, x + 1, y + 1, w - 2, CARD_HEIGHT - 2, hover ? Ui.CARD_HOVER : Ui.CARD);

        drawIcon(context, feature, x + w / 2, y + 3);

        context.centeredText(font, feature.label(), x + w / 2, y + 29, Ui.TEXT);

        if (providedElsewhere(feature)) {
            Ui.button(context, font, "ZOOMIFY", x + 4, y + 54, w - 8, 13, Ui.BUTTON, Ui.BUTTON);
            if (hover) {
                context.setTooltipForNextFrame(font, Component.literal("Zooming is handled by Zoomify"),
                    context.mouseX(), context.mouseY());
            }
            return;
        }
        if (feature.hasOptions()) {
            Ui.button(context, font, "Options", x + 4, y + 40, w - 8, 12, Ui.BUTTON, Ui.BUTTON_HOVER);
        }
        Ui.button(context, font, enabled ? "ENABLED" : "DISABLED", x + 4, y + 54, w - 8, 13,
            enabled ? Ui.ON : Ui.OFF, enabled ? Ui.ON_HOVER : Ui.OFF_HOVER);

        if (hover && !feature.hasOptions() && context.mouseY() < y + 54) {
            context.setTooltipForNextFrame(font, Component.literal(feature.description()),
                context.mouseX(), context.mouseY());
        }
    }

    /** The item icon at 1.5 times size, or four little keys for Keystrokes. */
    private void drawIcon(GuiGraphicsExtractor context, Feature feature, int centerX, int y) {
        if (feature.icon() == null) {
            Ui.panel(context, centerX - 4, y + 2, 9, 9, Ui.TEXT);
            for (int key = -1; key <= 1; key++) {
                Ui.panel(context, centerX - 4 + key * 11, y + 13, 9, 9, Ui.TEXT);
            }
            return;
        }
        Matrix3x2fStack pose = context.pose();
        pose.pushMatrix();
        pose.translate(centerX - 12, y);
        pose.scale(1.5f, 1.5f);
        context.item(new ItemStack(feature.icon()), 0, 0);
        pose.popMatrix();
    }

    private boolean hoversGrid(double x, double y) {
        return Ui.inside(x, y, left, gridTop(), panelWidth, gridHeight());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x();
        double y = event.y();
        if (event.button() == 0 || event.button() == 1) {
            if (Ui.inside(x, y, left + panelWidth - 20, top + 4, 16, 16)) {
                Ui.clickSound();
                onClose();
                return true;
            }
            if (Ui.inside(x, y, left + SPACING, top + panelHeight - FOOTER_HEIGHT + 5, 110, 16)) {
                Ui.clickSound();
                minecraft.gui.setScreen(new HudEditorScreen(this));
                return true;
            }
            if (hoversGrid(x, y) && clickCard(x, y)) {
                Ui.clickSound();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean clickCard(double px, double py) {
        List<Feature> features = visible();
        for (int i = 0; i < features.size(); i++) {
            Feature feature = features.get(i);
            int x = cardX(i);
            int y = cardY(i);
            if (!Ui.inside(px, py, x, y, cardWidth(), CARD_HEIGHT)) {
                continue;
            }
            if (providedElsewhere(feature)) {
                return false;
            }
            if (feature.hasOptions() && Ui.inside(px, py, x + 4, y + 40, cardWidth() - 8, 12)) {
                minecraft.gui.setScreen(feature.name().equals("FPS Counter")
                    ? new FpsOptionsScreen(this)
                    : feature.name().equals("Chat Filters")
                        ? new ChatFilterScreen(this)
                        : new ModuleOptionsScreen(this, feature.name()));
            } else {
                config.setModEnabled(feature.name(), !config.isModEnabled(feature.name()));
                config.saveFromGame();
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.round(vertical * 20)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (ClientCoreMod.settingsKey().matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }
}
