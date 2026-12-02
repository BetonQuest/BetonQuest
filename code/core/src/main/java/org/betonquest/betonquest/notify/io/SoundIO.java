package org.betonquest.betonquest.notify.io;

import net.kyori.adventure.text.Component;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.betonquest.betonquest.notify.NotifyIO;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Plays a sound.
 */
public class SoundIO extends NotifyIO {

    /**
     * Create a new Sound IO.
     *
     * @param placeholderManager the {@link PlaceholderManager} to create and resolve placeholders
     * @param pack               the source pack to resolve placeholders
     * @param data               the customization data for sound
     * @throws QuestException when data could not be parsed
     */
    public SoundIO(final PlaceholderManager placeholderManager, @Nullable final QuestPackage pack, final Map<String, String> data) throws QuestException {
        super(placeholderManager, pack, data);
    }

    @Override
    protected void notifyPlayer(final Component message, final OnlineProfile onlineProfile) {
        // Empty
    }
}
