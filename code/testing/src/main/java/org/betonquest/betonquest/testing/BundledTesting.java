package org.betonquest.betonquest.testing;

import org.betonquest.betonquest.api.BetonQuestApi;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.lib.integration.IntegrationTemplate;
import org.betonquest.betonquest.testing.element.action.test.ActionTestActionFactory;
import org.betonquest.betonquest.testing.element.action.test.ConditionTestActionFactory;
import org.betonquest.betonquest.testing.element.action.test.PlaceholderTestActionFactory;

import java.io.IOException;

/**
 * Allows registering test features with BetonQuest.
 */
public class BundledTesting extends IntegrationTemplate {

    /**
     * Creates the bundled testing integration.
     */
    public BundledTesting() {
        super();
    }

    @Override
    public void enable(final BetonQuestApi api) throws QuestException {
        final BetonQuestLoggerFactory loggerFactory = api.loggerFactory();

        nullableAction("condition", new ConditionTestActionFactory(loggerFactory, api.conditions().manager()));
        nullableAction("action", new ActionTestActionFactory(loggerFactory, api.actions().manager(), api.conditions().manager()));
        nullableAction("placeholder", new PlaceholderTestActionFactory(loggerFactory, api.placeholders().manager()));

        try {
            BundledTestingSource.updateTestPackage(api.bukkit().plugin());
        } catch (final IOException e) {
            throw new QuestException("An error occurred while updating the test package: %s".formatted(e.getMessage()), e);
        }

        registerFeatures(api, "test_");

        final BetonQuestLogger log = loggerFactory.create(BundledTesting.class);
        log.info("Bundled testing module enabled.");
    }

    @Override
    public void postEnable(final BetonQuestApi api) {
        // Empty
    }

    @Override
    public void disable() {
        // Empty
    }
}
