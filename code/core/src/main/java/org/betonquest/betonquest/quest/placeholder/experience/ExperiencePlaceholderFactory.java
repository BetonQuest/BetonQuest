package org.betonquest.betonquest.quest.placeholder.experience;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.quest.placeholder.OnlinePlaceholderAdapter;
import org.betonquest.betonquest.api.quest.placeholder.PlayerPlaceholder;
import org.betonquest.betonquest.api.quest.placeholder.PlayerPlaceholderFactory;

/**
 * Factory to create experience placeholders from {@link Instruction}s.
 */
public class ExperiencePlaceholderFactory implements PlayerPlaceholderFactory {

    /**
     * Create a new experience placeholder factory.
     */
    public ExperiencePlaceholderFactory() {
    }

    @Override
    public PlayerPlaceholder parsePlayer(final Instruction instruction) throws QuestException {
        final FlagArgument<Boolean> level = instruction.bool().getFlag("level", true);
        return new OnlinePlaceholderAdapter(new ExperiencePlaceholder(level));
    }
}
