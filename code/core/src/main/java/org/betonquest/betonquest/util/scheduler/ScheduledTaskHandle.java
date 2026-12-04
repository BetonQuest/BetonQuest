package org.betonquest.betonquest.util.scheduler;

/**
 * Handle for a scheduled task that can be cancelled.
 */
@FunctionalInterface
public interface ScheduledTaskHandle {

    /**
     * Creates a handle that does nothing when cancelled.
     *
     * @return a no-op handle
     */
    static ScheduledTaskHandle noop() {
        return () -> {
        };
    }

    /**
     * Cancels the task.
     */
    void cancel();
}
