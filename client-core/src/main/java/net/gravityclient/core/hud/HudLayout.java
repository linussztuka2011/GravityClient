package net.gravityclient.core.hud;

import net.gravityclient.core.config.ClientCoreConfig;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Decides where each HUD module goes in the current frame. A module the player
 * has dragged sits where they put it; the others stack in their screen corner
 * so they do not draw over one another. Reset once per frame.
 */
public class HudLayout {
    /** Gap between stacked modules, in scaled screen pixels. */
    private static final int GAP = 2;

    /** Screen area a module occupies. */
    public record Box(int x, int y, int width, int height) {
        public boolean contains(double px, double py) {
            return px >= x && px < x + width && py >= y && py < y + height;
        }
    }

    /** How full a corner's current column is, and how far earlier columns reach. */
    private static final class Stack {
        int height;
        int width;
        int shift;
    }

    private final Map<HudAnchor, Stack> stacks = new EnumMap<>(HudAnchor.class);
    private final Map<String, Box> boxes = new LinkedHashMap<>();
    private ClientCoreConfig config;
    private String module;
    private boolean editing;

    private int leftInset;
    private int rightInset;

    /**
     * @param leftInset  space to leave at the left of the top-left corner, for a minimap
     * @param rightInset space to leave above the top-right corner, for effect icons
     */
    public void reset(ClientCoreConfig config, boolean editing, int leftInset, int rightInset) {
        this.leftInset = leftInset;
        this.rightInset = rightInset;
        this.config = config;
        this.editing = editing;
        stacks.clear();
        boxes.clear();
    }

    /** Names the module whose {@link #place} call comes next. */
    public void begin(String moduleName) {
        module = moduleName;
    }

    /** True while the layout editor is open: modules with nothing to show draw a sample. */
    public boolean isEditing() {
        return editing;
    }

    /** Boxes drawn in the last frame, by module name. */
    public Map<String, Box> boxes() {
        return boxes;
    }

    public Box place(HudAnchor anchor, int width, int height, int screenWidth, int screenHeight) {
        ClientCoreConfig.HudPosition custom = config.hudPositions.get(module);
        int x;
        int y;
        if (custom != null) {
            x = Math.round(clamp(custom.x) * Math.max(0, screenWidth - width));
            y = Math.round(clamp(custom.y) * Math.max(0, screenHeight - height));
        } else {
            Stack stack = stacks.computeIfAbsent(anchor, key -> new Stack());
            // A corner may fill just under half the screen before it starts a new column,
            // so the top and bottom stacks never meet.
            if (anchor != HudAnchor.TOP_CENTER && stack.height > 0 && stack.height + height > screenHeight * 45 / 100) {
                stack.shift += stack.width + GAP;
                stack.height = 0;
                stack.width = 0;
            }
            int offset = stack.height;
            stack.height += height + GAP;
            stack.width = Math.max(stack.width, width);
            x = anchor == HudAnchor.TOP_CENTER
                ? (screenWidth - width) / 2
                : anchor.isLeft()
                    ? HudPainter.MARGIN + stack.shift
                    : screenWidth - HudPainter.MARGIN - width - stack.shift;
            y = anchor.isTop()
                ? HudPainter.MARGIN + offset
                : screenHeight - HudPainter.MARGIN - height - offset;
            if (anchor == HudAnchor.TOP_LEFT) {
                x += leftInset;
            } else if (anchor == HudAnchor.TOP_RIGHT) {
                y += rightInset;
            }
        }
        Box box = new Box(x, y, width, height);
        boxes.put(module, box);
        return box;
    }

    private static float clamp(float share) {
        return Math.max(0f, Math.min(1f, share));
    }
}
