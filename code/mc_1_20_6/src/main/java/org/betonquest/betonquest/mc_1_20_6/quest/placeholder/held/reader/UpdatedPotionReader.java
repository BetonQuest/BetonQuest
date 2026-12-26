package org.betonquest.betonquest.mc_1_20_6.quest.placeholder.held.reader;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.betonquest.betonquest.quest.placeholder.held.readers.RangePredicate;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads configured potion data.
 */
public class UpdatedPotionReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public UpdatedPotionReader() {
    }

    private static String serializeEffect(final PotionEffect effect) {
        return effect.getType().getKey().asMinimalString() + ":" + effect.getAmplifier() + ":" + effect.getDuration();
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final PotionMeta potionMeta)) {
            return Optional.empty();
        }
        final String field = cfg.isEmpty() ? "type" : cfg;
        final PotionType basePotionType = potionMeta.getBasePotionType();
        return switch (field.toLowerCase(Locale.ROOT)) {
            case "type" -> readType(basePotionType);
            case "effects" ->
                    RangePredicate.processSelection(potionMeta.getCustomEffects(), selection, UpdatedPotionReader::serializeEffect);
            default -> throw new QuestException("Unknown potion field: " + field);
        };
    }

    private Optional<String> readType(@Nullable final PotionType basePotionType) {
        return basePotionType == null ? Optional.empty() : Optional.of(basePotionType.getKey().asMinimalString());
    }
}
