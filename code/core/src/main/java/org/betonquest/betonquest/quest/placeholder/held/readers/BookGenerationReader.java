package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Reads the copy generation of a book.
 */
public class BookGenerationReader implements ItemPropertyReader {

    /**
     * Creates a book generation reader.
     */
    public BookGenerationReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final BookMeta bookMeta)) {
            return Optional.empty();
        }
        if (!bookMeta.hasGeneration()) {
            return Optional.empty();
        }
        final BookMeta.Generation generation = bookMeta.getGeneration();
        if (generation == null) {
            return Optional.empty();
        }
        return Optional.of(generation.name().toLowerCase(Locale.ROOT));
    }
}
