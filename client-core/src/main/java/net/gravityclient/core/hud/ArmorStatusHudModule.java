package net.gravityclient.core.hud;

import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows equipped armour and the held item with their durability bars.
 *
 * Equipment is read through getItemBySlot(EquipmentSlot), which is stable
 * across versions, rather than reaching into the inventory's armour list.
 */
public class ArmorStatusHudModule implements HudModule {
    private static final int SLOT = 20;
    private static final int GAP = 2;

    /** Head first so the column reads top-down like the player model. */
    private static final EquipmentSlot[] SLOTS = {
        EquipmentSlot.HEAD,
        EquipmentSlot.CHEST,
        EquipmentSlot.LEGS,
        EquipmentSlot.FEET,
        EquipmentSlot.MAINHAND,
    };

    @Override
    public String moduleName() {
        return "Armor Status";
    }

    @Override
    public HudAnchor anchor() {
        return HudAnchor.BOTTOM_RIGHT;
    }

    @Override
    public void render(GuiGraphicsExtractor context, Minecraft client, ClientCoreConfig config, HudLayout layout) {
        if (client.player == null || client.font == null || client.getWindow() == null) {
            return;
        }

        List<ItemStack> equipped = new ArrayList<>();
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = client.player.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                equipped.add(stack);
            }
        }
        if (equipped.isEmpty()) {
            if (!layout.isEditing()) {
                return;
            }
            // A stand-in, so the module can be placed with no armour on.
            equipped.add(new ItemStack(Items.IRON_HELMET));
            equipped.add(new ItemStack(Items.IRON_CHESTPLATE));
            equipped.add(new ItemStack(Items.IRON_LEGGINGS));
            equipped.add(new ItemStack(Items.IRON_BOOTS));
        }

        int totalHeight = equipped.size() * SLOT + (equipped.size() - 1) * GAP;
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        HudLayout.Box box = layout.place(anchor(), SLOT, totalHeight, screenWidth, screenHeight);
        int x = box.x();
        int top = box.y();

        for (int i = 0; i < equipped.size(); i++) {
            ItemStack stack = equipped.get(i);
            int y = top + i * (SLOT + GAP);
            context.item(stack, x, y);
            // Draws the stack count and the durability bar over the icon.
            context.itemDecorations(client.font, stack, x, y);
        }
    }
}
