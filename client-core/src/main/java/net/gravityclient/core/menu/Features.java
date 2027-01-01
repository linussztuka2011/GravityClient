package net.gravityclient.core.menu;

import net.gravityclient.core.config.ClientCoreConfig;
import net.gravityclient.core.gui.ChatFilterScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static net.gravityclient.core.menu.Category.CHAT;
import static net.gravityclient.core.menu.Category.HUD;
import static net.gravityclient.core.menu.Category.UTILITY;
import static net.gravityclient.core.menu.Category.VISUAL;

/** Every feature the click GUI lists. */
public final class Features {
    private static final List<Feature> ALL = new ArrayList<>();

    static {
        add("FPS Counter", "FPS Counter", HUD, Items.CLOCK, "Frame rate and its average", Features::fpsOptions);
        add("CPS Counter", "CPS Counter", HUD, Items.IRON_SWORD, "Clicks per second", text("CPS Counter"));
        add("Ping Display", "Ping Display", HUD, Items.ENDER_PEARL, "Your delay to the server", text("Ping Display"));
        add("Direction HUD", "Direction HUD", HUD, Items.COMPASS, "Facing and coordinates", text("Direction HUD"));
        add("Keystrokes", "Keystrokes", HUD, null, "Shows the keys you press", none());
        add("Armor Status", "Armor Status", HUD, Items.DIAMOND_CHESTPLATE, "Armour and tool durability", none());
        add("Potion Effects", "Potion Effects", HUD, Items.POTION, "Active effects and time left",
            text("Potion Effects"));
        add("Clock", "Clock", HUD, Items.DAYLIGHT_DETECTOR, "The time of day where you are", text("Clock"));
        add("Memory Usage", "Memory", HUD, Items.REDSTONE, "How full the game's memory is", text("Memory Usage"));
        add("Speed", "Speed", HUD, Items.SUGAR, "How fast you are moving", text("Speed"));
        add("Day Counter", "Day Counter", HUD, Items.SUNFLOWER, "Days the world has seen", text("Day Counter"));
        add("Server Address", "Server", HUD, Items.OAK_SIGN, "Where you are playing", text("Server Address"));
        add("Session Time", "Session", HUD, Items.REPEATER, "How long the game has been open",
            text("Session Time"));
        add("Saturation", "Saturation", HUD, Items.COOKED_BEEF, "The hidden part of your hunger bar",
            text("Saturation"));
        add("Biome Info", "Biome", HUD, Items.OAK_SAPLING, "Biome and light level", text("Biome Info"));
        add("Item Counter", "Item Counter", HUD, Items.TOTEM_OF_UNDYING, "Totems, arrows and more in your pack",
            text("Item Counter"));
        add("Combo Counter", "Combo", HUD, Items.BLAZE_ROD, "Hits in a row without being hit",
            text("Combo Counter"));
        add("Reach Display", "Reach", HUD, Items.STICK, "How far away your last hit was", text("Reach Display"));
        add("Pack Display", "Packs", HUD, Items.PAINTING, "Your active resource packs", text("Pack Display"));

        add("Zoom", "Zoom", VISUAL, Items.SPYGLASS, "Hold C to zoom in", config -> List.of(
            new Option.Slider("Strength", 2, 10, 1, () -> config.moduleOptions.zoomFactor,
                value -> config.moduleOptions.zoomFactor = value, value -> value + "x")));
        add("Fullbright", "Fullbright", VISUAL, Items.TORCH, "See in the dark", none());
        add("Hitbox Display", "Hitboxes", VISUAL, Items.ARMOR_STAND, "Outlines around entities", none());

        add("Chat Filters", "Chat Filters", CHAT, Items.PAPER, "Hide lines with chosen words", config -> List.of(
            new Option.Action("Hidden words", "Edit", () -> {
                Minecraft client = Minecraft.getInstance();
                client.gui.setScreen(new ChatFilterScreen(client.gui.screen()));
            })));

        add("ToggleSprint/Sneak", "ToggleSprint", UTILITY, Items.FEATHER, "Press once to keep sprinting",
            config -> {
                List<Option> options = new ArrayList<>();
                options.add(new Option.Toggle("Toggle sprint", () -> config.moduleOptions.toggleSprint,
                    value -> config.moduleOptions.toggleSprint = value));
                options.add(new Option.Toggle("Toggle sneak", () -> config.moduleOptions.toggleSneak,
                    value -> config.moduleOptions.toggleSneak = value));
                options.addAll(text("ToggleSprint/Sneak").apply(config));
                return options;
            });
    }

    private Features() {}

    public static List<Feature> all() {
        return ALL;
    }

    public static Feature byName(String name) {
        return ALL.stream().filter(feature -> feature.name().equals(name)).findFirst().orElseThrow();
    }

    private static void add(String name, String label, Category category, Item icon, String description,
                            Function<ClientCoreConfig, List<Option>> options) {
        ALL.add(new Feature(name, label, category, icon, description, options));
    }

    private static Function<ClientCoreConfig, List<Option>> none() {
        return config -> List.of();
    }

    /** Colour, backing and size, for a module that draws text. */
    private static Function<ClientCoreConfig, List<Option>> text(String name) {
        return config -> {
            ClientCoreConfig.TextStyle style = config.moduleOptions.style(name);
            return List.of(
                new Option.Colour("Text colour", () -> style.color, value -> style.color = value),
                new Option.Toggle("Background", () -> style.background, value -> style.background = value),
                new Option.Slider("Size", 50, 200, 10, () -> style.scale, value -> style.scale = value,
                    value -> value + "%"));
        };
    }

    private static List<Option> fpsOptions(ClientCoreConfig config) {
        ClientCoreConfig.FpsSettings fps = config.fps;
        return List.of(
            new Option.Colour("Text colour", () -> fps.useCustomTextColor ? fps.textColor : "#FFFFFF", value -> {
                fps.textColor = value;
                fps.useCustomTextColor = true;
            }),
            new Option.Toggle("Background", () -> fps.showBackground, value -> fps.showBackground = value),
            new Option.Slider("Opacity", 0, 100, 10, () -> fps.backgroundOpacity,
                value -> fps.backgroundOpacity = value, value -> value + "%"),
            new Option.Slider("Size", 6, 32, 1, () -> fps.fontSize, value -> fps.fontSize = value,
                String::valueOf),
            new Option.Toggle("Average", () -> fps.showAverage, value -> fps.showAverage = value));
    }
}
