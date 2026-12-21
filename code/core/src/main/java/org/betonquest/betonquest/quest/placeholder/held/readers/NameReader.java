package org.betonquest.betonquest.quest.placeholder.held.readers;

import net.kyori.adventure.text.Component;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads the name of an item.
 */
public class NameReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public NameReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            return Optional.empty();
        }
        final Component displayName = itemMeta.displayName();
        if (displayName == null) {
            return Optional.empty();
        }
        return Optional.of(parser.serialize(displayName));
    }
}
