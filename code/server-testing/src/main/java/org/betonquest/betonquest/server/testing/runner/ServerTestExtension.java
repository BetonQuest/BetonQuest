package org.betonquest.betonquest.server.testing.runner;

import org.betonquest.betonquest.api.BetonQuestApi;
import org.betonquest.betonquest.api.BetonQuestApiService;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

/**
 * Provides {@link ServerThread} and {@link BetonQuestApi} parameters to server-side tests.
 */
public final class ServerTestExtension implements ParameterResolver {

    /**
     * Creates the extension.
     */
    public ServerTestExtension() {
    }

    @Override
    public boolean supportsParameter(final ParameterContext parameterContext, final ExtensionContext extensionContext) {
        final Class<?> type = parameterContext.getParameter().getType();
        return type == ServerThread.class || type == BetonQuestApi.class;
    }

    @Override
    public Object resolveParameter(final ParameterContext parameterContext, final ExtensionContext extensionContext) {
        final JavaPlugin plugin = JavaPlugin.getPlugin(ServerTestingPlugin.class);
        if (parameterContext.getParameter().getType() == ServerThread.class) {
            return new ServerThread(plugin);
        }
        return BetonQuestApiService.get()
                .map(service -> service.api(plugin))
                .orElseThrow(() -> new ParameterResolutionException("The BetonQuest API service is not available"));
    }
}
