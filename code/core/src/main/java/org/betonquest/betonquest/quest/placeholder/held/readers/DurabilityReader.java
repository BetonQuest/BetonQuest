package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.Map;
import java.util.Optional;

/**
 * Reads the remaining durability of an item.
 */
public class DurabilityReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public DurabilityReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final int maxDurability = itemStack.getType().getMaxDurability();
        if (!(itemStack.getItemMeta() instanceof final Damageable damageable)) {
            return Optional.of(String.valueOf(maxDurability));
        }
        return Optional.of(String.valueOf(maxDurability - damageable.getDamage()));
    }
}
