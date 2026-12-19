package org.betonquest.betonquest.quest.placeholder.held.readers;

import net.kyori.adventure.text.Component;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.argument.parser.NumberParser;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads the lore of an item.
 */
public class LoreReader implements ItemPropertyReader {

    /**
     * The meta key for the lines.
     */
    private static final String META_LINES = "lines";

    /**
     * Constructor for LoreReader.
     */
    public LoreReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final List<Component> lore = itemStack.lore();
        if (lore == null) {
            return Optional.empty();
        }
        final String lines = meta.getOrDefault(META_LINES, "");
        final Predicate<Integer> lineFilter = lineFilter(lines);
        final StringBuilder builder = new StringBuilder();
        for (int i = 0; i < lore.size(); i++) {
            if (lineFilter.test(i)) {
                builder.append(",").append(parser.serialize(lore.get(i)));
            }
        }
        return Optional.of(builder.substring(1));
    }

    private Predicate<Integer> lineFilter(final String lines) throws QuestException {
        if (lines.isBlank()) {
            return index -> true;
        }
        final String[] split = lines.split(",");
        Predicate<Integer> root = index -> false;
        for (final String element : split) {
            root = element.contains("-") ? range(root, element) : exact(root, element);
        }
        return root;
    }

    private Predicate<Integer> exact(final Predicate<Integer> root, final String element) throws QuestException {
        final int index = NumberParser.DEFAULT.apply(element).intValue();
        return root.or(sourceIndex -> sourceIndex == index);
    }

    private Predicate<Integer> range(final Predicate<Integer> root, final String element) throws QuestException {
        final String[] range = element.split("-");
        if (range.length != 2) {
            throw new QuestException("Invalid range format: " + element);
        }
        final int start = NumberParser.DEFAULT.apply(range[0]).intValue();
        final int end = NumberParser.DEFAULT.apply(range[1]).intValue();
        return root.or(index -> index >= start && index <= end);
    }
}
