package net.gravityclient.core.menu;

import net.minecraft.client.KeyMapping;
import net.gravityclient.core.feature.Zoom;
import net.gravityclient.core.feature.Freelook;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.gravityclient.core.config.ClientCoreConfig;
import net.gravityclient.core.gui.MacroScreen;
import net.gravityclient.core.gui.WordListScreen;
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

        add("Zoom", "Zoom", VISUAL, Items.SPYGLASS, "Hold a key to zoom in", config -> withHoldKey(Zoom.key(),
            new Option.Slider("Strength", 2, 10, 1, () -> config.moduleOptions.zoomFactor,
                value -> config.moduleOptions.zoomFactor = value, value -> value + "x"),
            new Option.Toggle("Scroll to zoom", () -> config.moduleOptions.text("Zoom/scroll", "true").equals("true"),
                value -> config.moduleOptions.set("Zoom/scroll", value))));
        add("Fullbright", "Fullbright", VISUAL, Items.TORCH, "See in the dark", none());
        add("Hitbox Display", "Hitboxes", VISUAL, Items.ARMOR_STAND, "Outlines around entities", none());

        add("Item Physics", "Item Physics", VISUAL, Items.APPLE, "Dropped items lie flat", none());
        add("Crosshair", "Crosshair", VISUAL, Items.TARGET, "Your own crosshair", config -> List.of(
            choice(config, "Crosshair/style", "Style", "Cross", "Dot", "Cross + Dot", "Square"),
            colour(config, "Crosshair/colour", "Colour", "#66FCF1"),
            number(config, "Crosshair/size", "Size", 1, 10, 1, 4, ""),
            number(config, "Crosshair/gap", "Gap", 0, 6, 1, 2, "")));
        add("Block Outline", "Block Outline", VISUAL, Items.GLASS, "Colour of the box around blocks", config -> List.of(
            colour(config, "Block Outline/colour", "Colour", "#66FCF1"),
            number(config, "Block Outline/width", "Width", 1, 8, 1, 3, "")));
        add("Time Changer", "Time", VISUAL, Items.NETHER_STAR, "The time of day you see", config -> List.of(
            number(config, "Time Changer/hour", "Hour", 0, 23, 1, 12, ":00")));
        add("Weather Changer", "Weather", VISUAL, Items.WATER_BUCKET, "The weather you see", config -> List.of(
            choice(config, "Weather Changer/weather", "Weather", "Clear", "Rain", "Thunder")));
        add("Low Fire", "Low Fire", VISUAL, Items.FLINT_AND_STEEL, "Less fire in your view", none());
        add("Low Shield", "Low Shield", VISUAL, Items.SHIELD, "Less shield in your view", none());
        add("No Hurt Cam", "No Hurt Cam", VISUAL, Items.POPPY, "No screen shake when hit", none());
        add("Chunk Borders", "Chunk Borders", VISUAL, Items.MAP, "Lines along chunk edges", none());
        add("Hide Scoreboard", "Scoreboard", VISUAL, Items.NAME_TAG, "Hide the sidebar", none());
        add("Hide Boss Bar", "Boss Bar", VISUAL, Items.DRAGON_HEAD, "Hide boss health bars", none());
        add("Hide Effect Icons", "Effect Icons", VISUAL, Items.GLASS_BOTTLE, "Hide the icons at the top right", none());
        add("Freelook", "Freelook", UTILITY, Items.ENDER_EYE,
            "Hold a key to look around. Some servers ban this",
            config -> withHoldKey(Freelook.key()));

        add("Motion Blur", "Motion Blur", VISUAL, Items.FEATHER, "Smear fast movement", config -> List.of(
            choice(config, "Motion Blur/strength", "Strength", "Medium", "High", "Low")));
        add("Item Filters", "Item Filters", VISUAL, Items.HOPPER, "Hide chosen dropped items", config -> List.of(
            words("Hidden items", "Item name to hide...", config.moduleOptions.itemFilters)));
        add("Hit Color", "Hit Color", VISUAL, Items.PORKCHOP, "Colour of the flash on a hit mob", config -> List.of(
            colour(config, "Hit Color/colour", "Colour", "#FF5555"),
            number(config, "Hit Color/strength", "Strength", 10, 90, 10, 40, "%")));
        add("Particles", "Particles", VISUAL, Items.BLAZE_POWDER, "Fewer particles", config -> List.of(
            number(config, "Particles/amount", "Amount", 0, 100, 10, 30, "%")));
        add("Cape", "Cape", VISUAL, Items.ELYTRA, "A GravityClient cape only you see", none());
        add("Old Animations", "1.7 Swing", VISUAL, Items.GOLDEN_APPLE, "Swing while eating, as in 1.7", none());
        add("TNT Timer", "TNT Timer", VISUAL, Items.TNT, "Seconds left on lit TNT", none());
        add("Own Nametag", "Own Nametag", VISUAL, Items.ARMOR_STAND, "Your name in third person", none());

        add("Compass Bar", "Compass", HUD, Items.RECOVERY_COMPASS, "Directions across the top",
            text("Compass Bar"));
        add("Block Info", "Block Info", HUD, Items.BRICKS, "Name of what you look at", text("Block Info"));
        add("Inventory HUD", "Inventory", HUD, Items.CHEST, "Your inventory on screen", none());
        add("Stopwatch", "Stopwatch", HUD, Items.CLOCK, "Time things with your own keys", config -> {
            List<Option> options = new ArrayList<>();
            options.add(key(config, "Stopwatch/start", "Start / stop"));
            options.add(key(config, "Stopwatch/reset", "Reset time"));
            options.addAll(text("Stopwatch").apply(config));
            return options;
        });

        add("Death Location", "Death Spot", UTILITY, Items.BONE, "Says where you died, only to you", none());
        add("Chat Macros", "Chat Macros", CHAT, Items.WRITABLE_BOOK, "Send a message with one key",
            config -> List.of(new Option.Action("Macros", "Edit", () -> {
                Minecraft client = Minecraft.getInstance();
                client.gui.setScreen(new MacroScreen(client.gui.screen()));
            })));

        add("Chat Filters", "Chat Filters", CHAT, Items.PAPER, "Hide lines with chosen words", config -> List.of(
            words("Hidden words", "Word to hide...", config.moduleOptions.chatFilters)));
        add("Chat Timestamps", "Timestamps", CHAT, Items.CLOCK, "The time in front of each line", none());
        add("Compact Chat", "Compact Chat", CHAT, Items.PISTON, "Repeated lines become one with a count", none());
        add("Longer Chat", "Longer Chat", CHAT, Items.BOOK, "Keep 1000 lines of history", none());
        add("Auto GG", "Auto GG", CHAT, Items.CAKE, "Says gg when a game ends", config -> List.of(
            choice(config, "Auto GG/message", "Message", "gg", "GG", "gg wp", "Good game!")));
        add("Nick Hider", "Nick Hider", CHAT, Items.LEATHER_HELMET, "Hides your name in chat and tab", config -> List.of(
            choice(config, "Nick Hider/alias", "Show as", "You", "Player", "Hidden")));

        add("Tab Ping", "Tab Ping", UTILITY, Items.REDSTONE_TORCH, "Ping numbers in the player list", none());
        add("Shulker Preview", "Shulkers", UTILITY, Items.SHULKER_BOX, "See inside shulker boxes", none());
        add("Durability Warning", "Durability", UTILITY, Items.ANVIL, "Warns before gear breaks",
            text("Durability Warning"));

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

    private static Option key(ClientCoreConfig config, String key, String label) {
        return new Option.Key(label, () -> config.moduleOptions.number(key, -1),
            value -> config.moduleOptions.set(key, value));
    }

    private static Option words(String title, String hint, List<String> words) {
        return new Option.Action(title, "Edit", () -> {
            Minecraft client = Minecraft.getInstance();
            client.gui.setScreen(new WordListScreen(client.gui.screen(), title, hint, words));
        });
    }

    private static Option choice(ClientCoreConfig config, String key, String label, String... choices) {
        return new Option.Choice(label, List.of(choices), () -> config.moduleOptions.text(key, choices[0]),
            value -> config.moduleOptions.set(key, value));
    }

    private static Option colour(ClientCoreConfig config, String key, String label, String fallback) {
        return new Option.Colour(label, () -> config.moduleOptions.text(key, fallback),
            value -> config.moduleOptions.set(key, value));
    }

    private static Option number(ClientCoreConfig config, String key, String label,
                                 int min, int max, int step, int fallback, String suffix) {
        return new Option.Slider(label, min, max, step, () -> config.moduleOptions.number(key, fallback),
            value -> config.moduleOptions.set(key, value), value -> value + suffix);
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

    /** The key held to use a feature, followed by its other options. The key is a normal Minecraft control. */
    private static List<Option> withHoldKey(KeyMapping mapping, Option... others) {
        List<Option> options = new ArrayList<>();
        // Zoom has no key of its own when another mod provides zooming.
        if (mapping != null) {
            options.add(new Option.Key("Hold key", () -> {
                InputConstants.Key bound = KeyMappingHelper.getBoundKeyOf(mapping);
                return bound.getType() == InputConstants.Type.KEYBOARD && bound != InputConstants.UNKNOWN
                    ? bound.getValue() : -1;
            }, code -> bind(mapping, code < 0 ? InputConstants.UNKNOWN : InputConstants.Type.KEYBOARD.getOrCreate(code))));
        }
        options.addAll(List.of(others));
        return options;
    }

    public static void bind(KeyMapping mapping, InputConstants.Key key) {
        mapping.setKey(key);
        KeyMapping.resetMapping();
        Minecraft.getInstance().options.save();
    }
}
