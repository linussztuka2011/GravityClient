package net.gravityclient.core.feature;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Nick hiding, chat timestamps and saying "gg" when a game ends. */
public final class ChatTweaks {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    /** How servers commonly announce the end of a round. */
    private static final List<String> GAME_OVER = List.of(
        "winner:", "winners:", "winner!", "1st killer", "won the game", "victory!");
    private static final long GG_COOLDOWN_MS = 30_000;
    private static long lastGg;

    private ChatTweaks() {}

    public static void register() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) {
                gameMessage(message.getString());
            }
        });
    }

    private static void gameMessage(String line) {
        Minecraft client = Minecraft.getInstance();
        if (!ClientCoreMod.enabled("Auto GG") || client.player == null
                || System.currentTimeMillis() - lastGg < GG_COOLDOWN_MS) {
            return;
        }
        String text = line.toLowerCase(Locale.ROOT);
        if (GAME_OVER.stream().anyMatch(text::contains)) {
            lastGg = System.currentTimeMillis();
            client.player.connection.sendChat(
                ClientCoreMod.getConfig().moduleOptions.text("Auto GG/message", "gg"));
        }
    }

    /** The text with the player's own name replaced, keeping its styling. */
    public static Component hideName(Component text) {
        String own = Minecraft.getInstance().getUser().getName();
        if (!ClientCoreMod.enabled("Nick Hider") || own.isEmpty() || !text.getString().contains(own)) {
            return text;
        }
        String alias = ClientCoreMod.getConfig().moduleOptions.text("Nick Hider/alias", "You");
        MutableComponent hidden = Component.empty();
        text.visitWithoutResult((style, part) -> {
            hidden.append(Component.literal(part.replace(own, alias)).withStyle(style));
            return Optional.empty();
        }, Style.EMPTY);
        return hidden;
    }

    public static Component timestamp(Component text) {
        if (!ClientCoreMod.enabled("Chat Timestamps")) {
            return text;
        }
        return Component.literal("[" + LocalTime.now().format(TIME) + "] ")
            .withColor(0x8B949E)
            .append(Component.empty().withStyle(Style.EMPTY.withColor(0xFFFFFF)).append(text));
    }
}
