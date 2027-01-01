package net.gravityclient.core.feature;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Hold a key to swing the camera around without turning the player. */
public final class Freelook {
    private static KeyMapping key;
    private static CameraType previous;
    private static float yaw;
    private static float pitch;

    private Freelook() {}

    public static void register(KeyMapping.Category category) {
        key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.gravityclient.freelook", InputConstants.Type.KEYBOARD, InputConstants.KEY_LALT, category));
        ClientTickEvents.END_CLIENT_TICK.register(Freelook::tick);
    }

    public static KeyMapping key() {
        return key;
    }

    private static void tick(Minecraft client) {
        boolean wanted = key.isDown() && client.player != null && ClientCoreMod.enabled("Freelook");
        if (wanted && previous == null) {
            previous = client.options.getCameraType();
            yaw = client.player.getYRot();
            pitch = client.player.getXRot();
            client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else if (!wanted && previous != null) {
            client.options.setCameraType(previous);
            previous = null;
        }
    }

    public static boolean active() {
        return previous != null;
    }

    /** Mouse movement, in the units the player's own turn method takes. */
    public static void turn(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Math.max(-90f, Math.min(90f, pitch + (float) dy * 0.15f));
    }

    public static float yaw() {
        return yaw;
    }

    public static float pitch() {
        return pitch;
    }
}
