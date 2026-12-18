package org.betonquest.betonquest.api.schedule;

/**
 * Defines how a scheduler behaves if an execution of a schedule was missed.
 *
 * @since 3.4.0
 */
public enum CatchupStrategy {

    /**
     * Do not catch up missed schedules.
     */
    NONE,

    /**
     * Catch up only once, even if a schedule was missed multiple times.
     */
    ONE,

    /**
     * Catch up all missed schedules.
     */
    ALL
}
