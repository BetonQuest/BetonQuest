package org.betonquest.betonquest.schedule.impl.gametime.daily;

import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.schedule.AbstractSchedule;
import org.betonquest.betonquest.api.schedule.CatchupStrategy;
import org.betonquest.betonquest.schedule.impl.gametime.GameTimeSchedule;
import org.betonquest.betonquest.schedule.impl.gametime.GameTimeScheduleConfig;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * A daily schedule evaluated against a configured world's game time.
 */
public class GameTimeDailySchedule extends AbstractSchedule implements GameTimeSchedule {

    /**
     * World and calendar settings for this schedule.
     */
    private final GameTimeScheduleConfig gameTimeConfig;

    /**
     * Local time of day when the schedule runs.
     */
    private final LocalTime timeToRun;

    /**
     * Creates a daily game-time schedule.
     *
     * @param scheduleID schedule identifier
     * @param actions    actions to execute
     * @param catchup    missed-run strategy
     * @param config     world and time-source configuration
     * @param timeToRun  time of day to execute
     */
    public GameTimeDailySchedule(final ScheduleIdentifier scheduleID, final List<ActionIdentifier> actions,
                                 final CatchupStrategy catchup, final GameTimeScheduleConfig config, final LocalTime timeToRun) {
        super(scheduleID, actions, catchup);
        this.gameTimeConfig = config;
        this.timeToRun = timeToRun;
    }

    @Override
    public GameTimeScheduleConfig config() {
        return gameTimeConfig;
    }

    @Override
    public Optional<LocalDateTime> nextExecutionAfter(final LocalDateTime time) {
        LocalDateTime nextExecution = time.toLocalDate().atTime(timeToRun);
        if (!nextExecution.isAfter(time)) {
            nextExecution = nextExecution.plusDays(1);
        }
        return Optional.of(nextExecution);
    }
}
