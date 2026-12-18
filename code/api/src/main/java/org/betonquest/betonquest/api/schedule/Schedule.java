package org.betonquest.betonquest.api.schedule;

import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;

import java.util.List;

/**
 * Data and options of a schedule that executes actions at specific times.
 *
 * @since 3.4.0
 */
public interface Schedule {

    /**
     * Gets the identifier of this schedule.
     *
     * @return the schedule identifier
     * @since 3.4.0
     */
    ScheduleIdentifier getId();

    /**
     * Gets the actions executed by this schedule.
     *
     * @return the actions to execute
     * @since 3.4.0
     */
    List<ActionIdentifier> getActions();

    /**
     * Gets the strategy used to recover missed executions.
     *
     * @return the catch-up strategy
     * @since 3.4.0
     */
    CatchupStrategy getCatchup();
}