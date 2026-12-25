package org.betonquest.betonquest.quest.placeholder.experience;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.quest.placeholder.OnlinePlaceholder;
import org.bukkit.entity.Player;

/**
 * Placeholder for experience.
 */
public class ExperiencePlaceholder implements OnlinePlaceholder {

    /**
     * Flag argument for level.
     */
    private final FlagArgument<Boolean> level;

    /**
     * Default constructor.
     *
     * @param level flag argument for level
     */
    public ExperiencePlaceholder(final FlagArgument<Boolean> level) {
        this.level = level;
    }

    @Override
    public String getValue(final OnlineProfile profile) throws QuestException {
        final Player player = profile.getPlayer();
        if (level.getValue(profile).orElse(false)) {
            return String.valueOf(player.getLevel());
        }
        //has to wait until paper 1.20.6+
        return String.valueOf(player.getTotalExperience());
    }
}
