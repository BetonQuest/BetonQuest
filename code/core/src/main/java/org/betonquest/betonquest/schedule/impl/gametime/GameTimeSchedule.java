package org.betonquest.betonquest.schedule.impl.gametime;

import org.betonquest.betonquest.api.schedule.Schedule;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * A schedule evaluated against a configured game-time source.
 */
public interface GameTimeSchedule extends Schedule {

    /**
     * Gets this schedule's world and time-source configuration.
     *
     * @return the game-time configuration
     */
    GameTimeScheduleConfig config();

    /**
     * Gets the next execution strictly after the supplied time.
     *
     * @param time reference time
     * @return the next execution, if one is available
     */
    Optional<LocalDateTime> nextExecutionAfter(LocalDateTime time);
}