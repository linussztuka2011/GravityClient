package net.gravityclient.core.feature;

import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** A grid of a container item's contents in its tooltip. */
public final class ShulkerPreview {
    private static final int SLOT = 18;
    private static final int COLUMNS = 9;

    private ShulkerPreview() {}

    public record Contents(List<ItemStack> items) implements TooltipComponent {}

    public static void register() {
        ClientTooltipComponentCallback.EVENT.register(data ->
            data instanceof Contents contents ? new Grid(contents.items()) : null);
    }

    private record Grid(List<ItemStack> items) implements ClientTooltipComponent {
        @Override
        public int getHeight(Font font) {
            return (items.size() + COLUMNS - 1) / COLUMNS * SLOT + 2;
        }

        @Override
        public int getWidth(Font font) {
            return COLUMNS * SLOT;
        }

        @Override
        public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor context) {
            for (int i = 0; i < items.size(); i++) {
                int slotX = x + i % COLUMNS * SLOT;
                int slotY = y + i / COLUMNS * SLOT;
                context.fill(slotX, slotY, slotX + SLOT - 1, slotY + SLOT - 1, 0x40FFFFFF);
                context.item(items.get(i), slotX, slotY);
                context.itemDecorations(font, items.get(i), slotX, slotY);
            }
        }
    }
}
