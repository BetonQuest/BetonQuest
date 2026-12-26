package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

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
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            return Optional.empty();
        }
        final List<Map.Entry<Enchantment, Integer>> enchantments = getEnchantments(itemMeta, cfg.equalsIgnoreCase("sorted"));
        return RangePredicate.processSelection(enchantments, selection, entry -> entry.getKey().getKey() + ":" + entry.getValue());
    }

    private List<Map.Entry<Enchantment, Integer>> getEnchantments(final ItemMeta itemMeta, final boolean sorted) {
        final Map<Enchantment, Integer> enchantments = itemMeta instanceof final EnchantmentStorageMeta storageMeta
                ? storageMeta.getStoredEnchants() : itemMeta.getEnchants();
        final Stream<Map.Entry<Enchantment, Integer>> entryStream = enchantments.entrySet().stream();
        return sorted ? entryStream.sorted(Map.Entry.comparingByKey(Comparator.comparing(Enchantment::getKey))).toList()
                : entryStream.toList();
    }
}
