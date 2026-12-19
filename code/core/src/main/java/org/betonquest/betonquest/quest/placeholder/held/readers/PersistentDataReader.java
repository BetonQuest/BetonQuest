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

import java.util.Map;
import java.util.Optional;

/**
 * Reads a supported persistent data value from an item.
 */
public class PersistentDataReader implements ItemPropertyReader {

    /**
     * The meta key for selecting the persistent data key.
     */
    private static final String META_KEY = "key";

    /**
     * Creates a persistent data reader.
     */
    public PersistentDataReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        if (!meta.containsKey(META_KEY)) {
            throw new QuestException("A persistent data key must be specified");
        }
        final String keyString = meta.get(META_KEY);
        if (keyString == null) {
            throw new QuestException("A persistent data key must be specified");
        }
        final ItemMeta itemMeta = itemStack.getItemMeta();
        final NamespacedKey key = NamespacedKeyParser.parse(keyString);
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
