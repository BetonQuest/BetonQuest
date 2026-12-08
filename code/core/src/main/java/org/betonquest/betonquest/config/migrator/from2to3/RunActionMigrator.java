package org.betonquest.betonquest.config.migrator.from2to3;

import org.betonquest.betonquest.lib.config.patcher.migration.QuestMigration;
import org.betonquest.betonquest.lib.config.quest.Quest;
import org.bukkit.configuration.InvalidConfigurationException;

/**
 * Migrates the deprecated {@code run} action to implicit actions.
 * <p>
 * Converts {@code "run ^action1 ^action2"} to a YAML section with numbered sub-keys:
 * <pre>
 * actions:
 *   myRun:
 *     1: "action1"
 *     2: "action2"
 * </pre>
 */
public class RunActionMigrator implements QuestMigration {

    /**
     * Creates a new RunAction migrator.
     */
    public RunActionMigrator() {
    }

    @Override
    public void migrate(final Quest quest) throws InvalidConfigurationException {
        expandToSubSection(quest.getQuestConfig(), "actions", "run ",
                CaretSeparatedInstructionMigrator::splitInstructions);
    }
}
