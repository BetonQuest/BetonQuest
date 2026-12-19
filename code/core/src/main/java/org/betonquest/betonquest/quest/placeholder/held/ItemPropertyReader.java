package org.betonquest.betonquest.quest.placeholder.held;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.Optional;

/**
 * Reader for item properties.
 */
public interface ItemPropertyReader {

    /**
     * Reads the item property using the given meta and text parser from the item stack.
     * If the property is not found or invalid, an empty optional is returned.
     *
     * @param itemStack the item stack to read the property from
     * @param meta      the meta to use for reading the property
     * @param parser    the text parser to use
     * @return the optional item property
     * @throws QuestException if an error occurs while reading the item property
     */
    Optional<String> read(ItemStack itemStack, Map<String, String> meta, TextParser parser) throws QuestException;
}
