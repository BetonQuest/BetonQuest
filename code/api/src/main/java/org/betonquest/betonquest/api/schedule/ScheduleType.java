package org.betonquest.betonquest.api.schedule;

/**
 * Groups the factory and scheduler for one registered schedule type.
 *
 * @param <S> the schedule type
 * @param <T> the time type used by the scheduler
 * @since 3.4.0
 */
public interface ScheduleType<S extends Schedule, T> {

    /**
     * Gets the factory used to parse this schedule type.
     *
     * @return the schedule factory
     * @since 3.4.0
     */
    ScheduleFactory<S> scheduleFactory();

    /**
     * Gets the scheduler used to run this schedule type.
     *
     * @return the scheduler
     * @since 3.4.0
     */
    Scheduler<S, T> scheduler();
}