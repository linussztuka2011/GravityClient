package net.gravityclient.core.mixin;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.feature.ChatTweaks;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Constant;

import java.util.List;

/** Compact chat, longer history, timestamps and the nick hider, as lines arrive. */
@Mixin(ChatComponent.class)
public abstract class ChatMixin {
    @Shadow @Final private List<GuiMessage> allMessages;

    @Shadow private void refreshTrimmedMessages() {}

    @Unique private String gravity$lastLine;
    @Unique private int gravity$repeats;

    @ModifyVariable(method = "addMessage", at = @At("HEAD"), argsOnly = true)
    private Component gravity$rewrite(Component message) {
        Component text = ChatTweaks.hideName(message);
        String line = text.getString();
        if (ClientCoreMod.enabled("Compact Chat") && line.equals(gravity$lastLine) && !allMessages.isEmpty()) {
            // Replace the previous copy with one that counts them.
            allMessages.remove(0);
            refreshTrimmedMessages();
            gravity$repeats++;
            text = text.copy().append(Component.literal(" (x" + gravity$repeats + ")").withColor(0x8B949E));
        } else {
            gravity$repeats = 1;
        }
        gravity$lastLine = line;
        return ChatTweaks.timestamp(text);
    }

    @ModifyConstant(method = {"addMessageToQueue", "addMessageToDisplayQueue"},
        constant = @Constant(intValue = 100))
    private int gravity$longerHistory(int limit) {
        return ClientCoreMod.enabled("Longer Chat") ? 1000 : limit;
    }
}
