package org.betonquest.betonquest.mc_1_20_6.scheduler;

import org.betonquest.betonquest.api.scheduler.PlatformScheduler;
import org.betonquest.betonquest.api.scheduler.TaskBuilder;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

/**
 * Scheduler implementation for Folia.
 */
public class FoliaPlatformScheduler implements PlatformScheduler {

    /**
     * Plugin instance.
     */
    private final Plugin plugin;

    /**
     * Constructor for FoliaPlatformScheduler.
     *
     * @param plugin plugin instance
     */
    public FoliaPlatformScheduler(final Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public TaskBuilder global() {
        return new FoliaTaskBuilder(plugin, new FoliaTaskConfiguration(false));
    }

    @Override
    public TaskBuilder async() {
        return new FoliaTaskBuilder(plugin, new FoliaTaskConfiguration(true));
    }

    @Override
    public TaskBuilder forEntity(final Entity entity) {
        return new FoliaTaskBuilder(plugin, new FoliaTaskConfiguration(entity, null));
    }

    @Override
    public TaskBuilder forEntity(final Entity entity, final Runnable retired) {
        return new FoliaTaskBuilder(plugin, new FoliaTaskConfiguration(entity, retired));
    }

    @Override
    public TaskBuilder forChunk(final World world, final int chunkX, final int chunkY) {
        return new FoliaTaskBuilder(plugin, new FoliaTaskConfiguration(world, chunkX, chunkY));
    }

    @Override
    public TaskBuilder forLocation(final Location location) {
        return new FoliaTaskBuilder(plugin, new FoliaTaskConfiguration(location));
    }
}
