package org.betonquest.betonquest.quest.placeholder.held.readers;

import com.destroystokyo.paper.profile.PlayerProfile;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Reads a player head's owner name or UUID.
 */
public class HeadOwnerReader implements ItemPropertyReader {

    /**
     * The owner field to return.
     */
    private final String ownerField;

    /**
     * Creates a head owner reader.
     *
     * @param ownerField the owner field to read
     */
    public HeadOwnerReader(final String ownerField) {
        this.ownerField = ownerField;
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final SkullMeta skullMeta)) {
            return Optional.empty();
        }
        return "uuid".equalsIgnoreCase(ownerField) ? readUuid(skullMeta) : readName(skullMeta);
    }

    private Optional<String> readName(final SkullMeta skullMeta) {
        final OfflinePlayer owner = skullMeta.getOwningPlayer();
        return owner == null ? Optional.empty() : Optional.ofNullable(owner.getName());
    }

    private Optional<String> readUuid(final SkullMeta skullMeta) {
        final PlayerProfile profile = skullMeta.getPlayerProfile();
        if (profile == null) {
            return Optional.empty();
        }
        final UUID playerId = profile.getId();
        return playerId == null ? Optional.empty() : Optional.of(playerId.toString());
    }
}
