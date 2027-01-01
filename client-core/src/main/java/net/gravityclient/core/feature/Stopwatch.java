package net.gravityclient.core.feature;

import java.util.Locale;

/** A stopwatch started, stopped and reset with the player's own keys. */
public final class Stopwatch {
    private static long startedAt;
    private static long banked;
    private static boolean running;

    private Stopwatch() {}

    public static void startStop() {
        long now = System.currentTimeMillis();
        if (running) {
            banked += now - startedAt;
        } else {
            startedAt = now;
        }
        running = !running;
    }

    public static void reset() {
        running = false;
        banked = 0;
    }

    public static boolean running() {
        return running;
    }

    public static String text() {
        long elapsed = banked + (running ? System.currentTimeMillis() - startedAt : 0);
        return String.format(Locale.ROOT, "%d:%02d.%d", elapsed / 60000, elapsed / 1000 % 60, elapsed / 100 % 10);
    }
}
