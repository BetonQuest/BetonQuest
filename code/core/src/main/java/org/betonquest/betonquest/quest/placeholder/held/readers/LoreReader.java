package org.betonquest.betonquest.quest.placeholder.held.readers;

import net.kyori.adventure.text.Component;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads the lore of an item.
 */
public class LoreReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public LoreReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final List<Component> lore = itemStack.lore();
        if (lore == null) {
            return Optional.empty();
        }
        final StringBuilder builder = new StringBuilder();
        for (int i = 0; i < lore.size(); i++) {
            if (selection.test(i)) {
                builder.append(',').append(parser.serialize(lore.get(i)));
            }
        }
        if (builder.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(builder.substring(1));
    }
}
