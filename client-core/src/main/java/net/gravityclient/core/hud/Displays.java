package net.gravityclient.core.hud;

import net.gravityclient.core.feature.Combat;
import net.gravityclient.core.feature.Stopwatch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The simple text displays. */
public final class Displays {
    private static final long STARTED = System.currentTimeMillis();
    private static final List<Item> COUNTED = List.of(
        Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.ENDER_PEARL, Items.ARROW);

    private Displays() {}

    public static List<HudModule> all() {
        return List.of(
            new TextHudModule("Speed", HudAnchor.TOP_RIGHT, "Speed: 5.6 b/s", Displays::speed),
            new TextHudModule("Day Counter", HudAnchor.TOP_RIGHT, "Day 12", client ->
                List.of("Day " + (client.level.getDefaultClockTime() / 24000 + 1))),
            new TextHudModule("Server Address", HudAnchor.TOP_RIGHT, "play.example.net", Displays::server),
            new TextHudModule("Session Time", HudAnchor.TOP_RIGHT, "Session 0:42:00", client -> session()),
            new TextHudModule("Saturation", HudAnchor.BOTTOM_RIGHT, "Saturation: 5.0", client -> List.of(
                String.format(Locale.ROOT, "Saturation: %.1f",
                    client.player.getFoodData().getSaturationLevel()))),
            new TextHudModule("Biome Info", HudAnchor.TOP_RIGHT, "Biome: Plains", Displays::biome),
            new TextHudModule("Item Counter", HudAnchor.BOTTOM_RIGHT, "Arrow: 64", Displays::items),
            new TextHudModule("Combo Counter", HudAnchor.TOP_LEFT, "Combo: 3", client ->
                Combat.combo() > 0 ? List.of("Combo: " + Combat.combo()) : List.of()),
            new TextHudModule("Reach Display", HudAnchor.TOP_LEFT, "Reach: 2.85", client ->
                Combat.recentReach() >= 0
                    ? List.of(String.format(Locale.ROOT, "Reach: %.2f", Combat.recentReach()))
                    : List.of()),
            new TextHudModule("Durability Warning", HudAnchor.TOP_LEFT, "Elytra is about to break",
                Displays::wornOut),
            new TextHudModule("Stopwatch", HudAnchor.TOP_LEFT, "0:00.0",
                client -> List.of(Stopwatch.text())),
            new TextHudModule("Block Info", HudAnchor.TOP_CENTER, "Grass Block", Displays::lookingAt),
            new CompassBarModule(),
            new InventoryHudModule(),
            new TextHudModule("Pack Display", HudAnchor.BOTTOM_RIGHT, "My Resource Pack", Displays::packs));
    }

    private static List<String> speed(Minecraft client) {
        double dx = client.player.getX() - client.player.xo;
        double dz = client.player.getZ() - client.player.zo;
        return List.of(String.format(Locale.ROOT, "Speed: %.1f b/s", Math.sqrt(dx * dx + dz * dz) * 20));
    }

    private static List<String> server(Minecraft client) {
        ServerData server = client.getCurrentServer();
        return List.of(server != null ? server.ip : "Singleplayer");
    }

    private static List<String> session() {
        long seconds = (System.currentTimeMillis() - STARTED) / 1000;
        return List.of(String.format(Locale.ROOT, "Session %d:%02d:%02d",
            seconds / 3600, seconds / 60 % 60, seconds % 60));
    }

    private static List<String> biome(Minecraft client) {
        BlockPos pos = client.player.blockPosition();
        String name = client.level.getBiome(pos).unwrapKey()
            .map(key -> Component.translatable(key.identifier().toLanguageKey("biome")).getString())
            .orElse("Unknown");
        return List.of("Biome: " + name,
            "Light: " + client.level.getBrightness(LightLayer.BLOCK, pos) + " block, "
                + client.level.getBrightness(LightLayer.SKY, pos) + " sky");
    }

    private static List<String> items(Minecraft client) {
        List<String> lines = new ArrayList<>();
        for (Item item : COUNTED) {
            int count = 0;
            for (ItemStack stack : client.player.getInventory()) {
                if (stack.is(item)) {
                    count += stack.getCount();
                }
            }
            if (count > 0) {
                lines.add(new ItemStack(item).getHoverName().getString() + ": " + count);
            }
        }
        return lines;
    }

    /** Armour and held items with less than a tenth of their durability left. */
    private static List<String> wornOut(Minecraft client) {
        List<String> lines = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = client.player.getItemBySlot(slot);
            if (stack.isDamageableItem()
                    && stack.getMaxDamage() - stack.getDamageValue() <= stack.getMaxDamage() / 10) {
                lines.add(stack.getHoverName().getString() + " is about to break");
            }
        }
        return lines;
    }

    private static List<String> lookingAt(Minecraft client) {
        if (client.hitResult instanceof BlockHitResult block && block.getType() == HitResult.Type.BLOCK) {
            return List.of(client.level.getBlockState(block.getBlockPos()).getBlock().getName().getString());
        }
        if (client.hitResult instanceof EntityHitResult entity) {
            return List.of(entity.getEntity().getDisplayName().getString());
        }
        return List.of();
    }

    private static List<String> packs(Minecraft client) {
        // Only packs the player added: the built-in ones are always there.
        return client.getResourcePackRepository().getSelectedPacks().stream()
            .filter(pack -> pack.getId().startsWith("file/"))
            .map(pack -> pack.getTitle().getString())
            .toList();
    }
}
