package org.betonquest.betonquest.quest.placeholder.held;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reader for item properties.
 */
@FunctionalInterface
public interface ItemPropertyReader {

    /**
     * Reads the item property using the given configuration value, selection, and text parser from the item stack.
     * If the property is not found, an empty optional is returned.
     *
     * @param itemStack the item stack to read the property from
     * @param cfg       the configuration value to use for reading the property
     * @param selection the indices to select
     * @param parser    the text parser to use
     * @return the optional item property
     * @throws QuestException if an error occurs while reading the item property
     */
    Optional<String> read(ItemStack itemStack, String cfg, Predicate<Integer> selection, TextParser parser) throws QuestException;
}
