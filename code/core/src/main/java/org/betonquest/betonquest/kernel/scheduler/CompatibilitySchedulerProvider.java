package org.betonquest.betonquest.kernel.scheduler;

import org.betonquest.betonquest.api.scheduler.FoliaCompatibility;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;

/**
 * {@link SchedulerProvider} that maps every call onto the {@link FoliaCompatibility} of the running server.
 * <p>
 * Null tasks and null targets are ignored: they return a no-op handle, or a future completed with {@code null}.
 */
@SuppressWarnings("PMD.TooManyMethods")
public final class CompatibilitySchedulerProvider implements SchedulerProvider {

    /**
     * The scheduling backend of the running server.
     */
    private final FoliaCompatibility compatibility;

    /**
     * Creates a provider that delegates to the given backend.
     *
     * @param compatibility the scheduling backend of the running server
     */
    public CompatibilitySchedulerProvider(final FoliaCompatibility compatibility) {
        this.compatibility = compatibility;
    }

    @Override
    public ScheduledTaskHandle runTask(final Runnable task) {
        return runGlobal(task, 0, 0);
    }

    @Override
    public ScheduledTaskHandle runTaskLater(final Runnable task, final long delayTicks) {
        return runGlobal(task, delayTicks, 0);
    }

    @Override
    public ScheduledTaskHandle runTaskTimer(final Runnable task, final long delayTicks, final long periodTicks) {
        return runGlobal(task, delayTicks, periodTicks);
    }

    @Override
    public ScheduledTaskHandle runTaskAsync(final Runnable task) {
        return runAsync(task, 0, 0);
    }

    @Override
    public ScheduledTaskHandle runTaskLaterAsync(final Runnable task, final long delayTicks) {
        return runAsync(task, delayTicks, 0);
    }

    @Override
    public ScheduledTaskHandle runTaskTimerAsync(final Runnable task, final long delayTicks, final long periodTicks) {
        return runAsync(task, delayTicks, periodTicks);
    }

    @Override
    public ScheduledTaskHandle runTaskForEntity(final Entity entity, final Runnable task) {
        return runEntity(entity, task, null, 0, 0);
    }

    @Override
    public ScheduledTaskHandle runTaskForEntity(final Entity entity, final Runnable task, @Nullable final Runnable retired,
                                                final long delayTicks) {
        return runEntity(entity, task, retired, delayTicks, 0);
    }

    @Override
    public ScheduledTaskHandle runTaskTimerForEntity(final Entity entity, final Runnable task, @Nullable final Runnable retired,
                                                     final long delayTicks, final long periodTicks) {
        return runEntity(entity, task, retired, delayTicks, periodTicks);
    }

    @Override
    public ScheduledTaskHandle runTaskForLocation(final Location location, final Runnable task) {
        return runLocation(location, task, 0, 0);
    }

    @Override
    public ScheduledTaskHandle runTaskLaterForLocation(final Location location, final Runnable task, final long delayTicks) {
        return runLocation(location, task, delayTicks, 0);
    }

    @Override
    public ScheduledTaskHandle runTaskTimerForLocation(final Location location, final Runnable task,
                                                       final long delayTicks, final long periodTicks) {
        return runLocation(location, task, delayTicks, periodTicks);
    }

    @Override
    public <T> CompletableFuture<T> callSync(final Callable<T> task) {
        if (task == null) {
            return CompletableFuture.completedFuture(null);
        }
        return compatibility.callGlobal(task);
    }

    @Override
    public <T> CompletableFuture<T> callSyncForEntity(final Entity entity, final Callable<T> task) {
        if (entity == null) {
            return callSync(task);
        }
        if (task == null) {
            return CompletableFuture.completedFuture(null);
        }
        return compatibility.callEntity(entity, task);
    }

    @Override
    public boolean isPrimaryThread() {
        return compatibility.isGlobalThread();
    }

    @Override
    public boolean isOwnedByCurrentRegion(final Entity entity) {
        return entity != null && compatibility.isOwnedByCurrentRegion(entity);
    }

    @Override
    public boolean isOwnedByCurrentRegion(final Location location) {
        return location != null && compatibility.isOwnedByCurrentRegion(location);
    }

    @Override
    public void cancelTasks() {
        compatibility.cancelTasks();
    }

    private ScheduledTaskHandle runGlobal(final Runnable task, final long delayTicks, final long periodTicks) {
        if (task == null) {
            return ScheduledTaskHandle.noop();
        }
        return compatibility.runGlobal(task, delayTicks, periodTicks);
    }

    private ScheduledTaskHandle runAsync(final Runnable task, final long delayTicks, final long periodTicks) {
        if (task == null) {
            return ScheduledTaskHandle.noop();
        }
        return compatibility.runAsync(task, delayTicks, periodTicks);
    }

    private ScheduledTaskHandle runEntity(final Entity entity, final Runnable task, @Nullable final Runnable retired,
                                          final long delayTicks, final long periodTicks) {
        if (entity == null || task == null) {
            return ScheduledTaskHandle.noop();
        }
        return compatibility.runEntity(entity, task, retired, delayTicks, periodTicks);
    }

    private ScheduledTaskHandle runLocation(final Location location, final Runnable task,
                                            final long delayTicks, final long periodTicks) {
        if (location == null || task == null) {
            return ScheduledTaskHandle.noop();
        }
        return compatibility.runLocation(location, task, delayTicks, periodTicks);
    }
}
