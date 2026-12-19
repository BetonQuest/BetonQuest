package org.betonquest.betonquest.quest.placeholder.held.readers;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Map;
import java.util.Optional;

/**
 * Reads the encoded texture of a player head.
 */
public class HeadTextureReader implements ItemPropertyReader {

    /**
     * Creates a head texture reader.
     */
    public HeadTextureReader() {
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final Map<String, String> meta, final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final SkullMeta skullMeta)) {
            return Optional.empty();
        }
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
