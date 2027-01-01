package net.gravityclient.core.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Runtime configuration for the companion mod. The launcher writes this exact
 * file (config/gravity-client-core.json) whenever settings change or a profile
 * is launched, so the fields here mirror the launcher's schema one-to-one.
 */
public class ClientCoreConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static File configFile;

    /** Kept in sync with DEFAULT_SETTINGS.enabledMods in the launcher. */
    private static final List<String> DEFAULT_ENABLED_MODS = List.of(
        "FPS Counter", "Ping Display", "ToggleSprint/Sneak", "Direction HUD", "Armor Status"
    );

    public String theme = "cyan";
    public boolean enableBranding = true;
    public boolean enableCustomMainMenu = true;
    public boolean debugOverlay = false;
    public boolean renderFpsOnHUD = true;
    /**
     * Mirrors the launcher's default module selection, so the mod still shows
     * something sensible if the jar is installed without the launcher ever
     * having written a config.
     */
    public List<String> enabledMods = new ArrayList<>(DEFAULT_ENABLED_MODS);
    public FpsSettings fps = new FpsSettings();
    /** HUD modules the player has dragged somewhere; the rest stack in their corner. */
    public Map<String, HudPosition> hudPositions = new LinkedHashMap<>();
    /**
     * When the player last changed something from inside the game, in epoch
     * milliseconds. The launcher reads this to copy the change back into its own
     * settings before it rewrites this file.
     */
    public long changedInGameAt = 0L;
    public ModuleOptions moduleOptions = new ModuleOptions();

    public static class ModuleOptions {
        public boolean toggleSprint = true;
        /** Off to start with: a sneak that stays on is a surprise nobody asked for. */
        public boolean toggleSneak = false;
        public int zoomFactor = 4;
        /** Text colour and backing of the other text HUD modules, by module name. */
        public Map<String, TextStyle> styles = new LinkedHashMap<>();
        /** Chat lines containing any of these are hidden. */
        public List<String> chatFilters = new ArrayList<>();
        /** Dropped items whose name contains any of these are not drawn. */
        public List<String> itemFilters = new ArrayList<>();
        /** Keys that switch a feature on and off, by feature name. */
        public Map<String, Integer> keybinds = new LinkedHashMap<>();
        /** Other feature settings, keyed "Feature/setting". */
        public Map<String, String> values = new LinkedHashMap<>();

        public String text(String key, String fallback) {
            return values.getOrDefault(key, fallback);
        }

        public int number(String key, int fallback) {
            try {
                return Integer.parseInt(values.getOrDefault(key, ""));
            } catch (NumberFormatException e) {
                return fallback;
            }
        }

        public void set(String key, Object value) {
            values.put(key, String.valueOf(value));
        }

        /** Set while the client has switched Minecraft's chunk borders on. */
        public boolean chunkBordersShown = false;
        /** Set while the client has switched Minecraft's hitboxes on, so it can switch them off. */
        public boolean hitboxesShown = false;

        public TextStyle style(String module) {
            return styles.computeIfAbsent(module, name -> new TextStyle());
        }
    }

    public static class TextStyle {
        public String color = "#FFFFFF";
        public boolean background = true;
        /** Percent of the normal text size. */
        public int scale = 100;
    }

    /** Share of the free screen space left of and above a module, 0 to 1. */
    public static class HudPosition {
        public float x;
        public float y;

        public HudPosition(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    /** Mirrors the launcher's "Mod-Settings: FPS Counter" screen. */
    public static class FpsSettings {
        public String position = "TOP_LEFT";
        public String textColor = "#FFFFFF";
        public boolean useCustomTextColor = true;
        public String background = "#000000";
        public boolean showBackground = true;
        public int backgroundOpacity = 50;
        public int fontSize = 14;
        public boolean showAverage = true;
    }

    private static File resolveConfigFile() {
        if (configFile == null) {
            configFile = new File(FabricLoader.getInstance().getConfigDir().toFile(), "gravity-client-core.json");
        }
        return configFile;
    }

    public static ClientCoreConfig load() {
        File file = resolveConfigFile();
        if (!file.exists()) {
            ClientCoreConfig defaultConfig = new ClientCoreConfig();
            defaultConfig.save();
            return defaultConfig;
        }

        try (FileReader reader = new FileReader(file)) {
            ClientCoreConfig loaded = GSON.fromJson(reader, ClientCoreConfig.class);
            if (loaded == null) {
                return new ClientCoreConfig();
            }
            loaded.normalise();
            return loaded;
        } catch (IOException | RuntimeException e) {
            // A malformed file must not stop the game from starting.
            System.err.println("[GravityClient] Failed to load config file: " + e.getMessage());
            return new ClientCoreConfig();
        }
    }

    /** JSON may omit or null out nested objects; keep every accessor safe. */
    private void normalise() {
        if (fps == null) {
            fps = new FpsSettings();
        }
        if (moduleOptions == null) {
            moduleOptions = new ModuleOptions();
        }
        if (moduleOptions.styles == null) {
            moduleOptions.styles = new LinkedHashMap<>();
        }
        if (moduleOptions.chatFilters == null) {
            moduleOptions.chatFilters = new ArrayList<>();
        }
        if (moduleOptions.itemFilters == null) {
            moduleOptions.itemFilters = new ArrayList<>();
        }
        moduleOptions.itemFilters.removeIf(word -> word == null || word.isBlank());
        moduleOptions.chatFilters.removeIf(word -> word == null || word.isBlank());
        moduleOptions.styles.values().removeIf(style -> style == null);
        moduleOptions.styles.values().forEach(style -> style.scale = Math.max(50, Math.min(200, style.scale)));
        if (moduleOptions.keybinds == null) {
            moduleOptions.keybinds = new LinkedHashMap<>();
        }
        moduleOptions.keybinds.values().removeIf(code -> code == null);
        if (moduleOptions.values == null) {
            moduleOptions.values = new LinkedHashMap<>();
        }
        moduleOptions.values.values().removeIf(value -> value == null);
        moduleOptions.zoomFactor = Math.max(2, Math.min(10, moduleOptions.zoomFactor));
        if (enabledMods == null) {
            enabledMods = new ArrayList<>();
        }
        if (hudPositions == null) {
            hudPositions = new LinkedHashMap<>();
        }
        hudPositions.values().removeIf(position -> position == null);
        if (fps.position == null) {
            fps.position = "TOP_LEFT";
        }
        fps.backgroundOpacity = Math.max(0, Math.min(100, fps.backgroundOpacity));
        fps.fontSize = Math.max(6, Math.min(48, fps.fontSize));
    }

    /** Saves a change the player made in-game, so the launcher picks it up. */
    public void saveFromGame() {
        changedInGameAt = System.currentTimeMillis();
        save();
    }

    public void save() {
        File file = resolveConfigFile();
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        // Keep keys this class does not know about, such as ones from a preset.
        JsonObject merged = new JsonObject();
        if (file.exists()) {
            try (FileReader reader = new FileReader(file)) {
                JsonObject existing = GSON.fromJson(reader, JsonObject.class);
                if (existing != null) {
                    merged = existing;
                }
            } catch (IOException | RuntimeException ignored) {
                // Unreadable file: replace it.
            }
        }
        for (var entry : GSON.toJsonTree(this).getAsJsonObject().entrySet()) {
            merged.add(entry.getKey(), entry.getValue());
        }

        try (FileWriter writer = new FileWriter(file)) {
            GSON.toJson(merged, writer);
        } catch (IOException e) {
            System.err.println("[GravityClient] Failed to save config file: " + e.getMessage());
        }
    }

    public void setModEnabled(String modName, boolean enabled) {
        enabledMods.remove(modName);
        if (enabled) {
            enabledMods.add(modName);
        }
        if (modName.equals("FPS Counter")) {
            renderFpsOnHUD = enabled;
        }
    }

    public boolean isModEnabled(String modName) {
        return enabledMods != null && enabledMods.contains(modName);
    }

    /**
     * Parses a "#RRGGBB" string into a 0xAARRGGBB colour.
     *
     * @param alphaPercent 0-100 opacity applied to the alpha channel
     */
    public static int parseColor(String hex, int alphaPercent, int fallbackRgb) {
        int rgb = fallbackRgb;
        if (hex != null) {
            String cleaned = hex.trim();
            if (cleaned.startsWith("#")) {
                cleaned = cleaned.substring(1);
            }
            if (cleaned.length() == 3) {
                // Expand shorthand (#abc -> #aabbcc).
                cleaned = new String(new char[] {
                    cleaned.charAt(0), cleaned.charAt(0),
                    cleaned.charAt(1), cleaned.charAt(1),
                    cleaned.charAt(2), cleaned.charAt(2)
                });
            }
            if (cleaned.length() == 6) {
                try {
                    rgb = Integer.parseInt(cleaned, 16);
                } catch (NumberFormatException ignored) {
                    rgb = fallbackRgb;
                }
            }
        }
        int alpha = Math.max(0, Math.min(255, Math.round(alphaPercent * 255f / 100f)));
        return (alpha << 24) | (rgb & 0xFFFFFF);
    }
}
