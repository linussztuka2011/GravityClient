package net.gravityclient.core.menu;

import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.Function;

/**
 * A card in the click GUI. {@code name} is what the config stores and must match
 * the launcher's Mod-Menu; {@code label} is the shorter text on the card.
 */
public record Feature(String name, String label, Category category, Item icon, String description,
                      Function<ClientCoreConfig, List<Option>> options) {}
