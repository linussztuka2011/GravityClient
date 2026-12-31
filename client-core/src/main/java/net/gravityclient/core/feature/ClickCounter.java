package net.gravityclient.core.feature;

import java.util.ArrayDeque;
import java.util.Deque;

/** Clicks of one mouse button during the last second. */
public final class ClickCounter {
    public static final ClickCounter ATTACK = new ClickCounter();
    public static final ClickCounter USE = new ClickCounter();

    private final Deque<Long> clicks = new ArrayDeque<>();

    public void click() {
        clicks.addLast(System.currentTimeMillis());
    }

    public int perSecond() {
        long cutoff = System.currentTimeMillis() - 1000L;
        while (!clicks.isEmpty() && clicks.peekFirst() < cutoff) {
            clicks.removeFirst();
        }
        return clicks.size();
    }
}
