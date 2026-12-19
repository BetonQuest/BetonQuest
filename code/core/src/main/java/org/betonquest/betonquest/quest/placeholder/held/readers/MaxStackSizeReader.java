package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.Optional;

/**
 * Reads the maximum stack size of an item.
 */
public class MaxStackSizeReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public MaxStackSizeReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        return Optional.of(String.valueOf(itemStack.getMaxStackSize()));
    }
}
