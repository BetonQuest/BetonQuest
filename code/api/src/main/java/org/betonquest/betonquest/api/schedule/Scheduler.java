package org.betonquest.betonquest.api.schedule;

/**
 * Runs schedules of a specific type.
 *
 * @param <S> the schedule type
 * @param <T> the time type used by the scheduler
 * @since 3.4.0
 */
public interface Scheduler<S extends Schedule, T> {

    /**
     * Adds a schedule to this scheduler. It remains inactive until the scheduler starts.
     *
     * @param schedule the schedule to add
     * @since 3.4.0
     */
    void addSchedule(S schedule);

    /**
     * Starts this scheduler using its current time.
     *
     * @since 3.4.0
     */
    void start();

    /**
     * Starts this scheduler using the supplied time.
     *
     * @param now the current time
     * @since 3.4.0
     */
    void start(T now);

    /**
     * Stops this scheduler and clears its schedules.
     *
     * @since 3.4.0
     */
    void stop();

    /**
     * Checks whether this scheduler is running.
     *
     * @return {@code true} if this scheduler is running
     * @since 3.4.0
     */
    boolean isRunning();
}