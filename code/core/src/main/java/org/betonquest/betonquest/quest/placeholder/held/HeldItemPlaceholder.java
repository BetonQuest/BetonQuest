package org.betonquest.betonquest.quest.placeholder.held;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.quest.placeholder.OnlinePlaceholder;
import org.betonquest.betonquest.api.text.TextParser;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

/**
 * Returns a property of an item in a player's inventory.
 */
public class HeldItemPlaceholder implements OnlinePlaceholder {

    /**
     * The requested item property reader.
     */
    private final Argument<ItemPropertyReader> property;

    /**
     * The inventory slot containing the item.
     */
    private final Argument<ItemStack> itemStack;

    /**
     * The meta to read properties from.
     */
    private final Argument<Map<String, String>> meta;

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
     * @param meta      the meta to read properties from
     * @param parser    the text parser to use for text properties
     * @param fallback  the fallback value to use if the property is not found
     */
    public HeldItemPlaceholder(final Argument<ItemPropertyReader> property, final Argument<ItemStack> itemStack,
                               final Argument<Map<String, String>> meta, final Argument<TextParser> parser, final Argument<String> fallback) {
        this.property = property;
        this.itemStack = itemStack;
        this.meta = meta;
        this.parser = parser;
        this.fallback = fallback;
    }

    @Override
    public String getValue(final OnlineProfile profile) throws QuestException {
        final ItemPropertyReader propertyName = property.getValue(profile);
        final ItemStack item = itemStack.getValue(profile);
        final Map<String, String> metaValue = meta.getValue(profile);
        return propertyName.read(item, metaValue, parser.getValue(profile)).orElse(fallback.getValue(profile));
    }
}
