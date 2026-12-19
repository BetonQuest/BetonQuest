package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.DyeColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.Map;
import java.util.Optional;

/**
 * Reads the color of a leather armor item.
 */
public class ColorReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public ColorReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final LeatherArmorMeta leatherArmorMeta)) {
            return Optional.empty();
        }
        final DyeColor dyeColor = DyeColor.getByColor(leatherArmorMeta.getColor());
        return Optional.of(dyeColor == null ? "#" + Integer.toHexString(leatherArmorMeta.getColor().asRGB()) : dyeColor.toString());
    }
}
