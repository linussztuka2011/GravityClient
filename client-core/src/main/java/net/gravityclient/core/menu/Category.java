package net.gravityclient.core.menu;

/** The tabs of the click GUI. */
public enum Category {
    HUD("HUD"), VISUAL("Visual"), CHAT("Chat"), UTILITY("Utility");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
