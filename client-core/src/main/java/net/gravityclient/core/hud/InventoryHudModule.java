package net.gravityclient.core.hud;

import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/** The three rows of the inventory that the hotbar does not show. */
public class InventoryHudModule implements HudModule {
    private static final int SLOT = 18;
    private static final int COLUMNS = 9;
    private static final int ROWS = 3;

    @Override
    public String moduleName() {
        return "Inventory HUD";
    }

    @Override
    public HudAnchor anchor() {
        return HudAnchor.BOTTOM_RIGHT;
    }

    @Override
    public void render(GuiGraphicsExtractor context, Minecraft client, ClientCoreConfig config, HudLayout layout) {
        if (client.player == null) {
            return;
        }
        HudLayout.Box box = layout.place(anchor(), COLUMNS * SLOT, ROWS * SLOT,
            client.getWindow().getGuiScaledWidth(), client.getWindow().getGuiScaledHeight());
        context.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), 0x60000000);
        for (int i = 0; i < COLUMNS * ROWS; i++) {
            // Slots 0 to 8 are the hotbar.
            ItemStack stack = client.player.getInventory().getItem(COLUMNS + i);
            if (!stack.isEmpty()) {
                int x = box.x() + i % COLUMNS * SLOT + 1;
                int y = box.y() + i / COLUMNS * SLOT + 1;
                context.item(stack, x, y);
                context.itemDecorations(client.font, stack, x, y);
            }
        }
    }
}
