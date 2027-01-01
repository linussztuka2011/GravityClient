package net.gravityclient.core;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import net.gravityclient.core.config.ClientCoreConfig;
import net.gravityclient.core.gui.HudEditorScreen;
import net.gravityclient.core.gui.ModMenuScreen;
import net.gravityclient.core.feature.ToggleSprint;
import net.gravityclient.core.feature.ChatFilter;
import net.gravityclient.core.feature.Combat;
import net.gravityclient.core.hud.Displays;
import net.gravityclient.core.feature.DebugOverlays;
import net.gravityclient.core.feature.ChatTweaks;
import net.gravityclient.core.feature.DeathLocation;
import net.gravityclient.core.feature.Freelook;
import net.gravityclient.core.feature.HitColor;
import net.gravityclient.core.feature.ShulkerPreview;
import net.gravityclient.core.feature.HudTweaks;
import net.gravityclient.core.hud.ClockHudModule;
import net.gravityclient.core.hud.MemoryHudModule;
import net.gravityclient.core.feature.Zoom;
import net.gravityclient.core.hud.PotionHudModule;
import net.gravityclient.core.hud.CpsHudModule;
import net.gravityclient.core.hud.ToggleSprintHudModule;
import net.gravityclient.core.hud.ArmorStatusHudModule;
import net.gravityclient.core.hud.DirectionHudModule;
import net.gravityclient.core.hud.FpsHudRenderer;
import net.gravityclient.core.hud.HudLayout;
import net.gravityclient.core.hud.HudModule;
import net.gravityclient.core.hud.KeystrokesHudModule;
import net.gravityclient.core.hud.PingHudModule;

import java.util.ArrayList;
import java.util.List;

public class ClientCoreMod implements ClientModInitializer {
    public static final String MOD_ID = "gravity-client-core";
    private static KeyMapping settingsKey;
    private static ClientCoreConfig config;

    /** Every overlay the mod can draw; each is gated on the launcher's toggles. */
    private static final List<HudModule> HUD_MODULES = modules(
        new FpsHudRenderer(),
        new PingHudModule(),
        new DirectionHudModule(),
        new KeystrokesHudModule(),
        new ArmorStatusHudModule(),
        new CpsHudModule(),
        new ToggleSprintHudModule(),
        new PotionHudModule(),
        new ClockHudModule(),
        new MemoryHudModule()
    );

    private static List<HudModule> modules(HudModule... own) {
        List<HudModule> all = new ArrayList<>(List.of(own));
        all.addAll(Displays.all());
        return all;
    }

    private static final HudLayout HUD_LAYOUT = new HudLayout();

    @Override
    public void onInitializeClient() {
        System.out.println("[GravityClient] Initializing companion Client-Core mod...");

        // Load config preset state written by launcher
        config = ClientCoreConfig.load();

        // Register custom Right Shift keybind to open settings.
        // Key codes come from InputConstants: 26.3 replaced GLFW with SDL, so
        // the old GLFW constants no longer match.
        settingsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.gravityclient.settings", // Key description translation key
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_RSHIFT, // Default key is Right Shift
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "general"))
        ));

        KeyMapping.Category category = settingsKey.getCategory();
        Zoom.register(category);
        ChatFilter.register();
        Combat.register();
        ClientTickEvents.END_CLIENT_TICK.register(Combat::tick);
        ClientTickEvents.START_CLIENT_TICK.register(ToggleSprint::tick);
        ClientTickEvents.END_CLIENT_TICK.register(DebugOverlays::tick);
        Freelook.register(category);
        HudTweaks.register();
        ClientTickEvents.END_CLIENT_TICK.register(HitColor::tick);
        ClientTickEvents.END_CLIENT_TICK.register(DeathLocation::tick);
        ChatTweaks.register();
        ShulkerPreview.register();

        // Listen for keys pressed to open in-game Client Settings screen
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (settingsKey.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen(new ModMenuScreen());
                }
            }
        });

        // Draw the enabled overlays underneath chat, so chat stays readable.
        HudElementRegistry.attachElementBefore(
            VanillaHudElements.CHAT,
            Identifier.fromNamespaceAndPath(MOD_ID, "hud"),
            ClientCoreMod::renderHud
        );

        System.out.println("[GravityClient] Successfully bound settings trigger (Default: RIGHT_SHIFT).");
        System.out.println("[GravityClient] Active HUD modules: " + describeEnabledModules());
    }

    private static void renderHud(GuiGraphicsExtractor context) {
        ClientCoreConfig current = config;
        if (current == null) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client == null || client.getWindow() == null) {
            return;
        }
        // The layout editor needs every module on screen to drag it.
        boolean editing = client.gui.screen() instanceof HudEditorScreen;
        // Respect the player hiding the HUD with F1.
        if (client.gui.hud.isHidden() && !editing) {
            return;
        }

        // Corner offsets are per-frame, so stacked modules do not drift.
        // Keep the default corners clear of Xaero's minimap and the effect icons.
        boolean minimap = FabricLoader.getInstance().isModLoaded("xaerominimap");
        boolean effects = client.player != null && !client.player.getActiveEffects().isEmpty()
            && !enabled("Hide Effect Icons");
        HUD_LAYOUT.reset(current, editing, minimap ? 72 : 0, effects ? 52 : 0);
        for (HudModule module : HUD_MODULES) {
            if (!current.isModEnabled(module.moduleName())) {
                continue;
            }
            if (module.requiresPlayer() && client.player == null) {
                continue;
            }
            try {
                HUD_LAYOUT.begin(module.moduleName());
                module.render(context, client, current, HUD_LAYOUT);
            } catch (RuntimeException e) {
                // One misbehaving overlay must not take down the whole HUD.
                System.err.println("[GravityClient] HUD module '" + module.moduleName() + "' failed: " + e);
            }
        }
    }

    private static String describeEnabledModules() {
        StringBuilder enabled = new StringBuilder();
        for (HudModule module : HUD_MODULES) {
            if (config.isModEnabled(module.moduleName())) {
                if (enabled.length() > 0) {
                    enabled.append(", ");
                }
                enabled.append(module.moduleName());
            }
        }
        return enabled.length() == 0 ? "none" : enabled.toString();
    }

    /** Where each module was drawn in the last frame, for the layout editor. */
    public static HudLayout hudLayout() {
        return HUD_LAYOUT;
    }

    public static KeyMapping settingsKey() {
        return settingsKey;
    }

    /** True if the named feature is switched on. */
    public static boolean enabled(String feature) {
        return config != null && config.isModEnabled(feature);
    }

    public static ClientCoreConfig getConfig() {
        return config;
    }
}
