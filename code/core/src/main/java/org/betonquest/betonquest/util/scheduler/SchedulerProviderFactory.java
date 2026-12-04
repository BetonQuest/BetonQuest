package org.betonquest.betonquest.util.scheduler;

import org.bukkit.Server;
import org.bukkit.plugin.Plugin;

/**
 * Creates the {@link SchedulerProvider} matching the running server.
 */
public final class SchedulerProviderFactory {

    /**
     * The plugin owning all scheduled tasks.
     */
    private final Plugin plugin;

    /**
     * The server to detect Folia on.
     */
    private final Server server;

    /**
     * Creates a factory for the given plugin and server.
     *
     * @param plugin the plugin owning all scheduled tasks
     * @param server the server to inspect
     */
    public SchedulerProviderFactory(final Plugin plugin, final Server server) {
        this.plugin = plugin;
        this.server = server;
    }

    /**
     * Creates a Folia provider when Folia is running, otherwise a Bukkit provider.
     *
     * @return the provider for the current server
     */
    public SchedulerProvider create() {
        if (FoliaSchedulerProvider.isFolia(server)) {
            return new FoliaSchedulerProvider(plugin, server);
        }
        return new BukkitSchedulerProvider(plugin, server.getScheduler());
    }
}
