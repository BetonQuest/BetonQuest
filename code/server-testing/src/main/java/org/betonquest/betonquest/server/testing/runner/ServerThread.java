package org.betonquest.betonquest.server.testing.runner;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Executes code on the server's main thread for server-side tests running on their own thread.
 */
public final class ServerThread {

    /**
     * Maximum duration to wait for the main thread.
     */
    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    /**
     * Duration of a single server tick.
     */
    private static final Duration TICK = Duration.ofMillis(50);

    /**
     * Plugin owning the scheduled tasks.
     */
    private final Plugin plugin;

    /**
     * Creates a server thread helper.
     *
     * @param plugin the plugin owning the scheduled tasks
     */
    public ServerThread(final Plugin plugin) {
        this.plugin = plugin;
    }

    private static Exception unwrap(final ExecutionException exception) {
        final Throwable cause = exception.getCause();
        if (cause instanceof final Error error) {
            throw error;
        }
        return cause instanceof final Exception checked ? checked : exception;
    }

    /**
     * Executes a task on the main thread and waits for its result.
     * If called on the main thread, the task is executed directly.
     *
     * @param task the task to execute
     * @param <T>  the result type
     * @return the result of the task
     * @throws Exception the exception thrown by the task, or if waiting failed or timed out
     */
    @SuppressWarnings("PMD.SignatureDeclareThrowsException")
    public <T> T call(final Callable<T> task) throws Exception {
        if (Bukkit.isPrimaryThread()) {
            return task.call();
        }
        final Future<T> future = plugin.getServer().getScheduler().callSyncMethod(plugin, task);
        try {
            return future.get(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
        } catch (final ExecutionException exception) {
            throw unwrap(exception);
        } catch (final TimeoutException exception) {
            future.cancel(false);
            throw exception;
        }
    }

    /**
     * Waits until the server has processed the given number of ticks.
     *
     * @param ticks the number of ticks to wait
     * @throws InterruptedException  if the current thread is interrupted while waiting
     * @throws TimeoutException      if the server did not process the ticks in time
     * @throws IllegalStateException if called on the main thread, which would block the server
     */
    public void awaitTicks(final int ticks) throws InterruptedException, TimeoutException {
        if (Bukkit.isPrimaryThread()) {
            throw new IllegalStateException("Waiting for ticks on the main thread would block the server");
        }
        final CompletableFuture<Void> done = new CompletableFuture<>();
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> done.complete(null), ticks);
        try {
            done.get(TIMEOUT.plus(TICK.multipliedBy(ticks)).toMillis(), TimeUnit.MILLISECONDS);
        } catch (final ExecutionException exception) {
            throw new IllegalStateException("Waiting for ticks failed", exception);
        }
    }
}
