package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads the item flags of an item.
 */
public class FlagsReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public FlagsReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            return Optional.empty();
        }
        final List<ItemFlag> flags = itemMeta.getItemFlags().stream().sorted().toList();
        return RangePredicate.processSelection(flags, selection, ItemFlag::toString);
    }
}
