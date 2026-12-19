package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Reads custom effects from a potion.
 */
public class PotionEffectsReader implements ItemPropertyReader {

    /**
     * Creates a potion effects reader.
     */
    public PotionEffectsReader() {
    }

    private static String serializeEffect(final PotionEffect effect) {
        return effect.getType().getName() + ":" + effect.getAmplifier() + ":" + effect.getDuration();
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final PotionMeta potionMeta)) {
            return Optional.empty();
        }
        final List<PotionEffect> effects = potionMeta.getCustomEffects();
        if (effects.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(effects.stream()
                .map(PotionEffectsReader::serializeEffect)
                .collect(Collectors.joining(",")));
    }
}
