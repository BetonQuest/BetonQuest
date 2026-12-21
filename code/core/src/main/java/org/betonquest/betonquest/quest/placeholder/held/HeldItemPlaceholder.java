package org.betonquest.betonquest.quest.placeholder.held;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.quest.placeholder.OnlinePlaceholder;
import org.betonquest.betonquest.api.text.TextParser;
import org.bukkit.inventory.ItemStack;

import java.util.function.Predicate;

/**
 * Returns a property of an item in a player's inventory.
 */
public class HeldItemPlaceholder implements OnlinePlaceholder {

    /**
     * The requested item property reader.
     */
    private final Argument<ItemPropertyReader> property;

    /**
     * The ItemStack retrieved from the player's inventory.
     */
    private final Argument<ItemStack> itemStack;

    /**
     * The configuration value to read properties from.
     */
    private final Argument<String> cfg;

    /**
     * The selected indices for properties that support selection.
     */
    private final Argument<Predicate<Integer>> selection;

    /**
     * The text parser to use for text properties.
     */
    private final Argument<TextParser> parser;

    /**
     * The fallback value to use if the property is not found.
     */
    private final Argument<String> fallback;

    /**
     * Creates a new placeholder for a property of an inventory item.
     *
     * @param property  the property to return
     * @param itemStack the itemstack to read properties from
     * @param cfg       the configuration value to read properties from
     * @param selection the indices to select
     * @param parser    the text parser to use for text properties
     * @param fallback  the fallback value to use if the property is not found
     */
    public HeldItemPlaceholder(final Argument<ItemPropertyReader> property, final Argument<ItemStack> itemStack,
                               final Argument<String> cfg, final Argument<Predicate<Integer>> selection,
                               final Argument<TextParser> parser, final Argument<String> fallback) {
        this.property = property;
        this.itemStack = itemStack;
        this.cfg = cfg;
        this.selection = selection;
        this.parser = parser;
        this.fallback = fallback;
    }

    @Override
    public String getValue(final OnlineProfile profile) throws QuestException {
        final ItemStack item = itemStack.getValue(profile);
        if (item == null || item.getType().isAir()) {
            return fallback.getValue(profile);
        }
        final ItemPropertyReader propertyName = property.getValue(profile);
        final String cfgValue = cfg.getValue(profile);
        final Predicate<Integer> selectedIndices = selection.getValue(profile);
        return propertyName.read(item, cfgValue, selectedIndices, parser.getValue(profile)).orElse(fallback.getValue(profile));
    }
}
