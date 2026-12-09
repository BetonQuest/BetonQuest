package org.betonquest.betonquest.kernel.scheduler;

import org.betonquest.betonquest.api.scheduler.FoliaCompatibility;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.Nullable;

/**
 * {@link FoliaCompatibility} for Bukkit and Paper servers without region threads.
 * <p>
 * Every task runs on the primary server thread, so the entity and location overloads schedule on the global
 * thread as well. Entities are never retired from another thread on these servers, so the retired task is not run.
 */
public final class BukkitSchedulerCompatibility implements FoliaCompatibility {

    /**
     * The plugin owning all scheduled tasks.
     */
    private final Plugin plugin;

    /**
     * The Bukkit scheduler used to dispatch tasks.
     */
    private final BukkitScheduler scheduler;

    /**
     * Creates a compatibility layer using the given scheduler.
     *
     * @param plugin the plugin owning all scheduled tasks
     * @param scheduler the scheduler to dispatch tasks with
     */
    public BukkitSchedulerCompatibility(final Plugin plugin, final BukkitScheduler scheduler) {
        this.plugin = plugin;
        this.scheduler = scheduler;
    }

    private static ScheduledTaskHandle handle(final BukkitTask task) {
        return task::cancel;
    }

    @Override
    public ScheduledTaskHandle runGlobal(final Runnable task, final long delayTicks, final long periodTicks) {
        if (periodTicks > 0) {
            return handle(scheduler.runTaskTimer(plugin, task, Math.max(0L, delayTicks), periodTicks));
        }
        if (delayTicks > 0) {
            return handle(scheduler.runTaskLater(plugin, task, delayTicks));
        }
        return handle(scheduler.runTask(plugin, task));
    }

    @Override
    public ScheduledTaskHandle runAsync(final Runnable task, final long delayTicks, final long periodTicks) {
        if (periodTicks > 0) {
            return handle(scheduler.runTaskTimerAsynchronously(plugin, task, Math.max(0L, delayTicks), periodTicks));
        }
        if (delayTicks > 0) {
            return handle(scheduler.runTaskLaterAsynchronously(plugin, task, delayTicks));
        }
        return handle(scheduler.runTaskAsynchronously(plugin, task));
    }

    @Override
    public ScheduledTaskHandle runEntity(final Entity entity, final Runnable task, @Nullable final Runnable retired,
                                         final long delayTicks, final long periodTicks) {
        return runGlobal(task, delayTicks, periodTicks);
    }

    @Override
    public ScheduledTaskHandle runLocation(final Location location, final Runnable task,
                                           final long delayTicks, final long periodTicks) {
        return runGlobal(task, delayTicks, periodTicks);
    }

    @Override
    public boolean isGlobalThread() {
        return Bukkit.isPrimaryThread();
    }

    @Override
    public boolean isOwnedByCurrentRegion(final Entity entity) {
        return isGlobalThread();
    }

    @Override
    public boolean isOwnedByCurrentRegion(final Location location) {
        return isGlobalThread();
    }

    @Override
    public void cancelTasks() {
        scheduler.cancelTasks(plugin);
    }
}
