package org.betonquest.betonquest.logger.util;

import org.betonquest.betonquest.api.BetonQuestApi;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.lib.logger.SingletonLoggerFactory;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

import java.util.Objects;
import java.util.logging.Logger;

import static org.mockito.Mockito.*;

/**
 * This class provides a {@link BetonQuestLogger} and {@link BetonQuestLoggerFactory} for testing.
 * It can also expose the parent {@link Logger} used for the created BetonQuestLogger
 * and a {@link java.util.logging.Handler} that is registered for the parent logger.
 */
public class BetonQuestLoggerExtension implements BeforeEachCallback, ParameterResolver {

    /**
     * The namespace used to store test-specific state in the {@link ExtensionContext}.
     */
    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(BetonQuestLoggerExtension.class);

    /**
     * The store key for the {@link BetonQuestLogger}.
     */
    private static final String LOGGER_KEY = "logger";

    /**
     * The store key for the {@link BetonQuestLoggerFactory}.
     */
    private static final String LOGGER_FACTORY_KEY = "loggerFactory";

    /**
     * The store key for the {@link BetonQuestApi}.
     */
    private static final String API_KEY = "api";

    /**
     * Default {@link BetonQuestLoggerExtension} Constructor.
     */
    public BetonQuestLoggerExtension() {
    }

    /**
     * Creates an anonymous and silent logger. This is an optimal way to obtain a logger for testing.
     *
     * @return a silent logger
     */
    public static Logger getSilentLogger() {
        final Logger logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        return logger;
    }

    @Override
    public void beforeEach(final ExtensionContext context) {
        final BetonQuestLogger logger = mock(BetonQuestLogger.class);
        final BetonQuestLoggerFactory loggerFactory = new SingletonLoggerFactory(logger);
        final BetonQuestApi betonQuestApi = mock(BetonQuestApi.class);
        lenient().when(betonQuestApi.loggerFactory()).thenReturn(loggerFactory);
        final ExtensionContext.Store store = context.getStore(NAMESPACE);
        store.put(LOGGER_KEY, logger);
        store.put(LOGGER_FACTORY_KEY, loggerFactory);
        store.put(API_KEY, betonQuestApi);
    }

    @Override
    public boolean supportsParameter(final ParameterContext parameterContext, final ExtensionContext extensionContext) {
        return parameterContext.getParameter().getType() == BetonQuestApi.class
                || parameterContext.getParameter().getType() == BetonQuestLogger.class
                || parameterContext.getParameter().getType() == BetonQuestLoggerFactory.class;
    }

    @Override
    @Nullable
    public Object resolveParameter(final ParameterContext parameterContext, final ExtensionContext extensionContext) {
        final ExtensionContext.Store store = extensionContext.getStore(NAMESPACE);
        if (parameterContext.getParameter().getType() == BetonQuestApi.class) {
            return Objects.requireNonNull(store.get(API_KEY, BetonQuestApi.class));
        }
        if (parameterContext.getParameter().getType() == BetonQuestLogger.class) {
            return Objects.requireNonNull(store.get(LOGGER_KEY, BetonQuestLogger.class));
        }
        if (parameterContext.getParameter().getType() == BetonQuestLoggerFactory.class) {
            return Objects.requireNonNull(store.get(LOGGER_FACTORY_KEY, BetonQuestLoggerFactory.class));
        }
        return null;
    }
}
