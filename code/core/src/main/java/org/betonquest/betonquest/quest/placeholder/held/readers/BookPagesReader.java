package org.betonquest.betonquest.quest.placeholder.held.readers;

import net.kyori.adventure.text.Component;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Reads all pages, one selected page, or the page count of a book.
 */
public class BookPagesReader implements ItemPropertyReader {

    /**
     * The meta key for selecting a page.
     */
    private static final String META_PAGE = "page";

    /**
     * The meta key for selecting the page count.
     */
    private static final String META_COUNT = "count";

    /**
     * Creates a book pages reader.
     */
    public BookPagesReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final BookMeta bookMeta)) {
            return Optional.empty();
        }
        final List<Component> pages = bookMeta.pages();
        if (meta.containsKey(META_COUNT)) {
            if (meta.containsKey(META_PAGE)) {
                throw new QuestException("Cannot select a book page and page count at the same time");
            }
            return Optional.of(String.valueOf(pages.size()));
        }
        if (meta.containsKey(META_PAGE)) {
            return readPage(pages, meta, parser);
        }
        throw new QuestException("Neither count nor page was specified");
    }

    private Optional<String> readPage(final List<Component> pages, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final int index;
        try {
            index = Integer.parseInt(meta.get(META_PAGE));
        } catch (final NumberFormatException exception) {
            throw new QuestException("Invalid book page: " + meta.get(META_PAGE), exception);
        }
        if (index < 0 || index >= pages.size()) {
            return Optional.empty();
        }
        return Optional.of(serialize(pages.get(index), parser));
    }

    private String serialize(final Component page, final TextParser parser) throws QuestException {
        return parser.serialize(page);
    }
}
