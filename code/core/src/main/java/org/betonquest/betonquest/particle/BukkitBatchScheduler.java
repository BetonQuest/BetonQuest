package org.betonquest.betonquest.particle;

import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;

import java.util.Iterator;
import java.util.concurrent.atomic.AtomicReference;

/**
 * A scheduler that executes batches of tasks using the injected {@link SchedulerProvider}.
 * <p>
 * This implementation allows execution of runnables with a specified delay between each task,
 * either synchronously on the primary server thread or asynchronously on a separate thread.
 * <p>
 * The delay is rounded down to the nearest 50ms because scheduler delays are counted in ticks.
 */
public class BukkitBatchScheduler implements BatchScheduler {

    /**
     * The scheduler provider.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Whether to run the tasks in sync.
     */
    private final boolean runInSync;

    /**
     * Create a new {@link BukkitBatchScheduler}.
     *
     * @param schedulerProvider the scheduler provider to schedule the batches
     * @param runInSync         whether to run the tasks in sync
     */
    public BukkitBatchScheduler(final SchedulerProvider schedulerProvider, final boolean runInSync) {
        this.schedulerProvider = schedulerProvider;
        this.runInSync = runInSync;
    }

    @Override
    public Runnable scheduleBatch(final Iterator<Runnable> batch, final long delayMillis) {
        final long delayTicks = Math.max(1, delayMillis / 50);
        final AtomicReference<ScheduledTaskHandle> handle = new AtomicReference<>();
        final Runnable batchRunner = () -> {
            if (batch.hasNext()) {
                batch.next().run();
            } else {
                handle.get().cancel();
            }
        };
        handle.set(runInSync
                ? schedulerProvider.runTaskTimer(batchRunner, 0, delayTicks)
                : schedulerProvider.runTaskTimerAsync(batchRunner, 0, delayTicks));
        return () -> handle.get().cancel();
    }
}
