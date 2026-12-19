package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta.getItemFlags().isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(itemMeta.getItemFlags().stream()
                .map(ItemFlag::name)
                .sorted()
                .collect(Collectors.joining(",")));
    }
}
