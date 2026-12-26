package org.betonquest.betonquest.api.scheduler;

import org.bukkit.plugin.Plugin;

/**
 * Represents a task that can be scheduled on the server.
 *
 * @since 3.4.0
 */
public interface PlatformTask {

    /**
     * Checks if the task is cancelled.
     *
     * @return true if the task is cancelled, false otherwise
     * @since 3.4.0
     */
    boolean isCancelled();

    /**
     * Checks if the task is repeating.
     *
     * @return true if the task is repeating, false otherwise
     * @since 3.4.0
     */
    boolean isRepeating();

    /**
     * Gets the plugin that this task was scheduled for.
     *
     * @return the plugin associated with this task
     * @since 3.4.0
     */
    Plugin getPlugin();

    /**
     * Attempts to cancel the task.
     *
     * @since 3.4.0
     */
    void cancel();
}
