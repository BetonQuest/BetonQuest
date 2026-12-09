package org.betonquest.betonquest.testing;

import org.betonquest.betonquest.api.BetonQuestApi;
import org.betonquest.betonquest.api.integration.Integration;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;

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
        final BetonQuestLogger log = api.loggerFactory().create(BundledTesting.class);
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
