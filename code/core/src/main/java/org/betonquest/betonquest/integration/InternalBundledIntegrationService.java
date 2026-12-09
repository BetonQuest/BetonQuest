package org.betonquest.betonquest.integration;

import org.betonquest.betonquest.api.integration.Integration;

/**
 * Creates integrations from optional bundled modules.
 */
@FunctionalInterface
public interface InternalBundledIntegrationService {

    /**
     * Creates the integration provided by this factory.
     *
     * @return the integration
     */
    Integration create();
}
