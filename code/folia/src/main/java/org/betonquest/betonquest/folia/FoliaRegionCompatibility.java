package org.betonquest.betonquest.folia;

import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler;
import io.papermc.paper.threadedregions.scheduler.RegionScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.betonquest.betonquest.api.scheduler.FoliaCompatibility;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * {@link FoliaCompatibility} that schedules every task on the Folia region scheduler responsible for it.
 * <ul>
 *     <li>Global work runs on the global region scheduler.</li>
 *     <li>Entity work runs on the entity scheduler, which follows the entity between regions.</li>
 *     <li>Location work runs on the region scheduler of the chunk containing the location,
 *     even when no player is near.</li>
 *     <li>Async work runs on the async scheduler, with ticks converted to milliseconds.</li>
 * </ul>
 * Folia requires an initial delay of at least one tick for repeating tasks, so a zero delay is raised to one
 * tick there.
 * Region tasks have no bulk cancel in the Folia API, so {@link #cancelTasks()} cancels only the global and async tasks.
 * Region and entity tasks are cancelled through their handles, and Folia cancels the rest when the plugin disables.
 */
public final class FoliaRegionCompatibility implements FoliaCompatibility {

    /**
     * Milliseconds in one server tick.
     */
    private static final long MILLIS_PER_TICK = 50L;

    /**
     * The plugin owning all scheduled tasks.
     */
    private final Plugin plugin;

    /**
     * The server that exposes the Folia schedulers.
     */
    private final Server server;

    /**
     * Creates a compatibility layer for the given plugin on a Folia server.
     *
     * @param plugin the plugin owning all scheduled tasks
     * @param server the Folia server
     */
    public FoliaRegionCompatibility(final Plugin plugin, final Server server) {
        this.plugin = plugin;
        this.server = server;
    }

    private static ScheduledTaskHandle handle(final ScheduledTask task) {
        if (task == null) {
            return ScheduledTaskHandle.noop();
        }
        return task::cancel;
    }

    private static Consumer<ScheduledTask> consumer(final Runnable task) {
        return ignored -> task.run();
    }

    private static Runnable orNoOp(@Nullable final Runnable task) {
        return task == null ? () -> { } : task;
    }

    @Override
    public ScheduledTaskHandle runGlobal(final Runnable task, final long delayTicks, final long periodTicks) {
        final GlobalRegionScheduler scheduler = server.getGlobalRegionScheduler();
        if (periodTicks > 0) {
            return handle(scheduler.runAtFixedRate(plugin, consumer(task), Math.max(1L, delayTicks), periodTicks));
        }
        if (delayTicks > 0) {
            return handle(scheduler.runDelayed(plugin, consumer(task), delayTicks));
        }
        return handle(scheduler.run(plugin, consumer(task)));
    }

    @Override
    public ScheduledTaskHandle runAsync(final Runnable task, final long delayTicks, final long periodTicks) {
        final AsyncScheduler scheduler = server.getAsyncScheduler();
        if (periodTicks > 0) {
            return handle(scheduler.runAtFixedRate(plugin, consumer(task), Math.max(1L, delayTicks) * MILLIS_PER_TICK,
                    periodTicks * MILLIS_PER_TICK, TimeUnit.MILLISECONDS));
        }
        if (delayTicks > 0) {
            return handle(scheduler.runDelayed(plugin, consumer(task), delayTicks * MILLIS_PER_TICK,
                    TimeUnit.MILLISECONDS));
        }
        return handle(scheduler.runNow(plugin, consumer(task)));
    }

    @Override
    public ScheduledTaskHandle runEntity(final Entity entity, final Runnable task, @Nullable final Runnable retired,
                                         final long delayTicks, final long periodTicks) {
        final EntityScheduler scheduler = entity.getScheduler();
        final Runnable onRetire = orNoOp(retired);
        if (periodTicks > 0) {
            return handle(scheduler.runAtFixedRate(plugin, consumer(task), onRetire,
                    Math.max(1L, delayTicks), periodTicks));
        }
        if (delayTicks > 0) {
            return handle(scheduler.runDelayed(plugin, consumer(task), onRetire, delayTicks));
        }
        return handle(scheduler.run(plugin, consumer(task), onRetire));
    }

    @Override
    public ScheduledTaskHandle runLocation(final Location location, final Runnable task,
                                           final long delayTicks, final long periodTicks) {
        final RegionScheduler scheduler = server.getRegionScheduler();
        if (periodTicks > 0) {
            return handle(scheduler.runAtFixedRate(plugin, location, consumer(task),
                    Math.max(1L, delayTicks), periodTicks));
        }
        if (delayTicks > 0) {
            return handle(scheduler.runDelayed(plugin, location, consumer(task), delayTicks));
        }
        return handle(scheduler.run(plugin, location, consumer(task)));
    }

    @Override
    public boolean isGlobalThread() {
        return server.isGlobalTickThread();
    }

    @Override
    public boolean isOwnedByCurrentRegion(final Entity entity) {
        return server.isOwnedByCurrentRegion(entity);
    }

    @Override
    public boolean isOwnedByCurrentRegion(final Location location) {
        return server.isOwnedByCurrentRegion(location);
    }

    @Override
    public void cancelTasks() {
        server.getGlobalRegionScheduler().cancelTasks(plugin);
        server.getAsyncScheduler().cancelTasks(plugin);
    }
}
