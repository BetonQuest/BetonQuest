package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.FireworkEffect;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkEffectMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Reads configured firework data.
 */
public class FireworkReader implements ItemPropertyReader {

    /**
     * The field for reading firework effects.
     */
    private static final String EFFECTS_FIELD = "effects";

    /**
     * The field for reading firework power.
     */
    private static final String POWER_FIELD = "power";

    /**
     * Default constructor.
     */
    public FireworkReader() {
    }

    private static String serializeEffect(final FireworkEffect effect) {
        return effect.getType().name() + ":" + serializeColors(effect.getColors()) + ":"
                + serializeColors(effect.getFadeColors()) + ":" + effect.hasTrail() + ":" + effect.hasFlicker();
    }

    private static String serializeColors(final List<Color> colors) {
        return colors.stream().map(FireworkReader::serializeColor).collect(Collectors.joining(";"));
    }

    private static String serializeColor(final Color color) {
        final DyeColor dyeColor = DyeColor.getByFireworkColor(color);
        return dyeColor == null ? String.format(Locale.ROOT, "#%06x", color.asRGB()) : dyeColor.toString();
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof FireworkMeta) && !(itemMeta instanceof FireworkEffectMeta)) {
            return Optional.empty();
        }
        final String field = cfg.isEmpty() ? EFFECTS_FIELD : cfg;
        if (POWER_FIELD.equalsIgnoreCase(field)) {
            if (itemMeta instanceof final FireworkMeta fireworkMeta) {
                return Optional.of(String.valueOf(fireworkMeta.getPower()));
            }
            return Optional.empty();
        }
        if (!EFFECTS_FIELD.equalsIgnoreCase(field)) {
            throw new QuestException("Unknown firework field: " + field);
        }
        return RangePredicate.processSelection(getEffects(itemMeta), selection, FireworkReader::serializeEffect);
    }

    private List<FireworkEffect> getEffects(final ItemMeta itemMeta) {
        if (itemMeta instanceof final FireworkMeta fireworkMeta) {
            return fireworkMeta.getEffects();
        }
        if (itemMeta instanceof final FireworkEffectMeta effectMeta && effectMeta.hasEffect()) {
            final FireworkEffect effect = effectMeta.getEffect();
            if (effect != null) {
                return List.of(effect);
            }
        }
        return List.of();
    }
}
