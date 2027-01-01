package net.gravityclient.core.feature;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;

/** Replaces or hides parts of the game's own HUD. */
public final class HudTweaks {
    private HudTweaks() {}

    public static void register() {
        hideWhen(VanillaHudElements.SCOREBOARD, "Hide Scoreboard");
        hideWhen(VanillaHudElements.BOSS_BAR, "Hide Boss Bar");
        hideWhen(VanillaHudElements.MOB_EFFECTS, "Hide Effect Icons");
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> wrap(original, context -> {
            if (ClientCoreMod.enabled("Crosshair")
                    && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
                crosshair(context, ClientCoreMod.getConfig().moduleOptions);
            } else {
                original.extractRenderState(context);
            }
        }));
    }

    private static void hideWhen(Identifier element, String feature) {
        HudElementRegistry.replaceElement(element, original -> wrap(original, context -> {
            if (!ClientCoreMod.enabled(feature)) {
                original.extractRenderState(context);
            }
        }));
    }

    /** An element that draws something else but still updates the one it replaces. */
    private static HudElement wrap(HudElement original, Consumer<GuiGraphicsExtractor> draw) {
        return new HudElement() {
            @Override
            public void update(DeltaTracker delta) {
                original.update(delta);
            }

            @Override
            public void extractRenderState(GuiGraphicsExtractor context) {
                draw.accept(context);
            }
        };
    }

    private static void crosshair(GuiGraphicsExtractor context, ClientCoreConfig.ModuleOptions options) {
        String style = options.text("Crosshair/style", "Cross");
        int color = ClientCoreConfig.parseColor(options.text("Crosshair/colour", "#66FCF1"), 100, 0x66FCF1);
        int size = options.number("Crosshair/size", 4);
        int gap = options.number("Crosshair/gap", 2);
        int x = context.guiWidth() / 2;
        int y = context.guiHeight() / 2;

        if (style.startsWith("Cross")) {
            context.fill(x - gap - size, y, x - gap, y + 1, color);
            context.fill(x + gap + 1, y, x + gap + 1 + size, y + 1, color);
            context.fill(x, y - gap - size, x + 1, y - gap, color);
            context.fill(x, y + gap + 1, x + 1, y + gap + 1 + size, color);
        }
        if (style.endsWith("Dot")) {
            context.fill(x, y, x + 1, y + 1, color);
        }
        if (style.equals("Square")) {
            context.fill(x - size, y - size, x + size + 1, y - size + 1, color);
            context.fill(x - size, y + size, x + size + 1, y + size + 1, color);
            context.fill(x - size, y - size + 1, x - size + 1, y + size, color);
            context.fill(x + size, y - size + 1, x + size + 1, y + size, color);
        }
    }
}
