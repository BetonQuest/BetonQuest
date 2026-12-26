package org.betonquest.betonquest.quest.placeholder.held.readers;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Reads configured information from a player head.
 */
public class HeadReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public HeadReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final SkullMeta skullMeta)) {
            return Optional.empty();
        }
        final String field = cfg.isEmpty() ? "name" : cfg;
        return switch (field.toLowerCase(Locale.ROOT)) {
            case "name" -> readName(skullMeta);
            case "uuid" -> readUuid(skullMeta);
            case "texture" -> readTexture(skullMeta);
            default -> throw new QuestException("Unknown head field: " + field);
        };
    }

    private Optional<String> readName(final SkullMeta skullMeta) {
        return Optional.ofNullable(skullMeta.getOwningPlayer()).map(OfflinePlayer::getName)
                .or(() -> Optional.ofNullable(skullMeta.getPlayerProfile()).map(PlayerProfile::getName));
    }

    private Optional<String> readUuid(final SkullMeta skullMeta) {
        return Optional.ofNullable(skullMeta.getPlayerProfile()).map(PlayerProfile::getId).map(UUID::toString);
    }

    private Optional<String> readTexture(final SkullMeta skullMeta) {
        final PlayerProfile profile = skullMeta.getPlayerProfile();
        if (profile == null) {
            return Optional.empty();
        }
        return profile.getProperties().stream()
                .filter(property -> "textures".equals(property.getName()))
                .map(ProfileProperty::getValue)
                .findFirst();
    }
}
