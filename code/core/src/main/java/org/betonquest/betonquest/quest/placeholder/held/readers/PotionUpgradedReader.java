package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;

import java.util.Map;
import java.util.Optional;

/**
 * Reads whether a potion's base type is upgraded.
 */
public class PotionUpgradedReader implements ItemPropertyReader {

    /**
     * Creates a potion upgraded reader.
     */
    public PotionUpgradedReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final PotionMeta potionMeta)) {
            return Optional.empty();
        }
        return Optional.of(String.valueOf(potionMeta.getBasePotionData().isUpgraded()));
    }
}