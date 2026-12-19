package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Reads the enchantments of an item.
 */
public class EnchantmentsReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public EnchantmentsReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        final Map<Enchantment, Integer> enchantments = itemMeta instanceof final EnchantmentStorageMeta storageMeta
                ? storageMeta.getStoredEnchants() : itemMeta.getEnchants();
        if (enchantments.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(enchantments.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(Enchantment::getKey)))
                .map(entry -> entry.getKey().toString() + ":" + entry.getValue())
                .collect(Collectors.joining(",")));
    }
}
