package org.betonquest.betonquest.quest.placeholder.held;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.quest.placeholder.held.readers.AmountReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.BannerReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.BookReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.ColorReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.CustomModelDataReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.DurabilityReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.EnchantmentsReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.FireworkReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.FlagsReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.HeadReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.LoreReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.MaxStackSizeReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.NameReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.PersistentDataReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.PotionReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.TypeReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.UnbreakableReader;

import java.util.HashMap;
import java.util.Map;

/**
 * The class that manages item property readers.
 */
public class ItemPropertyReaders {

    /**
     * The map of item property readers.
     */
    private final Map<String, ItemPropertyReader> readers = new HashMap<>();

    /**
     * Creates a new instance of ItemPropertyReaders.
     */
    public ItemPropertyReaders() {
        init();
    }

    private void init() {
        readers.put("amount", new AmountReader());
        readers.put("banner", new BannerReader());
        readers.put("book", new BookReader());
        readers.put("color", new ColorReader());
        readers.put("model-data", new CustomModelDataReader());
        readers.put("durability", new DurabilityReader());
        readers.put("enchants", new EnchantmentsReader());
        readers.put("firework", new FireworkReader());
        readers.put("flags", new FlagsReader());
        readers.put("head", new HeadReader());
        readers.put("lore", new LoreReader());
        readers.put("max-stack", new MaxStackSizeReader());
        readers.put("name", new NameReader());
        readers.put("pdc", new PersistentDataReader());
        readers.put("potion", new PotionReader());
        readers.put("type", new TypeReader());
        readers.put("unbreakable", new UnbreakableReader());
    }

    /**
     * Registers a new item property reader.
     *
     * @param key    the key to register the reader for
     * @param reader the reader to register
     */
    public void registerReader(final String key, final ItemPropertyReader reader) {
        readers.put(key, reader);
    }

    /**
     * Gets the item property reader for the given property.
     *
     * @param property the property
     * @return the item property reader
     * @throws QuestException if no item property reader is found for the given property
     */
    public ItemPropertyReader getReader(final String property) throws QuestException {
        final ItemPropertyReader propertyReader = readers.get(property);
        if (propertyReader == null) {
            throw new QuestException("No item property reader found for property: " + property);
        }
        return propertyReader;
    }
}
