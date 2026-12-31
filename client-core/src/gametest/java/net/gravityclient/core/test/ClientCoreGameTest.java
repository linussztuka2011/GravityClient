package net.gravityclient.core.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.feature.ClickCounter;
import net.gravityclient.core.feature.ToggleSprint;
import net.gravityclient.core.feature.Zoom;
import net.gravityclient.core.gui.FpsOptionsScreen;
import net.gravityclient.core.gui.HudEditorScreen;
import net.gravityclient.core.gui.ModMenuScreen;
import net.gravityclient.core.gui.ModuleOptionsScreen;

import net.minecraft.client.gui.components.debug.DebugScreenEntries;

import java.util.List;

/** Drives the client in a real world and checks each feature does something. */
public class ClientCoreGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(client -> {
            var config = ClientCoreMod.getConfig();
            for (String name : List.of("FPS Counter", "CPS Counter", "Ping Display", "Direction HUD",
                    "Keystrokes", "Armor Status", "ToggleSprint/Sneak", "Zoom", "Potion Effects", "Hitbox Display")) {
                config.setModEnabled(name, true);
            }
        });

        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.waitTicks(40);

            // An active effect shows up in the HUD, and hitboxes follow their switch.
            world.getServer().runCommand("effect give @a minecraft:speed 120 1");
            context.waitTicks(20);
            check(context.computeOnClient(client -> ClientCoreMod.hudLayout().boxes().containsKey("Potion Effects")),
                "active effect not shown");
            context.takeScreenshot("effects");
            check(hitboxes(context), "hitboxes not switched on");
            context.runOnClient(client -> ClientCoreMod.getConfig().setModEnabled("Hitbox Display", false));
            context.waitTicks(3);
            check(!hitboxes(context), "hitboxes not switched off");

            // Zoom narrows the view only while the key is held.
            float normal = context.computeOnClient(client -> client.gameRenderer.mainCamera().getFov());
            context.getInput().holdKey(Zoom.key());
            context.waitTicks(5);
            float zoomed = context.computeOnClient(client -> client.gameRenderer.mainCamera().getFov());
            context.getInput().releaseKey(Zoom.key());
            context.waitTicks(5);
            check(zoomed < normal / 2, "zoom did not narrow the view: " + normal + " -> " + zoomed);

            // One press keeps sprint held; a second lets go.
            context.getInput().pressKey(options -> options.keySprint);
            context.waitTicks(10);
            check(ToggleSprint.sprinting(), "sprint did not toggle on");
            check(context.computeOnClient(client -> client.options.keySprint.isDown()), "sprint key not held");
            context.takeScreenshot("hud");
            context.getInput().pressKey(options -> options.keySprint);
            context.waitTicks(5);
            check(!ToggleSprint.sprinting(), "sprint did not toggle off");

            context.getInput().pressKey(options -> options.keyAttack);
            context.waitTick();
            check(ClickCounter.ATTACK.perSecond() > 0, "click was not counted");

            context.getInput().pressKey(ClientCoreMod.settingsKey());
            context.waitTicks(5);
            context.takeScreenshot("menu");
            check(context.computeOnClient(client -> client.gui.screen() instanceof ModMenuScreen),
                "Right Shift did not open the menu");
            // The options screens must at least draw without crashing.
            for (String feature : List.of("ToggleSprint/Sneak", "Zoom", "Potion Effects")) {
                context.setScreen(() -> new ModuleOptionsScreen(null, feature));
                context.waitTicks(2);
                context.takeScreenshot("options-" + feature.substring(0, 4).toLowerCase());
            }
            context.setScreen(() -> new FpsOptionsScreen(null));
            context.waitTicks(2);
            context.setScreen(() -> new HudEditorScreen(null));
            context.waitTicks(2);
            context.takeScreenshot("hud-editor");
            context.setScreen(() -> null);
        }
    }

    private static boolean hitboxes(ClientGameTestContext context) {
        return context.computeOnClient(client ->
            client.debugEntries.isCurrentlyEnabled(DebugScreenEntries.ENTITY_HITBOXES));
    }

    private static void check(boolean passed, String message) {
        if (!passed) {
            throw new AssertionError(message);
        }
    }
}
