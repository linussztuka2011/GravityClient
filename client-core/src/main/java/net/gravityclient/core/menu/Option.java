package net.gravityclient.core.menu;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** One row of a feature's options screen. */
public sealed interface Option {
    String label();

    record Toggle(String label, BooleanSupplier get, Consumer<Boolean> set) implements Option {}

    record Slider(String label, int min, int max, int step, IntSupplier get, IntConsumer set,
                  IntFunction<String> format) implements Option {}

    record Choice(String label, List<String> choices, Supplier<String> get, Consumer<String> set) implements Option {}

    record Colour(String label, Supplier<String> get, Consumer<String> set) implements Option {}

    /** A key the player picks; -1 for none. */
    record Key(String label, IntSupplier get, IntConsumer set) implements Option {}

    /** A button that opens something bigger than a row. */
    record Action(String label, String button, Runnable run) implements Option {}
}
