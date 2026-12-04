package org.betonquest.betonquest.util.scheduler;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;

/**
 * {@link SchedulerProvider} for Bukkit servers, using the injected scheduler.
 */
@SuppressWarnings({"PMD.TooManyMethods", "PMD.AvoidCatchingGenericException"})
public final class BukkitSchedulerProvider implements SchedulerProvider {

    /**
     * The plugin owning all scheduled tasks.
     */
    private final Plugin plugin;

    /**
     * The Bukkit scheduler used to dispatch tasks.
     */
    private final BukkitScheduler scheduler;

    /**
     * Creates a provider using the given scheduler.
     *
     * @param plugin the plugin owning all scheduled tasks
     * @param scheduler the scheduler to use
     */
    public BukkitSchedulerProvider(final Plugin plugin, final BukkitScheduler scheduler) {
        this.plugin = plugin;
        this.scheduler = scheduler;
    }

    private static <T> void complete(final CompletableFuture<T> future, final Callable<T> task) {
        try {
            future.complete(task.call());
        } catch (final Throwable throwable) {
            future.completeExceptionally(throwable);
        }
    }

    private static <T> CompletableFuture<T> failedFuture(final Throwable throwable) {
        final CompletableFuture<T> future = new CompletableFuture<>();
        future.completeExceptionally(throwable);
        return future;
    }

    private ScheduledTaskHandle handle(final BukkitTask task) {
        if (task == null) {
            return ScheduledTaskHandle.noop();
        }
        return task::cancel;
    }

    @Override
    public ScheduledTaskHandle runTask(final Runnable task) {
        if (task == null) {
            return ScheduledTaskHandle.noop();
        }
        return handle(scheduler.runTask(plugin, task));
    }

    @Override
    public ScheduledTaskHandle runTaskLater(final Runnable task, final long delayTicks) {
        if (task == null) {
            return ScheduledTaskHandle.noop();
        }
        return handle(scheduler.runTaskLater(plugin, task, delayTicks));
    }

    @Override
    public ScheduledTaskHandle runTaskTimer(final Runnable task, final long delayTicks, final long periodTicks) {
        if (task == null) {
            return ScheduledTaskHandle.noop();
        }
        return handle(scheduler.runTaskTimer(plugin, task, delayTicks, periodTicks));
    }

    @Override
    public ScheduledTaskHandle runTaskAsync(final Runnable task) {
        if (task == null) {
            return ScheduledTaskHandle.noop();
        }
        return handle(scheduler.runTaskAsynchronously(plugin, task));
    }

    @Override
    public ScheduledTaskHandle runTaskLaterAsync(final Runnable task, final long delayTicks) {
        if (task == null) {
            return ScheduledTaskHandle.noop();
        }
        return handle(scheduler.runTaskLaterAsynchronously(plugin, task, delayTicks));
    }

    @Override
    public ScheduledTaskHandle runTaskTimerAsync(final Runnable task, final long delayTicks, final long periodTicks) {
        if (task == null) {
            return ScheduledTaskHandle.noop();
        }
        return handle(scheduler.runTaskTimerAsynchronously(plugin, task, delayTicks, periodTicks));
    }

    @Override
    public ScheduledTaskHandle runTaskForEntity(final Entity entity, final Runnable task) {
        return runTask(task);
    }

    @Override
    public ScheduledTaskHandle runTaskForEntity(final Entity entity, final Runnable task, final Runnable retired, final long delayTicks) {
        return runTaskLater(task, delayTicks);
    }

    @Override
    public ScheduledTaskHandle runTaskTimerForEntity(final Entity entity, final Runnable task, final Runnable retired, final long delayTicks, final long periodTicks) {
        return runTaskTimer(task, delayTicks, periodTicks);
    }

    @Override
    public ScheduledTaskHandle runTaskForLocation(final Location location, final Runnable task) {
        return runTask(task);
    }

    @Override
    public ScheduledTaskHandle runTaskLaterForLocation(final Location location, final Runnable task, final long delayTicks) {
        return runTaskLater(task, delayTicks);
    }

    @Override
    public ScheduledTaskHandle runTaskTimerForLocation(final Location location, final Runnable task, final long delayTicks, final long periodTicks) {
        return runTaskTimer(task, delayTicks, periodTicks);
    }

    @Override
    public <T> CompletableFuture<T> callSync(final Callable<T> task) {
        if (task == null) {
            return CompletableFuture.completedFuture(null);
        }
        if (Bukkit.isPrimaryThread()) {
            try {
                return CompletableFuture.completedFuture(task.call());
            } catch (final Throwable throwable) {
                return failedFuture(throwable);
            }
        }
        final CompletableFuture<T> future = new CompletableFuture<>();
        runTask(() -> complete(future, task));
        return future;
    }

    @Override
    public <T> CompletableFuture<T> callSyncForEntity(final Entity entity, final Callable<T> task) {
        return callSync(task);
    }

    @Override
    public CompletableFuture<Boolean> teleportAsync(final Entity entity, final Location location) {
        return teleportAsync(entity, location, null);
    }

    @Override
    public CompletableFuture<Boolean> teleportAsync(final Entity entity, final Location location, final TeleportCause cause) {
        if (entity == null || location == null) {
            return CompletableFuture.completedFuture(false);
        }
        if (Bukkit.isPrimaryThread()) {
            try {
                return CompletableFuture.completedFuture(teleport(entity, location, cause));
            } catch (final Throwable throwable) {
                return failedFuture(throwable);
            }
        }
        final CompletableFuture<Boolean> future = new CompletableFuture<>();
        runTask(() -> {
            try {
                future.complete(teleport(entity, location, cause));
            } catch (final Throwable throwable) {
                future.completeExceptionally(throwable);
            }
        });
        return future;
    }

    private boolean teleport(final Entity entity, final Location location, final TeleportCause cause) {
        if (cause == null) {
            return entity.teleport(location);
        }
        return entity.teleport(location, cause);
    }

    @Override
    public boolean isFolia() {
        return false;
    }

    @Override
    public boolean isPrimaryThread() {
        return Bukkit.isPrimaryThread();
    }

    @Override
    public boolean isOwnedByCurrentRegion(final Entity entity) {
        return isPrimaryThread();
    }

    @Override
    public boolean isOwnedByCurrentRegion(final Location location) {
        return isPrimaryThread();
    }

    @Override
    public void cancelTasks() {
        scheduler.cancelTasks(plugin);
    }
}
