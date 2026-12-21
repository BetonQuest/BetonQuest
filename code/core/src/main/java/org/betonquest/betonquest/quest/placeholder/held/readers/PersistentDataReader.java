package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.argument.parser.NamespacedKeyParser;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads a supported persistent data value from an item.
 */
public class PersistentDataReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public PersistentDataReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        if (cfg.isEmpty()) {
            throw new QuestException("A persistent data key must be specified");
        }
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            return Optional.empty();
        }
        final NamespacedKey key = NamespacedKeyParser.parse(cfg);
        return readValue(itemMeta.getPersistentDataContainer(), key);
    }

    private Optional<String> readValue(final PersistentDataContainer container, final NamespacedKey key) {
        return readValue(container, key, PersistentDataType.BYTE)
                .or(() -> readValue(container, key, PersistentDataType.SHORT))
                .or(() -> readValue(container, key, PersistentDataType.INTEGER))
                .or(() -> readValue(container, key, PersistentDataType.LONG))
                .or(() -> readValue(container, key, PersistentDataType.FLOAT))
                .or(() -> readValue(container, key, PersistentDataType.DOUBLE))
                .or(() -> readValue(container, key, PersistentDataType.STRING));
    }

    private <T> Optional<String> readValue(final PersistentDataContainer container, final NamespacedKey key,
                                           final PersistentDataType<?, T> type) {
        if (!container.has(key, type)) {
            return Optional.empty();
        }
        final T value = container.get(key, type);
        if (value == null) {
            return Optional.empty();
        }
        return Optional.of(value.toString());
    }
}
