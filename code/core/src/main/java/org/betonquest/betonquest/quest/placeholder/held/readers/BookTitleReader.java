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
 * Reads the title of a book.
 */
public class BookTitleReader implements ItemPropertyReader {

    /**
     * Creates a book title reader.
     */
    public BookTitleReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final BookMeta bookMeta) || !bookMeta.hasTitle()) {
            return Optional.empty();
        }
        final Component title = bookMeta.title();
        if (title == null) {
            return Optional.empty();
        }
        return Optional.of(parser.serialize(title));
    }
}
