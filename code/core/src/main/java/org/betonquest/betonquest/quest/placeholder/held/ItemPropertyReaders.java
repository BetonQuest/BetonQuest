package org.betonquest.betonquest.quest.placeholder.held;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.quest.placeholder.held.readers.AmountReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.BannerReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.BookAuthorReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.BookGenerationReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.BookPagesReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.BookTitleReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.ColorReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.CustomModelDataReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.DurabilityReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.EnchantmentsReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.FireworkEffectsReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.FireworkPowerReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.FlagsReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.HeadOwnerReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.HeadTextureReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.LoreReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.MaxDurabilityReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.MaxStackSizeReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.NameReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.PersistentDataReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.PotionEffectsReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.PotionExtendedReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.PotionTypeReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.PotionUpgradedReader;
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
    private final Map<String, ItemPropertyReader> readers;

    /**
     * Constructs a new instance of ItemPropertyReaders.
     */
    public ItemPropertyReaders() {
        this.readers = new HashMap<>();
        registerDefaultReaders();
    }

    private void registerDefaultReaders() {
        readers.put("amount", new AmountReader());
        readers.put("banner", new BannerReader());
        readers.put("book-author", new BookAuthorReader());
        readers.put("book-generation", new BookGenerationReader());
        readers.put("book-pages", new BookPagesReader());
        readers.put("book-title", new BookTitleReader());
        readers.put("color", new ColorReader());
        readers.put("model", new CustomModelDataReader());
        readers.put("durability", new DurabilityReader());
        readers.put("enchants", new EnchantmentsReader());
        readers.put("firework-effects", new FireworkEffectsReader());
        readers.put("firework-power", new FireworkPowerReader());
        readers.put("flags", new FlagsReader());
        readers.put("head-owner-name", new HeadOwnerReader("name"));
        readers.put("head-owner-uuid", new HeadOwnerReader("uuid"));
        readers.put("head-texture", new HeadTextureReader());
        readers.put("lore", new LoreReader());
        readers.put("max-durability", new MaxDurabilityReader());
        readers.put("max-stack", new MaxStackSizeReader());
        readers.put("name", new NameReader());
        readers.put("pdc", new PersistentDataReader());
        readers.put("potion-effects", new PotionEffectsReader());
        readers.put("potion-extended", new PotionExtendedReader());
        readers.put("potion-type", new PotionTypeReader());
        readers.put("potion-upgraded", new PotionUpgradedReader());
        readers.put("type", new TypeReader());
        readers.put("unbreakable", new UnbreakableReader());
    }

    /**
     * Gets the item property reader for the given property.
     *
     * @param property the property
     * @return the item property reader, or null if not found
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
