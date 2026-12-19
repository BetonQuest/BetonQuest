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
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Reads firework effects.
 */
public class FireworkEffectsReader implements ItemPropertyReader {

    /**
     * Creates a firework effects reader.
     */
    public FireworkEffectsReader() {
    }

    private static String serializeEffect(final FireworkEffect effect) {
        return effect.getType().name() + ":" + serializeColors(effect.getColors()) + ":"
                + serializeColors(effect.getFadeColors()) + ":" + effect.hasTrail() + ":" + effect.hasFlicker();
    }

    private static String serializeColors(final List<Color> colors) {
        return colors.stream().map(FireworkEffectsReader::serializeColor).collect(Collectors.joining(";"));
    }

    private static String serializeColor(final Color color) {
        @Nullable final DyeColor dyeColor = DyeColor.getByFireworkColor(color);
        return dyeColor == null ? "#" + Integer.toHexString(color.asRGB()) : dyeColor.name();
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof FireworkMeta) && !(itemMeta instanceof FireworkEffectMeta)) {
            return Optional.empty();
        }
        final List<FireworkEffect> effects = getEffects(itemMeta);
        if (effects.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(effects.stream()
                .map(FireworkEffectsReader::serializeEffect)
                .collect(Collectors.joining(",")));
    }

    private List<FireworkEffect> getEffects(final ItemMeta itemMeta) {
        if (itemMeta instanceof final FireworkMeta fireworkMeta) {
            return fireworkMeta.getEffects();
        }
        if (itemMeta instanceof final FireworkEffectMeta effectMeta && effectMeta.hasEffect()) {
            return List.of(effectMeta.getEffect());
        }
        return List.of();
    }
}
