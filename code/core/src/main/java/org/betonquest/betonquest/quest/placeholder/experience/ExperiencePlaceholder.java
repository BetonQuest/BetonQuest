package org.betonquest.betonquest.quest.placeholder.experience;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.quest.placeholder.OnlinePlaceholder;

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
        if (level.getValue(profile).orElse(false)) {
            return String.valueOf(profile.getPlayer().getLevel());
        }
        return String.valueOf(profile.getPlayer().getTotalExperience());
    }
}
