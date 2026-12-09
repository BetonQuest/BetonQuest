package org.betonquest.betonquest.config.migrator.from2to3;

import org.betonquest.betonquest.lib.config.patcher.migration.QuestMigration;
import org.betonquest.betonquest.lib.config.quest.Quest;
import org.bukkit.configuration.InvalidConfigurationException;

/**
 * Migrates the deprecated {@code check} condition to implicit conditions.
 * <p>
 * Converts {@code "check ^condition1 ^condition2"} to a YAML section with numbered sub-keys:
 * <pre>
 * conditions:
 *   myCheck:
 *     1: "condition1"
 *     2: "condition2"
 * </pre>
 */
public class CheckConditionMigrator implements QuestMigration {

    /**
     * Creates a new instance of the CheckConditionMigrator.
     */
    public CheckConditionMigrator() {
    }

    @Override
    public void migrate(final Quest quest) throws InvalidConfigurationException {
        expandToSubSection(quest.getQuestConfig(), "conditions", "check ",
                CaretSeparatedInstructionMigrator::splitInstructions);
    }
}
