package org.betonquest.betonquest.quest.placeholder.constant;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.quest.placeholder.NullablePlaceholderAdapter;
import org.betonquest.betonquest.api.quest.placeholder.PlayerPlaceholder;
import org.betonquest.betonquest.api.quest.placeholder.PlayerPlaceholderFactory;
import org.betonquest.betonquest.api.quest.placeholder.PlayerlessPlaceholder;
import org.betonquest.betonquest.api.quest.placeholder.PlayerlessPlaceholderFactory;
import org.bukkit.configuration.ConfigurationSection;

/**
 * A factory for creating constant placeholders.
 */
public class ConstantPlaceholderFactory implements PlayerPlaceholderFactory, PlayerlessPlaceholderFactory {

    /**
     * Create a new constant placeholder factory.
     */
    public ConstantPlaceholderFactory() {
    }

    @Override
    public PlayerPlaceholder parsePlayer(final Instruction instruction) throws QuestException {
        return parseConstantPlaceholder(instruction);
    }

    @Override
    public PlayerlessPlaceholder parsePlayerless(final Instruction instruction) throws QuestException {
        return parseConstantPlaceholder(instruction);
    }

    private NullablePlaceholderAdapter parseConstantPlaceholder(final Instruction instruction) throws QuestException {
        final ConfigurationSection section = instruction.getPackage().getConfig().getConfigurationSection("constants");
        if (section == null) {
            throw new QuestException("Section 'constants' does not exist in the QuestPackage");
        }
        final Argument<String> constant = instruction.string()
                .invalidate(section::isConfigurationSection, "Path '%s' is not a constant but a configuration section")
                .validate(section::contains, "Constant '%s' does not exist in the 'constants' section")
                .map(section::getString).get();
        return new NullablePlaceholderAdapter(new ConstantPlaceholder(instruction.chainForArgument(constant.getValue(null)).string().get()));
    }
}
