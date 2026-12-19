package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;
import java.util.Optional;

/**
 * Reads the power of a firework rocket.
 */
public class FireworkPowerReader implements ItemPropertyReader {

    /**
     * Creates a firework power reader.
     */
    public FireworkPowerReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final FireworkMeta fireworkMeta)) {
            return Optional.empty();
        }
        return Optional.of(String.valueOf(fireworkMeta.getPower()));
    }
}