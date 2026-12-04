package org.betonquest.betonquest.util.scheduler;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;

/**
 * Schedules work on the scheduler of the server the plugin is running on.
 * <p>
 * Implementations route tasks to the correct thread or region: on Bukkit all
 * synchronous work runs on the primary server thread, on Folia work runs on
 * the global, entity or location region scheduler as appropriate.
 */
@SuppressWarnings("PMD.TooManyMethods")
public interface SchedulerProvider {

    /**
     * Runs a plugin-global task on the next tick.
     *
     * @param task the task to run
     * @return a handle that cancels the task
     */
    ScheduledTaskHandle runTask(Runnable task);

    /**
     * Runs a plugin-global task after the given delay.
     *
     * @param task the task to run
     * @param delayTicks the delay in ticks
     * @return a handle that cancels the task
     */
    ScheduledTaskHandle runTaskLater(Runnable task, long delayTicks);

    /**
     * Runs a plugin-global task repeatedly.
     *
     * @param task the task to run
     * @param delayTicks the delay before the first run in ticks
     * @param periodTicks the period between runs in ticks
     * @return a handle that cancels the task
     */
    ScheduledTaskHandle runTaskTimer(Runnable task, long delayTicks, long periodTicks);

    /**
     * Runs a plugin-global task asynchronously.
     *
     * @param task the task to run
     * @return a handle that cancels the task
     */
    ScheduledTaskHandle runTaskAsync(Runnable task);

    /**
     * Runs a plugin-global task asynchronously after the given delay.
     *
     * @param task the task to run
     * @param delayTicks the delay in ticks
     * @return a handle that cancels the task
     */
    ScheduledTaskHandle runTaskLaterAsync(Runnable task, long delayTicks);

    /**
     * Runs a plugin-global task asynchronously and repeatedly.
     *
     * @param task the task to run
     * @param delayTicks the delay before the first run in ticks
     * @param periodTicks the period between runs in ticks
     * @return a handle that cancels the task
     */
    ScheduledTaskHandle runTaskTimerAsync(Runnable task, long delayTicks, long periodTicks);

    /**
     * Runs a task on the region owning the entity. On Bukkit this is the
     * primary server thread.
     *
     * @param entity the entity whose region owns the task
     * @param task the task to run
     * @return a handle that cancels the task, or a no-op handle for a retired entity
     */
    ScheduledTaskHandle runTaskForEntity(Entity entity, Runnable task);

    /**
     * Runs a task on the region owning the entity after the given delay. On
     * Bukkit this is the primary server thread.
     *
     * @param entity the entity whose region owns the task
     * @param task the task to run
     * @param retired the fallback task if the entity is retired before execution
     * @param delayTicks the delay in ticks
     * @return a handle that cancels the task, or a no-op handle for a retired entity
     */
    ScheduledTaskHandle runTaskForEntity(Entity entity, Runnable task, Runnable retired, long delayTicks);

    /**
     * Runs a task repeatedly on the region owning the entity. On Bukkit this
     * is the primary server thread.
     *
     * @param entity the entity whose region owns the task
     * @param task the task to run
     * @param retired the fallback task if the entity is retired before execution
     * @param delayTicks the delay before the first run in ticks
     * @param periodTicks the period between runs in ticks
     * @return a handle that cancels the task, or a no-op handle for a retired entity
     */
    ScheduledTaskHandle runTaskTimerForEntity(Entity entity, Runnable task, Runnable retired, long delayTicks, long periodTicks);

    /**
     * Runs a task in the region owning the location. On Bukkit this is the
     * primary server thread.
     *
     * @param location the location whose region owns the task
     * @param task the task to run
     * @return a handle that cancels the task
     */
    ScheduledTaskHandle runTaskForLocation(Location location, Runnable task);

    /**
     * Runs a task in the region owning the location after the given delay. On
     * Bukkit this is the primary server thread.
     *
     * @param location the location whose region owns the task
     * @param task the task to run
     * @param delayTicks the delay in ticks
     * @return a handle that cancels the task
     */
    ScheduledTaskHandle runTaskLaterForLocation(Location location, Runnable task, long delayTicks);

    /**
     * Runs a task repeatedly in the region owning the location. On Bukkit this
     * is the primary server thread.
     *
     * @param location the location whose region owns the task
     * @param task the task to run
     * @param delayTicks the delay before the first run in ticks
     * @param periodTicks the period between runs in ticks
     * @return a handle that cancels the task
     */
    ScheduledTaskHandle runTaskTimerForLocation(Location location, Runnable task, long delayTicks, long periodTicks);

    /**
     * Calls a callable on the global tick thread and returns its result.
     * Executes inline when already on the correct thread.
     *
     * @param task the callable to execute
     * @param <T> the result type
     * @return a future completed with the callable's value, or exceptionally on failure
     */
    <T> CompletableFuture<T> callSync(Callable<T> task);

    /**
     * Calls a callable on the region owning the entity and returns its result.
     * Executes inline when already on the correct region.
     *
     * @param entity the entity whose region owns the call
     * @param task the callable to execute
     * @param <T> the result type
     * @return a future completed with the callable's value, or exceptionally on failure
     */
    <T> CompletableFuture<T> callSyncForEntity(Entity entity, Callable<T> task);

    /**
     * Teleports an entity asynchronously where supported.
     *
     * @param entity the entity to teleport
     * @param location the target location
     * @return a future completed with the teleport result
     */
    CompletableFuture<Boolean> teleportAsync(Entity entity, Location location);

    /**
     * Teleports an entity asynchronously with the given cause where supported.
     *
     * @param entity the entity to teleport
     * @param location the target location
     * @param cause the cause of the teleport
     * @return a future completed with the teleport result
     */
    CompletableFuture<Boolean> teleportAsync(Entity entity, Location location, TeleportCause cause);

    /**
     * Checks whether the server is running Folia.
     *
     * @return true when Folia schedulers are available
     */
    boolean isFolia();

    /**
     * Checks whether the current thread is the primary tick thread. On Folia
     * this is the global tick thread.
     *
     * @return true when called on the primary thread
     */
    boolean isPrimaryThread();

    /**
     * Checks whether the current thread owns the region of the entity.
     *
     * @param entity the entity to check
     * @return true when the current thread owns the entity's region
     */
    boolean isOwnedByCurrentRegion(Entity entity);

    /**
     * Checks whether the current thread owns the region of the location.
     *
     * @param location the location to check
     * @return true when the current thread owns the location's region
     */
    boolean isOwnedByCurrentRegion(Location location);

    /**
     * Cancels all tasks scheduled by this plugin on all schedulers.
     */
    void cancelTasks();
}
