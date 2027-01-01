package net.gravityclient.core.feature;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Remembers the player's own hits, for the combo and reach displays. */
public final class Combat {
    private static final long COMBO_TIMEOUT_MS = 3000;
    private static int combo;
    private static double reach;
    private static long lastHit;

    private Combat() {}

    public static void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            Minecraft client = Minecraft.getInstance();
            if (level.isClientSide() && player == client.player && entity instanceof LivingEntity) {
                record(distance(player.getEyePosition(), entity.getBoundingBox()));
            }
            return InteractionResult.PASS;
        });
    }

    private static double distance(Vec3 from, AABB box) {
        double x = Math.max(box.minX, Math.min(from.x, box.maxX));
        double y = Math.max(box.minY, Math.min(from.y, box.maxY));
        double z = Math.max(box.minZ, Math.min(from.z, box.maxZ));
        return from.distanceTo(new Vec3(x, y, z));
    }

    private static void record(double distance) {
        combo = combo() + 1;
        reach = distance;
        lastHit = System.currentTimeMillis();
    }

    /** Taking damage ends a combo. */
    public static void tick(Minecraft client) {
        if (client.player != null && client.player.hurtTime > 0) {
            combo = 0;
        }
    }

    public static int combo() {
        return System.currentTimeMillis() - lastHit > COMBO_TIMEOUT_MS ? 0 : combo;
    }

    /** Distance of the last hit, or a negative number if there has been none lately. */
    public static double recentReach() {
        return System.currentTimeMillis() - lastHit > COMBO_TIMEOUT_MS ? -1 : reach;
    }
}
