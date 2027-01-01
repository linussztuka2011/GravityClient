package net.gravityclient.core.feature;

import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** Notes in the player's own chat where they died. */
public final class DeathLocation {
    private static boolean wasDead;

    private DeathLocation() {}

    public static void tick(Minecraft client) {
        boolean dead = client.player != null && client.player.isDeadOrDying();
        if (dead && !wasDead && ClientCoreMod.enabled("Death Location")) {
            BlockPos pos = client.player.blockPosition();
            client.gui.hud.getChat().addClientSystemMessage(Component.literal(String.format(
                "You died at %d %d %d (%s)", pos.getX(), pos.getY(), pos.getZ(),
                client.player.level().dimension().identifier().getPath())).withColor(0xFF5555));
        }
        wasDead = dead;
    }
}
