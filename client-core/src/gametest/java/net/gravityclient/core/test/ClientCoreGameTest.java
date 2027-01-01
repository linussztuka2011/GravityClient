package net.gravityclient.core.test;

import net.gravityclient.core.menu.Option;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.feature.ClickCounter;
import net.gravityclient.core.feature.ToggleSprint;
import net.gravityclient.core.feature.Zoom;
import net.gravityclient.core.feature.Combat;
import net.gravityclient.core.feature.Freelook;
import net.gravityclient.core.feature.ShulkerPreview;
import net.gravityclient.core.feature.Stopwatch;
import net.gravityclient.core.gui.MacroScreen;
import net.gravityclient.core.gui.WordListScreen;
import net.gravityclient.core.menu.Feature;
import net.gravityclient.core.menu.Features;
import net.gravityclient.core.gui.HudEditorScreen;
import net.gravityclient.core.gui.ModMenuScreen;
import net.gravityclient.core.gui.ModuleOptionsScreen;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Drives the client in a real world and checks each feature does something. */
public class ClientCoreGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(client -> {
            var config = ClientCoreMod.getConfig();
                for (Feature feature : Features.all()) {
                    // These change how the world looks and are checked on their own further down.
                    config.setModEnabled(feature.name(), !List.of(
                        "Fullbright", "Time Changer", "Weather Changer", "Chunk Borders", "Motion Blur").contains(feature.name()));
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

            // Filtered words never reach the chat; other lines still do.
            List<String> shown = new CopyOnWriteArrayList<>();
            context.runOnClient(client -> {
                ClientReceiveMessageEvents.GAME.register((message, overlay) -> shown.add(message.getString()));
                ClientCoreMod.getConfig().moduleOptions.chatFilters.add("Spam");
            });
            world.getServer().runCommand("tellraw @a \"buy my spam now\"");
            world.getServer().runCommand("tellraw @a \"hello there\"");
            context.waitTicks(10);
            check(shown.contains("hello there"), "normal chat line missing: " + shown);
            check(!shown.contains("buy my spam now"), "filtered chat line shown");

            // At night the ground is dark without Fullbright and bright with it.
            world.getServer().runCommand("time set midnight");
            context.waitTicks(40);
            double dark = brightness(context.takeScreenshot("night"));
            context.runOnClient(client -> ClientCoreMod.getConfig().setModEnabled("Fullbright", true));
            context.waitTicks(10);
            double lit = brightness(context.takeScreenshot("fullbright"));
            context.runOnClient(client -> ClientCoreMod.getConfig().setModEnabled("Fullbright", false));
            check(lit > dark * 1.5, "fullbright did not brighten the view: " + dark + " -> " + lit);

            // Time and weather change only what the client sees.
            set(context, "Time Changer", true);
            context.waitTicks(40);
            double noon = brightness(context.takeScreenshot("noon"));
            set(context, "Time Changer", false);
            check(noon > dark * 1.5, "time changer did not brighten midnight: " + dark + " -> " + noon);

            set(context, "Weather Changer", true);
            context.runOnClient(client ->
                ClientCoreMod.getConfig().moduleOptions.set("Weather Changer/weather", "Rain"));
            context.waitTicks(3);
            check(context.computeOnClient(client -> client.level.getRainLevel(1f)) == 1f, "no rain");
            set(context, "Weather Changer", false);
            check(context.computeOnClient(client -> client.level.getRainLevel(1f)) == 0f, "rain stayed");

            set(context, "Chunk Borders", true);
            context.waitTicks(3);
            check(context.computeOnClient(client ->
                client.debugEntries.isCurrentlyEnabled(DebugScreenEntries.CHUNK_BORDERS)), "no chunk borders");
            set(context, "Chunk Borders", false);
            context.waitTicks(3);

            // Freelook turns the camera, not the player.
            float yawBefore = context.computeOnClient(client -> client.player.getYRot());
            context.getInput().holdKey(Freelook.key());
            context.waitTicks(3);
            context.runOnClient(client -> client.player.turn(600, 0));
            context.waitTicks(3);
            float cameraYaw = context.computeOnClient(client -> client.gameRenderer.mainCamera().yRot());
            check(context.computeOnClient(client -> client.player.getYRot()) == yawBefore, "freelook turned the player");
            check(Math.abs(cameraYaw - yawBefore) > 45, "freelook did not turn the camera: " + cameraYaw);
            context.takeScreenshot("freelook");
            context.getInput().releaseKey(Freelook.key());
            context.waitTicks(3);
            check(context.computeOnClient(client -> client.options.getCameraType().isFirstPerson()),
                "freelook did not return to first person");

            // The hold key can be changed from Freelook's own options.
            context.runOnClient(client -> {
                Option.Key hold = (Option.Key) Features.byName("Freelook").options()
                    .apply(ClientCoreMod.getConfig()).get(0);
                int before = hold.get().getAsInt();
                hold.set().accept(InputConstants.KEY_V);
                check(Freelook.key().saveString().equals("key.keyboard.v"), "hold key not bound");
                hold.set().accept(before);
                check(hold.get().getAsInt() == before, "hold key not restored");
            });

            // Something to look at for the outline, dropped items, fire and shield.
            world.getServer().runCommand("time set noon");
            world.getServer().runCommand("kill @e[type=pig]");
            world.getServer().runCommand("execute at @p run setblock ~1 ~ ~2 stone");
            world.getServer().runCommand(
                "execute at @p run summon item ~-1 ~ ~2 {Item:{id:\"minecraft:diamond_sword\",count:1}}");
            world.getServer().runCommand(
                "execute at @p run summon item ~ ~ ~2 {Item:{id:\"minecraft:cobblestone\",count:20}}");
            world.getServer().runCommand("item replace entity @p weapon.offhand with shield");
            world.getServer().runCommand("execute as @p at @s run tp @s ~ ~ ~ -25 35");
            context.waitTicks(40);
            context.takeScreenshot("visuals");

            // Repeats collapse, the own name is hidden and lines carry a time.
            String own = context.computeOnClient(client -> client.getUser().getName());
            context.runOnClient(client -> client.gui.hud.getChat().clearMessages(false));
            for (int i = 0; i < 3; i++) {
                world.getServer().runCommand("tellraw @a \"echo " + own + "\"");
            }
            context.waitTicks(10);
            context.takeScreenshot("chat");

            world.getServer().runCommand("tellraw @a \"Winner: somebody\"");
            context.waitTicks(20);
            check(shown.stream().anyMatch(line -> line.contains("Winner:")), "no game over line");

            // A shulker box shows its contents, and worn gear is reported.
            world.getServer().runCommand("item replace entity @p weapon.mainhand with shulker_box"
                + "[container=[{slot:0,item:{id:\"minecraft:diamond\",count:5}}]]");
            context.waitTicks(5);
            check(context.computeOnClient(client ->
                client.player.getMainHandItem().getTooltipImage().orElse(null) instanceof ShulkerPreview.Contents),
                "no shulker preview");
            context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
            context.waitTicks(3);
            // Hover the first hotbar slot, where the held box is.
            int scale = context.computeOnClient(client -> client.getWindow().getGuiScale());
            int width = context.computeOnClient(client -> client.getWindow().getGuiScaledWidth());
            int height = context.computeOnClient(client -> client.getWindow().getGuiScaledHeight());
            context.getInput().setCursorPos((width / 2.0 - 88 + 16) * scale, (height / 2.0 - 83 + 150) * scale);
            context.waitTicks(3);
            context.takeScreenshot("shulker");
            context.setScreen(() -> null);
            world.getServer().runCommand("item replace entity @p weapon.mainhand with diamond_pickaxe[damage=1550]");
            context.waitTicks(5);
            check(context.computeOnClient(client -> ClientCoreMod.hudLayout().boxes().containsKey("Durability Warning")),
                "no durability warning");

            // Macros and the stopwatch run from their own keys.
            context.runOnClient(client -> {
                var options = ClientCoreMod.getConfig().moduleOptions;
                options.set("Chat Macros/text0", "macro works");
                options.set("Chat Macros/key0", InputConstants.KEY_M);
                options.set("Stopwatch/start", InputConstants.KEY_J);
            });
            List<String> heard = new CopyOnWriteArrayList<>();
            context.runOnClient(client -> ClientReceiveMessageEvents.CHAT.register(
                (message, signed, sender, type, received) -> heard.add(message.getString())));
            context.getInput().pressKey(InputConstants.KEY_M);
            context.getInput().pressKey(InputConstants.KEY_J);
            context.waitTicks(10);
            check(heard.stream().anyMatch(line -> line.contains("macro works")), "macro not sent: " + heard);
            check(Stopwatch.running(), "stopwatch did not start");
            context.getInput().pressKey(InputConstants.KEY_J);
            context.waitTicks(3);
            check(!Stopwatch.running(), "stopwatch did not stop");

            // Filtered items, TNT timer, own nametag, hit colour and particles, all on screen.
            context.runOnClient(client -> ClientCoreMod.getConfig().moduleOptions.itemFilters.add("cobblestone"));
            context.runOnClient(client ->
                ClientCoreMod.getConfig().moduleOptions.set("Hit Color/colour", "#5599FF"));
            set(context, "Hit Color", true);
            world.getServer().runCommand("execute at @p run summon tnt ~1 ~ ~3 {fuse:400}");
            world.getServer().runCommand("execute at @p run summon pig ~-1 ~ ~2 {NoAI:1b,Tags:[\"hit\"]}");
            world.getServer().runCommand("execute as @p at @s run tp @s ~ ~ ~ 0 30");
            context.waitTicks(20);
            world.getServer().runCommand("damage @e[tag=hit,limit=1] 1");
            context.waitTicks(3);
            context.takeScreenshot("extras");
            context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            context.waitTicks(5);
            context.takeScreenshot("nametag");
            context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
            set(context, "Hit Color", false);
            world.getServer().runCommand("kill @e[type=tnt]");

            // The cape from behind, and a swinging hand while eating.
            context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            context.waitTicks(10);
            context.takeScreenshot("cape");
            context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
            world.getServer().runCommand("item replace entity @p weapon.mainhand with golden_apple");
            world.getServer().runCommand("execute as @p at @s run tp @s ~ ~ ~ 180 0");
            context.waitTicks(10);
            context.getInput().holdKey(options -> options.keyUse);
            context.getInput().holdKey(options -> options.keyAttack);
            context.waitTicks(8);
            check(context.computeOnClient(client -> client.player.isUsingItem()), "not eating");
            context.takeScreenshot("eating");
            context.getInput().releaseKey(options -> options.keyUse);
            context.getInput().releaseKey(options -> options.keyAttack);
            context.waitTicks(3);

            // Motion blur leaves a trail: the view is still changing just after a turn.
            set(context, "Motion Blur", true);
            context.runOnClient(client -> ClientCoreMod.getConfig().moduleOptions.set("Motion Blur/strength", "High"));
            context.waitTicks(5);
            context.runOnClient(client -> client.player.turn(300, 0));
            context.waitTick();
            context.takeScreenshot("motion-blur");
            check(context.computeOnClient(client -> client.gameRenderer.getAppliedPostEffects().stream()
                .anyMatch(id -> id.getPath().startsWith("motion_blur"))), "motion blur not applied");
            set(context, "Motion Blur", false);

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

            // Hitting a mob starts a combo and records the distance.
            // Two blocks to the south, and look down at it.
            world.getServer().runCommand("execute at @p run summon pig ~ ~ ~2 {NoAI:1b}");
            world.getServer().runCommand("execute as @p at @s run tp @s ~ ~ ~ 0 35");
            context.waitTicks(10);
            context.getInput().pressKey(options -> options.keyAttack);
            context.waitTicks(3);
            check(Combat.combo() > 0, "hit not counted in the combo, aiming at "
                + context.computeOnClient(client -> String.valueOf(client.hitResult.getType())));
            check(Combat.recentReach() > 0 && Combat.recentReach() < 5, "reach: " + Combat.recentReach());
            context.takeScreenshot("combat");

            // A feature's own key switches it off and on again.
            context.runOnClient(client ->
                ClientCoreMod.getConfig().moduleOptions.keybinds.put("Clock", InputConstants.KEY_K));
            context.getInput().pressKey(InputConstants.KEY_K);
            context.waitTicks(3);
            check(!context.computeOnClient(client -> ClientCoreMod.getConfig().isModEnabled("Clock")),
                "toggle key did not switch the clock off");
            context.getInput().pressKey(InputConstants.KEY_K);
            context.waitTicks(3);
            check(context.computeOnClient(client -> ClientCoreMod.getConfig().isModEnabled("Clock")),
                "toggle key did not switch the clock on");

            context.getInput().pressKey(ClientCoreMod.settingsKey());
            context.waitTicks(5);
            context.takeScreenshot("menu");
            check(context.computeOnClient(client -> client.gui.screen() instanceof ModMenuScreen),
                "Right Shift did not open the menu");
            // Every feature's options screen must at least draw without crashing.
            for (Feature feature : Features.all()) {
                context.setScreen(() -> new ModuleOptionsScreen(null, feature.name()));
                context.waitTicks(2);
                if (List.of("FPS Counter", "ToggleSprint/Sneak", "Zoom").contains(feature.name())) {
                    context.takeScreenshot("options-" + feature.label().substring(0, 4).toLowerCase());
                }
            }
            context.setScreen(() -> new WordListScreen(null, "Hidden words", "Word to hide...",
                ClientCoreMod.getConfig().moduleOptions.chatFilters));
            context.waitTicks(2);
            context.takeScreenshot("options-chat");
            context.setScreen(() -> new MacroScreen(null));
            context.waitTicks(2);
            context.takeScreenshot("options-macros");
            context.setScreen(() -> new HudEditorScreen(null));
            context.waitTicks(2);
            context.takeScreenshot("hud-editor");
            context.setScreen(() -> null);

            world.getServer().runCommand("kill @p");
            context.waitTicks(10);
            context.takeScreenshot("death");
        }
    }

    private static void set(ClientGameTestContext context, String feature, boolean on) {
        context.runOnClient(client -> ClientCoreMod.getConfig().setModEnabled(feature, on));
    }

    private static boolean hitboxes(ClientGameTestContext context) {
        return context.computeOnClient(client ->
            client.debugEntries.isCurrentlyEnabled(DebugScreenEntries.ENTITY_HITBOXES));
    }

    /** Average brightness of the lower middle of a screenshot, where the ground is. */
    private static double brightness(Path screenshot) {
        try {
            BufferedImage image = ImageIO.read(screenshot.toFile());
            long total = 0;
            int samples = 0;
            for (int x = image.getWidth() / 3; x < image.getWidth() * 2 / 3; x += 4) {
                for (int y = image.getHeight() * 6 / 10; y < image.getHeight() * 7 / 10; y += 4) {
                    int rgb = image.getRGB(x, y);
                    total += ((rgb >> 16) & 0xFF) + ((rgb >> 8) & 0xFF) + (rgb & 0xFF);
                    samples++;
                }
            }
            return total / (3.0 * samples);
        } catch (IOException e) {
            throw new AssertionError("could not read " + screenshot, e);
        }
    }

    private static void check(boolean passed, String message) {
        if (!passed) {
            throw new AssertionError(message);
        }
    }
}
