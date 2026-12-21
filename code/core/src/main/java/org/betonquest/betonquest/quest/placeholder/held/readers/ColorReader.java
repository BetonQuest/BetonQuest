package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads the color of an item.
 */
public class ColorReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public ColorReader() {
    }

    private static Optional<String> readMaterialColor(final Material material) {
        final String materialName = material.name();
        for (final DyeColor dyeColor : DyeColor.values()) {
            final String prefix = dyeColor.name() + "_";
            if (materialName.startsWith(prefix)) {
                return Optional.of(dyeColor.toString());
            }
        }
        return Optional.empty();
    }

    private static String serializeColor(final Color color) {
        final DyeColor dyeColor = DyeColor.getByColor(color);
        return dyeColor == null ? String.format(Locale.ROOT, "#%06x", color.asRGB()) : dyeColor.toString();
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta instanceof final LeatherArmorMeta leatherArmorMeta) {
            return Optional.of(serializeColor(leatherArmorMeta.getColor()));
        }
        if (itemMeta instanceof final PotionMeta potionMeta) {
            final Color color = potionMeta.getColor();
            if (color != null) {
                return Optional.of(serializeColor(color));
            }
        }
        return readMaterialColor(itemStack.getType());
    }
}
