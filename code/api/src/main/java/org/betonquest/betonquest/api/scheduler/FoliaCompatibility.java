package org.betonquest.betonquest.api.scheduler;

import org.betonquest.betonquest.api.QuestException;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Schedules work on the threads of the server the plugin runs on.
 * <p>
 * Timing parameters are in server ticks (one tick is 50 milliseconds):
 * <ul>
 *     <li>A delay of zero or less runs the task on the next tick.</li>
 *     <li>A period of zero or less runs the task once, a positive period runs it repeatedly.</li>
 * </ul>
 * <p>
 * Implementations never block a thread that is currently running a region tick. Work for a location or
 * entity that is not owned by the current thread is always submitted to the owning region, so callers
 * chain follow-up work through the returned futures instead of waiting for them.
 */
public interface FoliaCompatibility {

    /**
     * Runs a task on the global thread, which is the only thread that may touch plugin-global state.
     *
     * @param task the task to run
     * @param delayTicks the delay before the first run, zero or less for the next tick
     * @param periodTicks the period between runs, zero or less to run once
     * @return a handle that cancels the task
     */
    ScheduledTaskHandle runGlobal(Runnable task, long delayTicks, long periodTicks);

    /**
     * Runs a task on a thread that is not a server tick thread.
     *
     * @param task the task to run
     * @param delayTicks the delay before the first run, zero or less for the next tick
     * @param periodTicks the period between runs, zero or less to run once
     * @return a handle that cancels the task
     */
    ScheduledTaskHandle runAsync(Runnable task, long delayTicks, long periodTicks);

    /**
     * Runs a task on the thread that owns the region of the entity. If the entity is removed before the task
     * runs, the retired task runs instead. Where the server never retires an entity from another thread,
     * the retired task is not run.
     *
     * @param entity the entity whose region owns the task
     * @param task the task to run
     * @param retired the task to run instead when the entity is removed, may be {@code null}
     * @param delayTicks the delay before the first run, zero or less for the next tick
     * @param periodTicks the period between runs, zero or less to run once
     * @return a handle that cancels the task, a no-op handle if the entity is already removed
     */
    ScheduledTaskHandle runEntity(Entity entity, Runnable task, @Nullable Runnable retired, long delayTicks, long periodTicks);

    /**
     * Runs a task on the thread that owns the region containing the location. The location does not need to be
     * near any player.
     *
     * @param location the location whose region owns the task
     * @param task the task to run
     * @param delayTicks the delay before the first run, zero or less for the next tick
     * @param periodTicks the period between runs, zero or less to run once
     * @return a handle that cancels the task
     */
    ScheduledTaskHandle runLocation(Location location, Runnable task, long delayTicks, long periodTicks);

    /**
     * Checks whether the current thread is the global thread.
     *
     * @return true when the current thread may touch plugin-global state
     */
    boolean isGlobalThread();

    /**
     * Checks whether the current thread owns the region of the entity and may touch it directly.
     *
     * @param entity the entity to check
     * @return true when the current thread owns the region of the entity
     */
    boolean isOwnedByCurrentRegion(Entity entity);

    /**
     * Checks whether the current thread owns the region containing the location and may touch it directly.
     *
     * @param location the location to check
     * @return true when the current thread owns the region containing the location
     */
    boolean isOwnedByCurrentRegion(Location location);

    /**
     * Cancels the tasks this plugin scheduled through the global and async schedulers.
     */
    void cancelTasks();

    /**
     * Calls a callable on the global thread. The callable runs inline when the current thread already is the
     * global thread.
     *
     * @param task the callable to run
     * @param <T> the result type
     * @return a future completed with the result, or exceptionally with the exception thrown by the callable
     */
    default <T> CompletableFuture<T> callGlobal(final Callable<T> task) {
        return call(task, isGlobalThread(), runnable -> runGlobal(runnable, 0, 0));
    }

    /**
     * Calls a callable on the thread owning the region of the entity. The callable runs inline when the current
     * thread already owns that region.
     *
     * @param entity the entity whose region runs the callable
     * @param task the callable to run
     * @param <T> the result type
     * @return a future completed with the result, or exceptionally with the exception thrown by the callable
     *         or because the entity was retired or the task was rejected
     */
    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    default <T> CompletableFuture<T> callEntity(final Entity entity, final Callable<T> task) {
        final CompletableFuture<T> future = new CompletableFuture<>();
        if (isOwnedByCurrentRegion(entity)) {
            run(future, task);
            return future;
        }
        try {
            runEntity(entity, () -> run(future, task), () -> future.completeExceptionally(
                    new QuestException("Entity was retired before the task could run.")), 0, 0);
        } catch (final RuntimeException exception) {
            future.completeExceptionally(exception);
        }
        return future;
    }

    /**
     * Calls a callable on the thread owning the region containing the location. The callable runs inline when the
     * current thread already owns that region.
     *
     * @param location the location whose region runs the callable
     * @param task the callable to run
     * @param <T> the result type
     * @return a future completed with the result, or exceptionally with the exception thrown by the callable
     */
    default <T> CompletableFuture<T> callLocation(final Location location, final Callable<T> task) {
        return call(task, isOwnedByCurrentRegion(location), runnable -> runLocation(location, runnable, 0, 0));
    }

    /**
     * Runs the callable inline when {@code inline} is true, otherwise hands it to {@code submit}.
     *
     * @param task the callable to run
     * @param inline whether the current thread already is the correct thread
     * @param submit schedules a runnable on the correct thread
     * @param <T> the result type
     * @return the future of the call
     */
    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    private static <T> CompletableFuture<T> call(final Callable<T> task, final boolean inline,
                                                 final Consumer<Runnable> submit) {
        final CompletableFuture<T> future = new CompletableFuture<>();
        final Runnable runnable = () -> run(future, task);
        if (inline) {
            runnable.run();
        } else {
            try {
                submit.accept(runnable);
            } catch (final RuntimeException exception) {
                future.completeExceptionally(exception);
            }
        }
        return future;
    }

    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    private static <T> void run(final CompletableFuture<T> future, final Callable<T> task) {
        try {
            future.complete(task.call());
        } catch (final Throwable throwable) {
            future.completeExceptionally(throwable);
        }
    }
}
