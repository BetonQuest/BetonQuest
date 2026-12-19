package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.block.banner.Pattern;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Reads the patterns of a banner.
 */
public class BannerReader implements ItemPropertyReader {

    /**
     * Creates a banner reader.
     */
    public BannerReader() {
    }

    private static String serializePattern(final Pattern pattern) {
        return pattern.getColor().name() + ":" + pattern.getPattern().name();
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final BannerMeta bannerMeta)) {
            return Optional.empty();
        }
        final List<Pattern> patterns = bannerMeta.getPatterns();
        if (patterns.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(patterns.stream()
                .map(BannerReader::serializePattern)
                .collect(Collectors.joining(",")));
    }
}
