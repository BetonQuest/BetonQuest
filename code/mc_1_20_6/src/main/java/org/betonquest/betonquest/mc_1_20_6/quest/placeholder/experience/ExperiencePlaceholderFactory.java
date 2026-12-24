package org.betonquest.betonquest.mc_1_20_6.quest.placeholder.experience;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.quest.placeholder.OnlinePlaceholderAdapter;
import org.betonquest.betonquest.api.quest.placeholder.PlayerPlaceholder;
import org.betonquest.betonquest.api.quest.placeholder.PlayerPlaceholderFactory;

/**
 * Factory to create experience placeholders from {@link Instruction}s.
 */
public class ExperiencePlaceholderFactory implements PlayerPlaceholderFactory {

    /**
     * Default constructor.
     */
    public ExperiencePlaceholderFactory() {
    }

    @Override
    public PlayerPlaceholder parsePlayer(final Instruction instruction) throws QuestException {
        final Argument<ExperienceMode> mode = instruction.enumeration(ExperienceMode.class)
                .get("mode", ExperienceMode.TOTAL);
        return new OnlinePlaceholderAdapter(new ExperiencePlaceholder(mode));
    }
}
