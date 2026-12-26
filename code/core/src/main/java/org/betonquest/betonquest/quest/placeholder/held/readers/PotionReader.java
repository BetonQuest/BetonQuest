package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads configured potion data.
 */
public class PotionReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public PotionReader() {
    }

    private static String serializeEffect(final PotionEffect effect) {
        return effect.getType().getName().toLowerCase(Locale.ROOT) + ":" + effect.getAmplifier() + ":" + effect.getDuration();
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final PotionMeta potionMeta)) {
            return Optional.empty();
        }
        final String field = cfg.isEmpty() ? "type" : cfg;
        return switch (field.toLowerCase(Locale.ROOT)) {
            case "type" -> Optional.of(potionMeta.getBasePotionData().getType().name());
            case "effects" ->
                    RangePredicate.processSelection(potionMeta.getCustomEffects(), selection, PotionReader::serializeEffect);
            default -> throw new QuestException("Unknown potion field: " + field);
        };
    }
}
