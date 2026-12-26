package org.betonquest.betonquest.lib.scheduler;

import org.betonquest.betonquest.api.scheduler.PlatformScheduler;
import org.betonquest.betonquest.api.scheduler.TaskBuilder;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

/**
 * Default implementation of the {@link PlatformScheduler} interface.
 */
public class DefaultPlatformScheduler implements PlatformScheduler {

    /**
     * The plugin instance.
     */
    private final Plugin plugin;

    /**
     * Constructor for DefaultPlatformScheduler.
     *
     * @param plugin the plugin instance
     */
    public DefaultPlatformScheduler(final Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public TaskBuilder global() {
        return new DefaultTaskBuilder(plugin, false);
    }

    @Override
    public TaskBuilder async() {
        return new DefaultTaskBuilder(plugin, true);
    }

    @Override
    public TaskBuilder forEntity(final Entity entity) {
        return new DefaultTaskBuilder(plugin, false);
    }

    @Override
    public TaskBuilder forEntity(final Entity entity, final Runnable retired) {
        return new DefaultTaskBuilder(plugin, false);
    }

    @Override
    public TaskBuilder forChunk(final World world, final int chunkX, final int chunkY) {
        return new DefaultTaskBuilder(plugin, false);
    }

    @Override
    public TaskBuilder forLocation(final Location location) {
        return new DefaultTaskBuilder(plugin, false);
    }
}
