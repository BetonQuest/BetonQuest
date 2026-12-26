package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads whether an item is unbreakable.
 */
public class UnbreakableReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public UnbreakableReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            return Optional.empty();
        }
        return Optional.of(String.valueOf(itemMeta.isUnbreakable()));
    }
}
