package org.betonquest.betonquest.logger.handler.history;

import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.time.InstantSource;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.logging.LogRecord;

/**
 * LogRecord Queue that cleans old records by using a {@link SchedulerProvider} to drop expired records regularly.
 */
public class BukkitSchedulerCleaningLogQueue extends QueueBackedLogRecordQueue {

    /**
     * Time that new log records are valid for.
     */
    private final Duration validFor;

    /**
     * Instant source to get the current time when comparing {@link LogRecord}s.
     */
    private final InstantSource instantSource;

    /**
     * Create a log record queue cleaned by a scheduler. The scheduler will not be started until
     * {@link #runCleanupTimerAsynchronously(SchedulerProvider, long, long)} is called.
     *
     * @param instantSource instant source
     * @param validFor      duration that log records should be valid for
     */
    public BukkitSchedulerCleaningLogQueue(final InstantSource instantSource, final Duration validFor) {
        super(new ConcurrentLinkedQueue<>());
        this.validFor = validFor;
        this.instantSource = instantSource;
    }

    /**
     * Start a new task that regularly removes old entries from the log queue.
     *
     * @param schedulerProvider scheduler provider to run the task in
     * @param delay             the ticks to wait before running the task for the first time
     * @param period            the ticks to wait between runs
     * @return a handle that cancels the task
     */
    public ScheduledTaskHandle runCleanupTimerAsynchronously(final SchedulerProvider schedulerProvider,
                                                             final long delay, final long period) {
        return schedulerProvider.runTaskTimerAsync(() -> {
            while (isExpired(getRecordQueue().peek())) {
                getRecordQueue().remove();
            }
        }, delay, period);
    }

    private boolean isExpired(@Nullable final LogRecord record) {
        return record != null && record.getInstant().isBefore(instantSource.instant().minus(validFor));
    }
}
