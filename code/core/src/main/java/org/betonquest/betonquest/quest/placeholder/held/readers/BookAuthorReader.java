package org.betonquest.betonquest.quest.placeholder.held.readers;

import net.kyori.adventure.text.Component;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;
import java.util.Optional;

/**
 * Reads the author of a book.
 */
public class BookAuthorReader implements ItemPropertyReader {

    /**
     * Creates a book author reader.
     */
    public BookAuthorReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final BookMeta bookMeta) || !bookMeta.hasAuthor()) {
            return Optional.empty();
        }
        final Component author = bookMeta.author();
        if (author == null) {
            return Optional.empty();
        }
        return Optional.of(parser.serialize(author));
    }
}
