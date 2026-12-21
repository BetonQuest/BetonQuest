package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.block.banner.Pattern;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads the patterns of a banner.
 */
public class BannerReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public BannerReader() {
    }

    private static String serializePattern(final Pattern pattern) {
        return pattern.getColor().name() + ":" + pattern.getPattern().name();
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final BannerMeta bannerMeta)) {
            return Optional.empty();
        }
        return RangePredicate.processSelection(bannerMeta.getPatterns(), selection, BannerReader::serializePattern);
    }
}
