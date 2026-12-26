package org.betonquest.betonquest.mc_1_20_6.scheduler;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.betonquest.betonquest.api.scheduler.PlatformTask;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Holds configuration for a Folia task and enables execution.
 *
 * @param handle the scheduler handle to execute the task with
 */
public record FoliaTaskConfiguration(FoliaSchedulerHandle handle) {

    /**
     * Creates a new Folia task configuration with the specified asynchronous flag.
     * Tasks that are not asynchronous will be executed globally.
     *
     * @param async whether the task should be executed asynchronously
     */
    public FoliaTaskConfiguration(final boolean async) {
        this((plugin, task, delay, period) -> {
            if (!async) {
                plugin.getServer().getGlobalRegionScheduler().runAtFixedRate(plugin, task, delay, period);
            }
            if (period > 0) {
                return plugin.getServer().getAsyncScheduler().runAtFixedRate(plugin, task, delay * 50, period * 50, TimeUnit.MILLISECONDS);
            }
            if (delay > 0) {
                return plugin.getServer().getAsyncScheduler().runDelayed(plugin, task, delay * 50, TimeUnit.MILLISECONDS);
            }
            return plugin.getServer().getAsyncScheduler().runNow(plugin, task);
        });
    }

    /**
     * Creates a new Folia task configuration with the specified entity and optional retired runnable.
     *
     * @param entity  the entity for which the task is scheduled, or null if not applicable
     * @param retired the runnable to be executed when the task is retired, or null if not applicable
     */
    public FoliaTaskConfiguration(final Entity entity, @Nullable final Runnable retired) {
        this((plugin, task, delay, period) -> {
            if (period > 0) {
                return entity.getScheduler().runAtFixedRate(plugin, task, retired, delay, period);
            }
            if (delay > 0) {
                return entity.getScheduler().runDelayed(plugin, task, retired, delay);
            }
            return entity.getScheduler().run(plugin, task, retired);
        });
    }

    /**
     * Creates a new Folia task configuration for a specific chunk.
     *
     * @param world  the world in which the chunk is located, or null if not applicable
     * @param chunkX the X coordinate of the chunk
     * @param chunkZ the Y coordinate of the chunk
     */
    public FoliaTaskConfiguration(final World world, final int chunkX, final int chunkZ) {
        this((plugin, task, delay, period) -> {
            if (period > 0) {
                return plugin.getServer().getRegionScheduler().runAtFixedRate(plugin, world, chunkX, chunkZ, task, delay, period);
            }
            if (delay > 0) {
                return plugin.getServer().getRegionScheduler().runDelayed(plugin, world, chunkX, chunkZ, task, delay);
            }
            return plugin.getServer().getRegionScheduler().run(plugin, world, chunkX, chunkZ, task);
        });
    }

    /**
     * Creates a new Folia task configuration for a specific location.
     *
     * @param location the location for which the task is scheduled, or null if not applicable
     */
    public FoliaTaskConfiguration(final Location location) {
        this((plugin, task, delay, period) -> {
            if (period > 0) {
                return plugin.getServer().getRegionScheduler().runAtFixedRate(plugin, location, task, delay, period);
            }
            if (delay > 0) {
                return plugin.getServer().getRegionScheduler().runDelayed(plugin, location, task, delay);
            }
            return plugin.getServer().getRegionScheduler().run(plugin, location, task);
        });
    }

    /**
     * Runs the task with the given delay and period.
     *
     * @param plugin the plugin that schedules the task
     * @param task   the task to run
     * @param delay  the delay before the task is run
     * @param period the period at which the task is repeated
     * @return the scheduled {@link PlatformTask}
     */
    public Optional<PlatformTask> run(final Plugin plugin, final Consumer<PlatformTask> task, final long delay, final long period) {
        final ScheduledTask result = handle().run(plugin, scheduledTask -> task.accept(new FoliaTask(scheduledTask)), delay, period);
        return Optional.ofNullable(result).map(FoliaTask::new);
    }

    /**
     * Interface for handling Folia scheduler tasks.
     */
    private interface FoliaSchedulerHandle {

        @Nullable
        ScheduledTask run(final Plugin plugin, final Consumer<ScheduledTask> task, final long delay, final long period);
    }
}
