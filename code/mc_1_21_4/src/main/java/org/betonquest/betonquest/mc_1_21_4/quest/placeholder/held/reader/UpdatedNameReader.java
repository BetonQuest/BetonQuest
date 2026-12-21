package org.betonquest.betonquest.mc_1_21_4.quest.placeholder.held.reader;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads the name of an item.
 */
public class UpdatedNameReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public UpdatedNameReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        return Optional.of(parser.serialize(itemStack.effectiveName()));
    }
}
