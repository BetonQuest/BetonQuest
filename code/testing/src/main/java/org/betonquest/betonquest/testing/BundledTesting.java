package org.betonquest.betonquest.testing;

import org.betonquest.betonquest.api.BetonQuestApi;
import org.betonquest.betonquest.api.integration.Integration;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.testing.element.action.test.ConditionTestActionFactory;

/**
 * Allows registering test features with BetonQuest.
 */
public class BundledTesting implements Integration {

    /**
     * Creates the bundled testing integration.
     */
    public BundledTesting() {
    }

    @Override
    public void enable(final BetonQuestApi api) {
        final BetonQuestLoggerFactory loggerFactory = api.loggerFactory();

        api.actions().registry().registerCombined("test", new ConditionTestActionFactory(loggerFactory, api.conditions().manager()));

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
