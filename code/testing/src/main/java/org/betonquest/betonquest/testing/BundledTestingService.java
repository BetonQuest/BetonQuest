package org.betonquest.betonquest.testing;

import org.betonquest.betonquest.api.integration.Integration;
import org.betonquest.betonquest.integration.InternalBundledIntegrationService;

/**
 * Creates the bundled testing integration.
 */
public class BundledTestingService implements InternalBundledIntegrationService {

    /**
     * Creates a factory for the bundled testing integration.
     */
    public BundledTestingService() {
    }

    @Override
    public Integration create() {
        return new BundledTesting();
    }
}
