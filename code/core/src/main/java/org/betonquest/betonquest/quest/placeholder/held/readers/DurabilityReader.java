package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads the remaining durability of an item.
 */
public class DurabilityReader implements ItemPropertyReader {

    /**
     * The field for reading remaining durability.
     */
    private static final String REMAINING_FIELD = "remaining";

    /**
     * The field for reading maximum durability.
     */
    private static final String MAX_FIELD = "max";

    /**
     * Default constructor.
     */
    public DurabilityReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final int maxDurability = itemStack.getType().getMaxDurability();
        final String field = cfg.isEmpty() ? REMAINING_FIELD : cfg;
        return switch (field.toLowerCase(Locale.ROOT)) {
            case REMAINING_FIELD -> readRemaining(itemStack, maxDurability);
            case MAX_FIELD -> Optional.of(String.valueOf(maxDurability));
            default -> throw new QuestException("Unknown durability field: " + field);
        };
    }

    private Optional<String> readRemaining(final ItemStack itemStack, final int maxDurability) {
        if (!(itemStack.getItemMeta() instanceof final Damageable damageable)) {
            return Optional.empty();
        }
        return Optional.of(String.valueOf(maxDurability - damageable.getDamage()));
    }
}
