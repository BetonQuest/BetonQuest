package org.betonquest.betonquest.mc_1_20_6.quest.placeholder.experience;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.quest.placeholder.OnlinePlaceholder;
import org.bukkit.entity.Player;

/**
 * Placeholder for accessing a player's experience.
 */
public class ExperiencePlaceholder implements OnlinePlaceholder {

    /**
     * The mode to use.
     */
    private final Argument<ExperienceMode> mode;

    /**
     * Creates a new experience placeholder with the given mode.
     *
     * @param mode the mode to use
     */
    public ExperiencePlaceholder(final Argument<ExperienceMode> mode) {
        this.mode = mode;
    }

    @Override
    public String getValue(final OnlineProfile profile) throws QuestException {
        final Player player = profile.getPlayer();
        return mode.getValue(profile).getValue(player);
    }
}
