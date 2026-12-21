package org.betonquest.betonquest.quest.placeholder.held.readers;

import net.kyori.adventure.text.Component;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads configured metadata from a book.
 */
public class BookReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public BookReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final BookMeta bookMeta)) {
            return Optional.empty();
        }
        final String field = cfg.isEmpty() ? "title" : cfg;
        return switch (field.toLowerCase(Locale.ROOT)) {
            case "author" -> readAuthor(bookMeta, parser);
            case "generation" -> readGeneration(bookMeta);
            case "pages" -> readPages(bookMeta.pages(), selection, parser);
            case "pages-count" -> Optional.of(String.valueOf(bookMeta.pages().size()));
            case "title" -> readTitle(bookMeta, parser);
            default -> throw new QuestException("Unknown book field: " + field);
        };
    }

    private Optional<String> readAuthor(final BookMeta bookMeta, final TextParser parser) throws QuestException {
        if (!bookMeta.hasAuthor()) {
            return Optional.empty();
        }
        final Component author = bookMeta.author();
        return author == null ? Optional.empty() : Optional.of(parser.serialize(author));
    }

    private Optional<String> readGeneration(final BookMeta bookMeta) {
        if (!bookMeta.hasGeneration()) {
            return Optional.empty();
        }
        final BookMeta.Generation generation = bookMeta.getGeneration();
        return generation == null ? Optional.empty() : Optional.of(generation.name().toLowerCase(Locale.ROOT));
    }

    private Optional<String> readPages(final List<Component> pages, final Predicate<Integer> selection,
                                       final TextParser parser) throws QuestException {
        final StringBuilder builder = new StringBuilder();
        boolean selected = false;
        for (int i = 0; i < pages.size(); i++) {
            if (selection.test(i)) {
                if (selected) {
                    builder.append(',');
                }
                builder.append(parser.serialize(pages.get(i)));
                selected = true;
            }
        }
        return selected ? Optional.of(builder.toString()) : Optional.empty();
    }

    private Optional<String> readTitle(final BookMeta bookMeta, final TextParser parser) throws QuestException {
        if (!bookMeta.hasTitle()) {
            return Optional.empty();
        }
        final Component title = bookMeta.title();
        return title == null ? Optional.empty() : Optional.of(parser.serialize(title));
    }
}
